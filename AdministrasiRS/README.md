# 🏥 Sistem Administrasi Pelayanan Rawat Inap Rumah Sakit

Aplikasi desktop untuk membantu staf administrasi rumah sakit dalam mengelola data pasien, pendaftaran rawat inap, ketersediaan ruangan, riwayat pasien, data dokter, dan stok obat.

Proyek ini dikembangkan sebagai tugas besar mata kuliah **Pemrograman Berorientasi Objek (PBO)** menggunakan Java Swing dan database MySQL.

## 📌 Deskripsi Proyek

Sistem Administrasi Pelayanan Rawat Inap Rumah Sakit merupakan aplikasi berbasis desktop yang dirancang untuk mempermudah proses administrasi rumah sakit, khususnya dalam pengelolaan pasien rawat inap.

Aplikasi menyediakan halaman Dashboard sebagai halaman utama yang menampilkan ringkasan informasi pasien dan ruangan. Staf administrasi dapat mengelola data pasien, melakukan pendaftaran rawat inap, memilih ruangan yang tersedia, memproses pemulangan pasien, serta melihat riwayat rawat inap.

Selain itu, aplikasi juga menyediakan fitur pengelolaan informasi dokter dan data stok obat.

Aplikasi ini ditujukan untuk staf administrasi rumah sakit dan tidak menggunakan fitur login.

## 🎯 Tujuan Proyek

- Mempermudah pengelolaan data pasien rumah sakit.
- Membantu proses pencatatan pasien rawat inap.
- Mempermudah pemantauan ketersediaan ruangan.
- Menyimpan riwayat rawat inap dan pemulangan pasien.
- Membantu pengelolaan data dokter dan obat-obatan.
- Menerapkan konsep Pemrograman Berorientasi Objek dalam aplikasi desktop.

## ✨ Fitur Aplikasi

Fitur berikut merupakan rancangan fungsional aplikasi yang dikembangkan secara bertahap oleh anggota kelompok.

### 1. Dashboard

- Menampilkan total pasien.
- Menampilkan jumlah pasien yang sedang dirawat.
- Menampilkan jumlah ruangan kosong.
- Menampilkan jumlah ruangan terisi.
- Menampilkan ringkasan informasi rumah sakit.

### 2. Data Pasien

- Menambahkan data pasien.
- Menampilkan daftar pasien.
- Mengedit data pasien.
- Menghapus data pasien.
- Mencari pasien berdasarkan nama atau NIK.

### 3. Rawat Inap

- Mendaftarkan pasien untuk menjalani rawat inap.
- Mencatat tanggal masuk pasien.
- Mencatat keluhan pasien.
- Memilih ruangan yang masih kosong.
- Menampilkan daftar pasien yang sedang dirawat.

### 4. Manajemen Ruangan

- Menambahkan data ruangan.
- Menampilkan daftar ruangan.
- Mengedit data ruangan.
- Menghapus data ruangan yang belum digunakan.
- Melihat status ruangan (Kosong/Terisi).
- Mencari ruangan yang tersedia.
- Memperbarui status ruangan saat pasien masuk dan pulang.

### 5. Riwayat Pasien

- Menampilkan riwayat rawat inap pasien.
- Menampilkan tanggal masuk dan tanggal keluar.
- Menampilkan status rawat inap.
- Menampilkan ruangan yang pernah ditempati.
- Mencari riwayat pasien.

### 6. Pemulangan Pasien

- Memproses pemulangan pasien.
- Mengubah status pasien menjadi Pulang.
- Mencatat tanggal keluar pasien.
- Mengubah status ruangan menjadi Kosong.

### 7. Data Dokter

- Menambahkan data dokter.
- Menampilkan daftar dokter.
- Mengedit data dokter.
- Menghapus data dokter.

### 8. Data Obat

- Menambahkan data obat.
- Menampilkan daftar obat.
- Mengedit data obat.
- Menghapus data obat.
- Melihat jumlah stok obat.
- Memperbarui stok obat.

## 🛠️ Teknologi yang Digunakan

| Teknologi | Kegunaan |
|---|---|
| Java | Bahasa pemrograman utama |
| Java Swing | Membuat antarmuka GUI |
| MySQL | Menyimpan data aplikasi |
| JDBC | Menghubungkan Java dengan database |
| NetBeans IDE / VS Code | Lingkungan pengembangan |
| Thread / SwingWorker | Menjalankan proses background |
| Git & GitHub | Pengelolaan kode proyek |

## 📂 Struktur Folder Proyek

Struktur berikut menggambarkan susunan package dan file proyek setelah seluruh bagian anggota kelompok digabungkan.

