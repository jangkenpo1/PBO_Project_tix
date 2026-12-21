package view;

import controller.RuanganController;
import model.Ruangan;
import util.Tampilan;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.List;

public class DataRuangan extends JPanel {
    private final RuanganController controller;
    private JTable tabelRuangan;
    private DefaultTableModel tableModel;
    private JTextField txtCari;
    private JComboBox<String> cmbFilterStatus;
    private JLabel lblRingkasan;

    public DataRuangan() {
        this.controller = new RuanganController();
        initComponents();
        muatData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // === BAGIAN ATAS: JUDUL, FILTER STATUS & PENCARIAN ===
        JPanel panelAtas = new JPanel(new BorderLayout(10, 10));

        JLabel lblJudul = new JLabel("Data & Status Ruangan Rawat Inap");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 18));
        panelAtas.add(lblJudul, BorderLayout.NORTH);

        JPanel panelFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelFilter.add(new JLabel("Filter Status:"));
        cmbFilterStatus = new JComboBox<>(new String[]{"Semua Status", "Kosong", "Terisi", "Perbaikan"});
        panelFilter.add(cmbFilterStatus);

        panelFilter.add(Box.createHorizontalStrut(10));
        panelFilter.add(new JLabel("Cari:"));
        txtCari = new JTextField(18);
        panelFilter.add(txtCari);

        JButton btnCari = new JButton("Cari");
        JButton btnRefresh = new JButton("Refresh");
        panelFilter.add(btnCari);
        panelFilter.add(btnRefresh);

        panelAtas.add(panelFilter, BorderLayout.CENTER);
        add(panelAtas, BorderLayout.NORTH);

        // === BAGIAN TENGAH: TABEL RUANGAN ===
        String[] kolom = {"ID", "Nomor Ruangan", "Jenis", "Tarif / Hari", "Kapasitas", "Status", "Fasilitas", "Keterangan"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelRuangan = new JTable(tableModel);
        tabelRuangan.setRowHeight(28);
        tabelRuangan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelRuangan.getTableHeader().setReorderingAllowed(false);//biar kolom tabelnya tidak bisa di geser geser
        tabelRuangan.getColumnModel().getColumn(0).setMaxWidth(50);
        tabelRuangan.getColumnModel().getColumn(1).setPreferredWidth(105);
        tabelRuangan.getColumnModel().getColumn(2).setPreferredWidth(80);
        tabelRuangan.getColumnModel().getColumn(3).setPreferredWidth(110);
        tabelRuangan.getColumnModel().getColumn(4).setPreferredWidth(105);
        tabelRuangan.getColumnModel().getColumn(5).setPreferredWidth(90);
        tabelRuangan.getColumnModel().getColumn(6).setPreferredWidth(230);

        tabelRuangan.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(getFont().deriveFont(Font.BOLD));
                String status = value != null ? value.toString() : "";

                if (!isSelected) {
                    if ("Kosong".equalsIgnoreCase(status)) {
                        c.setForeground(new Color(27, 138, 61));
                    } else if ("Terisi".equalsIgnoreCase(status)) {
                        c.setForeground(new Color(198, 40, 40));
                    } else {
                        c.setForeground(new Color(217, 119, 6));
                    }
                }
                return c;
            }
        });

        tabelRuangan.getColumnModel().getColumn(6).setCellRenderer(new TableCellRenderer() {
            private final JTextArea area = new JTextArea();

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                area.setLineWrap(true);
                area.setWrapStyleWord(true);
                area.setOpaque(true);
                area.setFont(table.getFont());
                area.setText(value != null ? value.toString() : "");
                area.setBorder(BorderFactory.createEmptyBorder(5, 6, 5, 6));

                Color belang = UIManager.getColor("Table.alternateRowColor");
                Color bg = isSelected ? table.getSelectionBackground()
                        : (row % 2 != 0 && belang != null ? belang : table.getBackground());
                Color fg = isSelected ? table.getSelectionForeground() : table.getForeground();
                area.setBackground(new Color(bg.getRGB()));
                area.setForeground(new Color(fg.getRGB()));

                int lebar = table.getColumnModel().getColumn(column).getWidth();
                area.setSize(lebar, Short.MAX_VALUE);
                int tinggi = Math.max(28, area.getPreferredSize().height);
                if (table.getRowHeight(row) != tinggi) {
                    table.setRowHeight(row, tinggi);
                }
                return area;
            }
        });

        add(new JScrollPane(tabelRuangan), BorderLayout.CENTER);

        // === BAGIAN BAWAH: INFO RINGKASAN & TOMBOL AKSI ===
        JPanel panelBawah = new JPanel(new BorderLayout());

        lblRingkasan = new JLabel("Total: 0 | Kosong: 0 | Terisi: 0");
        lblRingkasan.setFont(new Font("SansSerif", Font.BOLD, 12));
        panelBawah.add(lblRingkasan, BorderLayout.WEST);

        JPanel panelAksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnTambah = new JButton("+ Tambah Ruangan");
        btnTambah.setBackground(new Color(25, 118, 210));
        btnTambah.setForeground(Color.WHITE);

        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        btnHapus.setBackground(new Color(211, 47, 47));
        btnHapus.setForeground(Color.WHITE);

        panelAksi.add(btnTambah);
        panelAksi.add(btnUbah);
        panelAksi.add(btnHapus);
        panelBawah.add(panelAksi, BorderLayout.EAST);

        add(panelBawah, BorderLayout.SOUTH);

        // === EVENT LISTENERS ===
        cmbFilterStatus.addActionListener(e -> filterStatus());
        btnCari.addActionListener(e -> cariData());
        txtCari.addActionListener(e -> cariData());
        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            cmbFilterStatus.setSelectedIndex(0);
            muatData();
        });

        btnTambah.addActionListener(e -> bukaFormTambah());
        btnUbah.addActionListener(e -> bukaFormUbah());
        btnHapus.addActionListener(e -> hapusRuangan());
    }

    public void muatData() {
        try {
            tampilkanKeTabel(controller.getAll());
        } catch (Exception e) {
            Tampilan.error(this, e);
        }
    }

    private void filterStatus() {
        try {
            String status = (String) cmbFilterStatus.getSelectedItem();
            tampilkanKeTabel(controller.getByStatus(status));
        } catch (Exception e) {
            Tampilan.error(this, e);
        }
    }

    private void cariData() {
        String keyword = txtCari.getText().trim();
        if (keyword.isEmpty()) {
            muatData();
            return;
        }
        try {
            tampilkanKeTabel(controller.cari(keyword));
        } catch (Exception e) {
            Tampilan.error(this, e);
        }
    }

    private void tampilkanKeTabel(List<Ruangan> daftar) {
        tableModel.setRowCount(0);
        int kosong = 0;
        int terisi = 0;

        for (Ruangan r : daftar) {
            if ("Kosong".equalsIgnoreCase(r.getStatus())) kosong++;
            if ("Terisi".equalsIgnoreCase(r.getStatus())) terisi++;

            tableModel.addRow(new Object[]{
                r.getId(),
                r.getNomorRuangan(),
                r.getJenis(),
                Tampilan.rupiah(r.getTarifPerHari()),
                r.getJumlahTerisi() + " / " + r.getKapasitas() + " Ranjang",
                r.getStatus(),
                r.getFasilitas(),
                r.getKeterangan() != null ? r.getKeterangan() : "-"
            });
        }

        lblRingkasan.setText(String.format("Ditampilkan: %d ruangan  |  Kosong: %d  |  Terisi: %d",
                daftar.size(), kosong, terisi));
    }

    private void bukaFormTambah() {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        FormRuangan form = new FormRuangan(parent, controller);
        form.setVisible(true);
        if (form.isBerhasil()) {
            muatData();
        }
    }

    private void bukaFormUbah() {
        int baris = tabelRuangan.getSelectedRow();
        if (baris == -1) {
            Tampilan.peringatan(this, "Pilih baris ruangan yang ingin diubah terlebih dahulu.");
            return;
        }

        int id = (int) tableModel.getValueAt(baris, 0);
        try {
            Ruangan ruangan = controller.getById(id);
            if (ruangan != null) {
                Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
                FormRuangan form = new FormRuangan(parent, controller, ruangan);
                form.setVisible(true);
                if (form.isBerhasil()) {
                    muatData();
                }
            }
        } catch (Exception e) {
            Tampilan.error(this, e);
        }
    }

    private void hapusRuangan() {
        int baris = tabelRuangan.getSelectedRow();
        if (baris == -1) {
            Tampilan.peringatan(this, "Pilih baris ruangan yang ingin dihapus terlebih dahulu.");
            return;
        }

        int id = (int) tableModel.getValueAt(baris, 0);
        String nomor = tableModel.getValueAt(baris, 1).toString();
        String status = tableModel.getValueAt(baris, 5).toString();

        if ("Terisi".equalsIgnoreCase(status)) {
            Tampilan.peringatan(this, "Ruangan " + nomor + " sedang berstatus TERISI pasien dan tidak boleh dihapus!");
            return;
        }

        if (Tampilan.konfirmasi(this, "Yakin ingin menghapus ruangan " + nomor + "?")) {
            try {
                if (controller.hapus(id)) {
                    Tampilan.info(this, "Ruangan " + nomor + " berhasil dihapus.");
                    muatData();
                }
            } catch (Exception e) {
                Tampilan.error(this, e);
            }
        }
    }
}