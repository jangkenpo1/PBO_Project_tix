package model;

public class Dokter extends Orang {
    private String spesialisasi;
    private String alamat;

    public Dokter() { }

    public Dokter(int id, String nama, String noHp, String spesialisasi, String alamat) {
        super(id, nama, noHp);
        this.spesialisasi = spesialisasi;
        this.alamat = alamat;
    }

    public String getSpesialisasi() {
        return spesialisasi;
    }

    public void setSpesialisasi(String spesialisasi) {
        this.spesialisasi = spesialisasi;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    @Override
    public String getPeran() {
        return "Dokter";
    }
}