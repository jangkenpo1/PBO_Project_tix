import java.time.LocalDate;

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
