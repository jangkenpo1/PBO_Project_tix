package app;

import java.sql.Connection;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import util.Database;
import util.Tampilan;
import view.Dashboard;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> mulai());
    }

    private static void mulai() {

        aturTampilan();

        try {
            // Mengecek koneksi database
            try (Connection koneksi = Database.getConnection()) {

                if (koneksi == null || !koneksi.isValid(3)) {
                    throw new Exception("Koneksi database tidak valid!");
                }
            }

            // Jika koneksi berhasil, buka Dashboard
            Dashboard dashboard = new Dashboard();
            dashboard.setLocationRelativeTo(null);
            dashboard.setVisible(true);

        } catch (Exception ex) {

            Tampilan.error(
                null,
                "Tidak dapat terhubung ke database!\n\n"
                + "Pastikan:\n"
                + "1. MySQL di XAMPP sudah berjalan.\n"
                + "2. Database rs_rawat_inap sudah dibuat.\n"
                + "3. Pengaturan Database.java sudah benar.\n\n"
                + "Detail error: " + ex.getMessage()
            );

            System.exit(1);
        }
    }

    private static void aturTampilan() {

        try {
            for (UIManager.LookAndFeelInfo info :
                    UIManager.getInstalledLookAndFeels()) {

                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }

        } catch (Exception e) {
            System.out.println("Gagal mengatur tampilan: " + e.getMessage());
        }
    }
}
