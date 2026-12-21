package thread;

import controller.RiwayatController;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.SwingWorker;
import model.RiwayatRawatInap;

public class RiwayatBackgroundTask extends SwingWorker<List<RiwayatRawatInap>, Void> {

    private final RiwayatController controller;
    private final String keyword;
    private final Consumer<List<RiwayatRawatInap>> onSelesai;
    private final Consumer<Throwable> onGagal;

    public RiwayatBackgroundTask(RiwayatController controller,
                                 String keyword,
                                 Consumer<List<RiwayatRawatInap>> onSelesai,
                                 Consumer<Throwable> onGagal) {
        this.controller = controller;
        this.keyword = keyword;
        this.onSelesai = onSelesai;
        this.onGagal = onGagal;
    }

    @Override
    protected List<RiwayatRawatInap> doInBackground() {
        return controller.getRiwayatPasien(keyword);
    }

    @Override
    protected void done() {
        try {
            List<RiwayatRawatInap> data = get();
            if (onSelesai != null) {
                onSelesai.accept(data);
            }
        } catch (Exception e) {
            Throwable penyebab = (e.getCause() != null) ? e.getCause() : e;
            if (onGagal != null) {
                onGagal.accept(penyebab);
            }
        }
    }

    public static void muatRiwayat(String keyword,
                                   Consumer<List<RiwayatRawatInap>> onSelesai,
                                   Consumer<Throwable> onGagal) {
        new RiwayatBackgroundTask(new RiwayatController(), keyword, onSelesai, onGagal).execute();
    }
}