public class FilmSewa extends Film {
    public FilmSewa(int id, String j, String g, int t, int h, String p) { super(id, j, g, t, h, p); }
    @Override public int hitungHarga(int bulan) { // diskon untuk sewa lama
        return bulan == 12 ? harga * 9 : bulan == 6 ? harga * 5 : harga * bulan;
    }
    @Override public String info() { return "Sewa: " + super.info(); }
}
