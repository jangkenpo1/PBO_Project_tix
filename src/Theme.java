import java.awt.*;
import javax.swing.*;

public final class Theme {
    public static final Color NAVY = new Color(0x1A2C50), EMAS = new Color(0xFFC83D);
    public static final Font JUDUL = new Font("SansSerif", Font.BOLD, 20);

    private Theme() { }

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
}