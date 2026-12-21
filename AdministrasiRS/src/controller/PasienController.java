
package controller;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import model.Pasien;
import model.Ruangan;
import util.Database;
import util.Tampilan;

public class PasienController {

    private static final String SELECT_PASIEN =
            "SELECT p.*, "
            + "(SELECT rm.nomor_ruangan FROM riwayat_rawat_inap rw "
            + " JOIN ruangan rm ON rw.id_ruangan = rm.id "
            + " WHERE rw.id_pasien = p.id AND rw.status = 'Dirawat' "
            + " ORDER BY rw.id DESC LIMIT 1) AS nomor_ruangan "
            + "FROM pasien p ";

    private static final String FILTER_PASIEN_AKTIF =
            "(EXISTS (SELECT 1 FROM riwayat_rawat_inap rw WHERE rw.id_pasien = p.id AND rw.status = 'Dirawat') "
            + "OR NOT EXISTS (SELECT 1 FROM riwayat_rawat_inap rw WHERE rw.id_pasien = p.id)) ";

    // Menambahkan pasien baru sekaligus mencatat tanggal masuk & ruangan awal (default IGD)
    public boolean tambahPasienMasuk(Pasien p, Ruangan ruangan, LocalDate tanggalMasuk) {
        try {
            return Database.dalamTransaksi(c -> {
                Integer idPasien = null;
                String sqlCekNik = "SELECT p.id, "
                        + "EXISTS (SELECT 1 FROM riwayat_rawat_inap rw WHERE rw.id_pasien = p.id AND rw.status = 'Dirawat') AS aktif "
                        + "FROM pasien p WHERE p.nik = ?";
                try (PreparedStatement ps = c.prepareStatement(sqlCekNik)) {
                    ps.setString(1, p.getNik());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            if (rs.getBoolean("aktif")) {
                                throw new IllegalStateException("NIK " + p.getNik() + " masih sedang dirawat.");
                            }
                            idPasien = rs.getInt("id");
                        }
                    }
                }

                if (idPasien != null) {
                    String sqlUpdate = "UPDATE pasien SET nama=?, nik=?, no_hp=?, alamat=?, "
                            + "jenis_kelamin=?, tanggal_lahir=? WHERE id=?";
                    try (PreparedStatement ps = c.prepareStatement(sqlUpdate)) {
                        isiParameter(ps, p);
                        ps.setInt(7, idPasien);
                        ps.executeUpdate();
                    }
                } else {
                    String sqlPasien = "INSERT INTO pasien "
                            + "(nama, nik, no_hp, alamat, jenis_kelamin, tanggal_lahir) "
                            + "VALUES (?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = c.prepareStatement(sqlPasien, Statement.RETURN_GENERATED_KEYS)) {
                        isiParameter(ps, p);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (!keys.next()) {
                                return false;
                            }
                            idPasien = keys.getInt(1);
                        }
                    }
                }

                if (ruangan != null) {
                    int terisi = hitungTerisi(c, ruangan.getId());
                    if (terisi >= ruangan.getKapasitas()) {
                        throw new IllegalStateException("Kapasitas ruangan " + ruangan.getNomorRuangan() + " sudah penuh!");
                    }

                    simpanRiwayatMasuk(c, idPasien, ruangan, tanggalMasuk);

                    if (terisi + 1 >= ruangan.getKapasitas()) {
                        ubahStatusRuangan(c, ruangan.getId(), "Terisi");
                    }
                }

