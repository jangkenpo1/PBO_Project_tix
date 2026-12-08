import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

public class Gambar {
    public static ImageIcon poster(Film f) {
        int w = 160, h = 230;
        try {
            BufferedImage img = ImageIO.read(new File("posters/" + f.getPoster()));
            if (img != null) return new ImageIcon(img.getScaledInstance(w, h, Image.SCALE_SMOOTH));
        } catch (Exception e) { /* file belum ada: pakai poster buatan */ }
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        Color warna = Color.getHSBColor((f.getId() * 0.17f) % 1, 0.65f, 0.75f);
        g.setPaint(new GradientPaint(0, 0, warna, w, h, new Color(0x1A2C50)));
        g.fillRect(0, 0, w, h);
        g.setColor(new Color(255, 255, 255, 60));
        g.fillOval(40, 25, 130, 130);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        int y = 160;
        for (String kata : f.getJudul().split(" ")) { g.drawString(kata, 12, y); y += 23; }
        g.dispose();
        return new ImageIcon(img);
    }
    public static ImageIcon qr(String data) {
        try {
            BitMatrix m = new QRCodeWriter().encode(data, BarcodeFormat.QR_CODE, 200, 200);
            BufferedImage img = new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB);
            for (int x = 0; x < 200; x++)
                for (int y = 0; y < 200; y++) img.setRGB(x, y, m.get(x, y) ? 0 : 0xFFFFFF);
            return new ImageIcon(img);
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
