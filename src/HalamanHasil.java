import java.awt.*;
import javax.swing.*;

public class HalamanHasil extends JPanel {
    public HalamanHasil(MainApp app, String pesan, String kode, String detail, String catatan, boolean tampilQr) {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel status = new JLabel(pesan);
        status.setFont(status.getFont().deriveFont(Font.BOLD, 18f));
        status.setForeground(Theme.NAVY);

        JPanel isi = Theme.kolom(status);
        if (tampilQr) isi.add(rata(new JLabel(Gambar.qr(kode))));
        isi.add(Box.createVerticalStrut(10));
        isi.add(rata(new JLabel("Kode: " + kode)));
        isi.add(Box.createVerticalStrut(10));
        for (String baris : detail.split("\n")) {
            isi.add(rata(new JLabel(baris)));
        }
        isi.add(Box.createVerticalStrut(10));
        isi.add(rata(new JLabel(catatan)));

        JButton riwayat = Theme.tombol("Lihat Riwayat");
        riwayat.addActionListener(e -> app.bukaRiwayat());
        JButton beranda = Theme.tombol("Kembali ke Beranda");
        beranda.addActionListener(e -> app.beranda());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        bawah.add(riwayat);
        bawah.add(beranda);

        add(isi, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
    }

    private JLabel rata(JLabel l) {
        l.setAlignmentX(CENTER_ALIGNMENT);
        return l;
    }
}