import java.time.LocalDate;

//berfungsi untuk menyimpan data riwayat yang nanti digunakan untuk menampilkan data riwayat pada halaman riwayat
public record Riwayat(
    String kode,
    String judul,
    String tipe,
    String metode,
    int total,
    String waktu,
    String ringkasan,
    LocalDate tanggal,
    LocalDate berakhir
) {}
