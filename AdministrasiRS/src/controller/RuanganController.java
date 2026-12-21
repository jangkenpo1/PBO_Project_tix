package controller;

import interfaces.CrudOperation;
import interfaces.Searchable;
import model.Ruangan;
import model.RuanganFactory;
import util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RuanganController implements CrudOperation<Ruangan>, Searchable<Ruangan> {

    private static final String SELECT_RUANGAN =
            "SELECT id, nomor_ruangan, jenis, tarif_per_hari, kapasitas, status, keterangan, "
            + "(SELECT COUNT(*) FROM riwayat_rawat_inap rw WHERE rw.id_ruangan = ruangan.id AND rw.status = 'Dirawat') AS jumlah_terisi "
            + "FROM ruangan ";

    @Override
    public boolean tambah(Ruangan ruangan) {
        String sql = "INSERT INTO ruangan (nomor_ruangan, jenis, tarif_per_hari, kapasitas, status, keterangan) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ruangan.getNomorRuangan());
            ps.setString(2, ruangan.getJenis());
            ps.setDouble(3, ruangan.getTarifPerHari());
            ps.setInt(4, ruangan.getKapasitas());
            ps.setString(5, ruangan.getStatus());
            ps.setString(6, ruangan.getKeterangan());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new RuntimeException("Nomor ruangan '" + ruangan.getNomorRuangan() + "' sudah terdaftar!", e);
            }
            throw new RuntimeException("Gagal menambah ruangan: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean ubah(Ruangan ruangan) {
        String sql = "UPDATE ruangan SET nomor_ruangan = ?, jenis = ?, tarif_per_hari = ?, kapasitas = ?, status = ?, keterangan = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ruangan.getNomorRuangan());
            ps.setString(2, ruangan.getJenis());
            ps.setDouble(3, ruangan.getTarifPerHari());
            ps.setInt(4, ruangan.getKapasitas());
            ps.setString(5, ruangan.getStatus());
            ps.setString(6, ruangan.getKeterangan());
            ps.setInt(7, ruangan.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new RuntimeException("Nomor ruangan '" + ruangan.getNomorRuangan() + "' sudah digunakan kamar lain!", e);
            }
            throw new RuntimeException("Gagal mengubah ruangan: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean hapus(int id) {
        Ruangan target = getById(id);
        if (target != null && ("Terisi".equalsIgnoreCase(target.getStatus()) || target.getJumlahTerisi() > 0)) {
            throw new RuntimeException("Ruangan masih ditempati pasien dan tidak dapat dihapus.");
        }

        String sql = "DELETE FROM ruangan WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new RuntimeException("Ruangan tidak bisa dihapus karena sudah tercatat dalam riwayat rawat inap.", e);
            }
            throw new RuntimeException("Gagal menghapus ruangan: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Ruangan> getAll() {
        List<Ruangan> list = new ArrayList<>();
        String sql = SELECT_RUANGAN + "ORDER BY CASE WHEN UPPER(jenis) = 'IGD' THEN 0 ELSE 1 END, nomor_ruangan ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat data ruangan: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Ruangan> cari(String keyword) {
        List<Ruangan> list = new ArrayList<>();
        String sql = SELECT_RUANGAN
                     + "WHERE nomor_ruangan LIKE ? OR jenis LIKE ? OR keterangan LIKE ? "
                     + "ORDER BY nomor_ruangan ASC";
        String pola = "%" + keyword.trim() + "%";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari data ruangan: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Ruangan> getByStatus(String status) {
        if (status == null || status.equalsIgnoreCase("Semua Status")) {
            return getAll();
        }
        List<Ruangan> list = new ArrayList<>();
        String sql = SELECT_RUANGAN + "WHERE status = ? ORDER BY CASE WHEN UPPER(jenis) = 'IGD' THEN 0 ELSE 1 END, nomor_ruangan ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memfilter status ruangan: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Ruangan> getRuanganKosong() {
        return getByStatus("Kosong");
    }

    public Ruangan getById(int id) {
        String sql = SELECT_RUANGAN + "WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil detail ruangan: " + e.getMessage(), e);
        }
        return null;
    }

    private Ruangan mapRow(ResultSet rs) throws SQLException {
        Ruangan r = RuanganFactory.buatRuangan(
            rs.getInt("id"),
            rs.getString("nomor_ruangan"),
            rs.getString("jenis"),
            rs.getDouble("tarif_per_hari"),
            rs.getString("status"),
            rs.getString("keterangan")
        );
        r.setJumlahTerisi(rs.getInt("jumlah_terisi"));
        return r;
    }
}