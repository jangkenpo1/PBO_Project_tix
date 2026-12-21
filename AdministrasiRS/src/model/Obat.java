package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Obat {
    private int id;
    private String namaObat;
    private String jenisObat;
    private int stok;
    private String satuan;
    private BigDecimal harga;
    private LocalDate tanggalKedaluwarsa;

    public Obat() { }

    public Obat(int id, String namaObat, String jenisObat, int stok,
                String satuan, BigDecimal harga, LocalDate tanggalKedaluwarsa) {
        this.id = id;
        this.namaObat = namaObat;
        this.jenisObat = jenisObat;
        this.stok = stok;
        this.satuan = satuan;
        this.harga = harga;
        this.tanggalKedaluwarsa = tanggalKedaluwarsa;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNamaObat() { return namaObat; }
    public void setNamaObat(String namaObat) { this.namaObat = namaObat; }

    public String getJenisObat() { return jenisObat; }
    public void setJenisObat(String jenisObat) { this.jenisObat = jenisObat; }

    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }

    public String getSatuan() { return satuan; }
    public void setSatuan(String satuan) { this.satuan = satuan; }

    public BigDecimal getHarga() { return harga; }
    public void setHarga(BigDecimal harga) { this.harga = harga; }

    public LocalDate getTanggalKedaluwarsa() { return tanggalKedaluwarsa; }
    public void setTanggalKedaluwarsa(LocalDate tanggalKedaluwarsa) {
        this.tanggalKedaluwarsa = tanggalKedaluwarsa;
    }
}