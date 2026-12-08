// Abstraction + Encapsulation
public abstract class Film {
    private final int id, tahun;
    protected final int harga;
    private final String judul, genre, poster;
    protected Film(int id, String judul, String genre, int tahun, int harga, String poster) {
        this.id = id; this.judul = judul; this.genre = genre;
        this.tahun = tahun; this.harga = harga; this.poster = poster;
    }
    public int getId() { return id; }
    public String getJudul() { return judul; }
    public String getPoster() { return poster; }
    public String info() { return genre + " (" + tahun + ")"; }
    public abstract int hitungHarga(int jumlah); // di-override (polymorphism)
}
