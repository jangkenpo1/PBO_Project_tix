
package view;

import controller.PasienController;
import model.Pasien;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.SwingUtilities;

public class DataPasien extends JPanel {

    private final PasienController controller = new PasienController();

    private final JTextField txtCari = new JTextField(20);

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[]{
                        "ID", "NIK", "Nama", "Ruangan", "No. HP", "Alamat", "Jenis Kelamin",
                        "Tanggal Lahir"
                    }, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable tabel = new JTable(model);

    public DataPasien() {

        setLayout(new BorderLayout(10, 10));

        setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        // Judul halaman
        JLabel lblJudul = new JLabel("DATA PASIEN");

        lblJudul.setFont(
                lblJudul.getFont().deriveFont(20f)
        );

        add(lblJudul, BorderLayout.NORTH);

        // Panel pencarian
        JPanel panelAtas = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton btnCari = new JButton("Cari");
        JButton btnRefresh = new JButton("Refresh");

        panelAtas.add(new JLabel("Cari Nama / NIK:"));
        panelAtas.add(txtCari);
        panelAtas.add(btnCari);
        panelAtas.add(btnRefresh);

        // Panel tombol
        JButton btnTambah = new JButton("Tambah Pasien");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");

        panelAtas.add(btnTambah);
        panelAtas.add(btnUbah);
        panelAtas.add(btnHapus);

        // Menggabungkan panel pencarian dan tombol
        JPanel panelKontrol = new JPanel(new BorderLayout());
        panelKontrol.add(panelAtas, BorderLayout.CENTER);

        add(panelKontrol, BorderLayout.PAGE_START);

        // Tabel data pasien
        tabel.setRowHeight(25);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tabel.getTableHeader().setReorderingAllowed(false);

        tabel.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(130);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(150);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(110);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(110);
        tabel.getColumnModel().getColumn(6).setPreferredWidth(110);
        tabel.getColumnModel().getColumn(7).setPreferredWidth(200);

        add(new JScrollPane(tabel), BorderLayout.CENTER);

        // Event tombol
        btnCari.addActionListener(e -> cariPasien());

        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            refresh();
        });

        btnTambah.addActionListener(e -> tambahPasien());

        btnUbah.addActionListener(e -> ubahPasien());

        btnHapus.addActionListener(e -> hapusPasien());

        // Menampilkan data saat halaman dibuka
        refresh();
    }

    // Menampilkan seluruh data pasien
    public void refresh() {

        tampilkanData(controller.getAll());
    }

    // Mencari pasien berdasarkan nama atau NIK
    private void cariPasien() {

        String keyword = txtCari.getText().trim();

        List<Pasien> hasil;

        if (keyword.isEmpty()) {
            hasil = controller.getAll();
        } else {
            hasil = controller.cari(keyword);
        }

        tampilkanData(hasil);
    }

    // Memasukkan data pasien ke tabel
    private void tampilkanData(List<Pasien> daftarPasien) {

        model.setRowCount(0);

        for (Pasien p : daftarPasien) {

            String jenisKelamin =
                    "L".equals(p.getJenisKelamin())
                    ? "Laki-laki" : "Perempuan";

            String tanggalLahir =
                    p.getTanggalLahir() != null
                    ? p.getTanggalLahir().toString() : "-";

            model.addRow(new Object[]{
                p.getId(),
                p.getNik(),
                p.getNama(),
                p.getRuangan() != null ? p.getRuangan() : "-",
                p.getNoHp(),
                p.getAlamat(),
                jenisKelamin,
                tanggalLahir
            });
        }
    }

    // Menambahkan pasien
    private void tambahPasien() {

        Window induk = SwingUtilities.getWindowAncestor(this);

        FormPasien form = new FormPasien(
                induk, null, this::refresh
        );

        form.setVisible(true);
    }

    // Mengubah pasien yang dipilih
    private void ubahPasien() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                    this, "Pilih pasien yang ingin diubah."
            );
            return;
        }

        int id = Integer.parseInt(
                model.getValueAt(baris, 0).toString()
        );

        List<Pasien> daftar = controller.getAll();

        for (Pasien p : daftar) {

            if (p.getId() == id) {

                Window induk = SwingUtilities.getWindowAncestor(this);

                FormPasien form = new FormPasien(
                        induk, p, this::refresh
                );

                form.setVisible(true);

                return;
            }
        }

        JOptionPane.showMessageDialog(
                this, "Data pasien tidak ditemukan."
        );
    }

    // Menghapus pasien setelah memastikan tagihan kamar sudah dibayar
    private void hapusPasien() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                    this, "Pilih pasien yang ingin dihapus."
            );
            return;
        }

        int id = Integer.parseInt(
                model.getValueAt(baris, 0).toString()
        );

        try {
            String rincianTagihan = controller.getRincianTagihan(id);
            Object[] tombol = {"Sudah Dibayar", "Batal"};

            int pilihan = JOptionPane.showOptionDialog(
                    this,
                    rincianTagihan + "\n\nPastikan tagihan sudah dibayar sebelum pasien dipulangkan/dihapus.",
                    "Konfirmasi Pembayaran & Pemulangan",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE,
                    null,
                    tombol,
                    tombol[1]
            );

            if (pilihan == 0) {
                if (controller.hapus(id)) {
                    JOptionPane.showMessageDialog(
                            this, "Pembayaran dikonfirmasi. Pasien boleh pulang dan datanya telah masuk ke Riwayat Pasien."
                    );
                    refresh();
                } else {
                    JOptionPane.showMessageDialog(
                            this, "Data pasien gagal dihapus."
                    );
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
