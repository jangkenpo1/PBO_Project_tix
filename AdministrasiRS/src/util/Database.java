
package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    // Konfigurasi koneksi database
    private static final String URL =
            "jdbc:mysql://localhost:3306/rs_rawat_inap?useSSL=false&serverTimezone=Asia/Jakarta";

    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Constructor private
    private Database() {
    }

    // Membuat koneksi ke database
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }

    // Interface untuk menjalankan transaksi
    @FunctionalInterface
    public interface TugasTransaksi<T> {
        T jalankan(Connection koneksi) throws SQLException;
    }

    // Menjalankan transaksi database
    public static <T> T dalamTransaksi(
            TugasTransaksi<T> tugas) throws SQLException {

        try (Connection koneksi = getConnection()) {

            koneksi.setAutoCommit(false);

            try {
                T hasil = tugas.jalankan(koneksi);

                // Jika berhasil, simpan perubahan
                koneksi.commit();

                return hasil;

            } catch (SQLException | RuntimeException e) {

                // Jika gagal, batalkan perubahan
                try {
                    koneksi.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }

                throw e;
            }
        }
    }
}
