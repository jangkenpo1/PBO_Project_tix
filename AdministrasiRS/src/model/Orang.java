package model;

public abstract class Orang {
    private int id;
    private String nama;
    private String noHp;

    public Orang() { }

    public Orang(int id, String nama, String noHp) {
        this.id = id;
        this.nama = nama;
        this.noHp = noHp;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }

    public abstract String getPeran();

    @Override
    public String toString() {
        return getPeran() + ": " + nama;
    }
}
