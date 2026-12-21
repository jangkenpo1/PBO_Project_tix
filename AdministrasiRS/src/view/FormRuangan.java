package view;

import controller.RuanganController;
import model.Ruangan;
import model.RuanganFactory;
import util.Tampilan;

import javax.swing.*;
import java.awt.*;

public class FormRuangan extends JDialog {
    private final RuanganController controller;
    private final Ruangan ruanganEdit;
    private boolean berhasil = false;

    private JTextField txtNomor;
    private JComboBox<String> cmbJenis;
    private JTextField txtTarif;
    private JComboBox<String> cmbStatus;
    private JLabel lblFasilitas;
    private JTextArea txtKeterangan;

    public FormRuangan(Frame parent, RuanganController controller) {
        this(parent, controller, null);
    }

    public FormRuangan(Frame parent, RuanganController controller, Ruangan ruanganEdit) {
        super(parent, ruanganEdit == null ? "Tambah Data Ruangan" : "Ubah Data Ruangan", true);
        this.controller = controller;
        this.ruanganEdit = ruanganEdit;
        initComponents();
        isiDataJikaEdit();
        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 1. Nomor Ruangan
        gbc.gridx = 0; gbc.gridy = 0;
        panelForm.add(new JLabel("Nomor Ruangan *:"), gbc);
        gbc.gridx = 1;
        txtNomor = new JTextField(22);
        panelForm.add(txtNomor, gbc);

        // 2. Jenis Ruangan
        gbc.gridx = 0; gbc.gridy = 1;
        panelForm.add(new JLabel("Jenis Kelas *:"), gbc);
        gbc.gridx = 1;
        cmbJenis = new JComboBox<>(new String[]{"IGD", "VIP", "Kelas 1", "Kelas 2", "Kelas 3"});
        panelForm.add(cmbJenis, gbc);

        // 3. Info Fasilitas (Polymorphism dari RuanganFactory)
        gbc.gridx = 0; gbc.gridy = 2;
        panelForm.add(new JLabel("Fasilitas Standar:"), gbc);
        gbc.gridx = 1;
        lblFasilitas = new JLabel();
        lblFasilitas.setFont(lblFasilitas.getFont().deriveFont(Font.ITALIC, 11f));
        lblFasilitas.setForeground(new Color(60, 90, 130));
        panelForm.add(lblFasilitas, gbc);

        // 4. Tarif per Hari
        gbc.gridx = 0; gbc.gridy = 3;
        panelForm.add(new JLabel("Tarif per Hari (Rp) *:"), gbc);
        gbc.gridx = 1;
        txtTarif = new JTextField(22);
        panelForm.add(txtTarif, gbc);

        // 5. Status Ruangan
        gbc.gridx = 0; gbc.gridy = 4;
        panelForm.add(new JLabel("Status Kamar *:"), gbc);
        gbc.gridx = 1;
        cmbStatus = new JComboBox<>(new String[]{"Kosong", "Perbaikan"});
        panelForm.add(cmbStatus, gbc);

        // 6. Keterangan
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panelForm.add(new JLabel("Keterangan:"), gbc);
        gbc.gridx = 1;
        txtKeterangan = new JTextArea(3, 22);
        txtKeterangan.setLineWrap(true);
        txtKeterangan.setWrapStyleWord(true);
        panelForm.add(new JScrollPane(txtKeterangan), gbc);

        cmbJenis.addActionListener(e -> perbaruiInfoJenis(ruanganEdit == null));
        perbaruiInfoJenis(ruanganEdit == null);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnBatal = new JButton("Batal");
        JButton btnSimpan = new JButton("Simpan");
        btnSimpan.setBackground(new Color(25, 118, 210));
        btnSimpan.setForeground(Color.WHITE);

        btnBatal.addActionListener(e -> dispose());
        btnSimpan.addActionListener(e -> simpanData());

        panelTombol.add(btnBatal);
        panelTombol.add(btnSimpan);

        add(panelForm, BorderLayout.CENTER);
        add(panelTombol, BorderLayout.SOUTH);
    }

    private void perbaruiInfoJenis(boolean isiTarifDefault) {
        String jenis = (String) cmbJenis.getSelectedItem();
        Ruangan contoh = RuanganFactory.buatRuanganBaru("-", jenis, 0, "Kosong", "");
        lblFasilitas.setText("<html><body style='width:230px'>" + contoh.getFasilitas() + "</body></html>");

        if (isiTarifDefault && jenis != null) {
            switch (jenis) {
                case "IGD": txtTarif.setText("250000"); break;
                case "VIP": txtTarif.setText("750000"); break;
                case "Kelas 1": txtTarif.setText("500000"); break;
                case "Kelas 2": txtTarif.setText("300000"); break;
                default: txtTarif.setText("150000"); break;
            }
        }
    }

    private void isiDataJikaEdit() {
        if (ruanganEdit == null) return;

        txtNomor.setText(ruanganEdit.getNomorRuangan());
        cmbJenis.setSelectedItem(ruanganEdit.getJenis());
        txtTarif.setText(String.valueOf((long) ruanganEdit.getTarifPerHari()));
        txtKeterangan.setText(ruanganEdit.getKeterangan() != null ? ruanganEdit.getKeterangan() : "");

        if ("Terisi".equalsIgnoreCase(ruanganEdit.getStatus())) {
            cmbStatus.addItem("Terisi");
            cmbStatus.setSelectedItem("Terisi");
            cmbStatus.setEnabled(false);
        } else {
            cmbStatus.setSelectedItem(ruanganEdit.getStatus());
        }
    }

    private void simpanData() {
        String nomor = txtNomor.getText().trim().toUpperCase();
        String jenis = (String) cmbJenis.getSelectedItem();
        String tarifStr = txtTarif.getText().trim();
        String status = (String) cmbStatus.getSelectedItem();
        String keterangan = txtKeterangan.getText().trim();

        if (nomor.isEmpty()) {
            Tampilan.peringatan(this, "Nomor ruangan wajib diisi (contoh: VIP-02, K1-02).");
            txtNomor.requestFocus();
            return;
        }

        double tarif;
        try {
            tarif = Double.parseDouble(tarifStr);
            if (tarif <= 0) {
                Tampilan.peringatan(this, "Tarif per hari harus lebih dari 0.");
                return;
            }
        } catch (NumberFormatException e) {
            Tampilan.peringatan(this, "Tarif per hari harus berupa angka yang valid.");
            txtTarif.requestFocus();
            return;
        }

        try {
            if (ruanganEdit == null) {
                Ruangan baru = RuanganFactory.buatRuanganBaru(nomor, jenis, tarif, status, keterangan);
                if (controller.tambah(baru)) {
                    berhasil = true;
                    Tampilan.info(this, "Data ruangan berhasil ditambahkan.");
                    dispose();
                }
            } else {
                Ruangan update = RuanganFactory.buatRuangan(
                    ruanganEdit.getId(), nomor, jenis, tarif, status, keterangan
                );
                if (controller.ubah(update)) {
                    berhasil = true;
                    Tampilan.info(this, "Data ruangan berhasil diperbarui.");
                    dispose();
                }
            }
        } catch (Exception e) {
            Tampilan.error(this, e);
        }
    }

    public boolean isBerhasil() {
        return berhasil;
    }
}