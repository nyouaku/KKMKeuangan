-- =====================================================
-- Database: kkm_keuangan
-- Sistem Informasi Keuangan Kala Kopi Menggoda (KKM)
-- Sesuai rancangan BAB IV laporan KKP
--
-- Cara pakai:
--   1. Buka MySQL Workbench
--   2. File > Open SQL Script > pilih file ini (atau copy-paste seluruh isi)
--   3. Klik ikon petir (Execute) — jalankan seluruh script
--   4. Koneksi aplikasi (db.properties):
--        db.url  = jdbc:mysql://localhost:3306/kkm_keuangan
--        db.user = root
--        db.pass = (password MySQL Anda)
--
-- Akun demo (password semua: demo123):
--   aditya     — Pemilik
--   dewi       — Staf Keuangan
--   kgjakarta  — Kepala Gerai Jakarta
--   kgbogor    — Kepala Gerai Bogor
-- =====================================================

DROP DATABASE IF EXISTS kkm_keuangan;
CREATE DATABASE kkm_keuangan
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE kkm_keuangan;

-- ---------- Tabel gerai ----------
CREATE TABLE gerai (
  id_gerai     INT AUTO_INCREMENT PRIMARY KEY,
  nama_gerai   VARCHAR(100) NOT NULL,
  alamat       VARCHAR(255),
  kepala_gerai VARCHAR(100),
  status       VARCHAR(20) NOT NULL DEFAULT 'Aktif'
) ENGINE=InnoDB;

-- ---------- Tabel pengguna ----------
CREATE TABLE pengguna (
  id_pengguna INT AUTO_INCREMENT PRIMARY KEY,
  nama        VARCHAR(100) NOT NULL,
  username    VARCHAR(50)  NOT NULL UNIQUE,
  hash_sandi  VARCHAR(255) NOT NULL,
  peran       VARCHAR(30)  NOT NULL,  -- Kepala Gerai / Staf Keuangan / Pemilik
  id_gerai    INT NULL,               -- hanya untuk Kepala Gerai
  status      VARCHAR(20) NOT NULL DEFAULT 'Aktif',
  FOREIGN KEY (id_gerai) REFERENCES gerai(id_gerai)
) ENGINE=InnoDB;

-- ---------- Tabel karyawan ----------
CREATE TABLE karyawan (
  id_karyawan INT AUTO_INCREMENT PRIMARY KEY,
  nama        VARCHAR(100) NOT NULL,
  jabatan     VARCHAR(50)  NOT NULL,  -- Kepala Gerai / Kasir / Barista
  id_gerai    INT NULL,
  gaji_pokok  DECIMAL(15,2) NOT NULL DEFAULT 0,
  status      VARCHAR(20) NOT NULL DEFAULT 'Aktif',
  FOREIGN KEY (id_gerai) REFERENCES gerai(id_gerai)
) ENGINE=InnoDB;

-- ---------- Tabel pemasok ----------
CREATE TABLE pemasok (
  id_pemasok INT AUTO_INCREMENT PRIMARY KEY,
  nama       VARCHAR(100) NOT NULL,
  kontak     VARCHAR(100),
  kategori   VARCHAR(50),
  status     VARCHAR(20) NOT NULL DEFAULT 'Aktif'
) ENGINE=InnoDB;

-- ---------- Tabel akun_keuangan ----------
CREATE TABLE akun_keuangan (
  id_akun   INT AUTO_INCREMENT PRIMARY KEY,
  kode_akun VARCHAR(20)  NOT NULL UNIQUE,
  nama_akun VARCHAR(100) NOT NULL,
  tipe      VARCHAR(30)  NOT NULL,  -- Aset / Kewajiban / Pendapatan / Beban
  status    VARCHAR(20)  NOT NULL DEFAULT 'Aktif'
) ENGINE=InnoDB;

-- ---------- Tabel transaksi ----------
CREATE TABLE transaksi (
  id_transaksi INT AUTO_INCREMENT PRIMARY KEY,
  nomor_bukti  VARCHAR(40)   NOT NULL UNIQUE,
  tanggal      DATE          NOT NULL,
  jenis        VARCHAR(30)   NOT NULL,  -- Penerimaan / Pengeluaran
  kategori     VARCHAR(50),
  jumlah       DECIMAL(15,2) NOT NULL,
  tunai        DECIMAL(15,2) NULL,   -- rincian setoran gerai
  non_tunai    DECIMAL(15,2) NULL,   -- rincian setoran gerai
  metode_bayar VARCHAR(30),
  penerima     VARCHAR(100),
  keterangan   VARCHAR(255),
  status       VARCHAR(30)   NOT NULL DEFAULT 'Menunggu Verifikasi',
  id_gerai     INT NULL,
  id_pengguna  INT           NOT NULL,
  FOREIGN KEY (id_gerai)    REFERENCES gerai(id_gerai),
  FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna),
  CONSTRAINT chk_jumlah CHECK (jumlah >= 0)
) ENGINE=InnoDB;

