import java.util.List;
import javax.swing.SwingUtilities;

public class MuatRiwayatThread extends Thread {
    private final HalamanRiwayat halaman;

    public MuatRiwayatThread(HalamanRiwayat halaman) {
        this.halaman = halaman;
    }

    @Override
    public void run() {
        try {
            List<Riwayat> daftar = DB.riwayat(); 
            SwingUtilities.invokeLater(() -> halaman.tampilkan(daftar, null));
        } catch (Exception e) { 
            SwingUtilities.invokeLater(() -> halaman.tampilkan(null, e.getMessage()));
        }
    }
}
