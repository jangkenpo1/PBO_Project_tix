-- DATABASE SISTEM ADMINISTRASI PELAYANAN RAWAT INAP RUMAH SAKIT
-- Jalankan file ini melalui phpMyAdmin > SQL > Import / atau buka file lalu paste isinya ke tab SQL.

CREATE DATABASE IF NOT EXISTS rs_rawat_inap
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE rs_rawat_inap;

-- 1. DATA PASIEN
CREATE TABLE IF NOT EXISTS pasien (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    nik VARCHAR(20) NOT NULL UNIQUE,
    no_hp VARCHAR(20),
    alamat TEXT,
    jenis_kelamin VARCHAR(20) NOT NULL,
    tanggal_lahir DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. DATA RUANGAN
CREATE TABLE IF NOT EXISTS ruangan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nomor_ruangan VARCHAR(20) NOT NULL UNIQUE,
    jenis VARCHAR(20) NOT NULL,
    tarif_per_hari DECIMAL(12,2) NOT NULL DEFAULT 0,
    kapasitas INT NOT NULL DEFAULT 1,
    status VARCHAR(20) NOT NULL DEFAULT 'Kosong',
    keterangan TEXT,
    CHECK (kapasitas > 0),
    CHECK (status IN ('Kosong', 'Terisi', 'Perbaikan'))
) ENGINE=InnoDB;

ALTER TABLE ruangan ADD COLUMN IF NOT EXISTS kapasitas INT NOT NULL DEFAULT 1 AFTER tarif_per_hari;

-- 3. DATA DOKTER
CREATE TABLE IF NOT EXISTS dokter (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    spesialisasi VARCHAR(100),
    no_hp VARCHAR(20),
    alamat TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 4. DATA OBAT
CREATE TABLE IF NOT EXISTS obat (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama_obat VARCHAR(100) NOT NULL,
    jenis_obat VARCHAR(60),
    stok INT NOT NULL DEFAULT 0,
    satuan VARCHAR(30),
    harga DECIMAL(12,2) NOT NULL DEFAULT 0,
    tanggal_kedaluwarsa DATE,
    CHECK (stok >= 0)
) ENGINE=InnoDB;

-- 5. RIWAYAT RAWAT INAP
CREATE TABLE IF NOT EXISTS riwayat_rawat_inap (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_pasien INT NOT NULL,
    id_ruangan INT NOT NULL,
    id_dokter INT NULL,
    tanggal_masuk DATE NOT NULL,
    tanggal_keluar DATE NULL,
    diagnosis TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'Dirawat',
    jenis_ruangan_snapshot VARCHAR(20) NOT NULL,
    tarif_per_hari DECIMAL(12,2) NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_riwayat_pasien
      FOREIGN KEY (id_pasien) REFERENCES pasien(id)
      ON UPDATE CASCADE ON DELETE RESTRICT,

    CONSTRAINT fk_riwayat_ruangan
      FOREIGN KEY (id_ruangan) REFERENCES ruangan(id)
      ON UPDATE CASCADE ON DELETE RESTRICT,

    CONSTRAINT fk_riwayat_dokter
      FOREIGN KEY (id_dokter) REFERENCES dokter(id)
      ON UPDATE CASCADE ON DELETE SET NULL,

    CHECK (status IN ('Dirawat', 'Pulang')),
    CHECK (tanggal_keluar IS NULL OR tanggal_keluar >= tanggal_masuk)
) ENGINE=InnoDB;

CREATE INDEX idx_riwayat_pasien ON riwayat_rawat_inap(id_pasien);
CREATE INDEX idx_riwayat_ruangan ON riwayat_rawat_inap(id_ruangan);
CREATE INDEX idx_riwayat_status ON riwayat_rawat_inap(status);

-- Contoh data awal ruangan (opsional).
INSERT IGNORE INTO ruangan (nomor_ruangan, jenis, tarif_per_hari, kapasitas, status) VALUES
('IGD-01', 'IGD', 250000, 12, 'Kosong'),
('VIP-01', 'VIP', 1500000, 1, 'Kosong'),
('K1-01', 'Kelas 1', 750000, 2, 'Kosong'),
('K2-01', 'Kelas 2', 400000, 4, 'Kosong'),
('K3-01', 'Kelas 3', 150000, 6, 'Kosong');

-- Selesai. Database: rs_rawat_inap
