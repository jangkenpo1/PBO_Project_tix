package model;

public class RuanganIGD extends Ruangan {
    public RuanganIGD(int id, String nomorRuangan, double tarifPerHari, String status, String keterangan) {
        super(id, nomorRuangan, "IGD", tarifPerHari, status, keterangan);
    }

    public RuanganIGD(String nomorRuangan, double tarifPerHari, String status, String keterangan) {
        super(nomorRuangan, "IGD", tarifPerHari, status, keterangan);
    }

    @Override
    public int getKapasitas() {
        return 12;
    }

    @Override
    public String getFasilitas() {
        return "12 Ranjang Tindakan Darurat, Oksigen, Monitor Pasien, Tirai Pembatas, Alat Medis Darurat";
    }
}
