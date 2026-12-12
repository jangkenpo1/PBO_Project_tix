import javax.swing.JLabel;
import javax.swing.SwingUtilities;

public class TimerBayarThread extends Thread {
    private final JLabel label;
    private final int detik;
    private final Runnable habis;
    private volatile boolean dibatalkan = false;

    public TimerBayarThread(JLabel label, int detik, Runnable habis) {
        this.label = label;
        this.detik = detik;
        this.habis = habis;
        setDaemon(true);
    }

    
    public void batal() {
        dibatalkan = true;
        interrupt();
    }

    @Override
    public void run() {
        try {
            for (int s = detik; s >= 0; s--) {
                String t = String.format("Sisa waktu %02d:%02d", s / 60, s % 60);
                SwingUtilities.invokeLater(() -> label.setText(t));
                Thread.sleep(1000);
            }
            SwingUtilities.invokeLater(() -> {
                if (!dibatalkan) habis.run();
            });
        } catch (InterruptedException ignored) { }
    }
}