import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class HalamanBeranda extends JPanel {
    public HalamanBeranda(MainApp app) {
        setLayout(new BorderLayout());
        JTabbedPane tab = new JTabbedPane();
        try {
            tab.add("NOW SHOWING", daftar(app, "TAYANG"));
            tab.add("Sewa Film", daftar(app, "SEWA"));
        } catch (Exception e) {
            app.error(e);
        }
        add(tab, BorderLayout.CENTER);
    }

    private JScrollPane daftar(MainApp app, String tipe) throws Exception {
        JPanel grid = new JPanel(new GridLayout(0, 3, 10, 10));
        for (Film f : DB.film(tipe)) {
            JButton b = new JButton();
            b.setLayout(new BorderLayout(0, 6));
            b.add(new JLabel(Gambar.poster(f)), BorderLayout.CENTER);
            b.add(teksKartu(f.getJudul(), f.info()), BorderLayout.SOUTH);
            b.addActionListener(e -> {
                if (f instanceof FilmSewa s) app.bukaSewa(s);
                else app.bukaJadwal((FilmTayang) f);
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
}