-- ---------- Tabel detail_transaksi ----------
CREATE TABLE detail_transaksi (
  id_detail    INT AUTO_INCREMENT PRIMARY KEY,
  id_transaksi INT           NOT NULL,
  id_akun      INT           NOT NULL,
  jumlah       DECIMAL(15,2) NOT NULL,
  FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi),
  FOREIGN KEY (id_akun)      REFERENCES akun_keuangan(id_akun)
) ENGINE=InnoDB;

-- ---------- Tabel lampiran ----------
CREATE TABLE lampiran (
  id_lampiran  INT AUTO_INCREMENT PRIMARY KEY,
  id_transaksi INT          NOT NULL,
  nama_file    VARCHAR(255) NOT NULL,
  lokasi_file  VARCHAR(500) NOT NULL,
  FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi)
) ENGINE=InnoDB;

-- ---------- Tabel penggajian ----------
CREATE TABLE penggajian (
  id_gaji    INT AUTO_INCREMENT PRIMARY KEY,
  id_karyawan INT          NOT NULL,
  periode    VARCHAR(7)    NOT NULL,  -- YYYY-MM
  gaji_pokok DECIMAL(15,2) NOT NULL DEFAULT 0,
  tunjangan  DECIMAL(15,2) NOT NULL DEFAULT 0,
  potongan   DECIMAL(15,2) NOT NULL DEFAULT 0,
  status     VARCHAR(30)   NOT NULL DEFAULT 'Draft',
  id_pengguna INT NULL,                 -- pengaju, untuk aturan RB-07
  FOREIGN KEY (id_karyawan) REFERENCES karyawan(id_karyawan),
  FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna),
  UNIQUE KEY uq_karyawan_periode (id_karyawan, periode)
) ENGINE=InnoDB;

-- ---------- Tabel anggaran (budgeting + realisasi) ----------
CREATE TABLE anggaran (
  id_anggaran INT AUTO_INCREMENT PRIMARY KEY,
  id_gerai    INT NULL,                 -- NULL = gabungan semua gerai
  periode     VARCHAR(7)  NOT NULL,     -- YYYY-MM
  kategori    VARCHAR(50) NOT NULL,     -- kategori pengeluaran
  nominal     DECIMAL(15,2) NOT NULL DEFAULT 0,
  catatan     VARCHAR(255),
  id_pengguna INT           NOT NULL,
  FOREIGN KEY (id_gerai)    REFERENCES gerai(id_gerai),
  FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna),
  UNIQUE KEY uq_anggaran (id_gerai, periode, kategori)
) ENGINE=InnoDB;

-- ---------- Tabel rekonsiliasi kas ----------
CREATE TABLE rekonsiliasi (
  id_rekon    INT AUTO_INCREMENT PRIMARY KEY,
  id_gerai    INT           NOT NULL,
  tanggal     DATE          NOT NULL,
  saldo_buku  DECIMAL(15,2) NOT NULL DEFAULT 0,   -- dari sistem
  saldo_fisik DECIMAL(15,2) NOT NULL DEFAULT 0,   -- hasil hitung fisik
  selisih     DECIMAL(15,2) NOT NULL DEFAULT 0,
  keterangan  VARCHAR(255),
  status      VARCHAR(20)   NOT NULL DEFAULT 'Selisih',  -- Cocok / Selisih
  id_pengguna INT           NOT NULL,
  FOREIGN KEY (id_gerai)    REFERENCES gerai(id_gerai),
  FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
) ENGINE=InnoDB;

-- ---------- Tabel riwayat_aksi ----------
CREATE TABLE riwayat_aksi (
  id_riwayat  INT AUTO_INCREMENT PRIMARY KEY,
  id_pengguna INT          NOT NULL,
  waktu       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  entitas     VARCHAR(50)  NOT NULL,
  id_entitas  INT,
  aksi        VARCHAR(255) NOT NULL,
  FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
) ENGINE=InnoDB;

-- =====================================================
-- DATA AWAL
-- =====================================================

