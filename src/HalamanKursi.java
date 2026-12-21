import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.swing.*;

public class HalamanKursi extends JPanel {
    public HalamanKursi(MainApp app, FilmTayang f, Jadwal j, LocalDate tgl, Set<String> terisi) {
        setLayout(new BorderLayout());
        JPanel grid = new JPanel(new GridLayout(5, 8, 5, 5));
        List<JToggleButton> kursi = new ArrayList<>();
        for (char baris = 'A'; baris <= 'E'; baris++) {
            for (int n = 1; n <= 8; n++) {
                JToggleButton k = new JToggleButton("" + baris + n);
                k.setMargin(new Insets(4, 4, 4, 4));
                k.setEnabled(!terisi.contains(k.getText()));
                kursi.add(k);
                grid.add(k);
            }
        }
        JButton lanjut = Theme.tombol("Lanjut Bayar");
        lanjut.addActionListener(e -> {
            List<String> pilih = kursi.stream().filter(AbstractButton::isSelected).map(AbstractButton::getText).toList();
            if (pilih.isEmpty()) {
                JOptionPane.showMessageDialog(app, "Pilih minimal 1 kursi");
                return;
            }
            String detail = f.getJudul() + "\n" + j.cinema() + " | " + tgl + " | " + j.jam() + "\nKursi " + String.join(", ", pilih);
            app.bukaBayar(detail, f.hitungHarga(pilih.size(), j.harga()),
                (m, total) -> DB.simpanTiket(f, j.id(), tgl, pilih, m, total),
                kode -> app.bukaHasil("E-Tiket", "Pembayaran berhasil", kode, detail, "Tanggal tayang: " + tgl, true));
        });
        add(Theme.kolom(new JLabel("=========== LAYAR ==========="), grid, lanjut), BorderLayout.CENTER);
    }
}
