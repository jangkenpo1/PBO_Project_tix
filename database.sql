DROP DATABASE IF EXISTS bioskop;
CREATE DATABASE bioskop;
USE bioskop;
CREATE TABLE film(id INT AUTO_INCREMENT PRIMARY KEY, judul VARCHAR(100) NOT NULL, genre VARCHAR(50), tahun INT,
 tipe ENUM('TAYANG','SEWA') NOT NULL, harga INT NOT NULL, poster VARCHAR(100));
CREATE TABLE studio(id INT AUTO_INCREMENT PRIMARY KEY, nama VARCHAR(30) NOT NULL);
CREATE TABLE jadwal(id INT AUTO_INCREMENT PRIMARY KEY, film_id INT NOT NULL, studio_id INT NOT NULL, jam TIME NOT NULL,
 FOREIGN KEY(film_id) REFERENCES film(id), FOREIGN KEY(studio_id) REFERENCES studio(id));
CREATE TABLE transaksi(id INT AUTO_INCREMENT PRIMARY KEY, kode VARCHAR(30) UNIQUE NOT NULL, film_id INT NOT NULL,
 metode VARCHAR(20), total INT, waktu TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY(film_id) REFERENCES film(id));
CREATE TABLE tiket(id INT AUTO_INCREMENT PRIMARY KEY, transaksi_id INT NOT NULL, jadwal_id INT NOT NULL,
 tanggal DATE NOT NULL, kursi VARCHAR(5) NOT NULL, UNIQUE(jadwal_id,tanggal,kursi),
 FOREIGN KEY(transaksi_id) REFERENCES transaksi(id), FOREIGN KEY(jadwal_id) REFERENCES jadwal(id));
CREATE TABLE sewa(id INT AUTO_INCREMENT PRIMARY KEY, transaksi_id INT NOT NULL, lama_bulan INT NOT NULL,
 mulai DATE, berakhir DATE, FOREIGN KEY(transaksi_id) REFERENCES transaksi(id));
INSERT INTO film(judul,genre,tahun,tipe,harga,poster) VALUES
('Langit Rinjani','Petualangan',2026,'TAYANG',40000,'rinjani.jpg'),
('Rumah Tanpa Pintu','Horor',2026,'TAYANG',35000,'rumah.jpg'),
('Kode Terakhir','Thriller',2026,'TAYANG',45000,'kode.jpg'),
('Senja di Ampenan','Drama',2026,'TAYANG',35000,'senja.jpg'),
('Robot Sahabatku','Animasi',2026,'TAYANG',35000,'robot.jpg'),
('Surat dari Laut','Romantis',2021,'SEWA',20000,'surat.jpg'),
('Pendekar Sunyi','Aksi',2020,'SEWA',20000,'pendekar.jpg'),
('Kelas Malam','Misteri',2021,'SEWA',15000,'kelas.jpg');
INSERT INTO studio(nama) VALUES ('Studio 1'),('Studio 2');
INSERT INTO jadwal(film_id,studio_id,jam)
 SELECT f.id, s.id, j.jam FROM film f JOIN studio s ON s.id=1+MOD(f.id,2)
 JOIN (SELECT '12:30' jam UNION SELECT '15:15' UNION SELECT '19:00') j WHERE f.tipe='TAYANG';
