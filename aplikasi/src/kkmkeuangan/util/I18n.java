package kkmkeuangan.util;

import java.util.HashMap;
import java.util.Map;
import java.util.prefs.Preferences;

/**
 * Sederhana i18n untuk UI Swing — dua bahasa: Indonesia (id) dan Inggris (en).
 * Semua teks tampak pengguna dilewatkan I18n.t("kunci").
 *
 * Penggunaan:
 *   I18n.set("en");   // atau "id"
 *   JLabel l = new JLabel(I18n.t("sidebar.dashboard"));
 */
public final class I18n {

    private static final Map<String, Map<String, String>> DB = new HashMap<>();

    static {
        Map<String, String> id = new HashMap<>();
        id.put("app.title", "Sistem Keuangan — Kala Kopi Menggoda");
        id.put("app.subtitle", "Sistem Informasi Keuangan");
        id.put("app.desc", "Kelola pencatatan kas, setoran gerai, penggajian, dan pelaporan keuangan dalam satu aplikasi.");

        id.put("login.welcome", "Selamat datang");
        id.put("login.subtitle", "Masuk dengan akun Anda");
        id.put("login.judul", "Masuk");
        id.put("login.badge", "SISTEM KEUANGAN");
        id.put("login.infoJudul", "SEMUANYA DALAM SATU TEMPAT");
        id.put("login.info1", "Ringkasan Keuangan");
        id.put("login.info1d", "Pantau kas dan saldo gerai");
        id.put("login.info2", "Transaksi & Verifikasi");
        id.put("login.info2d", "Catat dan setujui transaksi");
        id.put("login.info3", "Laporan Keuangan");
        id.put("login.info3d", "Lihat laporan dan anggaran");
        id.put("login.footer", "© 2026 Kala Kopi Menggoda");
        id.put("login.lupa", "Lupa password?");
        id.put("login.lupa.info", "Hubungi administrator untuk mengatur ulang kata sandi.");
        id.put("login.wajib", "Username dan password wajib diisi.");
        id.put("login.memeriksa", "Memeriksa...");

        id.put("login.username", "Username");
        id.put("login.password", "Kata sandi");
        id.put("login.username.ph", "mis. aditya");
        id.put("login.button", "Masuk");
        id.put("login.error.salah", "Username atau password salah, atau akun tidak aktif.");
        id.put("login.error.salah.sisa", "Username atau password salah, atau akun tidak aktif. Sisa percobaan: %s.");
        id.put("login.error.terkunci", "Terlalu banyak percobaan gagal. Coba lagi dalam %s detik.");
        id.put("login.error.db", "Gagal terhubung basis data: %s");
        id.put("login.sessionEnded", "Sesi Anda telah berakhir.");
        id.put("login.yes", "Keluar");
        id.put("login.no", "Batal");

        id.put("sidebar.dashboard", "Dashboard");
        id.put("sidebar.transaksi", "Transaksi");
        id.put("sidebar.verifikasi", "Verifikasi");
        id.put("sidebar.penggajian", "Penggajian");
        id.put("sidebar.laporan", "Laporan");
        id.put("sidebar.anggaran", "Anggaran");
        id.put("sidebar.rekonsiliasi", "Rekonsiliasi");
        id.put("sidebar.master", "Master Data");
        id.put("sidebar.audit", "Audit");
        id.put("sidebar.keluar", "Keluar");
        id.put("sidebar.tema", "Tema");
        id.put("sidebar.bahasa", "Bahasa");
        id.put("notif.judul", "Notifikasi");
        id.put("notif.tombol", "Lihat notifikasi");

        id.put("komponen.cari", "Cari...");
        id.put("komponen.filter", "Filter");
        id.put("komponen.terapkan", "Terapkan");
        id.put("komponen.simpan", "Simpan");
        id.put("komponen.batal", "Batal");
        id.put("komponen.hapus", "Hapus");
        id.put("komponen.ubah", "Ubah");
        id.put("komponen.tambah", "Tambah");
        id.put("komponen.koreksi", "Koreksi");
        id.put("komponen.lihatBukti", "Lihat Bukti");
        id.put("komponen.muatUlang", "Muat Ulang");
        id.put("komponen.kosong.judul", "Belum ada data");
        id.put("komponen.kosong.ket", "Data yang ditambahkan akan tampil di sini.");

        id.put("dashboard.judul", "Dashboard");
        id.put("dashboard.sub", "Ringkasan keuangan bulan berjalan");
        id.put("dashboard.penerimaan", "Penerimaan");
        id.put("dashboard.pengeluaran", "Pengeluaran");
        id.put("dashboard.selisih", "Selisih");
        id.put("dashboard.grafik", "Tren Keuangan 6 Bulan Terakhir");
        id.put("dashboard.transaksiTerbaru", "Transaksi Terbaru");
        id.put("dashboard.sapaan", "Halo, %s");
        id.put("dashboard.subteks", "Selamat datang kembali di sistem keuangan.");
        id.put("dashboard.donut", "Rasio Penerimaan");
        id.put("dashboard.agenda", "Agenda Hari Ini");
        id.put("dashboard.tabel", "Aktivitas Terkini");
        id.put("master.judul", "Master Data");
        id.put("master.sub", "Kelola data gerai, karyawan, pemasok, akun, dan pengguna");
        id.put("master.tabGerai", "Gerai");
        id.put("master.tabKaryawan", "Karyawan");
        id.put("master.tabPemasok", "Pemasok");
        id.put("master.tabAkun", "Akun Keuangan");
        id.put("master.tabPengguna", "Pengguna");

        id.put("verif.judul", "Verifikasi & Persetujuan");
        id.put("verif.sub", "Transaksi yang menunggu persetujuan Anda");
        id.put("verif.seksi", "Antrean Verifikasi");
        id.put("verif.verifikasi", "Verifikasi");
        id.put("verif.tolak", "Tolak");
        id.put("verif.bukti", "Lihat Bukti");
        id.put("verif.massal", "Verifikasi Terpilih");
        id.put("verif.muat", "Muat Ulang");
        id.put("verif.semua", "Semua");
        id.put("verif.penerimaan", "Penerimaan");
        id.put("verif.pengeluaran", "Pengeluaran");
        id.put("verif.cari", "Cari bukti / gerai / pengaju");
        id.put("verif.tabMenunggu", "Menunggu");
        id.put("verif.tabSetuju", "Disetujui");
        id.put("verif.tabTolak", "Ditolak");
        id.put("verif.kpiMenunggu", "Menunggu Verifikasi");
        id.put("verif.kpiMenungguSub", "antrean");
        id.put("verif.kpiNominal", "Nominal Antrean");
        id.put("verif.kpiNominalSub", "total nilai");
        id.put("verif.kpiLuar", "Di Luar Wewenang");
        id.put("verif.kpiLuarSub", "tidak dapat disetujui");
        id.put("verif.kpiPeran", "Peran Anda");
        id.put("verif.kpiPeranSub", "hak persetujuan");
        id.put("verif.inspektur", "Detail & Keputusan");
        id.put("verif.fTanggal", "Tanggal");
        id.put("verif.fPengaju", "Pengaju / Gerai");
        id.put("verif.fJenis", "Jenis / Kategori");
        id.put("verif.fNominal", "Nominal");
        id.put("verif.fKet", "Status");
        id.put("verif.fCatatan", "Catatan / alasan keputusan");
        id.put("verif.setujui", "Setujui");
        id.put("verif.tolakRevisi", "Tolak / Revisi");
        id.put("verif.kosong", "Tidak ada transaksi yang menunggu persetujuan.");
        id.put("verif.menunggu", "menunggu persetujuan");


        id.put("trans.judul", "Transaksi");
        id.put("trans.sub", "Daftar seluruh transaksi keuangan");
        id.put("trans.tambah", "+ Catat Transaksi");
        id.put("trans.setoran", "Input Setoran");
        id.put("trans.impor", "Impor CSV");
        id.put("trans.koreksi", "Koreksi");
        id.put("trans.bukti", "Lihat Bukti");
        id.put("trans.muat", "Muat Ulang");
        id.put("trans.filterStatus", "Filter status");
        id.put("trans.semuaStatus", "Semua status");
        id.put("trans.tabMasuk", "Masuk");
        id.put("trans.tabMenunggu", "Menunggu Persetujuan");
        id.put("trans.tabSelesai", "Selesai / Lunas");
        id.put("trans.semua", "Semua");
        id.put("trans.tabKeluar", "Kas Keluar");
        id.put("trans.kpiTotal", "Total Transaksi");
        id.put("trans.kpiTotalSub", "semua status");
        id.put("trans.kpiMasuk", "Kas Masuk");
        id.put("trans.kpiMasukSub", "Kas masuk");
        id.put("trans.kpiKeluar", "Kas Keluar");
        id.put("trans.kpiKeluarSub", "Kas keluar");
        id.put("trans.kpiSaldo", "Saldo Bersih");
        id.put("trans.kpiSaldoSub", "Saldo bersih");
        id.put("trans.kpiSemuaPeriode", "semua periode");
        id.put("trans.kpiBulan", "bulan");
        id.put("trans.formJudul", "Input Transaksi Baru");
        id.put("trans.fJenis", "Jenis Transaksi");
        id.put("trans.fGerai", "Gerai / Akun Kas");
        id.put("trans.fTanggal", "Tanggal");
        id.put("trans.fKategori", "Kategori");
        id.put("trans.fNominal", "Nominal (Rp)");
        id.put("trans.fRef", "No. Referensi / Bukti");
        id.put("trans.fKet", "Keterangan");
        id.put("trans.fBukti", "Bukti Transaksi");
        id.put("trans.pilihBukti", "Pilih Berkas");
        id.put("trans.buktiBelum", "Belum ada berkas");
        id.put("trans.fSimpan", "Simpan Transaksi");
        id.put("trans.fBatal", "Batal / Reset");
        id.put("trans.kosongJudul", "Belum ada transaksi");
        id.put("trans.kosongKet", "Klik + Catat Transaksi untuk mencatat transaksi baru.");
        id.put("verif.kosongJudul", "Antrean kosong");
        id.put("verif.kosongKet", "Semua pengajuan sudah diperiksa.");

        id.put("trans.cari", "Cari no. bukti / gerai");
        id.put("trans.tutupPanel", "Tutup panel");
        id.put("trans.fNominalWajib", "Nominal wajib diisi.");
        id.put("trans.fTersimpan", "Tersimpan:");
        id.put("trans.fDiperbarui", "Perubahan tersimpan.");



        id.put("lapor.judul", "Laporan");
        id.put("lapor.sub", "Rekap dan analisis keuangan");
        id.put("lapor.tabKas", "Rekap Kas");
        id.put("lapor.tabArus", "Arus Kas");
        id.put("lapor.ekspor", "Ekspor CSV");
        id.put("lapor.cetak", "Cetak");
        id.put("lapor.periode", "Periode");
        id.put("lapor.filter", "Filter");

        id.put("anggaran.judul", "Anggaran");
        id.put("anggaran.sub", "Kelola pagu dan realisasi anggaran");
        id.put("anggaran.pengajuan", "Pengajuan Anggaran");
        id.put("anggaran.buat", "+ Buat Anggaran");
        id.put("anggaran.cari", "Cari pos / penanggung jawab");

        id.put("audit.judul", "Audit & Log Aktivitas");
        id.put("audit.sub", "Jejak seluruh perubahan data");
        id.put("audit.total", "Total Log");
        id.put("audit.ubah", "Perubahan Data");
        id.put("audit.tinjau", "Perlu Peninjauan");
        id.put("audit.anomali", "Anomali");
        id.put("audit.ekspor", "Ekspor Log");
        id.put("audit.inspektur", "Detail Log");
        id.put("audit.tandai", "Tandai Sudah Diperiksa");
        id.put("audit.salin", "Salin Detail");

        id.put("rekon.judul", "Rekonsiliasi");
        id.put("rekon.sub", "Cocokkan saldo buku dengan saldo fisik");
        id.put("rekon.proses", "Proses Rekonsiliasi");
        id.put("rekon.saldoSistem", "Saldo Sistem");
        id.put("rekon.saldoFisik", "Saldo Fisik");
        id.put("rekon.selisih", "Selisih");
        id.put("rekon.cocok", "Item Cocok");
        id.put("rekon.semua", "Semua");
        id.put("rekon.matched", "Cocok");
        id.put("rekon.unmatched", "Selisih");
        id.put("rekon.penyesuaian", "Perlu Penyesuaian");
        id.put("rekon.ringkasan", "Ringkasan Sesi");
        id.put("rekon.tandaiCocok", "Tandai Cocok");
        id.put("rekon.ajukan", "Ajukan Penyesuaian");

        id.put("gaji.judul", "Penggajian");
        id.put("gaji.sub", "Kelola gaji karyawan per periode");
        id.put("gaji.buat", "+ Buat Gaji");
        id.put("gaji.slip", "Cetak Slip");
        id.put("gaji.setujui", "Setujui");
        id.put("gaji.bayar", "Tandai Dibayar");
        id.put("gaji.karyawan", "Total Karyawan");
        id.put("gaji.kotor", "Gaji Kotor");
        id.put("gaji.potongan", "Total Potongan");
        id.put("gaji.bersih", "Gaji Bersih");
        id.put("gaji.daftar", "Daftar Penggajian");

        id.put("kpi.penerimaan", "Penerimaan");
        id.put("kpi.pengeluaran", "Pengeluaran");
        id.put("kpi.selisih", "Saldo");
        id.put("kpi.bulanIni", "bulan ini");
        id.put("kpi.transaksi", "Transaksi");

        id.put("status.diterima", "Diterima");
        id.put("status.ditolak", "Ditolak");
        id.put("status.menunggu", "Menunggu Verifikasi");
        id.put("status.draft", "Draft");
        id.put("status.aktif", "Aktif");
        id.put("status.nonaktif", "Nonaktif");

        Map<String, String> en = new HashMap<>();
        en.put("app.title", "Financial System — Kala Kopi Menggoda");
        en.put("app.subtitle", "Financial Information System");
        en.put("app.desc", "Manage cash recording, outlet deposits, payroll, and financial reporting in one app.");

        en.put("login.welcome", "Welcome");
        en.put("login.subtitle", "Sign in with your account");
        en.put("login.judul", "Sign in");
        en.put("login.badge", "FINANCIAL SYSTEM");
        en.put("login.infoJudul", "ALL IN ONE PLACE");
        en.put("login.info1", "Financial Summary");
        en.put("login.info1d", "Monitor cash and outlet balances");
        en.put("login.info2", "Transactions & Approval");
        en.put("login.info2d", "Record and approve transactions");
        en.put("login.info3", "Financial Reports");
        en.put("login.info3d", "View reports and budgets");
        en.put("login.footer", "© 2026 Kala Kopi Menggoda");
        en.put("login.lupa", "Forgot password?");
        en.put("login.lupa.info", "Contact your administrator to reset your password.");
        en.put("login.wajib", "Username and password are required.");
        en.put("login.memeriksa", "Checking...");

        en.put("login.username", "Username");
        en.put("login.password", "Password");
        en.put("login.username.ph", "e.g. aditya");
        en.put("login.button", "Sign In");
        en.put("login.error.salah", "Invalid username or password, or account is inactive.");
        en.put("login.error.salah.sisa", "Invalid username or password, or account is inactive. Attempts left: %s.");
        en.put("login.error.terkunci", "Too many failed attempts. Try again in %s seconds.");
        en.put("login.error.db", "Failed to connect to database: %s");
        en.put("login.exit", "Exit application?");
        en.put("login.exit.msg", "Your session will end. Make sure all work is saved.");
        en.put("login.yes", "Exit");
        en.put("login.no", "Cancel");

        en.put("sidebar.dashboard", "Dashboard");
        en.put("sidebar.transaksi", "Transactions");
        en.put("sidebar.verifikasi", "Verification");
        en.put("sidebar.penggajian", "Payroll");
        en.put("sidebar.laporan", "Reports");
        en.put("sidebar.anggaran", "Budget");
        en.put("sidebar.rekonsiliasi", "Reconciliation");
        en.put("sidebar.master", "Master Data");
        en.put("sidebar.audit", "Audit");
        en.put("sidebar.keluar", "Sign Out");
        en.put("sidebar.tema", "Theme");
        en.put("sidebar.bahasa", "Language");
        en.put("notif.judul", "Notifications");
        en.put("notif.tombol", "View notifications");

        en.put("komponen.cari", "Search...");
        en.put("komponen.filter", "Filter");
        en.put("komponen.terapkan", "Apply");
        en.put("komponen.simpan", "Save");
        en.put("komponen.batal", "Cancel");
        en.put("komponen.hapus", "Delete");
        en.put("komponen.ubah", "Edit");
        en.put("komponen.tambah", "Add");
        en.put("komponen.koreksi", "Correct");
        en.put("komponen.lihatBukti", "View Proof");
        en.put("komponen.muatUlang", "Reload");
        en.put("komponen.kosong.judul", "No data yet");
        en.put("komponen.kosong.ket", "Added data will appear here.");

        en.put("dashboard.judul", "Dashboard");
        en.put("dashboard.sub", "Monthly financial summary");
        en.put("dashboard.penerimaan", "Income");
        en.put("dashboard.pengeluaran", "Expense");
        en.put("dashboard.selisih", "Balance");
        en.put("dashboard.grafik", "Financial Trend — Last 6 Months");
        en.put("dashboard.transaksiTerbaru", "Recent Transactions");
        en.put("dashboard.sapaan", "Hello, %s");
        en.put("dashboard.subteks", "Welcome back to the financial system.");
        en.put("dashboard.donut", "Income Ratio");
        en.put("dashboard.agenda", "Today's Agenda");
        en.put("dashboard.tabel", "Recent Activity");
        en.put("master.judul", "Master Data");
        en.put("master.sub", "Manage outlets, employees, suppliers, accounts, and users");
        en.put("master.tabGerai", "Outlets");
        en.put("master.tabKaryawan", "Employees");
        en.put("master.tabPemasok", "Suppliers");
        en.put("master.tabAkun", "Accounts");
        en.put("master.tabPengguna", "Users");

        en.put("verif.judul", "Verification & Approval");
        en.put("verif.sub", "Transactions awaiting your approval");
        en.put("verif.seksi", "Approval Queue");
        en.put("verif.verifikasi", "Verify");
        en.put("verif.tolak", "Reject");
        en.put("verif.bukti", "View Proof");
        en.put("verif.massal", "Verify Selected");
        en.put("verif.muat", "Reload");
        en.put("verif.semua", "All");
        en.put("verif.penerimaan", "Income");
        en.put("verif.pengeluaran", "Expense");
        en.put("verif.cari", "Search proof / outlet / submitter");
        en.put("verif.tabMenunggu", "Pending");
        en.put("verif.tabSetuju", "Approved");
        en.put("verif.tabTolak", "Rejected");
        en.put("verif.kpiMenunggu", "Pending Verification");
        en.put("verif.kpiMenungguSub", "in queue");
        en.put("verif.kpiNominal", "Queue Amount");
        en.put("verif.kpiNominalSub", "total value");
        en.put("verif.kpiLuar", "Outside Authority");
        en.put("verif.kpiLuarSub", "cannot approve");
        en.put("verif.kpiPeran", "Your Role");
        en.put("verif.kpiPeranSub", "approval rights");
        en.put("verif.inspektur", "Detail & Decision");
        en.put("verif.fTanggal", "Date");
        en.put("verif.fPengaju", "Submitter / Outlet");
        en.put("verif.fJenis", "Type / Category");
        en.put("verif.fNominal", "Amount");
        en.put("verif.fKet", "Status");
        en.put("verif.fCatatan", "Decision notes / reason");
        en.put("verif.setujui", "Approve");
        en.put("verif.tolakRevisi", "Reject / Revise");
        en.put("verif.kosong", "No transactions awaiting approval.");
        en.put("verif.menunggu", "awaiting approval");


        en.put("trans.judul", "Transactions");
        en.put("trans.sub", "All financial transactions");
        en.put("trans.tambah", "+ Record Transaction");
        en.put("trans.setoran", "Deposit Entry");
        en.put("trans.impor", "Import CSV");
        en.put("trans.koreksi", "Correct");
        en.put("trans.bukti", "View Proof");
        en.put("trans.muat", "Reload");
        en.put("trans.filterStatus", "Filter status");
        en.put("trans.semuaStatus", "All status");
        en.put("trans.tabMasuk", "Inbox");
        en.put("trans.tabMenunggu", "Pending Approval");
        en.put("trans.tabSelesai", "Completed");
        en.put("trans.semua", "All");
        en.put("trans.tabKeluar", "Cash Out");
        en.put("trans.kpiTotal", "Total Transactions");
        en.put("trans.kpiTotalSub", "all status");
        en.put("trans.kpiMasuk", "Cash In");
        en.put("trans.kpiMasukSub", "Cash in");
        en.put("trans.kpiKeluar", "Cash Out");
        en.put("trans.kpiKeluarSub", "Cash out");
        en.put("trans.kpiSaldo", "Net Balance");
        en.put("trans.kpiSaldoSub", "Net balance");
        en.put("trans.kpiSemuaPeriode", "all periods");
        en.put("trans.kpiBulan", "month");
        en.put("trans.formJudul", "New Transaction");
        en.put("trans.fJenis", "Transaction Type");
        en.put("trans.fGerai", "Outlet / Cash Account");
        en.put("trans.fTanggal", "Date");
        en.put("trans.fKategori", "Category");
        en.put("trans.fNominal", "Amount (Rp)");
        en.put("trans.fRef", "Reference / Voucher No.");
        en.put("trans.fKet", "Notes");
        en.put("trans.fBukti", "Transaction Proof");
        en.put("trans.pilihBukti", "Choose File");
        en.put("trans.buktiBelum", "No file selected");
        en.put("trans.fSimpan", "Save Transaction");
        en.put("trans.fBatal", "Cancel / Reset");
        en.put("trans.kosongJudul", "No transactions yet");
        en.put("trans.kosongKet", "Click + Record Transaction to add one.");
        en.put("verif.kosongJudul", "Queue is empty");
        en.put("verif.kosongKet", "All submissions have been reviewed.");

        en.put("trans.cari", "Search voucher no. / outlet");
        en.put("trans.tutupPanel", "Close panel");
        en.put("trans.fNominalWajib", "Amount is required.");
        en.put("trans.fTersimpan", "Saved:");
        en.put("trans.fDiperbarui", "Changes saved.");



        en.put("lapor.judul", "Reports");
        en.put("lapor.sub", "Financial recaps and analysis");
        en.put("lapor.tabKas", "Cash Recap");
        en.put("lapor.tabArus", "Cash Flow");
        en.put("lapor.ekspor", "Export CSV");
        en.put("lapor.cetak", "Print");
        en.put("lapor.periode", "Period");
        en.put("lapor.filter", "Filter");

        en.put("anggaran.judul", "Budget");
        en.put("anggaran.sub", "Manage budget limits and realization");
        en.put("anggaran.pengajuan", "Budget Request");
        en.put("anggaran.buat", "+ Create Budget");
        en.put("anggaran.cari", "Search item / owner");

        en.put("audit.judul", "Audit & Activity Log");
        en.put("audit.sub", "Trail of every data change");
        en.put("audit.total", "Total Logs");
        en.put("audit.ubah", "Data Changes");
        en.put("audit.tinjau", "Needs Review");
        en.put("audit.anomali", "Anomalies");
        en.put("audit.ekspor", "Export Logs");
        en.put("audit.inspektur", "Log Detail");
        en.put("audit.tandai", "Mark as Reviewed");
        en.put("audit.salin", "Copy Detail");

        en.put("rekon.judul", "Reconciliation");
        en.put("rekon.sub", "Match book balance with physical balance");
        en.put("rekon.proses", "Process Reconciliation");
        en.put("rekon.saldoSistem", "System Balance");
        en.put("rekon.saldoFisik", "Physical Balance");
        en.put("rekon.selisih", "Difference");
        en.put("rekon.cocok", "Matched Items");
        en.put("rekon.semua", "All");
        en.put("rekon.matched", "Matched");
        en.put("rekon.unmatched", "Unmatched");
        en.put("rekon.penyesuaian", "Needs Adjustment");
        en.put("rekon.ringkasan", "Session Summary");
        en.put("rekon.tandaiCocok", "Mark Matched");
        en.put("rekon.ajukan", "Request Adjustment");

        en.put("gaji.judul", "Payroll");
        en.put("gaji.sub", "Manage employee payroll per period");
        en.put("gaji.buat", "+ Create Payroll");
        en.put("gaji.slip", "Print Slip");
        en.put("gaji.setujui", "Approve");
        en.put("gaji.bayar", "Mark Paid");
        en.put("gaji.karyawan", "Total Employees");
        en.put("gaji.kotor", "Gross Pay");
        en.put("gaji.potongan", "Total Deductions");
        en.put("gaji.bersih", "Net Pay");
        en.put("gaji.daftar", "Payroll List");

        en.put("kpi.penerimaan", "Income");
        en.put("kpi.pengeluaran", "Expense");
        en.put("kpi.selisih", "Balance");
        en.put("kpi.bulanIni", "this month");
        en.put("kpi.transaksi", "Transactions");

        en.put("status.diterima", "Accepted");
        en.put("status.ditolak", "Rejected");
        en.put("status.menunggu", "Pending Verification");
        en.put("status.draft", "Draft");
        en.put("status.aktif", "Active");
        en.put("status.nonaktif", "Inactive");

        DB.put("id", id);
        DB.put("en", en);
    }

    private static String locale = "id";
    private static final Preferences PREFS =
        Preferences.userNodeForPackage(I18n.class);

    private I18n() { }

    public static String getLocale() { return locale; }

    /** Muat bahasa tersimpan; bawaan Indonesia. */
    public static void muat() {
        locale = PREFS.get("bahasa", "id");
        if (!DB.containsKey(locale)) locale = "id";
    }

    /** Ganti bahasa: "id" atau "en". Simpan ke preferensi pengguna. */
    public static void set(String kode) {
        if (DB.containsKey(kode)) locale = kode;
        PREFS.put("bahasa", locale);
    }

    /** Ambil teks menurut bahasa aktif. Key tak dikenal dikembalikan utamanya. */
    public static String t(String kunci) {
        Map<String, String> m = DB.get(locale);
        if (m == null) return kunci;
        String v = m.get(kunci);
        return v == null ? kunci : v;
    }

    /** Isi %s dengan argumen. */
    public static String tf(String kunci, Object... args) {
        String s = t(kunci);
        for (Object a : args) s = s.replaceFirst("%s", String.valueOf(a));
        return s;
    }
}
