import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class DB {
    private static Connection konek() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/bioskop", "root", "");
    }
    public static List<Film> film(String tipe) throws SQLException {
        List<Film> list = new ArrayList<>();
        try (Connection c = konek(); PreparedStatement p = c.prepareStatement("SELECT * FROM film WHERE tipe=?")) {
            p.setString(1, tipe);
            ResultSet r = p.executeQuery();
            while (r.next()) {
                int id = r.getInt("id"), th = r.getInt("tahun"), h = r.getInt("harga");
                String j = r.getString("judul"), g = r.getString("genre"), ps = r.getString("poster");
                list.add(tipe.equals("SEWA") ? new FilmSewa(id, j, g, th, h, ps) : new FilmTayang(id, j, g, th, h, ps));
            }
        }
        return list;
    }
    public static List<Jadwal> jadwal(int filmId) throws SQLException {
        List<Jadwal> list = new ArrayList<>();
        String q = "SELECT j.id, TIME_FORMAT(j.jam,'%H:%i'), c.nama, c.harga FROM jadwal j JOIN cinema c ON c.id=j.cinema_id WHERE j.film_id=? ORDER BY c.id, j.jam";
        try (Connection c = konek(); PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, filmId);
            ResultSet r = p.executeQuery();
            while (r.next()) list.add(new Jadwal(r.getInt(1), r.getString(2), r.getString(3), r.getInt(4)));
        }
        return list;
    }
    public static Set<String> kursiTerisi(int jadwalId, LocalDate tgl) throws SQLException {
        Set<String> set = new HashSet<>();
        try (Connection c = konek(); PreparedStatement p = c.prepareStatement("SELECT kursi FROM tiket WHERE jadwal_id=? AND tanggal=?")) {
            p.setInt(1, jadwalId);
            p.setString(2, tgl.toString());
            ResultSet r = p.executeQuery();
            while (r.next()) set.add(r.getString(1));
        }
        return set;
    }
    public static Detail detail(int filmId) throws SQLException {
        try (Connection c = konek(); PreparedStatement p = c.prepareStatement("SELECT sinopsis,durasi,sutradara,rilis FROM film WHERE id=?")) {
            p.setInt(1, filmId);
            ResultSet r = p.executeQuery();
            r.next();
            java.sql.Date t = r.getDate(4);
            return new Detail(r.getString(1), r.getString(2), r.getString(3), t == null ? null : t.toLocalDate());
        }
    }
    private static void jalankan(Connection c, String q, Object... v) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(q)) {
            for (int i = 0; i < v.length; i++) p.setObject(i + 1, v[i]);
            p.executeUpdate();
        }
    }
    private static String transaksi(Connection c, Film f, Pembayaran m, int total) throws SQLException {
        String kode = "BK" + System.currentTimeMillis();
        jalankan(c, "INSERT INTO transaksi(kode,film_id,metode,total) VALUES(?,?,?,?)", kode, f.getId(), m.nama(), total);
        return kode;
    }
    public static String simpanTiket(Film f, int jadwalId, LocalDate tgl, List<String> kursi, Pembayaran m, int total) throws SQLException {
        try (Connection c = konek()) {
            c.setAutoCommit(false);
            try {
                String kode = transaksi(c, f, m, total);
                for (String k : kursi)
                    jalankan(c, "INSERT INTO tiket(transaksi_id,jadwal_id,tanggal,kursi) SELECT id,?,?,? FROM transaksi WHERE kode=?", jadwalId, tgl.toString(), k, kode);
                c.commit();
                return kode;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
    public static String simpanSewa(Film f, int bulan, Pembayaran m, int total) throws SQLException {
        try (Connection c = konek()) {
            c.setAutoCommit(false);
            try {
                String kode = transaksi(c, f, m, total);
                jalankan(c, "INSERT INTO sewa(transaksi_id,lama_bulan,mulai,berakhir) SELECT id,?,CURDATE(),DATE_ADD(CURDATE(),INTERVAL ? MONTH) FROM transaksi WHERE kode=?", bulan, bulan, kode);
                c.commit();
                return kode;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
    public static List<Riwayat> riwayat() throws SQLException {
        List<Riwayat> list = new ArrayList<>();
        String q = "SELECT t.kode, f.judul, f.tipe, t.metode, t.total, "
            + "DATE_FORMAT(t.waktu,'%Y-%m-%d %H:%i') AS waktu, "
            + "c.nama AS cinema, TIME_FORMAT(j.jam,'%H:%i') AS jam, tk.tanggal, "
            + "GROUP_CONCAT(tk.kursi ORDER BY tk.kursi SEPARATOR ', ') AS kursi, "
            + "s.lama_bulan, s.berakhir "
            + "FROM transaksi t "
            + "JOIN film f ON f.id=t.film_id "
            + "LEFT JOIN tiket tk ON tk.transaksi_id=t.id "
            + "LEFT JOIN jadwal j ON j.id=tk.jadwal_id "
            + "LEFT JOIN cinema c ON c.id=j.cinema_id "
            + "LEFT JOIN sewa s ON s.transaksi_id=t.id "
            + "GROUP BY t.id, t.kode, f.judul, f.tipe, t.metode, t.total, t.waktu, "
            + "c.nama, j.jam, tk.tanggal, s.lama_bulan, s.berakhir "
            + "ORDER BY t.waktu DESC, t.id DESC";
        try (Connection c = konek(); PreparedStatement p = c.prepareStatement(q); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                String tipe = r.getString("tipe");
                String ringkasan = tipe.equals("SEWA")
                    ? "Sewa " + r.getInt("lama_bulan") + " bulan"
                    : r.getString("cinema") + " | " + r.getString("jam") + " | Kursi " + r.getString("kursi");
                java.sql.Date tgl = r.getDate("tanggal");
                java.sql.Date akhir = r.getDate("berakhir");
                list.add(new Riwayat(
                    r.getString("kode"), r.getString("judul"), tipe,
                    r.getString("metode"), r.getInt("total"), r.getString("waktu"),
                    ringkasan, tgl == null ? null : tgl.toLocalDate(),
                    akhir == null ? null : akhir.toLocalDate()
                ));
            }
        }
        return list;
    }
}