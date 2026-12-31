-- =====================================================
-- MIGRASI: tambah tabel anggaran & rekonsiliasi
-- Untuk database kkm_keuangan yang SUDAH dibuat sebelumnya
-- (yang belum punya 2 tabel fitur baru ini).
--
-- Jalankan di MySQL Workbench, lalu klik Execute (petir).
-- Tidak menghapus data transaksi/gaji yang sudah ada.
-- =====================================================

USE kkm_keuangan;

-- ---------- Tabel anggaran ----------
CREATE TABLE IF NOT EXISTS anggaran (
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

-- ---------- Tabel rekonsiliasi ----------
CREATE TABLE IF NOT EXISTS rekonsiliasi (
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

-- =====================================================
-- Data contoh (boleh dihapus bila tidak ingin contoh)
-- =====================================================
INSERT INTO anggaran (id_gerai, periode, kategori, nominal, catatan, id_pengguna) VALUES
(NULL, '2026-11', 'Bahan Baku',  6000000, 'Anggaran bahan baku gabungan', 2),
(NULL, '2026-11', 'Operasional', 1500000, 'Listrik, air, internet',       2)
  ON DUPLICATE KEY UPDATE nominal = VALUES(nominal);

INSERT INTO rekonsiliasi
  (id_gerai, tanggal, saldo_buku, saldo_fisik, selisih, keterangan, status, id_pengguna) VALUES
(1, '2026-11-03', 6830000, 6830000,      0,      'Hitung kas akhir hari, cocok', 'Cocok',   2),
(2, '2026-11-03', 7225000, 7195000, -30000, 'Selisih Rp30.000, ditelusuri', 'Selisih', 2);

-- Verifikasi
SHOW TABLES LIKE 'anggaran';
SHOW TABLES LIKE 'rekonsiliasi';