```text
AdministrasiRS/
│
├── src/
│   ├── app/
│   │   └── Main.java
│   │
│   ├── controller/
│   │   ├── DashboardController.java
│   │   ├── PasienController.java
│   │   ├── RawatInapController.java
│   │   ├── RuanganController.java
│   │   ├── DokterController.java
│   │   └── ObatController.java
│   │
│   ├── interfaces/
│   │   ├── CrudOperation.java
│   │   └── Searchable.java
│   │
│   ├── model/
│   │   ├── Orang.java
│   │   ├── Pasien.java
│   │   ├── Dokter.java
│   │   ├── Obat.java
│   │   ├── Ruangan.java
│   │   ├── RuanganFactory.java
│   │   ├── RuanganVIP.java
│   │   ├── RuanganKelas1.java
│   │   ├── RuanganKelas2.java
│   │   ├── RuanganKelas3.java
│   │   ├── RiwayatRawatInap.java
│   │   ├── HasilPemulangan.java
│   │   └── Ringkasan.java
│   │
│   ├── thread/
│   │   ├── JamThread.java
│   │   └── ProsesBackground.java
│   │
│   ├── util/
│   │   ├── Database.java
│   │   └── Tampilan.java
│   │
│   └── view/
│       ├── Dashboard.java
│       ├── DataPasien.java
│       ├── FormPasien.java
│       ├── DataRawatInap.java
│       ├── FormRawatInap.java
│       ├── RiwayatPasien.java
│       ├── PemulanganPasien.java
│       ├── DataRuangan.java
│       ├── FormRuangan.java
│       ├── DataDokter.java
│       ├── FormDokter.java
│       ├── DataObat.java
│       ├── FormObat.java
│       └── FormDialog.java
│
├── database.sql
└── README.md
```

*Catatan: Struktur di atas merupakan struktur target berdasarkan susunan proyek. Beberapa file mungkin masih dalam proses pengerjaan dan belum tersedia di repository.*

## 🗄️ Struktur Database

Nama database: `rs_rawat_inap`

Database menggunakan lima tabel utama:

| No. | Nama Tabel | Keterangan |
|---|---|---|
| 1 | pasien | Menyimpan identitas pasien |
| 2 | ruangan | Menyimpan informasi dan status ruangan |
| 3 | riwayat_rawat_inap | Menyimpan data dan riwayat rawat inap pasien |
| 4 | dokter | Menyimpan informasi dokter |
| 5 | obat | Menyimpan informasi dan stok obat |

### Relasi Database

- Tabel `pasien` berelasi dengan `riwayat_rawat_inap` melalui `id_pasien`.
- Tabel `ruangan` berelasi dengan `riwayat_rawat_inap` melalui `id_ruangan`.
- Tabel `dokter` dan `obat` dikelola secara terpisah.

## 🧩 Konsep Pemrograman Berorientasi Objek

Dalam proyek ini diterapkan beberapa konsep utama PBO:

- **Encapsulation:** Membatasi akses atribut menggunakan modifier `private` serta getter dan setter.
- **Inheritance:** Menerapkan pewarisan antarclass, seperti class `Orang` yang menjadi induk dari `Pasien` dan `Dokter`.
- **Polymorphism:** Menerapkan perilaku berbeda melalui method yang sama menggunakan overriding.
- **Abstraction:** Menggunakan abstract class atau interface untuk menyederhanakan implementasi.
- **GUI:** Menggunakan Java Swing untuk membangun antarmuka aplikasi.
- **Multi-threading:** Menggunakan Thread atau SwingWorker untuk menjalankan proses background agar antarmuka tetap responsif.

*Implementasi setiap konsep dapat dilihat pada source code aplikasi.*

## 👥 Anggota Kelompok

| No. | Nama | NIM | Tanggung Jawab |
|---|---|---|---|
| 1 | Winona Andien Jihan Habbibah | F1D02410027 | Data Pasien dan Dashboard |
| 2 | [Nama Anggota 2] | [Isi NIM] | Rawat Inap, Riwayat, dan Ruangan |
| 3 | [Nama Anggota 3] | [Isi NIM] | Data Dokter, Obat, dan Thread |

## 🎓 Informasi Proyek

- **Mata Kuliah:** Pemrograman Berorientasi Objek
- **Program Studi:** Teknik Informatika
- **Fakultas:** Teknik
- **Universitas:** Universitas Mataram
- **Tahun:** 2026

---

**Dikembangkan sebagai proyek tugas besar mata kuliah Pemrograman Berorientasi Objek.**