                return true;
            });
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalStateException("NIK " + p.getNik() + " sudah terdaftar.", e);
            }
            throw new RuntimeException("Gagal menambah pasien: " + e.getMessage(), e);
        }
    }

    // Mengubah data pasien sekaligus memindahkan ruangan pasien
    public boolean ubahPasienDanRuangan(Pasien p, Ruangan ruanganBaru) {
        try {
            return Database.dalamTransaksi(c -> {
                String sqlPasien = "UPDATE pasien SET nama=?, nik=?, no_hp=?, alamat=?, "
                        + "jenis_kelamin=?, tanggal_lahir=? WHERE id=?";
                try (PreparedStatement ps = c.prepareStatement(sqlPasien)) {
                    isiParameter(ps, p);
                    ps.setInt(7, p.getId());
                    ps.executeUpdate();
                }

                if (ruanganBaru == null) {
                    return true;
                }

                // Cek ruangan pasien yang sedang aktif saat ini
                Integer idRiwayat = null;
                Integer idRuanganLama = null;
                String sqlAktif = "SELECT id, id_ruangan FROM riwayat_rawat_inap "
                        + "WHERE id_pasien=? AND status='Dirawat' ORDER BY id DESC LIMIT 1";
                try (PreparedStatement ps = c.prepareStatement(sqlAktif)) {
                    ps.setInt(1, p.getId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            idRiwayat = rs.getInt("id");
                            idRuanganLama = rs.getInt("id_ruangan");
                        }
                    }
                }

                // Jika ruangannya masih sama, tidak perlu pindah ruangan
                if (idRuanganLama != null && idRuanganLama == ruanganBaru.getId()) {
                    return true;
                }

                int terisiBaru = hitungTerisi(c, ruanganBaru.getId());
                if (terisiBaru >= ruanganBaru.getKapasitas()) {
                    throw new IllegalStateException("Kapasitas ruangan " + ruanganBaru.getNomorRuangan() + " sudah penuh!");
                }

                if (idRiwayat != null) {
                    String sqlPindah = "UPDATE riwayat_rawat_inap SET id_ruangan=?, "
                            + "jenis_ruangan_snapshot=?, tarif_per_hari=? WHERE id=?";
                    try (PreparedStatement ps = c.prepareStatement(sqlPindah)) {
                        ps.setInt(1, ruanganBaru.getId());
                        ps.setString(2, ruanganBaru.getJenis());
                        ps.setDouble(3, ruanganBaru.getTarifPerHari());
                        ps.setInt(4, idRiwayat);
                        ps.executeUpdate();
                    }
                    // Ruangan lama berkurang 1 pasien, jadi statusnya kembali Kosong jika sebelumnya Terisi
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE ruangan SET status='Kosong' WHERE id=? AND status='Terisi'")) {
                        ps.setInt(1, idRuanganLama);
                        ps.executeUpdate();
                    }
                } else {
                    simpanRiwayatMasuk(c, p.getId(), ruanganBaru, LocalDate.now());
                }

                if (terisiBaru + 1 >= ruanganBaru.getKapasitas()) {
                    ubahStatusRuangan(c, ruanganBaru.getId(), "Terisi");
                }
                return true;
            });
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalStateException("NIK " + p.getNik() + " sudah dipakai pasien lain.", e);
            }
            throw new RuntimeException("Gagal mengubah pasien: " + e.getMessage(), e);
        }
    }

    private int hitungTerisi(Connection c, int idRuangan) throws SQLException {
        String sql = "SELECT COUNT(*) FROM riwayat_rawat_inap WHERE id_ruangan=? AND status='Dirawat'";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idRuangan);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private void simpanRiwayatMasuk(Connection c, int idPasien, Ruangan r, LocalDate tglMasuk) throws SQLException {
        String sql = "INSERT INTO riwayat_rawat_inap "
                + "(id_pasien, id_ruangan, tanggal_masuk, diagnosis, status, jenis_ruangan_snapshot, tarif_per_hari) "
                + "VALUES (?, ?, ?, ?, 'Dirawat', ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPasien);
            ps.setInt(2, r.getId());
            ps.setDate(3, Date.valueOf(tglMasuk));
            ps.setString(4, "Penanganan Awal " + r.getJenis());
            ps.setString(5, r.getJenis());
            ps.setDouble(6, r.getTarifPerHari());
            ps.executeUpdate();
        }
    }

    private void ubahStatusRuangan(Connection c, int idRuangan, String status) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE ruangan SET status=? WHERE id=?")) {
            ps.setString(1, status);
            ps.setInt(2, idRuangan);
            ps.executeUpdate();
        }
    }

    // Menghitung rincian tagihan kamar pasien sebelum dipulangkan / dihapus
    public String getRincianTagihan(int id) {
        String sql = "SELECT p.nama, rm.nomor_ruangan, rm.jenis, rw.tanggal_masuk, rw.tarif_per_hari "
                + "FROM pasien p "
                + "LEFT JOIN riwayat_rawat_inap rw ON rw.id_pasien = p.id AND rw.status = 'Dirawat' "
                + "LEFT JOIN ruangan rm ON rw.id_ruangan = rm.id "
                + "WHERE p.id=? ORDER BY rw.id DESC LIMIT 1";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String nama = rs.getString("nama");
                    String nomorRuangan = rs.getString("nomor_ruangan");

                    if (nomorRuangan == null) {
                        return "Nama Pasien : " + nama
                                + "\n(Pasien ini tidak memiliki tagihan ruangan)";
                    }

                    String ruangan = nomorRuangan + " (" + rs.getString("jenis") + ")";
                    LocalDate tglMasuk = rs.getDate("tanggal_masuk").toLocalDate();
                    LocalDate tglKeluar = LocalDate.now();
                    double tarif = rs.getDouble("tarif_per_hari");

                    long jumlahHari = Math.max(1, ChronoUnit.DAYS.between(tglMasuk, tglKeluar));
                    double totalBiaya = tarif * jumlahHari;

                    return "=== Rincian Tagihan Kamar ==="
                            + "\nNama Pasien : " + nama
                            + "\nRuangan : " + ruangan
                            + "\nTanggal Masuk : " + Tampilan.tanggal(tglMasuk)
                            + "\nTanggal Keluar : " + Tampilan.tanggal(tglKeluar)
                            + "\nJumlah Hari : " + jumlahHari + " hari"
                            + "\nBiaya / Hari : " + Tampilan.rupiah(tarif)
                            + "\nTotal Tagihan : " + Tampilan.rupiah(totalBiaya);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung tagihan: " + e.getMessage(), e);
        }
        return "Data pasien tidak ditemukan.";
    }

    // Memindahkan pasien yang sudah membayar ke Riwayat Pasien (status Pulang) & mengosongkan ranjang
    public boolean hapus(int id) {
        try {
            return Database.dalamTransaksi(c -> {
                // 1. Kembalikan status ruangan ke Kosong jika pasien sedang dirawat di ruangan yang penuh
                String sqlRuangan = "UPDATE ruangan SET status='Kosong' WHERE status='Terisi' AND id IN "
                        + "(SELECT id_ruangan FROM riwayat_rawat_inap WHERE id_pasien=? AND status='Dirawat')";
                try (PreparedStatement ps = c.prepareStatement(sqlRuangan)) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }

                // 2. Ubah status riwayat menjadi Pulang dan catat tanggal keluar hari ini
                String sqlPulang = "UPDATE riwayat_rawat_inap "
                        + "SET status='Pulang', tanggal_keluar=GREATEST(CURDATE(), tanggal_masuk) "
                        + "WHERE id_pasien=? AND status='Dirawat'";
                try (PreparedStatement ps = c.prepareStatement(sqlPulang)) {
                    ps.setInt(1, id);
                    if (ps.executeUpdate() > 0) {
                        return true;
                    }
                }

                // 3. Jika pasien lama belum pernah masuk ruangan sama sekali, hapus dari tabel pasien
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM pasien WHERE id=?")) {
                    ps.setInt(1, id);
                    return ps.executeUpdate() > 0;
                }
            });
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memproses kepulangan pasien: " + e.getMessage(), e);
        }
    }

    // Menampilkan seluruh data pasien yang masih aktif dirawat
    public List<Pasien> getAll() {
        return query(
            SELECT_PASIEN + "WHERE " + FILTER_PASIEN_AKTIF + "ORDER BY p.nama", null
        );
    }

    // Mencari pasien aktif berdasarkan nama atau NIK
    public List<Pasien> cari(String keyword) {
        return query(
            SELECT_PASIEN
            + "WHERE " + FILTER_PASIEN_AKTIF + "AND (p.nama LIKE ? OR p.nik LIKE ?) ORDER BY p.nama",
            keyword
        );
    }

    // Menampilkan pasien yang belum menjalani rawat inap
    public List<Pasien> getBelumDirawat() {
        String sql = SELECT_PASIEN + "WHERE p.id NOT IN "
                   + "(SELECT id_pasien FROM riwayat_rawat_inap "
                   + "WHERE status='Dirawat') ORDER BY p.nama";

        return query(sql, null);
    }

    // Mengambil data pasien dari database
    private List<Pasien> query(String sql, String keyword) {
        List<Pasien> hasil = new ArrayList<>();

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            if (keyword != null) {
                String pola = "%" + keyword + "%";

                ps.setString(1, pola);
                ps.setString(2, pola);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Date lahir = rs.getDate("tanggal_lahir");

                    Pasien pasien = new Pasien(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getString("no_hp"),
                        rs.getString("nik"),
                        rs.getString("alamat"),
                        rs.getString("jenis_kelamin"),
                        lahir != null ? lahir.toLocalDate() : null
                    );

                    String nomorRuangan = rs.getString("nomor_ruangan");
                    pasien.setRuangan(nomorRuangan != null ? nomorRuangan : "-");

                    hasil.add(pasien);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Gagal membaca data pasien: " + e.getMessage(), e
            );
        }

        return hasil;
    }

    // Mengisi parameter untuk tambah dan ubah pasien
    private void isiParameter(
        PreparedStatement ps, Pasien p
    ) throws SQLException {

        ps.setString(1, p.getNama());
        ps.setString(2, p.getNik());
        ps.setString(3, p.getNoHp());
        ps.setString(4, p.getAlamat());
        ps.setString(5, p.getJenisKelamin());

        ps.setDate(6,p.getTanggalLahir() != null ? Date.valueOf(p.getTanggalLahir()): null);
    }
}
