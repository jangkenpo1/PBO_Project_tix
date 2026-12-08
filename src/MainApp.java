import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.*;

public class MainApp extends JFrame {
    static final Color NAVY = new Color(0x1A2C50), EMAS = new Color(0xFFC83D);
    private Thread timer;

    interface Simpan { String proses(Pembayaran m, int total) throws Exception; }

    public MainApp() {
        super("BioskopKu");
        setSize(620, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        beranda();
    }

    private JButton tampil(String judul, JComponent isi) {
        stopTimer();
        JPanel root = new JPanel(new BorderLayout());
        JPanel atas = new JPanel(new BorderLayout());
        atas.setBackground(NAVY);
        atas.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JLabel l = new JLabel(judul);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("SansSerif", Font.BOLD, 20));
        JButton home = tombol("Beranda");
        home.addActionListener(e -> beranda());
        atas.add(l);
        atas.add(home, BorderLayout.EAST);
        root.add(atas, BorderLayout.NORTH);
        root.add(isi);
        setContentPane(root);
        revalidate();
        repaint();
        return home;
    }

    private JButton tombol(String teks) {
        JButton b = new JButton(teks);
        b.setBackground(EMAS);
        b.setForeground(NAVY);
        return b;
    }

    private JPanel kolom(JComponent... isi) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        for (JComponent c : isi) {
            c.setAlignmentX(CENTER_ALIGNMENT);
            p.add(Box.createVerticalStrut(10));
            p.add(c);
        }
        return p;
    }

    private void error(Exception e) {
        JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
    }

    private void beranda() {
        JTabbedPane tab = new JTabbedPane();
        try {
            tab.add("NOW SHOWING", daftar("TAYANG"));
            tab.add("Sewa Film", daftar("SEWA"));
        } catch (Exception e) { error(e); }
        tampil("BioskopKu", tab);
    }

    private JScrollPane daftar(String tipe) throws Exception {
        JPanel grid = new JPanel(new GridLayout(0, 3, 10, 10));
        for (Film f : DB.film(tipe)) {
            JButton b = new JButton("<html><center><b>" + f.getJudul() + "</b><br>" + f.info() + "</center></html>", Gambar.poster(f));
            b.setVerticalTextPosition(SwingConstants.BOTTOM);
            b.setHorizontalTextPosition(SwingConstants.CENTER);
            b.addActionListener(e -> {
                if (f instanceof FilmSewa s) pilihLama(s); else pilihJam(f);
            });
            grid.add(b);
        }
        JPanel bungkus = new JPanel();
        bungkus.add(grid);
        JScrollPane s = new JScrollPane(bungkus);
        s.getVerticalScrollBar().setUnitIncrement(16);
        return s;
    }

    private void pilihJam(Film f) {
        JPanel p = kolom(new JLabel(Gambar.poster(f)), new JLabel(f.getJudul() + " - pilih jam hari ini"));
        try {
            for (Jadwal j : DB.jadwal(f.getId())) {
                JButton b = tombol(j.jam() + "  " + j.studio());
                b.addActionListener(e -> pilihKursi(f, j));
                b.setAlignmentX(CENTER_ALIGNMENT);
                p.add(Box.createVerticalStrut(8));
                p.add(b);
            }
        } catch (Exception e) { error(e); }
        tampil("Jam Nonton", p);
    }

    private void pilihKursi(Film f, Jadwal j) {
        Set<String> terisi;
        try { terisi = DB.kursiTerisi(j.id()); } catch (Exception e) { error(e); return; }
        JPanel grid = new JPanel(new GridLayout(5, 8, 5, 5));
        List<JToggleButton> kursi = new ArrayList<>();
        for (char baris = 'A'; baris <= 'E'; baris++)
            for (int n = 1; n <= 8; n++) {
                JToggleButton k = new JToggleButton("" + baris + n);
                k.setMargin(new Insets(4, 4, 4, 4));
                k.setEnabled(!terisi.contains(k.getText()));
                kursi.add(k);
                grid.add(k);
            }
        JButton lanjut = tombol("Lanjut Bayar");
        lanjut.addActionListener(e -> {
            List<String> pilih = kursi.stream().filter(AbstractButton::isSelected).map(AbstractButton::getText).toList();
            if (pilih.isEmpty()) { JOptionPane.showMessageDialog(this, "Pilih minimal 1 kursi"); return; }
            String detail = f.getJudul() + " | " + j.jam() + " | " + j.studio() + " | Kursi " + String.join(", ", pilih);
            bayar(detail, f.hitungHarga(pilih.size()),
                (m, total) -> DB.simpanTiket(f, j.id(), pilih, m, total),
                kode -> tampil("E-Tiket", kolom(new JLabel("Pembayaran berhasil"), new JLabel(Gambar.qr(kode)),
                    new JLabel("Kode: " + kode), new JLabel(detail), new JLabel("Tanggal: " + java.time.LocalDate.now()))));
        });
        tampil("Pilih Tempat", kolom(new JLabel("=========== LAYAR ==========="), grid, lanjut));
    }

    private void pilihLama(FilmSewa f) {
        JPanel p = kolom(new JLabel(Gambar.poster(f)), new JLabel(f.getJudul()));
        int[] lama = {1, 6, 12};
        String[] label = {"1 Bulan", "6 Bulan", "1 Tahun"};
        for (int i = 0; i < 3; i++) {
            int bulan = lama[i];
            String teks = label[i];
            JButton b = tombol(teks + " - Rp" + f.hitungHarga(bulan));
            b.addActionListener(e -> bayar("Sewa " + f.getJudul() + " " + teks, f.hitungHarga(bulan),
                (m, total) -> DB.simpanSewa(f, bulan, m, total),
                kode -> {
                    JOptionPane.showMessageDialog(this, "Film " + f.getJudul() + " sudah bisa ditonton!\nMasa sewa: " + teks + "\nKode: " + kode);
                    beranda();
                }));
            b.setAlignmentX(CENTER_ALIGNMENT);
            p.add(Box.createVerticalStrut(8));
            p.add(b);
        }
        tampil("Lama Sewa", p);
    }

    private void bayar(String detail, int harga, Simpan simpan, Consumer<String> sukses) {
        JComboBox<Pembayaran> metode = new JComboBox<>(new Pembayaran[]{new Qris(), new Dana(), new MBanking()});
        metode.setMaximumSize(new Dimension(220, 30));
        JLabel total = new JLabel(), info = new JLabel(), qr = new JLabel(), waktu = new JLabel();
        Runnable segarkan = () -> {
            Pembayaran m = (Pembayaran) metode.getSelectedItem();
            total.setText("Total: Rp" + (harga + m.biayaAdmin()) + " (admin Rp" + m.biayaAdmin() + ")");
            info.setText(m.instruksi());
            qr.setIcon(m instanceof Qris ? Gambar.qr("SIMULASI-QRIS-" + harga) : null);
        };
        metode.addActionListener(e -> segarkan.run());
        segarkan.run();
        JProgressBar proses = new JProgressBar();
        proses.setIndeterminate(true);
        proses.setVisible(false);
        JButton ok = tombol("Saya Sudah Bayar");
        JButton home = tampil("Pembayaran", kolom(new JLabel(detail), metode, total, info, qr, waktu, ok, proses));
        ok.addActionListener(e -> {
            stopTimer();
            ok.setEnabled(false);
            home.setEnabled(false);
            metode.setEnabled(false);
            proses.setVisible(true);
            Pembayaran m = (Pembayaran) metode.getSelectedItem();
            new Thread(() -> { // Thread 2: proses pembayaran tanpa membekukan GUI
                try {
                    Thread.sleep(2000);
                    String kode = simpan.proses(m, harga + m.biayaAdmin());
                    SwingUtilities.invokeLater(() -> sukses.accept(kode));
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> { error(ex); beranda(); });
                }
            }).start();
        });
        timer = new Thread(() -> { // Thread 1: hitung mundur 5 menit
            Thread ini = Thread.currentThread();
            try {
                for (int s = 300; s >= 0; s--) {
                    String t = String.format("Sisa waktu %02d:%02d", s / 60, s % 60);
                    SwingUtilities.invokeLater(() -> waktu.setText(t));
                    Thread.sleep(1000);
                }
                SwingUtilities.invokeLater(() -> {
                    if (timer != ini) return;
                    JOptionPane.showMessageDialog(this, "Waktu pembayaran habis");
                    beranda();
                });
            } catch (InterruptedException ignored) { }
        });
        timer.setDaemon(true);
        timer.start();
    }

    private void stopTimer() {
        if (timer != null) timer.interrupt();
        timer = null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainApp().setVisible(true));
    }
}
