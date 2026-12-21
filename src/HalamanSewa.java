import java.awt.*;
import javax.swing.*;

public class HalamanSewa extends JPanel {
    public HalamanSewa(MainApp app, FilmSewa f, Detail d) {
        setLayout(new BorderLayout());
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 6));
        int[] lama = {1, 6, 12};
        String[] label = {"1 Bulan", "6 Bulan", "1 Tahun"};
        for (int i = 0; i < 3; i++) {
            int bulan = lama[i];
            String teks = label[i];
            JButton b = Theme.tombol(teks + " - " + Theme.rupiah(f.hitungHarga(bulan)));
            b.addActionListener(e -> app.bukaBayar("Sewa " + f.getJudul() + " " + teks, f.hitungHarga(bulan),
                (m, total) -> DB.simpanSewa(f, bulan, m, total),
                kode -> app.bukaHasil("Sewa Berhasil", "Film " + f.getJudul() + " sudah bisa ditonton!",
                    kode, "Masa sewa: " + teks, "Tersimpan di Riwayat Transaksi", false)));
            p.add(b);
        }
        add(Theme.kepalaFilm(f, d), BorderLayout.NORTH);
        add(Theme.sinopsis(d), BorderLayout.CENTER);
        add(p, BorderLayout.SOUTH);
    }
}
