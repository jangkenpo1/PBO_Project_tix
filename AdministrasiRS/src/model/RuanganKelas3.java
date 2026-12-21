package model;

public class RuanganKelas3 extends Ruangan {
    public RuanganKelas3(int id, String nomorRuangan, double tarifPerHari, String status, String keterangan) {
        super(id, nomorRuangan, "Kelas 3", tarifPerHari, status, keterangan);
    }

    public RuanganKelas3(String nomorRuangan, double tarifPerHari, String status, String keterangan) {
        super(nomorRuangan, "Kelas 3", tarifPerHari, status, keterangan);
    }

    @Override
    public int getKapasitas() {
        return 6;
    }

    @Override
    public String getFasilitas() {
        return "Bangsal Umum (4-6 Bed Pasien), Kipas Angin, Kamar Mandi Bersama";
    }
}