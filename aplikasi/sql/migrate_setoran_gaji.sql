-- =====================================================
-- Migrasi: setoran tunai/non-tunai, pengaju gaji, bukti
-- Jalankan sekali di MySQL Workbench (Ctrl+Shift+Enter).
-- Aman dijalankan berulang: tiap ALTER dicek dulu.
-- =====================================================

USE kkm_keuangan;

-- ---------- 1. Rincian tunai & non-tunai pada setoran ----------
-- NULL = transaksi biasa (bukan setoran); terisi = setoran gerai.
SET @ada := (SELECT COUNT(*) FROM information_schema.columns
             WHERE table_schema='kkm_keuangan' AND table_name='transaksi'
               AND column_name='tunai');
SET @sql := IF(@ada = 0,
  'ALTER TABLE transaksi ADD COLUMN tunai DECIMAL(15,2) NULL AFTER jumlah',
  'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @ada := (SELECT COUNT(*) FROM information_schema.columns
             WHERE table_schema='kkm_keuangan' AND table_name='transaksi'
               AND column_name='non_tunai');
SET @sql := IF(@ada = 0,
  'ALTER TABLE transaksi ADD COLUMN non_tunai DECIMAL(15,2) NULL AFTER tunai',
  'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- ---------- 2. Pengaju gaji (untuk RB-07) ----------
SET @ada := (SELECT COUNT(*) FROM information_schema.columns
             WHERE table_schema='kkm_keuangan' AND table_name='penggajian'
               AND column_name='id_pengguna');
SET @sql := IF(@ada = 0,
  'ALTER TABLE penggajian ADD COLUMN id_pengguna INT NULL',
  'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @ada := (SELECT COUNT(*) FROM information_schema.table_constraints
             WHERE table_schema='kkm_keuangan' AND table_name='penggajian'
               AND constraint_name='fk_penggajian_pengaju');
SET @sql := IF(@ada = 0,
  'ALTER TABLE penggajian ADD CONSTRAINT fk_penggajian_pengaju FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)',
  'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- ---------- 3. Isi pengaju lama dengan pemilik (data contoh) ----------
UPDATE penggajian SET id_pengguna = (SELECT id_pengguna FROM pengguna
                                     WHERE username='aditya')
WHERE id_pengguna IS NULL;

-- ---------- Selesai ----------
SELECT 'Migrasi selesai' AS status;