package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.RiwayatRawatInap;
import thread.RiwayatBackgroundTask;
import util.Tampilan;

public class RiwayatPasienView extends JPanel {

    private final JTextField txtCari = new JTextField(20);
    private final JButton btnMuat = new JButton("Cari / Refresh");
    private final JLabel lblStatus = new JLabel("Siap");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{
                "ID", "NIK", "Nama Pasien", "Jenis Kelamin", "Tgl Lahir",
                "No. HP", "Alamat", "Ruangan", "Tgl Masuk", "Tgl Keluar",
                "Lama Rawat", "Tarif / Hari", "Total Biaya"
            }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabel = new JTable(model);

    public RiwayatPasienView() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblJudul = new JLabel("RIWAYAT RAWAT INAP PASIEN");
        lblJudul.setFont(lblJudul.getFont().deriveFont(20f));
        add(lblJudul, BorderLayout.NORTH);

        JPanel panelAtas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelAtas.add(new JLabel("Cari Pasien / NIK / Ruangan:"));
        panelAtas.add(txtCari);
        panelAtas.add(btnMuat);
        panelAtas.add(lblStatus);

        add(panelAtas, BorderLayout.PAGE_START);

        tabel.setRowHeight(25);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(130);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(150);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(100);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(115);
        tabel.getColumnModel().getColumn(6).setPreferredWidth(180);
        tabel.getColumnModel().getColumn(7).setPreferredWidth(115);
        tabel.getColumnModel().getColumn(8).setPreferredWidth(100);
        tabel.getColumnModel().getColumn(9).setPreferredWidth(100);
        tabel.getColumnModel().getColumn(10).setPreferredWidth(90);
        tabel.getColumnModel().getColumn(11).setPreferredWidth(115);
        tabel.getColumnModel().getColumn(12).setPreferredWidth(120);

        add(new JScrollPane(tabel), BorderLayout.CENTER);

        btnMuat.addActionListener(e -> ambilRiwayat());
        txtCari.addActionListener(e -> ambilRiwayat());
        ambilRiwayat();
    }

    public void ambilRiwayat() {
        btnMuat.setEnabled(false);
        lblStatus.setText("Mengambil riwayat di background...");

        RiwayatBackgroundTask.muatRiwayat(
            txtCari.getText().trim(),
            daftar -> {
                model.setRowCount(0);
                for (RiwayatRawatInap r : daftar) {
                    String jk = "L".equalsIgnoreCase(r.getJenisKelamin()) ? "Laki-laki" : "Perempuan";
                    String ruangan = r.getNomorRuangan() + " (" + r.getJenisRuanganSnapshot() + ")";

                    LocalDate masuk = r.getTanggalMasuk();
                    LocalDate keluar = r.getTanggalKeluar() != null ? r.getTanggalKeluar() : LocalDate.now();
                    long hari = (masuk != null) ? Math.max(1, ChronoUnit.DAYS.between(masuk, keluar)) : 1;
                    double tarif = r.getTarifPerHari() != null ? r.getTarifPerHari().doubleValue() : 0;
                    double total = tarif * hari;

                    model.addRow(new Object[]{
                        r.getId(),
                        r.getNik(),
                        r.getNamaPasien(),
                        jk,
                        Tampilan.tanggal(r.getTanggalLahir()),
                        r.getNoHp() != null && !r.getNoHp().isEmpty() ? r.getNoHp() : "-",
                        r.getAlamat() != null && !r.getAlamat().isEmpty() ? r.getAlamat() : "-",
                        ruangan,
                        Tampilan.tanggal(masuk),
                        Tampilan.tanggal(keluar),
                        hari + " Hari",
                        Tampilan.rupiah(tarif),
                        Tampilan.rupiah(total)
                    });
                }
                btnMuat.setEnabled(true);
                lblStatus.setText("Selesai (" + daftar.size() + " riwayat)");
            },
            err -> {
                btnMuat.setEnabled(true);
                lblStatus.setText("Gagal memuat");
                Tampilan.error(this, "Gagal mengambil riwayat pasien:\n" + err.getMessage());
            }
        );
    }
}