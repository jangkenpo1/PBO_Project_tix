import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;

public class HalamanJadwal extends JPanel {
    public HalamanJadwal(MainApp app, FilmTayang f, Detail d, List<Jadwal> semua) {
        setLayout(new BorderLayout());
        LocalDate mulai = d.rilis() != null && d.rilis().isAfter(LocalDate.now()) ? d.rilis() : LocalDate.now();
        LocalDate[] tanggal = {mulai};
        Jadwal[] pilih = {null};

        JButton beli = Theme.tombol("BUY TICKET");
        beli.setEnabled(false);
        beli.addActionListener(e -> app.bukaKursi(f, pilih[0], tanggal[0]));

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
        tab.add("SYNOPSIS", Theme.sinopsis(d));
        tab.add("SCHEDULE", jadwal);

        add(Theme.kepalaFilm(f, d), BorderLayout.NORTH);
        add(tab, BorderLayout.CENTER);
        add(beli, BorderLayout.SOUTH);
    }
}
