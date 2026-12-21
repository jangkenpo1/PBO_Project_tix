package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Ringkasan;
import util.Database;

public class DashboardController {

    public Ringkasan getRingkasan() {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM pasien), "
                + "(SELECT COUNT(*) FROM riwayat_rawat_inap WHERE status='Dirawat'), "
                + "(SELECT COUNT(*) FROM ruangan WHERE status='Kosong'), "
                + "(SELECT COUNT(*) FROM ruangan WHERE status='Terisi'), "
                + "(SELECT COUNT(*) FROM dokter), "
                + "(SELECT COUNT(*) FROM obat)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return new Ringkasan(rs.getInt(1), rs.getInt(2), rs.getInt(3),
                                 rs.getInt(4), rs.getInt(5), rs.getInt(6));
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat ringkasan: " + e.getMessage(), e);
        }
    }
}
