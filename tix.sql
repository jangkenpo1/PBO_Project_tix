DROP DATABASE IF EXISTS bioskop;
CREATE DATABASE bioskop;
USE bioskop;
CREATE TABLE film(id INT AUTO_INCREMENT PRIMARY KEY, judul VARCHAR(100) NOT NULL, genre VARCHAR(50), tahun INT,
 tipe ENUM('TAYANG','SEWA') NOT NULL, harga INT NOT NULL, poster VARCHAR(100),
 sinopsis TEXT, durasi VARCHAR(30) DEFAULT '-', sutradara VARCHAR(100) DEFAULT '-', rilis DATE);
CREATE TABLE cinema(id INT AUTO_INCREMENT PRIMARY KEY, nama VARCHAR(50) NOT NULL, harga INT NOT NULL);
CREATE TABLE jadwal(id INT AUTO_INCREMENT PRIMARY KEY, film_id INT NOT NULL, cinema_id INT NOT NULL, jam TIME NOT NULL,
 FOREIGN KEY(film_id) REFERENCES film(id), FOREIGN KEY(cinema_id) REFERENCES cinema(id));
CREATE TABLE transaksi(id INT AUTO_INCREMENT PRIMARY KEY, kode VARCHAR(30) UNIQUE NOT NULL, film_id INT NOT NULL,
 metode VARCHAR(20), total INT, waktu TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY(film_id) REFERENCES film(id));
CREATE TABLE tiket(id INT AUTO_INCREMENT PRIMARY KEY, transaksi_id INT NOT NULL, jadwal_id INT NOT NULL,
 tanggal DATE NOT NULL, kursi VARCHAR(5) NOT NULL, UNIQUE(jadwal_id,tanggal,kursi),
 FOREIGN KEY(transaksi_id) REFERENCES transaksi(id), FOREIGN KEY(jadwal_id) REFERENCES jadwal(id));
CREATE TABLE sewa(id INT AUTO_INCREMENT PRIMARY KEY, transaksi_id INT NOT NULL, lama_bulan INT NOT NULL,
 mulai DATE, berakhir DATE, FOREIGN KEY(transaksi_id) REFERENCES transaksi(id));
INSERT INTO film(judul,genre,tahun,tipe,harga,poster) VALUES
('3726 MDPL','Drama',2026,'TAYANG',40000,'mdpl.jpg'),
('Avengers: Doomsday','Aksi',2026,'TAYANG',50000,'avengers.jpg'),
('Dune: Part Three','Sci-Fi',2026,'TAYANG',50000,'dune.jpg'),
('The Hunger Games: Sunrise on the Reaping','Aksi',2026,'TAYANG',45000,'hunger.jpg'),
('Laut Bercerita','Drama',2026,'TAYANG',40000,'laut.jpg'),
('Seporsi Mie Ayam Sebelum Mati','Drama',2026,'TAYANG',35000,'mieayam.jpg'),
('Godzilla Minus Zero','Aksi',2026,'TAYANG',45000,'godzilla.jpg'),
('Ramayana: Rise of a Legend','Petualangan',2026,'TAYANG',45000,'ramayana.jpg'),
('Surat dari Laut','Romantis',2021,'SEWA',20000,'surat.jpg'),
('Pendekar Sunyi','Aksi',2020,'SEWA',20000,'pendekar.jpg'),
('Kelas Malam','Misteri',2021,'SEWA',15000,'kelas.jpg');
INSERT INTO cinema(nama,harga) VALUES ('LEM PREMIERE',60000),('LEM XXI',40000),('TRANSMART MATARAM CGV',30000);
INSERT INTO jadwal(film_id,cinema_id,jam)
 SELECT f.id, j.c, j.jam FROM film f JOIN (SELECT 1 c,'12:20' jam UNION SELECT 1 c,'15:10' jam UNION SELECT 1 c,'18:00' jam UNION SELECT 1 c,'20:50' jam UNION SELECT 2 c,'11:45' jam UNION SELECT 2 c,'14:35' jam UNION SELECT 2 c,'17:25' jam UNION SELECT 2 c,'20:15' jam UNION SELECT 3 c,'10:00' jam UNION SELECT 3 c,'13:00' jam UNION SELECT 3 c,'16:00' jam UNION SELECT 3 c,'19:00' jam) j WHERE f.tipe='TAYANG';

-- ========== ISI SINOPSIS DI SINI ==========
-- Tanda petik ' di dalam teks ditulis dua kali ('')
UPDATE film SET sinopsis='Sinopsis 3726 MDPL belum diisi.' WHERE poster='mdpl.jpg';
UPDATE film SET sinopsis='Sinopsis Avengers: Doomsday belum diisi.' WHERE poster='avengers.jpg';
UPDATE film SET sinopsis='Sinopsis Dune: Part Three belum diisi.' WHERE poster='dune.jpg';
UPDATE film SET sinopsis='Sinopsis The Hunger Games: Sunrise on the Reaping belum diisi.' WHERE poster='hunger.jpg';
UPDATE film SET sinopsis='Sinopsis Laut Bercerita belum diisi.' WHERE poster='laut.jpg';
UPDATE film SET sinopsis='Sinopsis Seporsi Mie Ayam Sebelum Mati belum diisi.' WHERE poster='mieayam.jpg';
UPDATE film SET sinopsis='Sinopsis Godzilla Minus Zero belum diisi.' WHERE poster='godzilla.jpg';
UPDATE film SET sinopsis='Sinopsis Ramayana: Rise of a Legend belum diisi.' WHERE poster='ramayana.jpg';
UPDATE film SET sinopsis='Sinopsis Surat dari Laut belum diisi.' WHERE poster='surat.jpg';
UPDATE film SET sinopsis='Sinopsis Pendekar Sunyi belum diisi.' WHERE poster='pendekar.jpg';
UPDATE film SET sinopsis='Sinopsis Kelas Malam belum diisi.' WHERE poster='kelas.jpg';

UPDATE film SET genre='Sci-fi, Superhero', durasi='2 jam 30 menit', sutradara='Anthony Russo, Joe Russo' WHERE poster='avengers.jpg';
UPDATE film SET rilis='2026-12-16' WHERE poster IN ('avengers.jpg','dune.jpg');