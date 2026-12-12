import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class HalamanRiwayat extends JPanel {
    private final MainApp app;
    private final DefaultTableModel model;
    private final JLabel status = new JLabel("Memuat riwayat...");
    private List<Riwayat> data = new ArrayList<>();

    public HalamanRiwayat(MainApp app) {
        this.app = app;
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        String[] kolom = {"Kode", "Film", "Jenis", "Detail", "Metode", "Total", "Waktu"};
        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        JTable tabel = new JTable(model);
        tabel.setRowHeight(24);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabel.getSelectedRow() >= 0) {
                    bukaDetail(tabel.getSelectedRow());
                }
            }
        });

        JButton refresh = buatTombol("Refresh");
        refresh.addActionListener(e -> muat());

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(status, BorderLayout.WEST);
        atas.add(refresh, BorderLayout.EAST);

        JButton detailBtn = buatTombol("Lihat Detail / QR");
        detailBtn.addActionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (baris < 0) {
                JOptionPane.showMessageDialog(app, "Pilih transaksi terlebih dahulu.");
                return;
            }
            bukaDetail(baris);
        });

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(detailBtn, BorderLayout.SOUTH);
    }

    public void muat() {
        status.setText("Memuat riwayat...");
        new MuatRiwayatThread(this).start();
    }

    public void tampilkan(List<Riwayat> daftar, String error) {
        model.setRowCount(0);
        data = new ArrayList<>();
        if (error != null) {
            status.setText("Gagal memuat: " + error);
            return;
        }
        data = daftar;
        for (Riwayat r : daftar) {
            String jenis = r.tipe().equals("SEWA") ? "Sewa" : "Tiket";
            model.addRow(new Object[]{
                r.kode(), r.judul(), jenis, r.ringkasan(),
                r.metode(), "Rp" + r.total(), r.waktu()
            });
        }
        status.setText(daftar.isEmpty() ? "Belum ada transaksi." : "Total " + daftar.size() + " transaksi");
    }

    private void bukaDetail(int baris) {
        Riwayat r = data.get(baris);
        if (r.tipe().equals("SEWA")) {
            boolean aktif = r.berakhir() != null && !r.berakhir().isBefore(LocalDate.now());
            String ket = aktif ? "AKTIF - Film siap ditonton" : "KEDALUWARSA";
            String pesan = "Kode: " + r.kode()
                + "\nFilm: " + r.judul()
                + "\nPaket: " + r.ringkasan()
                + "\nBerlaku s/d: " + r.berakhir()
                + "\nStatus: " + ket
                + "\nTotal: Rp" + r.total() + " (" + r.metode() + ")";
            JOptionPane.showMessageDialog(app, pesan, "Detail Sewa Film", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel qr = new JLabel(Gambar.qr(r.kode()));
        qr.setAlignmentX(CENTER_ALIGNMENT);
        panel.add(qr);
        panel.add(Box.createVerticalStrut(10));

        JLabel judul = buatLabel(r.judul());
        judul.setFont(judul.getFont().deriveFont(Font.BOLD));
        panel.add(judul);
        panel.add(buatLabel("Kode: " + r.kode()));
        panel.add(buatLabel(r.ringkasan()));
        panel.add(buatLabel("Tanggal: " + r.tanggal()));
        panel.add(buatLabel("Total: Rp" + r.total() + " (" + r.metode() + ")"));
        JOptionPane.showMessageDialog(app, panel, "E-Tiket Bioskop", JOptionPane.PLAIN_MESSAGE);
    }

    private JLabel buatLabel(String teks) {
        JLabel l = new JLabel(teks);
        l.setAlignmentX(CENTER_ALIGNMENT);
        return l;
    }

    private JButton buatTombol(String teks) {
        JButton b = new JButton(teks);
        b.setBackground(MainApp.EMAS);
        b.setForeground(MainApp.NAVY);
        return b;
    }
}
