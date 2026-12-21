package view;

import controller.DokterController;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import model.Dokter;
import thread.SimpanBackgroundTask;
import util.Tampilan;

public class FormDokter extends JDialog {

    private final DokterController controller = new DokterController();
    private final Dokter dokter;
    private final Runnable setelahSimpan;

    private final JTextField txtNama = new JTextField();
    private final JTextField txtSpesialisasi = new JTextField();
    private final JTextField txtNoHp = new JTextField();
    private final JTextField txtAlamat = new JTextField();
    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnBatal = new JButton("Batal");

    public FormDokter(Window induk, Dokter dokter, Runnable setelahSimpan) {
        super(induk, dokter == null ? "Tambah Dokter" : "Ubah Dokter",
                ModalityType.APPLICATION_MODAL);
        this.dokter = dokter;
        this.setelahSimpan = setelahSimpan;

        setSize(440, 290);
        setLocationRelativeTo(induk);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        buatForm();
        if (dokter != null) {
            isiForm();
        }
    }

    private void buatForm() {
        JPanel panelForm = new JPanel(new GridLayout(4, 2, 10, 12));
        panelForm.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        panelForm.add(new JLabel("Nama Dokter *"));
        panelForm.add(txtNama);
        panelForm.add(new JLabel("Spesialisasi"));
        panelForm.add(txtSpesialisasi);
        panelForm.add(new JLabel("No. HP"));
        panelForm.add(txtNoHp);
        panelForm.add(new JLabel("Alamat"));
        panelForm.add(txtAlamat);

        add(panelForm, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel();
        btnSimpan.addActionListener(e -> simpanData());
        btnBatal.addActionListener(e -> dispose());

        panelTombol.add(btnSimpan);
        panelTombol.add(btnBatal);
        add(panelTombol, BorderLayout.SOUTH);
    }

    private void isiForm() {
        txtNama.setText(dokter.getNama());
        txtSpesialisasi.setText(dokter.getSpesialisasi());
        txtNoHp.setText(dokter.getNoHp());
        txtAlamat.setText(dokter.getAlamat());
    }

    private void simpanData() {
        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) {
            Tampilan.peringatan(this, "Nama dokter wajib diisi.");
            return;
        }

        String hp = txtNoHp.getText().trim();
        if (!hp.isEmpty() && !hp.matches("\\+?\\d{8,15}")) {
            Tampilan.peringatan(this, "Nomor HP harus terdiri dari 8-15 digit.");
            return;
        }

        Dokter target = (dokter == null) ? new Dokter() : dokter;
        target.setNama(nama);
        target.setSpesialisasi(txtSpesialisasi.getText().trim());
        target.setNoHp(hp);
        target.setAlamat(txtAlamat.getText().trim());

        btnSimpan.setEnabled(false);
        btnSimpan.setText("Menyimpan...");

        SimpanBackgroundTask.jalankan(
            () -> dokter == null ? controller.tambah(target) : controller.ubah(target),
            berhasil -> {
                btnSimpan.setEnabled(true);
                btnSimpan.setText("Simpan");
                if (Boolean.TRUE.equals(berhasil)) {
                    Tampilan.info(this, "Data dokter berhasil disimpan.");
                    if (setelahSimpan != null) {
                        setelahSimpan.run();
                    }
                    dispose();
                } else {
                    Tampilan.peringatan(this, "Data dokter gagal disimpan.");
                }
            },
            err -> {
                btnSimpan.setEnabled(true);
                btnSimpan.setText("Simpan");
                Tampilan.error(this, "Terjadi kesalahan:\n" + err.getMessage());
            }
        );
    }
}