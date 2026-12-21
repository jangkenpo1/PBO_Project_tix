package view;

import controller.DokterController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.Dokter;
import thread.SimpanBackgroundTask;
import util.Tampilan;

public class DataDokter extends JPanel {

    private final DokterController controller = new DokterController();
    private final JTextField txtCari = new JTextField(20);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nama Dokter", "Spesialisasi", "No. HP", "Alamat"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabel = new JTable(model);

    public DataDokter() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblJudul = new JLabel("DATA DOKTER");
        lblJudul.setFont(lblJudul.getFont().deriveFont(20f));
        add(lblJudul, BorderLayout.NORTH);

        JPanel panelAtas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCari = new JButton("Cari");
        JButton btnRefresh = new JButton("Refresh");
        JButton btnTambah = new JButton("Tambah Dokter");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");

        panelAtas.add(new JLabel("Cari Nama / Spesialisasi:"));
        panelAtas.add(txtCari);
        panelAtas.add(btnCari);
        panelAtas.add(btnRefresh);
        panelAtas.add(btnTambah);
        panelAtas.add(btnUbah);
        panelAtas.add(btnHapus);

        add(panelAtas, BorderLayout.PAGE_START);

        tabel.setRowHeight(25);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(200);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(180);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(130);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(250);

        add(new JScrollPane(tabel), BorderLayout.CENTER);

        btnCari.addActionListener(e -> cariDokter());
        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            refresh();
        });
        btnTambah.addActionListener(e -> tambahDokter());
        btnUbah.addActionListener(e -> ubahDokter());
        btnHapus.addActionListener(e -> hapusDokter());

        refresh();
    }

    public void refresh() {
        tampilkanData(controller.getAll());
    }

    private void cariDokter() {
        String keyword = txtCari.getText().trim();
        List<Dokter> hasil = keyword.isEmpty() ? controller.getAll() : controller.cari(keyword);
        tampilkanData(hasil);
    }

    private void tampilkanData(List<Dokter> daftar) {
        model.setRowCount(0);
        for (Dokter d : daftar) {
            model.addRow(new Object[]{
                d.getId(),
                d.getNama(),
                d.getSpesialisasi(),
                d.getNoHp(),
                d.getAlamat()
            });
        }
    }

    private void tambahDokter() {
        Window induk = SwingUtilities.getWindowAncestor(this);
        FormDokter form = new FormDokter(induk, null, this::refresh);
        form.setVisible(true);
    }

    private void ubahDokter() {
        int baris = tabel.getSelectedRow();
        if (baris == -1) {
            Tampilan.peringatan(this, "Pilih dokter yang ingin diubah.");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(baris, 0).toString());
        for (Dokter d : controller.getAll()) {
            if (d.getId() == id) {
                Window induk = SwingUtilities.getWindowAncestor(this);
                FormDokter form = new FormDokter(induk, d, this::refresh);
                form.setVisible(true);
                return;
            }
        }
        Tampilan.peringatan(this, "Data dokter tidak ditemukan.");
    }

    private void hapusDokter() {
        int baris = tabel.getSelectedRow();
        if (baris == -1) {
            Tampilan.peringatan(this, "Pilih dokter yang ingin dihapus.");
            return;
        }

        if (Tampilan.konfirmasi(this, "Apakah kamu yakin ingin menghapus data dokter ini?")) {
            int id = Integer.parseInt(model.getValueAt(baris, 0).toString());
            SimpanBackgroundTask.jalankan(
                () -> controller.hapus(id),
                berhasil -> {
                    if (Boolean.TRUE.equals(berhasil)) {
                        Tampilan.info(this, "Data dokter berhasil dihapus.");
                        refresh();
                    } else {
                        Tampilan.peringatan(this, "Data dokter gagal dihapus.");
                    }
                },
                err -> Tampilan.error(this, err.getMessage())
            );
        }
    }
}