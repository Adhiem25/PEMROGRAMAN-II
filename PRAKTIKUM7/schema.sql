CREATE DATABASE IF NOT EXISTS db_praktikum7;
USE db_praktikum7;

CREATE TABLE IF NOT EXISTS pelanggan (
    pelanggan_id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    telepon VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS buku (
    buku_id INT AUTO_INCREMENT PRIMARY KEY,
    judul VARCHAR(150) NOT NULL,
    penulis VARCHAR(100) NOT NULL,
    harga DECIMAL(12,2) NOT NULL,
    stok INT NOT NULL
);

CREATE TABLE IF NOT EXISTS penjualan (
    penjualan_id INT AUTO_INCREMENT PRIMARY KEY,
    jumlah INT NOT NULL,
    total_harga DECIMAL(14,2) NOT NULL,
    tanggal DATE NOT NULL,
    pelanggan_id INT NOT NULL,
    buku_id INT NOT NULL,
    FOREIGN KEY (pelanggan_id) REFERENCES pelanggan(pelanggan_id),
    FOREIGN KEY (buku_id) REFERENCES buku(buku_id)
);

INSERT INTO pelanggan (nama, email, telepon) VALUES
('Muhammad Rizky Ramadhani', 'rizky@email.com', '081234567890'),
('Adhiem Nabil Maulana', 'adhiem@email.com', '081298765432');

INSERT INTO buku (judul, penulis, harga, stok) VALUES
('Pemrograman Java', 'Budi Raharjo', 85000, 20),
('Basis Data MySQL', 'Abdul Kadir', 90000, 15);

INSERT INTO penjualan (jumlah, total_harga, tanggal, pelanggan_id, buku_id) VALUES
(2, 170000, '2026-12-01', 1, 1);
