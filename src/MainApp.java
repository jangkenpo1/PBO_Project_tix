import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.*;

public class MainApp extends JFrame {
    private HalamanPembayaran pembayaranAktif;

    public MainApp() {
        super("BioskopKu");
        setSize(620, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        beranda();
    }

    public JButton tampil(String judul, JComponent isi) {
        if (pembayaranAktif != null) {
            pembayaranAktif.stopTimer();
            pembayaranAktif = null;
        }
        JPanel root = new JPanel(new BorderLayout());
        JButton home = Theme.tombol("Beranda");
        home.addActionListener(e -> beranda());
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        if (!judul.equals("Pembayaran")) {
            JButton riwayat = Theme.tombol("Riwayat");
            riwayat.addActionListener(e -> bukaRiwayat());
            kanan.add(riwayat);
        }
        kanan.add(home);
        root.add(Theme.header(judul, kanan), BorderLayout.NORTH);
        root.add(isi);
        setContentPane(root);
        revalidate();
        repaint();
        return home;
    }

    public void error(Exception e) {
        JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
    }

    public void beranda() {
        tampil("BioskopKu", new HalamanBeranda(this));
    }

    public void bukaJadwal(FilmTayang f) {
        try {
            Detail d = DB.detail(f.getId());
            List<Jadwal> semua = DB.jadwal(f.getId());
            tampil("Movie Details", new HalamanJadwal(this, f, d, semua));
        } catch (Exception e) {
            error(e);
        }
    }

    public void bukaKursi(FilmTayang f, Jadwal j, LocalDate tgl) {
        try {
            Set<String> terisi = DB.kursiTerisi(j.id(), tgl);
            tampil("Pilih Tempat", new HalamanKursi(this, f, j, tgl, terisi));
        } catch (Exception e) {
            error(e);
        }
    }

    public void bukaSewa(FilmSewa f) {
        try {
            Detail d = DB.detail(f.getId());
            tampil("Lama Sewa", new HalamanSewa(this, f, d));
        } catch (Exception e) {
            error(e);
        }
    }

    public void bukaBayar(String detail, int harga, ProsesBayarTask.Simpan simpan, Consumer<String> sukses) {
        HalamanPembayaran p = new HalamanPembayaran(this, detail, harga, simpan, sukses);
        JButton home = tampil("Pembayaran", p);
        pembayaranAktif = p;
        p.mulai(home);
    }

    public void bukaHasil(String judul, String pesan, String kode, String detail, String catatan, boolean tampilQr) {
        tampil(judul, new HalamanHasil(this, pesan, kode, detail, catatan, tampilQr));
    }

    public void bukaRiwayat() {
        HalamanRiwayat r = new HalamanRiwayat(this);
        tampil("Riwayat Transaksi", r);
        r.muat();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainApp().setVisible(true));
    }
}
