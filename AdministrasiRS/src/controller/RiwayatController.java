package controller;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.RiwayatRawatInap;
import util.Database;

public class RiwayatController {

    public List<RiwayatRawatInap> getRiwayatPasien(String keyword) {
        StringBuilder sql = new StringBuilder(
            "SELECT r.id, r.id_pasien, p.nik, p.nama AS nama_pasien, "
          + "p.jenis_kelamin, p.tanggal_lahir, p.no_hp, p.alamat, "
          + "r.id_ruangan, rm.nomor_ruangan, r.id_dokter, d.nama AS nama_dokter, "
          + "r.tanggal_masuk, r.tanggal_keluar, r.diagnosis, r.status, "
          + "r.jenis_ruangan_snapshot, r.tarif_per_hari "
          + "FROM riwayat_rawat_inap r "
          + "JOIN pasien p ON r.id_pasien = p.id "
          + "JOIN ruangan rm ON r.id_ruangan = rm.id "
          + "LEFT JOIN dokter d ON r.id_dokter = d.id "
          + "WHERE r.status = 'Pulang' "
        );

        boolean adaFilter = keyword != null && !keyword.trim().isEmpty();
        if (adaFilter) {
            sql.append("AND (p.nama LIKE ? OR p.nik LIKE ? OR rm.nomor_ruangan LIKE ?) ");
        }
        sql.append("ORDER BY r.tanggal_keluar DESC, r.id DESC");

        List<RiwayatRawatInap> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {

            if (adaFilter) {
                String pola = "%" + keyword.trim() + "%";
                ps.setString(1, pola);
                ps.setString(2, pola);
                ps.setString(3, pola);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RiwayatRawatInap item = new RiwayatRawatInap();
                    item.setId(rs.getInt("id"));
                    item.setIdPasien(rs.getInt("id_pasien"));
                    item.setNik(rs.getString("nik"));
                    item.setNamaPasien(rs.getString("nama_pasien"));
                    item.setJenisKelamin(rs.getString("jenis_kelamin"));

                    Date tglLahir = rs.getDate("tanggal_lahir");
                    item.setTanggalLahir(tglLahir != null ? tglLahir.toLocalDate() : null);
                    item.setNoHp(rs.getString("no_hp"));
                    item.setAlamat(rs.getString("alamat"));

                    item.setIdRuangan(rs.getInt("id_ruangan"));
                    item.setNomorRuangan(rs.getString("nomor_ruangan"));

                    int dokterId = rs.getInt("id_dokter");
                    item.setIdDokter(rs.wasNull() ? null : dokterId);
                    item.setNamaDokter(rs.getString("nama_dokter"));

                    Date tglMasuk = rs.getDate("tanggal_masuk");
                    Date tglKeluar = rs.getDate("tanggal_keluar");
                    item.setTanggalMasuk(tglMasuk != null ? tglMasuk.toLocalDate() : null);
                    item.setTanggalKeluar(tglKeluar != null ? tglKeluar.toLocalDate() : null);

                    item.setDiagnosis(rs.getString("diagnosis"));
                    item.setStatus(rs.getString("status"));
                    item.setJenisRuanganSnapshot(rs.getString("jenis_ruangan_snapshot"));
                    item.setTarifPerHari(rs.getBigDecimal("tarif_per_hari"));
                    hasil.add(item);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil riwayat rawat inap: " + e.getMessage(), e);
        }
        return hasil;
    }
}