-- Gerai
INSERT INTO gerai (nama_gerai, alamat, kepala_gerai, status) VALUES
('KKM Gerai Jakarta', 'Jl. Melati No. 12, Jakarta Selatan', 'Kepala Gerai Jakarta', 'Aktif'),
('KKM Gerai Bogor',   'Jl. Raya Bogor No. 45, Bogor',       'Kepala Gerai Bogor',   'Aktif');

-- Pengguna (kata sandi awal semua: demo123 -- GANTI setelah login pertama!)
INSERT INTO pengguna (nama, username, hash_sandi, peran, id_gerai, status) VALUES
('Dewi Lestari',      'dewi',    'b0cfb60383e489eb698b211d9cd18712$15edb4e24db9b96c6dcd3f6b852ef4d994bbd5688f373ad7feeeeee3060aa36e', 'Staf Keuangan', NULL, 'Aktif'),
('Aditya Pratama',    'aditya',  '38ea1254340e8b2e49458dcc88187bb6$13510ac91a187a6a74e41a00354a9fc7326a1e1c25dfcd237649a4b7443a69d5', 'Pemilik',       NULL, 'Aktif'),
('Kepala Gerai Jak.', 'kgjakarta','f3203d4813e7b347db4a63f5034e6113$08b8d610f41d3aa28cd87e54909fb9eb24288e8c9cc7bf7d324e56dfe33682b7', 'Kepala Gerai',  1,    'Aktif'),
('Kepala Gerai Bogor','kgbogor',  '38e05d163eee2868d8a2d654aa5454cb$f39303cc5a46e04006f2302d58347f05de90aa45cb99ded07ad316c17abef25c', 'Kepala Gerai',  2,    'Aktif');

-- Akun keuangan
INSERT INTO akun_keuangan (kode_akun, nama_akun, tipe, status) VALUES
('1010', 'Kas di Tangan',        'Aset',       'Aktif'),
('1020', 'Kas di Bank',          'Aset',       'Aktif'),
('1100', 'Persediaan Bahan',     'Aset',       'Aktif'),
('2010', 'Utang Pemasok',        'Kewajiban',  'Aktif'),
('4010', 'Pendapatan Penjualan', 'Pendapatan', 'Aktif'),
('5010', 'Beban Bahan Baku',     'Beban',      'Aktif'),
('5020', 'Beban Gaji',           'Beban',      'Aktif'),
('5030', 'Beban Operasional',    'Beban',      'Aktif');

-- Pemasok
INSERT INTO pemasok (nama, kontak, kategori, status) VALUES
('Kopi Nusantara',     '081200000001', 'Biji kopi',   'Aktif'),
('Susu Segar Jaya',    '081200000002', 'Susu & dairy','Aktif'),
('Kemasan Prima',      '081200000003', 'Kemasan',     'Aktif'),
('Gula Kristal Putih', '081200000004', 'Bahan baku',  'Aktif');

-- Karyawan
INSERT INTO karyawan (nama, jabatan, id_gerai, gaji_pokok, status) VALUES
('Rina Kartika',  'Barista',       1, 3200000, 'Aktif'),
('Budi Santoso',  'Kasir',         1, 3300000, 'Aktif'),
('Siti Aminah',   'Barista',       2, 3200000, 'Aktif'),
('Dodi Prasetyo', 'Kasir',         2, 3300000, 'Aktif'),
('Andi Wijaya',   'Barista',       1, 3200000, 'Aktif'),
('Maya Sari',     'Kasir',         2, 3300000, 'Aktif');

-- =====================================================
-- Contoh transaksi (tanggal terkini)
-- =====================================================
INSERT INTO transaksi
  (nomor_bukti, tanggal, jenis, kategori, jumlah, metode_bayar, penerima, keterangan, status, id_gerai, id_pengguna) VALUES
