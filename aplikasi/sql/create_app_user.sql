-- Membuat akun MySQL khusus aplikasi KKMKeuangan (bukan root tanpa sandi).
-- Jalankan sekali sebagai root pada server MySQL yang dipakai aplikasi:
--   mysql -u root -h 127.0.0.1 --port 3399 < sql/create_app_user.sql
-- Ganti 'GANTI_SANDI_KUAT' dan samakan dengan db.pass pada db.properties.

CREATE USER IF NOT EXISTS 'kkm_app'@'localhost' IDENTIFIED BY 'GANTI_SANDI_KUAT';
CREATE USER IF NOT EXISTS 'kkm_app'@'127.0.0.1' IDENTIFIED BY 'GANTI_SANDI_KUAT';

-- Hanya hak yang dibutuhkan aplikasi pada database-nya sendiri.
GRANT SELECT, INSERT, UPDATE, DELETE ON kkm_keuangan.* TO 'kkm_app'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON kkm_keuangan.* TO 'kkm_app'@'127.0.0.1';

FLUSH PRIVILEGES;
