package model;

public class RuanganKelas2 extends Ruangan {
    public RuanganKelas2(int id, String nomorRuangan, double tarifPerHari, String status, String keterangan) {
        super(id, nomorRuangan, "Kelas 2", tarifPerHari, status, keterangan);
    }

    public RuanganKelas2(String nomorRuangan, double tarifPerHari, String status, String keterangan) {
        super(nomorRuangan, "Kelas 2", tarifPerHari, status, keterangan);
    }

    @Override
    public int getKapasitas() {
        return 4;
    }

    @Override
    public String getFasilitas() {
        return "3-4 Bed Pasien, AC/Kipas Angin, Tirai Pembatas, Kamar Mandi Bersama";
    }
}