package model;

import java.time.LocalDate;

public class Pasien extends Orang {
    private String nik;
    private String alamat;
    private String jenisKelamin; // "L" atau "P"
    private LocalDate tanggalLahir;
    private String ruangan;

    public Pasien() { }

    public Pasien(int id, String nama, String noHp, String nik, String alamat,
                  String jenisKelamin, LocalDate tanggalLahir) {
        super(id, nama, noHp);
        this.nik = nik;
        this.alamat = alamat;
        this.jenisKelamin = jenisKelamin;
        this.tanggalLahir = tanggalLahir;
    }

    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }
    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }
    public String getJenisKelamin() { return jenisKelamin; }
    public void setJenisKelamin(String jenisKelamin) { this.jenisKelamin = jenisKelamin; }
    public LocalDate getTanggalLahir() { return tanggalLahir; }
    public void setTanggalLahir(LocalDate tanggalLahir) { this.tanggalLahir = tanggalLahir; }
    public String getRuangan() { return ruangan; }
    public void setRuangan(String ruangan) { this.ruangan = ruangan; }

    @Override
    public String getPeran() { return "Pasien"; }
}
