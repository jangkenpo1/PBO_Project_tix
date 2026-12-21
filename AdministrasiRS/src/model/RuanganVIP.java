package model;

public class RuanganVIP extends Ruangan {
    public RuanganVIP(int id, String nomorRuangan, double tarifPerHari, String status, String keterangan) {
        super(id, nomorRuangan, "VIP", tarifPerHari, status, keterangan);
    }

    public RuanganVIP(String nomorRuangan, double tarifPerHari, String status, String keterangan) {
        super(nomorRuangan, "VIP", tarifPerHari, status, keterangan);
    }

    @Override
    public int getKapasitas() {
        return 1;
    }

    @Override
    public String getFasilitas() {
        return "1 Bed Pasien Elektrik, AC, TV, Kulkas, Sofa Keluarga, Kamar Mandi Dalam";
    }
}