('IN-20261101-001', '2026-11-01', 'Penerimaan', 'Penjualan Harian', 5250000, 'Tunai',    'Kas Gerai', 'Setoran penjualan harian gerai Jakarta',        'Terverifikasi',     1, 3),
('IN-20261101-002', '2026-11-01', 'Penerimaan', 'Penjualan Harian', 4180000, 'QRIS',     'Kas Gerai', 'Setoran penjualan harian gerai Bogor',          'Terverifikasi',     2, 4),
('EX-20261101-001', '2026-11-01', 'Pengeluaran','Bahan Baku',       1750000, 'Transfer', 'Kopi Nusantara', 'Pembelian biji kopi mingguan',            'Terverifikasi',     1, 2),
('EX-20261102-001', '2026-11-02', 'Pengeluaran','Operasional',       450000, 'Tunai',    'PLN',       'Pembayaran listrik gerai Jakarta',              'Terverifikasi',     1, 2),
('IN-20261102-003', '2026-11-02', 'Penerimaan', 'Penjualan Harian', 4980000, 'Tunai',    'Kas Gerai', 'Setoran penjualan harian gerai Jakarta',        'Terverifikasi',     1, 3),
('IN-20261102-004', '2026-11-02', 'Penerimaan', 'Penjualan Harian', 3920000, 'Transfer', 'Kas Gerai', 'Setoran penjualan harian gerai Bogor',          'Terverifikasi',     2, 4),
('EX-20261102-002', '2026-11-02', 'Pengeluaran','Bahan Baku',       1200000, 'Transfer', 'Susu Segar Jaya', 'Pembelian susu & dairy',                'Terverifikasi',     1, 2),
('EX-20261103-001', '2026-11-03', 'Pengeluaran','Bahan Baku',        875000, 'Tunai',    'Gula Kristal Putih', 'Pembelian gula',                'Terverifikasi',     2, 4),
('IN-20261103-005', '2026-11-03', 'Penerimaan', 'Penjualan Harian', 5420000, 'QRIS',     'Kas Gerai', 'Setoran penjualan harian gerai Jakarta',        'Menunggu Verifikasi',1, 3),
('IN-20261103-006', '2026-11-03', 'Penerimaan', 'Penjualan Harian', 3760000, 'Tunai',    'Kas Gerai', 'Setoran penjualan harian gerai Bogor',          'Menunggu Verifikasi',2, 4),
('EX-20261103-002', '2026-11-03', 'Pengeluaran','Operasional',       320000, 'Tunai',    'WiFi & Internet', 'Langganan internet gerai Bogor',        'Menunggu Verifikasi',2, 4);

-- =====================================================
-- Contoh penggajian (periode 2026-10, sudah dibayar)
-- =====================================================
INSERT INTO penggajian (id_karyawan, periode, gaji_pokok, tunjangan, potongan, status) VALUES
(1, '2026-10', 3200000, 300000, 0, 'Dibayar'),
(2, '2026-10', 3300000, 300000, 0, 'Dibayar'),
(3, '2026-10', 3200000, 300000, 0, 'Dibayar'),
(4, '2026-10', 3300000, 300000, 0, 'Dibayar'),
(5, '2026-10', 3200000, 300000, 0, 'Dibayar'),
(6, '2026-10', 3300000, 300000, 0, 'Dibayar');

-- Periode berjalan (Draft — bisa disetujui via menu Penggajian)
INSERT INTO penggajian (id_karyawan, periode, gaji_pokok, tunjangan, potongan, status) VALUES
(1, '2026-11', 3200000, 300000, 0, 'Draft'),
(2, '2026-11', 3300000, 300000, 0, 'Draft'),
(3, '2026-11', 3200000, 300000, 0, 'Draft'),
(4, '2026-11', 3300000, 300000, 0, 'Draft'),
(5, '2026-11', 3200000, 300000, 0, 'Draft'),
(6, '2026-11', 3300000, 300000, 0, 'Draft');

-- =====================================================
-- Contoh anggaran bulanan (periode 2026-11)
-- id_gerai NULL = gabungan semua gerai
-- =====================================================
INSERT INTO anggaran (id_gerai, periode, kategori, nominal, catatan, id_pengguna) VALUES
(NULL, '2026-11', 'Bahan Baku',  6000000, 'Anggaran bahan baku gabungan',   2),
(NULL, '2026-11', 'Operasional', 1500000, 'Listrik, air, internet',         2),
(1,    '2026-11', 'Bahan Baku',  4000000, 'Jakarta',                        2),
(2,    '2026-11', 'Bahan Baku',  2500000, 'Bogor',                          2);

-- =====================================================
-- Contoh rekonsiliasi kas (hasil hitung fisik vs buku)
-- =====================================================
INSERT INTO rekonsiliasi
  (id_gerai, tanggal, saldo_buku, saldo_fisik, selisih, keterangan, status, id_pengguna) VALUES
(1, '2026-11-03', 6830000, 6830000,      0,      'Hitung kas akhir hari, cocok', 'Cocok',  2),
(2, '2026-11-03', 7225000, 7195000, -30000, 'Selisih Rp30.000, ditelusuri', 'Selisih', 2);

-- =====================================================
-- Selesai. Login dengan username di atas + password 'demo123'.
-- =====================================================
