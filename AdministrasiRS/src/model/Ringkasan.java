package model;

public class Ringkasan {
    private final int totalPasien;
    private final int pasienDirawat;
    private final int ruanganKosong;
    private final int ruanganTerisi;
    private final int totalDokter;
    private final int totalObat;

    public Ringkasan(int totalPasien, int pasienDirawat, int ruanganKosong,
                     int ruanganTerisi, int totalDokter, int totalObat) {
        this.totalPasien = totalPasien;
        this.pasienDirawat = pasienDirawat;
        this.ruanganKosong = ruanganKosong;
        this.ruanganTerisi = ruanganTerisi;
        this.totalDokter = totalDokter;
        this.totalObat = totalObat;
    }

    public int getTotalPasien() { 
        return totalPasien; 
    }
    public int getPasienDirawat() { 
        return pasienDirawat; 
    }
    public int getRuanganKosong() { 
        return ruanganKosong; 
    }
    public int getRuanganTerisi() { 
        return ruanganTerisi; 
    }
    public int getTotalDokter() { 
        return totalDokter; 
    }
    public int getTotalObat() { 
        return totalObat; 
    }
}
