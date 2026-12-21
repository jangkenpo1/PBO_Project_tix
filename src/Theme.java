import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.*;

public final class Theme {
    public static final Color NAVY = new Color(0x1A2C50), EMAS = new Color(0xFFC83D);
    public static final Font JUDUL = new Font("SansSerif", Font.BOLD, 20);
    private static final Locale ID = Locale.forLanguageTag("id-ID");

    private Theme() { }

    public static String rupiah(int nilai) {
        return "Rp" + NumberFormat.getIntegerInstance(ID).format(nilai);
    }

    public static JButton tombol(String teks) {
        JButton b = new JButton(teks);
        b.setBackground(EMAS);
        b.setForeground(NAVY);
        return b;
    }

    public static JPanel header(String judul, JComponent kanan) {
        JPanel atas = new JPanel(new BorderLayout());
        atas.setBackground(NAVY);
        atas.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JLabel l = new JLabel(judul);
        l.setForeground(Color.WHITE);
        l.setFont(JUDUL);
        atas.add(l);
        atas.add(kanan, BorderLayout.EAST);
        return atas;
    }

    public static JPanel kolom(JComponent... isi) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        for (JComponent c : isi) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
            p.add(Box.createVerticalStrut(10));
            p.add(c);
        }
        return p;
    }

    public static JPanel kepalaFilm(Film f, Detail d) {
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

    public static JScrollPane sinopsis(Detail d) {
        JTextArea t = new JTextArea(d.sinopsis());
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        t.setEditable(false);
        t.setMargin(new Insets(12, 12, 12, 12));
        return new JScrollPane(t);
    }
}