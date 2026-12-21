package controller;

import interfaces.CrudOperation;
import interfaces.Searchable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Dokter;
import util.Database;

public class DokterController implements CrudOperation<Dokter>, Searchable<Dokter> {

    @Override
    public boolean tambah(Dokter d) {
        String sql = "INSERT INTO dokter (nama, spesialisasi, no_hp, alamat) VALUES (?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getNama());
            ps.setString(2, d.getSpesialisasi());
            ps.setString(3, d.getNoHp());
            ps.setString(4, d.getAlamat());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah dokter: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean ubah(Dokter d) {
        String sql = "UPDATE dokter SET nama=?, spesialisasi=?, no_hp=?, alamat=? WHERE id=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getNama());
            ps.setString(2, d.getSpesialisasi());
            ps.setString(3, d.getNoHp());
            ps.setString(4, d.getAlamat());
            ps.setInt(5, d.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah data dokter: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean hapus(int id) {
        String sql = "DELETE FROM dokter WHERE id=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus data dokter: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Dokter> getAll() {
        return query("SELECT * FROM dokter ORDER BY nama", null);
    }

    @Override
    public List<Dokter> cari(String keyword) {
        return query(
            "SELECT * FROM dokter WHERE nama LIKE ? OR spesialisasi LIKE ? ORDER BY nama",
            keyword
        );
    }

    private List<Dokter> query(String sql, String keyword) {
        List<Dokter> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (keyword != null) {
                String pola = "%" + keyword + "%";
                ps.setString(1, pola);
                ps.setString(2, pola);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Dokter(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getString("no_hp"),
                        rs.getString("spesialisasi"),
                        rs.getString("alamat")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca data dokter: " + e.getMessage(), e);
        }
        return hasil;
    }
}