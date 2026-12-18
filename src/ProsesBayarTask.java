import java.util.function.Consumer;
import javax.swing.SwingUtilities;

// Thread
public class ProsesBayarTask implements Runnable {
    public interface Simpan { String proses(Pembayaran m, int total) throws Exception; }

    private final Pembayaran metode;
    private final int total;
    private final Simpan simpan;
    private final Consumer<String> sukses;
    private final Consumer<Exception> gagal;

    public ProsesBayarTask(Pembayaran metode, int total, Simpan simpan,
                           Consumer<String> sukses, Consumer<Exception> gagal) {
        this.metode = metode;
        this.total = total;
        this.simpan = simpan;
        this.sukses = sukses;
        this.gagal = gagal;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(2000); // simulasi menunggu konfirmasi bank
            String kode = simpan.proses(metode, total);
            SwingUtilities.invokeLater(() -> sukses.accept(kode));
        } catch (Exception ex) {
            SwingUtilities.invokeLater(() -> gagal.accept(ex));
        }
    }
}