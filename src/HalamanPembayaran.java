import java.awt.*;
import java.util.function.Consumer;
import javax.swing.*;

public class HalamanPembayaran extends JPanel {
    private final MainApp app;
    private final JLabel waktu = new JLabel();
    private TimerBayarThread timer;
    private JButton tombolHome;

    public HalamanPembayaran(MainApp app, String detail, int harga, ProsesBayarTask.Simpan simpan, Consumer<String> sukses) {
        this.app = app;
        setLayout(new BorderLayout());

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
        JLabel total = new JLabel(), info = new JLabel(), qr = new JLabel();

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

        ok.addActionListener(e -> {
            stopTimer();
            ok.setEnabled(false);
            if (tombolHome != null) tombolHome.setEnabled(false);
            metode.setEnabled(false);
            inputPromo.setEnabled(false);
            pakaiPromo.setEnabled(false);
            proses.setVisible(true);
            Pembayaran m = (Pembayaran) metode.getSelectedItem();
            int potongan = promoAktif[0] == null ? 0 : promoAktif[0].diskon(harga);
            int totalBayar = Math.max(0, harga - potongan) + m.biayaAdmin();
            new Thread(new ProsesBayarTask(m, totalBayar, simpan, sukses,
                ex -> { app.error(ex); app.beranda(); })).start();
        });

        add(Theme.kolom(panelDetail, metode, barisPromo, infoPromo, total, info, qr, waktu, ok, proses), BorderLayout.CENTER);
    }

    public void mulai(JButton home) {
        this.tombolHome = home;
        timer = new TimerBayarThread(waktu, 60, () -> {
            JOptionPane.showMessageDialog(app, "Waktu pembayaran habis");
            app.beranda();
        });
        timer.start();
    }

    public void stopTimer() {
        if (timer != null) timer.batal();
        timer = null;
    }
}
