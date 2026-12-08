public interface Pembayaran {
    String nama();
    String instruksi();
    default int biayaAdmin() { return 0; }
}
abstract class Metode implements Pembayaran {
    @Override public String toString() { return nama(); }
}
class Qris extends Metode {
    public String nama() { return "QRIS"; }
    public String instruksi() { return "Scan QR di bawah (simulasi)"; }
}
class Dana extends Metode {
    public String nama() { return "DANA"; }
    public String instruksi() { return "Transfer ke DANA 0812-0000-0000 (simulasi)"; }
    @Override public int biayaAdmin() { return 500; }
}
class MBanking extends Metode {
    public String nama() { return "M-BANKING"; }
    public String instruksi() { return "Virtual Account 8808 1234 5678 (simulasi)"; }
    @Override public int biayaAdmin() { return 1000; }
}
