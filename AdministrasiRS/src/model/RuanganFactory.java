package model;

public class RuanganFactory {

    public static Ruangan buatRuangan(int id, String nomorRuangan, String jenis,
                                      double tarifPerHari, String status, String keterangan) {
        if (jenis == null) {
            return new RuanganKelas3(id, nomorRuangan, tarifPerHari, status, keterangan);
        }

        switch (jenis.trim().toUpperCase()) {
            case "IGD":
                return new RuanganIGD(id, nomorRuangan, tarifPerHari, status, keterangan);
            case "VIP":
                return new RuanganVIP(id, nomorRuangan, tarifPerHari, status, keterangan);
            case "KELAS 1":
            case "KELAS1":
                return new RuanganKelas1(id, nomorRuangan, tarifPerHari, status, keterangan);
            case "KELAS 2":
            case "KELAS2":
                return new RuanganKelas2(id, nomorRuangan, tarifPerHari, status, keterangan);
            case "KELAS 3":
            case "KELAS3":
            default:
                return new RuanganKelas3(id, nomorRuangan, tarifPerHari, status, keterangan);
        }
    }

    public static Ruangan buatRuanganBaru(String nomorRuangan, String jenis,
                                          double tarifPerHari, String status, String keterangan) {
        return buatRuangan(0, nomorRuangan, jenis, tarifPerHari, status, keterangan);
    }
}