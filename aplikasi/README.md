# KKMKeuangan — Java Swing / NetBeans / MySQL

Proyek desktop awal untuk sistem informasi keuangan Kala Kopi Menggoda.

## Prasyarat
- Apache NetBeans IDE (versi yang tersedia saat instalasi)
- JDK 17 atau lebih baru
- MySQL Server 8.0 atau lebih baru
- MySQL Connector/J 8.x

> Versi di atas adalah baseline kompatibilitas, bukan klaim bahwa sudah terpasang. Setelah instalasi, catat versi yang benar di laporan.

## Buka proyek di NetBeans
1. Buka NetBeans.
2. Pilih **File → Open Project**.
3. Pilih folder `aplikasi`.
4. Tambahkan MySQL Connector/J lewat **Project Properties → Libraries → Add JAR/Folder**.
5. Pastikan JAR ditambahkan ke classpath proyek.

## Siapkan basis data
1. Jalankan MySQL Server.
2. Buka MySQL Workbench atau klien MySQL lain.
3. Jalankan seluruh skrip `sql/create_database.sql`.
4. Pastikan database `kkm_keuangan` dan tabel-tabelnya sudah terbentuk.
5. Periksa dan sesuaikan data awal gerai, pengguna, karyawan, akun, dan pemasok dengan data yang benar.

## Konfigurasi koneksi (mode hybrid online/offline)
- Edit `db.properties` di folder kerja aplikasi, atau lewat menu **Pengaturan Database**
  (tombol di layar login, dan menu *Pengaturan* untuk peran Pemilik).
- Beberapa profil koneksi dapat disimpan sekaligus:
  ```
  db.profil=Online
  db.profil.Online.url=jdbc:mysql://server-anda:3306/kkm_keuangan?...
  db.profil.Online.user=kkm_app
  db.profil.Online.pass=...
  db.profil.Lokal.url=jdbc:mysql://127.0.0.1:3399/kkm_keuangan?...
  db.profil.Lokal.user=kkm_app
  db.profil.Lokal.pass=...
  ```
  `db.profil` menentukan profil aktif. Kunci lama `db.url/db.user/db.pass` tetap dibaca
  sebagai profil "Utama". Ganti profil lalu klik **Simpan**; koneksi langsung dipakai
  tanpa menutup aplikasi.
- Mode ini berpindah koneksi, bukan menyinkronkan data: data di server dan lokal terpisah.
- `db.properties` memuat sandi database; aksesnya dibatasi ke pemilik akun Windows.
  Jangan mengunggahnya ke repositori publik.

## Pencadangan
- Cadangan otomatis dibuat sekali per 24 jam saat login, berupa berkas `.zip` di folder
  `backup/` (14 berkas terakhir disimpan). Cadangan manual: **Pengaturan Database → Cadangkan**.
- Paket distribusi tidak membawa `mysqldump`, jadi cadangan dibuat lewat JDBC (isi tabel
  sebagai pernyataan `INSERT`). Pulihkan dengan
  `mysql -u <user> -p <db> < berkas.sql`.

## Status awal proyek
- Login, dashboard dasar, daftar transaksi, input transaksi, verifikasi status, dan ringkasan penerimaan/pengeluaran sudah disiapkan.
- CRUD penuh untuk master data, unggah berkas bukti, riwayat audit, laporan tercetak, dan penggajian lengkap belum dibuat.
- Akun contoh di SQL memakai hash kata sandi PBKDF2-HMAC-SHA256 (210.000 iterasi) + salt; kata sandi semua akun demo: `demo123`.
  Hash format lama (SHA-256) tetap bisa login dan otomatis diganti ke PBKDF2 saat login berhasil.
- Aplikasi ini adalah draf awal, bukan hasil final teruji. Perlu kompilasi dan uji saat NetBeans, JDK, MySQL, dan Connector/J tersedia.

## Catatan keamanan
Password SQL contoh placeholder, tidak dapat dipakai untuk autentikasi. Jangan menyimpan password teks biasa. Kata sandi sudah di-hash dengan PBKDF2-HMAC-SHA256 + salt (lihat `PasswordUtil`). Untuk akun database, jangan pakai root tanpa sandi: jalankan `sql/create_app_user.sql` lalu isi `db.user`/`db.pass` di `db.properties` dengan akun `kkm_app`.

Sudah diterapkan:
- **Batas percobaan login** (`BatasLogin`, RB-14): 5 kali gagal mengunci username selama 5 menit (berlipat bila terulang); penghitung tersimpan antar aplikasi ditutup-buka.
- **Otorisasi di DAO**: RB-07 (tidak boleh menyetujui pengajuan sendiri) dan RB-08 (pengeluaran > Rp5.000.000 hanya Pemilik) diperiksa di `TransaksiDAO.verifikasi` dan `PenggajianDAO.update`, bukan hanya di UI.
- **Pencadangan otomatis** harian (lihat bagian Pencadangan).

Yang masih perlu disiapkan operator: mengisi sandi `kkm_app` yang sebenarnya dan membatasi akses jaringan MySQL. Aplikasi ini belum untuk data keuangan produksi tanpa uji dengan data nyata.
