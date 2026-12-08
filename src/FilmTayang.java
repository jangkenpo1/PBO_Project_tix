public class FilmTayang extends Film { // Inheritance
    public FilmTayang(int id, String j, String g, int t, int h, String p) { super(id, j, g, t, h, p); }
    @Override public int hitungHarga(int kursi) { return harga * kursi; }
    public int hitungHarga(int kursi, int hargaCinema) { return hargaCinema * kursi; } // overloading
}