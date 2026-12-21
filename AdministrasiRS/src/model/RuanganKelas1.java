package model;

public class RuanganKelas1 extends Ruangan {
    public RuanganKelas1(int id, String nomorRuangan, double tarifPerHari, String status, String keterangan) {
        super(id, nomorRuangan, "Kelas 1", tarifPerHari, status, keterangan);
    }

    public RuanganKelas1(String nomorRuangan, double tarifPerHari, String status, String keterangan) {
        super(nomorRuangan, "Kelas 1", tarifPerHari, status, keterangan);
    }

    @Override
    public int getKapasitas() {
        return 2;
    }

    @Override
    public String getFasilitas() {
        return "1-2 Bed Pasien, AC, TV, Kursi Tunggu, Kamar Mandi Dalam";
    }
}