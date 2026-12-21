package thread;

import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.SwingWorker;

public class SimpanBackgroundTask<T> extends SwingWorker<T, Void> {

    private final Callable<T> operasiSimpan;
    private final Consumer<T> onSukses;
    private final Consumer<Throwable> onGagal;

    public SimpanBackgroundTask(Callable<T> operasiSimpan,
                              Consumer<T> onSukses,
                              Consumer<Throwable> onGagal) {
        this.operasiSimpan = operasiSimpan;
        this.onSukses = onSukses;
        this.onGagal = onGagal;
    }

    @Override
    protected T doInBackground() throws Exception {
        return operasiSimpan.call();
    }

    @Override
    protected void done() {
        try {
            T hasil = get();
            if (onSukses != null) {
                onSukses.accept(hasil);
            }
        } catch (Exception e) {
            Throwable penyebab = (e.getCause() != null) ? e.getCause() : e;
            if (onGagal != null) {
                onGagal.accept(penyebab);
            }
        }
    }

    public static <T> void jalankan(Callable<T> operasiSimpan,
                                    Consumer<T> onSukses,
                                    Consumer<Throwable> onGagal) {
        new SimpanBackgroundTask<>(operasiSimpan, onSukses, onGagal).execute();
    }
}