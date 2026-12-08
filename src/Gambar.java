import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

public class Gambar {
    public static ImageIcon poster(Film f) {
        int w = 160, h = 240;
        try {
            File file = new File("posters/" + f.getPoster());
            if (!file.exists()) file = new File("../posters/" + f.getPoster()); // jika dijalankan dari src
            BufferedImage img = ImageIO.read(file);
            if (img != null) return new ImageIcon(img.getScaledInstance(w, h, Image.SCALE_SMOOTH));
        } catch (Exception e) { /* file belum ada: pakai poster buatan */ }
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        Color warna = Color.getHSBColor((f.getId() * 0.17f) % 1, 0.65f, 0.75f);
        g.setPaint(new GradientPaint(0, 0, warna, w, h, new Color(0x1A2C50)));
        g.fillRect(0, 0, w, h);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        int y = 160;
        for (String kata : f.getJudul().split(" ")) { g.drawString(kata, 12, y); y += 23; }
        g.dispose();
        return new ImageIcon(img);
    }

    // QR Code versi 2 (25x25), koreksi error L, maksimal 32 byte, tanpa library
    public static ImageIcon qr(String data) {
        boolean[][] m = matriks(data);
        int skala = 6, tepi = 4, px = (25 + 2 * tepi) * skala;
        BufferedImage img = new BufferedImage(px, px, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < px; y++)
            for (int x = 0; x < px; x++) {
                int r = y / skala - tepi, c = x / skala - tepi;
                boolean hitam = r >= 0 && r < 25 && c >= 0 && c < 25 && m[r][c];
                img.setRGB(x, y, hitam ? 0 : 0xFFFFFF);
            }
        return new ImageIcon(img);
    }

    private static boolean[][] matriks(String teks) {
        byte[] isi = teks.getBytes(StandardCharsets.UTF_8);
        if (isi.length > 32) throw new IllegalArgumentException("Data QR maksimal 32 byte");
        // 1. Susun data: mode byte, panjang, isi, penutup, lalu padding
        StringBuilder bit = new StringBuilder("0100");
        tambah(bit, isi.length);
        for (byte b : isi) tambah(bit, b & 255);
        bit.append("0000");
        int n = bit.length() / 8;
        int[] cw = new int[44]; // 34 data + 10 koreksi error
        for (int i = 0; i < 34; i++)
            cw[i] = i < n ? Integer.parseInt(bit.substring(i * 8, i * 8 + 8), 2) : (i - n) % 2 == 0 ? 0xEC : 0x11;
        // 2. Koreksi error Reed-Solomon
        int[] gen = {1};
        for (int i = 0, akar = 1; i < 10; i++, akar = kali(akar, 2)) {
            int[] baru = new int[gen.length + 1];
            for (int j = 0; j < gen.length; j++) {
                baru[j] ^= gen[j];
                baru[j + 1] ^= kali(gen[j], akar);
            }
            gen = baru;
        }
        int[] sisa = Arrays.copyOf(cw, 44);
        for (int i = 0; i < 34; i++) {
            int k = sisa[i];
            for (int j = 0; j < gen.length; j++) sisa[i + j] ^= kali(gen[j], k);
        }
        System.arraycopy(sisa, 34, cw, 34, 10);
        // 3. Pola tetap: 0 = kosong, 1 = putih, 2 = hitam
        int[][] p = new int[25][25];
        for (int i = 0; i < 25; i++) p[6][i] = p[i][6] = i % 2 == 0 ? 2 : 1;
        for (int[] s : new int[][]{{3, 3}, {3, 21}, {21, 3}})
            kotak(p, s[0], s[1], 4);
        kotak(p, 18, 18, 2);
        int format = 0x77C4; // level L, mask 0
        for (int i = 0; i < 15; i++) {
            int v = ((format >> i) & 1) + 1;
            if (i < 8) { p[i < 6 ? i : i + 1][8] = v; p[8][24 - i] = v; }
            else { p[8][i == 8 ? 7 : 14 - i] = v; p[10 + i][8] = v; }
        }
        p[17][8] = 2;
        // 4. Isi data secara zig-zag dengan mask 0
        boolean[][] m = new boolean[25][25];
        int idx = 0;
        for (int kanan = 24; kanan >= 1; kanan -= 2) {
            if (kanan == 6) kanan = 5;
            for (int v = 0; v < 25; v++)
                for (int j = 0; j < 2; j++) {
                    int x = kanan - j, y = ((kanan + 1) & 2) == 0 ? 24 - v : v;
                    if (p[y][x] != 0) { m[y][x] = p[y][x] == 2; continue; }
                    boolean b = idx < 352 && ((cw[idx / 8] >> (7 - idx % 8)) & 1) == 1;
                    idx++;
                    m[y][x] = b ^ ((x + y) % 2 == 0);
                }
        }
        for (int y = 0; y < 25; y++) m[y][6] = p[y][6] == 2; // kolom timing
        return m;
    }

    private static void kotak(int[][] p, int br, int kl, int jari) {
        for (int dy = -jari; dy <= jari; dy++)
            for (int dx = -jari; dx <= jari; dx++) {
                int r = br + dy, c = kl + dx, d = Math.max(Math.abs(dx), Math.abs(dy));
                if (r >= 0 && r < 25 && c >= 0 && c < 25) p[r][c] = d == jari / 2 || d == 4 ? 1 : 2;
            }
    }
    private static void tambah(StringBuilder s, int nilai) {
        for (int i = 7; i >= 0; i--) s.append((nilai >> i) & 1);
    }
    private static int kali(int a, int b) { // perkalian GF(256)
        int h = 0;
        for (int i = 7; i >= 0; i--) {
            h = (h << 1) ^ ((h >>> 7) * 0x11D);
            h ^= ((b >>> i) & 1) * a;
        }
        return h;
    }
}