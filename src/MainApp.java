import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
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
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        if (!judul.equals("Pembayaran")) {
            JButton riwayat = tombol("Riwayat");
            riwayat.addActionListener(e -> bukaRiwayat());
            kanan.add(riwayat);
        }
        kanan.add(home);
        atas.add(l);
        atas.add(kanan, BorderLayout.EAST);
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

    public void beranda() {
        JTabbedPane tab = new JTabbedPane();
        try {
            tab.add("NOW SHOWING", daftar("TAYANG"));
            tab.add("Sewa Film", daftar("SEWA"));
        } catch (Exception e) { error(e); }
        tampil("BioskopKu", tab);
    }

    private void bukaRiwayat() {
        HalamanRiwayat r = new HalamanRiwayat(this);
        tampil("Riwayat Transaksi", r);
        r.muat();
    }

    private JScrollPane daftar(String tipe) throws Exception {
        JPanel grid = new JPanel(new GridLayout(0, 3, 10, 10));
        for (Film f : DB.film(tipe)) {
            JButton b = new JButton("<html><div style='width:110px;text-align:center'><b>" + f.getJudul() + "</b><br>" + f.info() + "</div></html>", Gambar.poster(f));
            b.setVerticalTextPosition(SwingConstants.BOTTOM);
            b.setHorizontalTextPosition(SwingConstants.CENTER);
            b.addActionListener(e -> {
                if (f instanceof FilmSewa s) pilihLama(s); else pilihJam((FilmTayang) f);
            });
            grid.add(b);
        }
        JPanel bungkus = new JPanel();
        bungkus.add(grid);
        JScrollPane s = new JScrollPane(bungkus);
        s.getVerticalScrollBar().setUnitIncrement(16);
        return s;
    }

    private JPanel kepala(Film f, Detail d) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        p.add(new JLabel(new ImageIcon(Gambar.poster(f).getImage().getScaledInstance(100, 150, Image.SCALE_SMOOTH))));
        p.add(new JLabel("<html><div style='width:280px'><h2>" + f.getJudul() + "</h2>Genre: " + f.info()
            + "<br>Durasi: " + d.durasi() + "<br>Sutradara: " + d.sutradara() + "</div></html>"));
        return p;
    }

    private JScrollPane sinopsis(Detail d) {
        JTextArea t = new JTextArea(d.sinopsis());
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        t.setEditable(false);
        t.setMargin(new Insets(12, 12, 12, 12));
        return new JScrollPane(t);
    }

    private void pilihJam(FilmTayang f) {
        Detail d;
        List<Jadwal> semua;
        try {
            d = DB.detail(f.getId());
            semua = DB.jadwal(f.getId());
        } catch (Exception e) { error(e); return; }
        LocalDate mulai = d.rilis() != null && d.rilis().isAfter(LocalDate.now()) ? d.rilis() : LocalDate.now();
        LocalDate[] tanggal = {mulai};
        Jadwal[] pilih = {null};
        JButton beli = tombol("BUY TICKET");
        beli.setEnabled(false);
        beli.addActionListener(e -> pilihKursi(f, pilih[0], tanggal[0]));
        JTextField cari = new JTextField();
        cari.setBorder(BorderFactory.createTitledBorder("Search cinema (tekan Enter)"));
        JPanel daftarJam = new JPanel();
        daftarJam.setLayout(new BoxLayout(daftarJam, BoxLayout.Y_AXIS));
        Runnable isi = () -> {
            daftarJam.removeAll();
            pilih[0] = null;
            beli.setEnabled(false);
            ButtonGroup grup = new ButtonGroup();
            Map<String, JPanel> panel = new LinkedHashMap<>();
            for (Jadwal j : semua) {
                if (!j.cinema().toLowerCase().contains(cari.getText().trim().toLowerCase())) continue;
                JPanel baris = panel.computeIfAbsent(j.cinema(), n -> {
                    JPanel g = new JPanel(new GridLayout(0, 4, 8, 8));
                    g.setBorder(BorderFactory.createTitledBorder(n + "  -  Rp" + j.harga()));
                    daftarJam.add(g);
                    return g;
                });
                JToggleButton b = new JToggleButton(j.jam());
                b.addActionListener(e -> { pilih[0] = j; beli.setEnabled(true); });
                grup.add(b);
                baris.add(b);
            }
            daftarJam.revalidate();
            daftarJam.repaint();
        };
        JPanel chips = new JPanel(new GridLayout(1, 5, 6, 0));
        ButtonGroup grupTgl = new ButtonGroup();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("d MMM'<br>'EEE", Locale.ENGLISH);
        for (int i = 0; i < 5; i++) {
            LocalDate t = mulai.plusDays(i);
            JToggleButton c = new JToggleButton("<html><center>" + t.format(format) + "</center></html>", i == 0);
            c.addActionListener(e -> { tanggal[0] = t; isi.run(); });
            grupTgl.add(c);
            chips.add(c);
        }
        cari.addActionListener(e -> isi.run());
        isi.run();
        JPanel filter = new JPanel(new GridLayout(0, 1, 0, 6));
        filter.add(new JLabel("MATARAM"));
        filter.add(chips);
        filter.add(cari);
        JPanel bungkus = new JPanel(new BorderLayout());
        bungkus.add(daftarJam, BorderLayout.NORTH);
        JScrollPane gulir = new JScrollPane(bungkus);
        gulir.getVerticalScrollBar().setUnitIncrement(16);
        JPanel jadwal = new JPanel(new BorderLayout());
        jadwal.add(filter, BorderLayout.NORTH);
        jadwal.add(gulir);
        JTabbedPane tab = new JTabbedPane();
        tab.add("SYNOPSIS", sinopsis(d));
        tab.add("SCHEDULE", jadwal);
        JPanel hal = new JPanel(new BorderLayout());
        hal.add(kepala(f, d), BorderLayout.NORTH);
        hal.add(tab);
        hal.add(beli, BorderLayout.SOUTH);
        tampil("Movie Details", hal);
    }

    private void pilihKursi(FilmTayang f, Jadwal j, LocalDate tgl) {
        Set<String> terisi;
        try { terisi = DB.kursiTerisi(j.id(), tgl); } catch (Exception e) { error(e); return; }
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
            String detail = "<html><center>" + f.getJudul() + "<br>" + j.cinema() + " | " + tgl + " | " + j.jam() + "<br>Kursi " + String.join(", ", pilih) + "</center></html>";
            bayar(detail, f.hitungHarga(pilih.size(), j.harga()),
                (m, total) -> DB.simpanTiket(f, j.id(), tgl, pilih, m, total),
                kode -> tampil("E-Tiket", kolom(new JLabel("Pembayaran berhasil"), new JLabel(Gambar.qr(kode)),
                    new JLabel("Kode: " + kode), new JLabel(detail), new JLabel("Tanggal tayang: " + tgl))));
        });
        tampil("Pilih Tempat", kolom(new JLabel("=========== LAYAR ==========="), grid, lanjut));
    }

    private void pilihLama(FilmSewa f) {
        Detail d;
        try { d = DB.detail(f.getId()); } catch (Exception e) { error(e); return; }
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 6));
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
            p.add(b);
        }
        JPanel hal = new JPanel(new BorderLayout());
        hal.add(kepala(f, d), BorderLayout.NORTH);
        hal.add(sinopsis(d));
        hal.add(p, BorderLayout.SOUTH);
        tampil("Lama Sewa", hal);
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