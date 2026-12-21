package thread;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

//Thread murni (Runnable) untuk jam real-time di Dashboard
public class JamThread implements Runnable {
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy  |  HH:mm:ss", Locale.forLanguageTag("id-ID"));

    private final JLabel label;
    private volatile boolean berjalan = true;

    public JamThread(JLabel label) {
        this.label = label;
    }

    @Override
    public void run() {
        while (berjalan) {
            final String teks = LocalDateTime.now().format(FORMAT);
            SwingUtilities.invokeLater(() -> label.setText(teks));
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
    
    // Membuat dan menjalankan thread sebagai daemon agar tidak menahan aplikasi saat ditutup
    public static JamThread mulai(JLabel label) {
        JamThread jam = new JamThread(label);
        Thread t = new Thread(jam, "jam-dashboard");
        t.setDaemon(true);
        t.start();
        return jam;
    }
}
