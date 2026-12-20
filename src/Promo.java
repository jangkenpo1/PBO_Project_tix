public interface Promo {
    String kode();
    String keterangan();
    int diskon(int harga);

    static Promo cari(String input) {
        if (input == null) return null;
        return switch (input.trim().toUpperCase()) {
            case "HEMAT10" -> new PromoPersen("HEMAT10", 10);
            case "MAHASISWA" -> new PromoPersen("MAHASISWA", 15);
            case "POTONG5K" -> new PromoNominal("POTONG5K", 5000);
            case "BIOSKOP10K" -> new PromoNominal("BIOSKOP10K", 10000);
            default -> null;
        };
    }

    static String daftarKode() {
        return "Promo: HEMAT10, MAHASISWA, POTONG5K, BIOSKOP10K";
    }
}

abstract class Voucher implements Promo {
    private final String kode;

    protected Voucher(String kode) {
        this.kode = kode;
    }

    @Override
    public String kode() { return kode; }
}

class PromoPersen extends Voucher {
    private final int persen;

    PromoPersen(String kode, int persen) {
        super(kode);
        this.persen = persen;
    }

    @Override
    public String keterangan() { return "Diskon " + persen + "%"; }

    @Override
    public int diskon(int harga) { return harga * persen / 100; }
}

class PromoNominal extends Voucher {
    private final int potongan;

    PromoNominal(String kode, int potongan) {
        super(kode);
        this.potongan = potongan;
    }

    @Override
    public String keterangan() { return "Potongan " + Theme.rupiah(potongan); }

    @Override
    public int diskon(int harga) { return Math.min(potongan, harga); }
}
