
package view;

import controller.DashboardController;
import model.Ringkasan;
import thread.JamThread;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class Dashboard extends JFrame {

    private final DashboardController controller =
            new DashboardController();

    private final JLabel lblTotalPasien = new JLabel("0");
    private final JLabel lblPasienDirawat = new JLabel("0");
    private final JLabel lblRuanganKosong = new JLabel("0");
    private final JLabel lblRuanganTerisi = new JLabel("0");
    private final JLabel lblDokter = new JLabel("0");
    private final JLabel lblObat = new JLabel("0");
    private final JLabel lblTanggalWaktu = new JLabel();

    private JPanel panelUtama;

    public Dashboard() {

        setTitle("Sistem Administrasi Rumah Sakit");
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(31, 78, 121));
        header.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel judul = new JLabel(
                "SISTEM ADMINISTRASI PELAYANAN RAWAT INAP"
        );

        judul.setForeground(Color.WHITE);
        judul.setFont(new Font("Arial", Font.BOLD, 20));

        header.add(judul, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);

        // Menu navigasi
        JPanel menu = new JPanel(new GridLayout(0, 1, 5, 10));
        menu.setBorder(
                BorderFactory.createEmptyBorder(15, 10, 15, 10)
        );

        JButton btnBeranda = new JButton("Beranda");
        JButton btnPasien = new JButton("Data Pasien");
        JButton btnRuangan = new JButton("Data Ruangan");
        JButton btnDokter = new JButton("Data Dokter");
        // JButton btnObat = new JButton("Data Obat");
        JButton btnRiwayat = new JButton("Riwayat Pasien");
        JButton btnKeluar = new JButton("Keluar");

        menu.add(btnBeranda);
        menu.add(btnPasien);
        menu.add(btnRuangan);
        menu.add(btnDokter);
        // menu.add(btnObat);
        menu.add(btnRiwayat);
        menu.add(btnKeluar);

        JPanel panelKiri = new JPanel(new BorderLayout());
        panelKiri.setPreferredSize(new Dimension(180, 0));
        panelKiri.add(menu, BorderLayout.NORTH);

        add(panelKiri, BorderLayout.WEST);

        // Panel utama
        panelUtama = new JPanel(new BorderLayout());

        add(panelUtama, BorderLayout.CENTER);

        // Event tombol
        btnBeranda.addActionListener(e -> tampilkanBeranda());

        btnPasien.addActionListener(e -> tampilkanPasien());

        btnRuangan.addActionListener(e -> tampilkanPanel(new DataRuangan()));

        btnDokter.addActionListener(e -> tampilkanPanel(new DataDokter()));

        btnRiwayat.addActionListener(e -> tampilkanPanel(new RiwayatPasienView()));

        btnKeluar.addActionListener(e -> {
            int pilihan = javax.swing.JOptionPane.showConfirmDialog(
                    this,
                    "Apakah kamu yakin ingin keluar?",
                    "Konfirmasi",
                    javax.swing.JOptionPane.YES_NO_OPTION
            );

            if (pilihan == javax.swing.JOptionPane.YES_OPTION) {
                dispose();
            }
        });

        lblTanggalWaktu.setFont(new Font("Arial", Font.BOLD, 14));
        lblTanggalWaktu.setForeground(new Color(31, 78, 121));
        JamThread.mulai(lblTanggalWaktu);

        tampilkanBeranda();
    }

    // Menampilkan halaman beranda
    private void tampilkanBeranda() {

        panelUtama.removeAll();

        JPanel halaman = new JPanel(new BorderLayout(15, 15));

        halaman.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel judul = new JLabel("Dashboard Rumah Sakit");
        judul.setFont(new Font("Arial", Font.BOLD, 22));

        JPanel panelJudul = new JPanel(new BorderLayout());
        panelJudul.add(judul, BorderLayout.WEST);
        panelJudul.add(lblTanggalWaktu, BorderLayout.EAST);

        halaman.add(panelJudul, BorderLayout.NORTH);

        // Kartu ringkasan
        JPanel panelKartu = new JPanel(new GridLayout(2, 3, 15, 15));

        panelKartu.add(
                buatKartu("Total Pasien", lblTotalPasien,
                        new Color(46, 134, 193))
        );

        panelKartu.add(
                buatKartu("Pasien Dirawat", lblPasienDirawat,
                        new Color(192, 57, 43))
        );

        panelKartu.add(
                buatKartu("Ruangan Kosong", lblRuanganKosong,
                        new Color(39, 174, 96))
        );

        panelKartu.add(
                buatKartu("Ruangan Terisi", lblRuanganTerisi,
                        new Color(230, 126, 34))
        );

        panelKartu.add(
                buatKartu("Jumlah Dokter", lblDokter,
                        new Color(142, 68, 173))
        );

        panelKartu.add(
                buatKartu("Jenis Obat", lblObat,
                        new Color(22, 160, 133))
        );

        halaman.add(panelKartu, BorderLayout.CENTER);

        // Tombol refresh
        JButton btnRefresh = new JButton("Refresh Data");

        btnRefresh.addActionListener(e -> muatRingkasan());

        JPanel panelBawah = new JPanel();
        panelBawah.add(btnRefresh);

        halaman.add(panelBawah, BorderLayout.SOUTH);

        panelUtama.add(halaman, BorderLayout.CENTER);

        muatRingkasan();

        panelUtama.revalidate();
        panelUtama.repaint();
    }

    // Membuat kartu informasi
    private JPanel buatKartu(
            String nama,
            JLabel angka,
            Color warna
    ) {

        JPanel kartu = new JPanel(new BorderLayout(10, 10));

        kartu.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(warna, 2),
                        BorderFactory.createEmptyBorder(20, 10, 20, 10)
                )
        );

        angka.setHorizontalAlignment(SwingConstants.CENTER);
        angka.setFont(new Font("Arial", Font.BOLD, 35));
        angka.setForeground(warna);

        JLabel label = new JLabel(nama);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 14));

        kartu.add(angka, BorderLayout.CENTER);
        kartu.add(label, BorderLayout.SOUTH);

        return kartu;
    }

    // Mengambil ringkasan dari database
    private void muatRingkasan() {

        try {

            Ringkasan data = controller.getRingkasan();

            lblTotalPasien.setText(
                    String.valueOf(data.getTotalPasien())
            );

            lblPasienDirawat.setText(
                    String.valueOf(data.getPasienDirawat())
            );

            lblRuanganKosong.setText(
                    String.valueOf(data.getRuanganKosong())
            );

            lblRuanganTerisi.setText(
                    String.valueOf(data.getRuanganTerisi())
            );

            lblDokter.setText(
                    String.valueOf(data.getTotalDokter())
            );

            lblObat.setText(
                    String.valueOf(data.getTotalObat())
            );

        } catch (Exception e) {

            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengambil data dashboard:\n" + e.getMessage(),
                    "Kesalahan",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Menampilkan halaman data pasien
    private void tampilkanPasien() {

        panelUtama.removeAll();

        DataPasien halamanPasien = new DataPasien();

        panelUtama.add(halamanPasien, BorderLayout.CENTER);

        panelUtama.revalidate();
        panelUtama.repaint();
    }
    private void tampilkanPanel(JPanel halaman) {

        panelUtama.removeAll();

        panelUtama.add(halaman, BorderLayout.CENTER);

        panelUtama.revalidate();
        panelUtama.repaint();
    }
}
