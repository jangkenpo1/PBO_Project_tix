
package view;

import controller.PasienController;
import controller.RuanganController;
import model.Pasien;
import model.Ruangan;
import util.Tampilan;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;

public class FormPasien extends JDialog {

    private final PasienController controller = new PasienController();
    private final RuanganController ruanganController = new RuanganController();

    private final Pasien pasien;
    private final Runnable setelahSimpan;

    private final JTextField txtNama = new JTextField();
    private final JTextField txtNik = new JTextField();
    private final JTextField txtTanggalLahir = new JTextField();
    private final JTextField txtNoHp = new JTextField();
    private final JTextField txtAlamat = new JTextField();

    private final JComboBox<String> cmbJenisKelamin =
            new JComboBox<>(new String[]{"Laki-laki", "Perempuan"});
    private final JSpinner spnTanggalMasuk =
            Tampilan.spinnerTanggal(LocalDate.now());
    private final JComboBox<Ruangan> cmbRuangan = new JComboBox<>();

    public FormPasien(Window induk, Pasien pasien, Runnable setelahSimpan) {

        super(induk, pasien == null ? "Tambah Pasien" : "Ubah Pasien",
                ModalityType.APPLICATION_MODAL);

        this.pasien = pasien;
        this.setelahSimpan = setelahSimpan;

        setSize(470, pasien == null ? 490 : 455);
        setLocationRelativeTo(induk);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        buatForm();

        if (pasien != null) {
            isiForm();
        }
    }

    // Membuat tampilan form
    private void buatForm() {

        JPanel panelForm = new JPanel(new GridLayout(pasien == null ? 8 : 7, 2, 10, 12));

        panelForm.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 10, 20)
        );

        panelForm.add(new JLabel("Nama Lengkap"));
        panelForm.add(txtNama);

        panelForm.add(new JLabel("NIK (16 digit)"));
        panelForm.add(txtNik);

        panelForm.add(new JLabel("Jenis Kelamin"));
        panelForm.add(cmbJenisKelamin);

        panelForm.add(new JLabel("Tanggal Lahir (yyyy-MM-dd)"));
        panelForm.add(txtTanggalLahir);

        panelForm.add(new JLabel("No. HP"));
        panelForm.add(txtNoHp);

        panelForm.add(new JLabel("Alamat"));
        panelForm.add(txtAlamat);

        if (pasien == null) {
            panelForm.add(new JLabel("Tanggal Masuk"));
            panelForm.add(spnTanggalMasuk);
        }

        muatPilihanRuangan();
        panelForm.add(new JLabel("Ruangan"));
        panelForm.add(cmbRuangan);

        add(panelForm, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel();

        JButton btnSimpan = new JButton("Simpan");
        JButton btnBatal = new JButton("Batal");

        btnSimpan.addActionListener(e -> simpanData());
        btnBatal.addActionListener(e -> dispose());

        panelTombol.add(btnSimpan);
        panelTombol.add(btnBatal);

        add(panelTombol, BorderLayout.SOUTH);
    }

    // Memuat daftar ruangan kosong (atau ruangan pasien saat ini)
    private void muatPilihanRuangan() {
        String ruanganSaatIni = pasien != null ? pasien.getRuangan() : null;
        Ruangan pilihanDefault = null;

        for (Ruangan r : ruanganController.getAll()) {
            boolean sedangDitempati = r.getNomorRuangan().equalsIgnoreCase(ruanganSaatIni);
            boolean masihTersedia = r.isKosong() && r.getJumlahTerisi() < r.getKapasitas();

            if (masihTersedia || sedangDitempati) {
                cmbRuangan.addItem(r);
                if (sedangDitempati) {
                    pilihanDefault = r;
                } else if (pilihanDefault == null && "IGD".equalsIgnoreCase(r.getJenis())) {
                    pilihanDefault = r;
                }
            }
        }

        if (pilihanDefault != null) {
            cmbRuangan.setSelectedItem(pilihanDefault);
        }
    }

    // Mengisi form ketika mengubah data pasien
    private void isiForm() {

        txtNama.setText(pasien.getNama());
        txtNik.setText(pasien.getNik());

        cmbJenisKelamin.setSelectedIndex(
                "P".equals(pasien.getJenisKelamin()) ? 1 : 0
        );

        if (pasien.getTanggalLahir() != null) {
            txtTanggalLahir.setText(
                    pasien.getTanggalLahir().toString()
            );
        }

        txtNoHp.setText(pasien.getNoHp());
        txtAlamat.setText(pasien.getAlamat());
    }

    // Memvalidasi data pasien
    private boolean validasi() {

        if (txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Nama pasien wajib diisi."
            );
            return false;
        }

        if (!txtNik.getText().trim().matches("\\d{16}")) {
            JOptionPane.showMessageDialog(
                    this, "NIK harus terdiri dari 16 digit angka."
            );
            return false;
        }

        String hp = txtNoHp.getText().trim();

        if (!hp.isEmpty() && !hp.matches("\\+?\\d{8,15}")) {
            JOptionPane.showMessageDialog(
                    this, "Nomor HP harus terdiri dari 8-15 digit."
            );
            return false;
        }

        try {
            LocalDate tanggal = LocalDate.parse(
                    txtTanggalLahir.getText().trim()
            );

            if (tanggal.isAfter(LocalDate.now())) {
                JOptionPane.showMessageDialog(
                        this, "Tanggal lahir tidak boleh di masa depan."
                );
                return false;
            }

        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Format tanggal harus yyyy-MM-dd.\nContoh: 2005-08-17"
            );
            return false;
        }

        if (pasien == null && cmbRuangan.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(
                    this, "Tidak ada ruangan/ranjang kosong yang tersedia saat ini."
            );
            return false;
        }

        return true;
    }

    // Menyimpan data pasien ke database
    private void simpanData() {

        if (!validasi()) {
            return;
        }

        try {
            Pasien p = new Pasien();

            if (pasien != null) {
                p.setId(pasien.getId());
            }

            p.setNama(txtNama.getText().trim());
            p.setNik(txtNik.getText().trim());

            p.setJenisKelamin(
                    cmbJenisKelamin.getSelectedIndex() == 0 ? "L" : "P"
            );

            p.setTanggalLahir(
                    LocalDate.parse(txtTanggalLahir.getText().trim())
            );

            p.setNoHp(txtNoHp.getText().trim());
            p.setAlamat(txtAlamat.getText().trim());

            boolean berhasil;

            Ruangan ruanganDipilih = (Ruangan) cmbRuangan.getSelectedItem();

            if (pasien == null) {
                LocalDate tanggalMasuk = Tampilan.ambilTanggal(spnTanggalMasuk);
                berhasil = controller.tambahPasienMasuk(p, ruanganDipilih, tanggalMasuk);
            } else {
                berhasil = controller.ubahPasienDanRuangan(p, ruanganDipilih);
            }

            if (berhasil) {
                JOptionPane.showMessageDialog(
                        this, "Data pasien berhasil disimpan."
                );

                if (setelahSimpan != null) {
                    setelahSimpan.run();
                }

                dispose();
            } else {
                JOptionPane.showMessageDialog(
                        this, "Data pasien gagal disimpan."
                );
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Terjadi kesalahan: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
