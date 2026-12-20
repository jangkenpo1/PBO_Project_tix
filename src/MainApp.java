import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.*;

public class MainApp extends JFrame {
    private TimerBayarThread timer;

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
        JPanel atas = Theme.header(judul, kanan);
        root.add(atas, BorderLayout.NORTH);
        root.add(isi);
        setContentPane(root);
        revalidate();
        repaint();
        return home;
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

    public void bukaRiwayat() {
        HalamanRiwayat r = new HalamanRiwayat(this);
        tampil("Riwayat Transaksi", r);
        r.muat();
    }

    private JScrollPane daftar(String tipe) throws Exception {
        JPanel grid = new JPanel(new GridLayout(0, 3, 10, 10));
        for (Film f : DB.film(tipe)) {
            JButton b = new JButton();
            b.setLayout(new BorderLayout(0, 6));
            b.add(new JLabel(Gambar.poster(f)), BorderLayout.CENTER);
            b.add(teksKartu(f.getJudul(), f.info()), BorderLayout.SOUTH);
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

    private JPanel teksKartu(String judul, String info) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        for (String baris : bungkus(judul, 18)) {
            JLabel l = new JLabel(baris);
            l.setFont(l.getFont().deriveFont(Font.BOLD));
            l.setAlignmentX(CENTER_ALIGNMENT);
            p.add(l);
        }
        JLabel lInfo = new JLabel(info);
        lInfo.setAlignmentX(CENTER_ALIGNMENT);
        p.add(lInfo);
        return p;
    }

    private List<String> bungkus(String teks, int batas) {
        List<String> hasil = new ArrayList<>();
        StringBuilder baris = new StringBuilder();
        for (String kata : teks.split(" ")) {
            if (!baris.isEmpty() && baris.length() + 1 + kata.length() > batas) {
                hasil.add(baris.toString());
                baris.setLength(0);
            }
            if (!baris.isEmpty()) baris.append(' ');
            baris.append(kata);
        }
        if (!baris.isEmpty()) hasil.add(baris.toString());
        return hasil;
    }

    private JPanel kepala(Film f, Detail d) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        p.add(new JLabel(new ImageIcon(Gambar.poster(f).getImage().getScaledInstance(100, 150, Image.SCALE_SMOOTH))));
        JPanel teks = new JPanel();
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel judul = new JLabel(f.getJudul());
        judul.setFont(new Font("SansSerif", Font.BOLD, 18));
        teks.add(judul);
        teks.add(Box.createVerticalStrut(6));
        teks.add(new JLabel("Genre: " + f.info()));
        teks.add(new JLabel("Durasi: " + d.durasi()));
        teks.add(new JLabel("Sutradara: " + d.sutradara()));
        p.add(teks);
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
        JButton beli = Theme.tombol("BUY TICKET");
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
                    g.setBorder(BorderFactory.createTitledBorder(n + "  -  " + Theme.rupiah(j.harga())));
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
        DateTimeFormatter fTgl = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);
        DateTimeFormatter fHari = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH);
        for (int i = 0; i < 5; i++) {
            LocalDate t = mulai.plusDays(i);
            JToggleButton c = new JToggleButton("", i == 0);
            c.setLayout(new GridLayout(2, 1));
            c.setMargin(new Insets(4, 6, 4, 6));
            c.add(new JLabel(t.format(fTgl), SwingConstants.CENTER));
            c.add(new JLabel(t.format(fHari), SwingConstants.CENTER));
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
        JButton lanjut = Theme.tombol("Lanjut Bayar");
        lanjut.addActionListener(e -> {
            List<String> pilih = kursi.stream().filter(AbstractButton::isSelected).map(AbstractButton::getText).toList();
            if (pilih.isEmpty()) { JOptionPane.showMessageDialog(this, "Pilih minimal 1 kursi"); return; }
            String detail = f.getJudul() + "\n" + j.cinema() + " | " + tgl + " | " + j.jam() + "\nKursi " + String.join(", ", pilih);
            bayar(detail, f.hitungHarga(pilih.size(), j.harga()),
                (m, total) -> DB.simpanTiket(f, j.id(), tgl, pilih, m, total),
                kode -> tampil("E-Tiket", new HalamanHasil(this, "Pembayaran berhasil", kode, detail,
                    "Tanggal tayang: " + tgl, true)));
        });
        tampil("Pilih Tempat", Theme.kolom(new JLabel("=========== LAYAR ==========="), grid, lanjut));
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
            JButton b = Theme.tombol(teks + " - " + Theme.rupiah(f.hitungHarga(bulan)));
            b.addActionListener(e -> bayar("Sewa " + f.getJudul() + " " + teks, f.hitungHarga(bulan),
                (m, total) -> DB.simpanSewa(f, bulan, m, total),
                kode -> tampil("Sewa Berhasil", new HalamanHasil(this, "Film " + f.getJudul() + " sudah bisa ditonton!",
                    kode, "Masa sewa: " + teks, "Tersimpan di Riwayat Transaksi", false))));
            p.add(b);
        }
        JPanel hal = new JPanel(new BorderLayout());
        hal.add(kepala(f, d), BorderLayout.NORTH);
        hal.add(sinopsis(d));
        hal.add(p, BorderLayout.SOUTH);
        tampil("Lama Sewa", hal);
    }

    private void bayar(String detail, int harga, ProsesBayarTask.Simpan simpan, Consumer<String> sukses) {
        JComboBox<Pembayaran> metode = new JComboBox<>(new Pembayaran[]{new Qris(), new Dana(), new MBanking()});
        metode.setMaximumSize(new Dimension(220, 30));
        JTextField inputPromo = new JTextField(12);
        JButton pakaiPromo = Theme.tombol("Terapkan");
        JPanel barisPromo = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        barisPromo.setMaximumSize(new Dimension(360, 34));
        barisPromo.add(new JLabel("Kode Promo:"));
        barisPromo.add(inputPromo);
        barisPromo.add(pakaiPromo);
        JLabel infoPromo = new JLabel(Promo.daftarKode());
        Promo[] promoAktif = {null};
        JLabel total = new JLabel(), info = new JLabel(), qr = new JLabel(), waktu = new JLabel();
        Runnable segarkan = () -> {
            Pembayaran m = (Pembayaran) metode.getSelectedItem();
            int potongan = promoAktif[0] == null ? 0 : promoAktif[0].diskon(harga);
            int totalBayar = Math.max(0, harga - potongan) + m.biayaAdmin();
            String rincian = potongan > 0
                ? " (diskon -" + Theme.rupiah(potongan) + ", admin " + Theme.rupiah(m.biayaAdmin()) + ")"
                : " (admin " + Theme.rupiah(m.biayaAdmin()) + ")";
            total.setText("Total: " + Theme.rupiah(totalBayar) + rincian);
            info.setText(m.instruksi());
            qr.setIcon(m instanceof Qris ? Gambar.qr("SIMULASI-QRIS-" + totalBayar) : null);
        };
        pakaiPromo.addActionListener(e -> {
            String teks = inputPromo.getText().trim();
            if (teks.isEmpty()) {
                promoAktif[0] = null;
                infoPromo.setText(Promo.daftarKode());
            } else {
                Promo p = Promo.cari(teks);
                promoAktif[0] = p;
                infoPromo.setText(p == null
                    ? "Kode promo tidak ditemukan"
                    : "Aktif: " + p.kode() + " (" + p.keterangan() + ")");
            }
            segarkan.run();
        });
        metode.addActionListener(e -> segarkan.run());
        segarkan.run();
        JProgressBar proses = new JProgressBar();
        proses.setIndeterminate(true);
        proses.setVisible(false);
        JButton ok = Theme.tombol("Saya Sudah Bayar");
        JPanel panelDetail = new JPanel();
        panelDetail.setLayout(new BoxLayout(panelDetail, BoxLayout.Y_AXIS));
        for (String baris : detail.split("\n")) {
            JLabel l = new JLabel(baris);
            l.setAlignmentX(CENTER_ALIGNMENT);
            panelDetail.add(l);
        }
        JButton home = tampil("Pembayaran", Theme.kolom(panelDetail, metode, barisPromo, infoPromo, total, info, qr, waktu, ok, proses));
        ok.addActionListener(e -> {
            stopTimer();
            ok.setEnabled(false);
            home.setEnabled(false);
            metode.setEnabled(false);
            inputPromo.setEnabled(false);
            pakaiPromo.setEnabled(false);
            proses.setVisible(true);
            Pembayaran m = (Pembayaran) metode.getSelectedItem();
            int potongan = promoAktif[0] == null ? 0 : promoAktif[0].diskon(harga);
            int totalBayar = Math.max(0, harga - potongan) + m.biayaAdmin();
            new Thread(new ProsesBayarTask(m, totalBayar, simpan, sukses,
                ex -> { error(ex); beranda(); })).start(); // Thread 2
        });
        timer = new TimerBayarThread(waktu, 60, () -> { // Thread 1: hitung mundur 60 detik
            JOptionPane.showMessageDialog(this, "Waktu pembayaran habis");
            beranda();
        });
        timer.start();
    }

    private void stopTimer() {
        if (timer != null) timer.batal();
        timer = null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainApp().setVisible(true));
    }
}