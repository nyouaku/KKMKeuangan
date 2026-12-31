package kkmkeuangan.ui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import kkmkeuangan.dao.PenggunaDAO;
import kkmkeuangan.model.Pengguna;
import kkmkeuangan.util.Theme;

/**
 * Pemeriksa otomatis untuk logika non-visual hasil poles UI.
 * Dijalankan dengan -ea. Keluar dengan kode 1 bila ada assertion gagal.
 */
public class PemeriksaUI {

    public static void main(String[] a) {
        String hanya = a.length > 0 ? a[0] : null;

        if (hanya == null || "--tema".equals(hanya)) ujiTema();
        if (hanya == null || "--ikon".equals(hanya)) ujiIkon();
        if (hanya == null || "--sandi".equals(hanya)) ujiSandi();
        if (hanya == null || "--konfirmasi".equals(hanya)) ujiKonfirmasi();
        if (hanya == null || "--keluar".equals(hanya)) ujiKeluar();
        if (hanya == null || "--db-mati".equals(hanya)) ujiDbMati();
        if (hanya == null || "--tema-tersimpan".equals(hanya)) ujiTemaTersimpan();
        if (hanya == null || "--badge".equals(hanya)) ujiBadge();
        if (hanya == null || "--setoran-campuran".equals(hanya)) ujiSetoranCampuran();
        if (hanya == null || "--tolak".equals(hanya)) ujiAlasanTolak();
        if (hanya == null || "--dialog-setoran".equals(hanya)) ujiDialogSetoran();
        if (hanya == null || "--input-dialog".equals(hanya)) ujiInputDialog();
        if (hanya == null || "--pilih-sandi".equals(hanya)) ujiPilihSandi();
        if (hanya == null || "--verifikasi-aturan".equals(hanya)) ujiAturanVerifikasi();
        if (hanya == null || "--pengaju".equals(hanya)) ujiNamaPengaju();
        if (hanya == null || "--massal".equals(hanya)) ujiVerifikasiMassal();
        if (hanya == null || "--sortir".equals(hanya)) ujiBarisTerpilihSetelahSortir();
        if (hanya == null || "--form-karyawan".equals(hanya)) ujiFormKaryawan();
        if (hanya == null || "--gaji".equals(hanya)) ujiPembacaanGaji();
        if (hanya == null || "--aktifkan".equals(hanya)) ujiAktifkanKembali();
        if (hanya == null || "--cari".equals(hanya)) ujiPencarianTabel();

        System.out.println("OK");
        System.exit(0);   // ada jendela login yang mungkin masih terbuka
    }

    // ---------- Pencarian menyaring baris tabel ----------
    static void ujiPencarianTabel() {
        javax.swing.table.DefaultTableModel m = new javax.swing.table.DefaultTableModel(
            new Object[]{"ID", "Nama"}, 0);
        m.addRow(new Object[]{1, "KKM Gerai Jakarta"});
        m.addRow(new Object[]{2, "KKM Gerai Bogor"});
        m.addRow(new Object[]{3, "Supplier Kopi"});
        javax.swing.JTable t = new javax.swing.JTable(m);
        Komponen.gayaTabel(t);

        javax.swing.JTextField cari = Komponen.pencarianTabel(t);
        cek(t.getRowSorter() != null, "row sorter tidak terpasang");

        cari.setText("bogor");
        cek(t.getRowCount() == 1, "cari 'bogor' harus 1 baris, dapat " + t.getRowCount());
        cek(t.getValueAt(0, 1).toString().contains("Bogor"),
            "baris hasil salah: " + t.getValueAt(0, 1));

        cari.setText("");
        cek(t.getRowCount() == 3, "kosongkan cari harus 3 baris, dapat " + t.getRowCount());

        System.out.println("  cari OK");
    }

    // ---------- Nonaktifkan bisa dibalik ----------
    static void ujiAktifkanKembali() {
        kkmkeuangan.dao.GeraiDAO gerai = new kkmkeuangan.dao.GeraiDAO();
        try {
            java.util.List<kkmkeuangan.model.Gerai> semua = gerai.findAll();
            if (semua.isEmpty()) { System.out.println("  SKIP aktifkan (tidak ada gerai)"); return; }
            kkmkeuangan.model.Gerai g = semua.get(0);
            String statusAsli = g.getStatus();
            try {
                cek(gerai.nonaktifkan(g.getIdGerai()), "nonaktifkan() gagal");

                boolean terlihat = false;
                for (kkmkeuangan.model.Gerai x : gerai.findAktif()) {
                    if (x.getIdGerai() == g.getIdGerai()) { terlihat = true; break; }
                }
                cek(!terlihat, "gerai nonaktif masih muncul di findAktif()");

                cek(gerai.aktifkan(g.getIdGerai()), "aktifkan() gagal / belum ada");
                boolean kembali = false;
                for (kkmkeuangan.model.Gerai x : gerai.findAktif()) {
                    if (x.getIdGerai() == g.getIdGerai()) { kembali = true; break; }
                }
                cek(kembali, "gerai tidak kembali aktif setelah aktifkan()");
                System.out.println("  aktifkan OK (gerai " + g.getIdGerai() + ")");
            } finally {
                // pulihkan status asli apa pun hasilnya
                if (!"Aktif".equals(statusAsli)) gerai.nonaktifkan(g.getIdGerai());
            }
        } catch (java.sql.SQLException e) {
            System.out.println("  SKIP aktifkan (DB tidak tersedia: " + e.getMessage() + ")");
        }
    }

    // ---------- Pembacaan gaji toleran format ribuan ----------
    static void ujiPembacaanGaji() {
        String[][] kasus = {
            {"1500000", "1500000"},
            {"1500000.00", "1500000"},
            {"1.500.000", "1500000"},
            {"Rp 1.500.000", "1500000"},
            {"  2.750.000 ", "2750000"},
        };
        for (String[] k : kasus) {
            java.math.BigDecimal hasil = kkmkeuangan.util.FormatUtil.parseNominal(k[0]);
            cek(hasil.compareTo(new java.math.BigDecimal(k[1])) == 0,
                "gaji '" + k[0] + "' terbaca " + hasil + ", harus " + k[1]);
        }
        // nilai kosong / nol harus ditolak oleh validasi form
        cek(kkmkeuangan.util.FormatUtil.parseNominal("").signum() == 0, "kosong harus 0");
        cek(kkmkeuangan.util.FormatUtil.parseNominal("abc").signum() == 0,
            "bukan angka harus 0");
        System.out.println("  gaji OK");
    }

    // ---------- Form karyawan harus memuat pilihan gerai ----------
    static void ujiFormKaryawan() {
        Pengguna p;
        try {
            p = new PenggunaDAO().cariByUsername("aditya");
        } catch (java.sql.SQLException e) {
            System.out.println("  SKIP form-karyawan (DB tidak tersedia)");
            return;
        }
        if (p == null) { System.out.println("  SKIP form-karyawan (user demo tidak ada)"); return; }

        // Form karyawan kini berupa panel samping, bukan FormDialog.
        // bukaFormUji() membangun form tanpa menampilkan jendela.
        final PanelKaryawan[] panel = {null};
        try {
            SwingUtilities.invokeAndWait(() -> {
                javax.swing.JFrame induk = new javax.swing.JFrame();
                induk.setSize(1200, 720);
                PanelKaryawan pk = new PanelKaryawan(p);
                induk.add(pk);
                pk.bukaFormUji();                    // isi form tanpa menampilkan
                panel[0] = pk;
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        cek(panel[0] != null, "form karyawan tidak terbangun");
        java.awt.Component akar = panel[0].panelFormUji();
        cek(akar != null, "panel form karyawan kosong");

        // harus ada JComboBox berisi gerai aktif ("id - nama")
        java.util.Deque<java.awt.Component> t = new java.util.ArrayDeque<>();
        t.push(akar);
        int comboGerai = 0;
        while (!t.isEmpty()) {
            java.awt.Component c = t.pop();
            if (c instanceof javax.swing.JComboBox) {
                javax.swing.JComboBox<?> cb = (javax.swing.JComboBox<?>) c;
                for (int i = 0; i < cb.getItemCount(); i++) {
                    Object it = cb.getItemAt(i);
                    if (it != null && it.toString().contains(" - ")) { comboGerai++; break; }
                }
            }
            if (c instanceof java.awt.Container)
                for (java.awt.Component a : ((java.awt.Container) c).getComponents()) t.push(a);
        }
        cek(comboGerai >= 1,
            "form karyawan tidak menampilkan pilihan gerai (combo berisi 'id - nama')");
        System.out.println("  form-karyawan OK (combo gerai=" + comboGerai + ")");
    }

    // ---------- Baris terpilih tetap benar setelah tabel di-sortir ----------
    static void ujiBarisTerpilihSetelahSortir() {
        javax.swing.table.DefaultTableModel m = new javax.swing.table.DefaultTableModel(
            new Object[]{"ID", "Nama"}, 0);
        m.addRow(new Object[]{1, "Zebra"});
        m.addRow(new Object[]{2, "Apel"});
        m.addRow(new Object[]{3, "Mangga"});
        javax.swing.JTable t = new javax.swing.JTable(m);
        Komponen.gayaTabel(t);

        t.getRowSorter().toggleSortOrder(1);   // sortir kolom Nama naik
        cek("Apel".equals(t.getValueAt(0, 1)), "sortir tidak bekerja");

        // klik baris pertama (= Apel, id 2)
        t.setRowSelectionInterval(0, 0);

        int viewBaris = t.getSelectedRow();
        int idSalah = (int) m.getValueAt(viewBaris, 0);            // cara lama
        int idBenar = (int) m.getValueAt(t.convertRowIndexToModel(viewBaris), 0); // cara baru

        cek(idSalah == 1, "asumsi uji: cara lama harus salah (dapat " + idSalah + ")");
        cek(idBenar == 2, "id baris terpilih seharusnya 2, dapat " + idBenar);

        // helper yang dipakai panel harus mengembalikan indeks model
        cek(Komponen.barisModel(t, t.getSelectedRow()) == 1,
            "Komponen.barisModel salah: " + Komponen.barisModel(t, t.getSelectedRow()));

        System.out.println("  sortir OK (cara lama id=" + idSalah
            + ", cara benar id=" + idBenar + ")");
    }

    // ---------- Verifikasi massal: hanya baris berwenang yang diproses ----------
    static void ujiVerifikasiMassal() {
        Pengguna staf = new Pengguna();
        staf.setIdPengguna(2);
        staf.setPeran("Staf Keuangan");

        java.util.List<kkmkeuangan.model.Transaksi> baris = new java.util.ArrayList<>();
        // 1. milik orang lain, kecil -> boleh
        baris.add(tx(1, 3, "Penerimaan", "100000"));
        // 2. pengajuan sendiri -> RB-07, tolak
        baris.add(tx(2, 2, "Penerimaan", "100000"));
        // 3. pengeluaran besar milik orang lain -> RB-08, tolak
        baris.add(tx(3, 3, "Pengeluaran", "6000000"));

        kkmkeuangan.service.AturanVerifikasi.Pemilihan p =
            kkmkeuangan.service.AturanVerifikasi.saring(baris, staf);

        cek(p.boleh.size() == 1, "harus 1 yang boleh, dapat " + p.boleh.size());
        cek(p.boleh.get(0).getIdTransaksi() == 1, "yang boleh harus id 1");
        cek(p.ditolak.size() == 2, "harus 2 yang ditolak, dapat " + p.ditolak.size());

        System.out.println("  massal OK (boleh=" + p.boleh.size()
            + ", ditolak=" + p.ditolak.size() + ")");
    }

    static kkmkeuangan.model.Transaksi tx(int id, int idPengaju, String jenis, String jumlah) {
        kkmkeuangan.model.Transaksi t = new kkmkeuangan.model.Transaksi();
        t.setIdTransaksi(id);
        t.setIdPengguna(idPengaju);
        t.setJenis(jenis);
        t.setJumlah(new java.math.BigDecimal(jumlah));
        return t;
    }

    // ---------- Kolom pengaju terisi dari JOIN ----------
    static void ujiNamaPengaju() {
        try {
            java.util.List<kkmkeuangan.model.Transaksi> semua =
                new kkmkeuangan.dao.TransaksiDAO().findAll(null, null);
            if (semua.isEmpty()) {
                System.out.println("  SKIP pengaju (tidak ada transaksi)");
                return;
            }
            int terisi = 0;
            for (kkmkeuangan.model.Transaksi t : semua) {
                if (t.getNamaPengguna() != null && !t.getNamaPengguna().isBlank()) terisi++;
            }
            cek(terisi == semua.size(),
                "hanya " + terisi + "/" + semua.size()
                    + " transaksi punya nama pengaju (JOIN pengguna gagal?)");
            System.out.println("  pengaju OK (" + terisi + " baris)");
        } catch (java.sql.SQLException e) {
            System.out.println("  SKIP pengaju (DB tidak tersedia: " + e.getMessage() + ")");
        }
    }

    // ---------- Aturan verifikasi: RB-07, RB-08, total ringkasan ----------
    static void ujiAturanVerifikasi() {
        Pengguna staf = new Pengguna();
        staf.setIdPengguna(2);
        staf.setPeran("Staf Keuangan");

        // RB-07: pengaju tidak boleh menyetujui pengajuannya sendiri
        cek(!kkmkeuangan.service.AturanVerifikasi.bolehSetujui(staf, 2, "Penerimaan",
                new java.math.BigDecimal("100000")),
            "RB-07: staf menyetujui pengajuannya sendiri harusnya ditolak");
        cek(kkmkeuangan.service.AturanVerifikasi.bolehSetujui(staf, 3, "Penerimaan",
                new java.math.BigDecimal("100000")),
            "staf menyetujui pengajuan orang lain harusnya boleh");

        // RB-08: pengeluaran > 5 juta hanya Pemilik
        cek(!kkmkeuangan.service.AturanVerifikasi.bolehSetujui(staf, 3, "Pengeluaran",
                new java.math.BigDecimal("6000000")),
            "RB-08: staf menyetujui pengeluaran 6 juta harusnya ditolak");
        cek(kkmkeuangan.service.AturanVerifikasi.bolehSetujui(staf, 3, "Pengeluaran",
                new java.math.BigDecimal("5000000")),
            "RB-08: tepat 5 juta boleh (batasnya 'melebihi')");

        Pengguna pemilik = new Pengguna();
        pemilik.setIdPengguna(2);
        pemilik.setPeran("Pemilik");
        cek(kkmkeuangan.service.AturanVerifikasi.bolehSetujui(pemilik, 3, "Pengeluaran",
                new java.math.BigDecimal("6000000")),
            "RB-08: Pemilik harus boleh menyetujui pengeluaran besar");
        cek(!kkmkeuangan.service.AturanVerifikasi.bolehSetujui(pemilik, 2, "Pengeluaran",
                new java.math.BigDecimal("6000000")),
            "RB-07 tetap berlaku untuk Pemilik");

        // alasan penolakan yang ditampilkan untuk UI
        cek(kkmkeuangan.service.AturanVerifikasi.alasanTolak(staf, 2, "Penerimaan",
                new java.math.BigDecimal("100000")).contains("RB-07"),
            "alasan RB-07 tidak menyebut kodenya");
        cek(kkmkeuangan.service.AturanVerifikasi.alasanTolak(staf, 3, "Pengeluaran",
                new java.math.BigDecimal("6000000")).contains("RB-08"),
            "alasan RB-08 tidak menyebut kodenya");
        cek(kkmkeuangan.service.AturanVerifikasi.alasanTolak(pemilik, 3, "Penerimaan",
                new java.math.BigDecimal("100000")) == null,
            "yang boleh menyetujui tidak boleh punya alasan penolakan");

        System.out.println("  verifikasi-aturan OK");
    }

    // ---------- Dialog pilih dari daftar + dialog sandi ----------
    static void ujiPilihSandi() {
        // pilihDialog: batal -> null, pilih -> nilai
        final String[] pilihBatal = {"BUKAN_NULL"};
        Thread tutup = new Thread(() -> {
            try { Thread.sleep(500); } catch (InterruptedException e) { return; }
            SwingUtilities.invokeLater(() -> tutupSemuaDialog());
        });
        tutup.setDaemon(true);
        tutup.start();
        SwingUtilities.invokeLater(() -> pilihBatal[0] = Komponen.pilihDialog(
            null, "Pilih Bukti", "Pilih berkas:", new String[]{"a.pdf", "b.pdf"}));
        tunggu(() -> !"BUKAN_NULL".equals(pilihBatal[0]), 5000);
        cek(pilihBatal[0] == null, "batal pilihDialog harus null");

        // pilihDialog: memilih item pertama harus mengembalikan item itu
        final String[] pilihOk = {null};
        Thread tekan = new Thread(() -> {
            try { Thread.sleep(500); } catch (InterruptedException e) { return; }
            SwingUtilities.invokeLater(() -> {
                for (java.awt.Window w : java.awt.Window.getWindows()) {
                    if (!(w instanceof javax.swing.JDialog) || !w.isVisible()) continue;
                    javax.swing.JComboBox<?> cb = cariCombo(w);
                    if (cb != null) cb.setSelectedIndex(1);
                    javax.swing.JButton ok = cariTombol(w, "Buka", "Pilih", "Simpan", "OK");
                    if (ok != null) ok.doClick();
                }
            });
        });
        tekan.setDaemon(true);
        tekan.start();
        SwingUtilities.invokeLater(() -> pilihOk[0] = Komponen.pilihDialog(
            null, "Pilih Bukti", "Pilih berkas:", new String[]{"a.pdf", "b.pdf"}));
        tunggu(() -> pilihOk[0] != null, 5000);
        cek("b.pdf".equals(pilihOk[0]), "item terpilih salah: " + pilihOk[0]);

        // inputSandiDialog: field harus JPasswordField, bukan JTextField biasa
        final boolean[] pakaiPassword = {false};
        Thread cekSandi = new Thread(() -> {
            try { Thread.sleep(500); } catch (InterruptedException e) { return; }
            SwingUtilities.invokeLater(() -> {
                for (java.awt.Window w : java.awt.Window.getWindows()) {
                    if (!(w instanceof javax.swing.JDialog) || !w.isVisible()) continue;
                    pakaiPassword[0] = cariPasswordField(w) != null;
                    tutupSemuaDialog();
                }
            });
        });
        cekSandi.setDaemon(true);
        cekSandi.start();
        final String[] sandi = {"BUKAN_NULL"};
        SwingUtilities.invokeLater(() -> sandi[0] = Komponen.inputSandiDialog(
            null, "Reset Password", "Kata sandi baru untuk Budi:"));
        tunggu(() -> !"BUKAN_NULL".equals(sandi[0]), 5000);
        cek(pakaiPassword[0], "dialog sandi tidak memakai JPasswordField");
        cek(sandi[0] == null, "batal dialog sandi harus null");

        System.out.println("  pilih-sandi OK");
    }

    static void tutupSemuaDialog() {
        for (java.awt.Window w : java.awt.Window.getWindows()) {
            if (w instanceof javax.swing.JDialog && w.isVisible()) {
                w.dispatchEvent(new java.awt.event.WindowEvent(
                    w, java.awt.event.WindowEvent.WINDOW_CLOSING));
            }
        }
    }

    static javax.swing.JComboBox<?> cariCombo(java.awt.Component akar) {
        java.util.Deque<java.awt.Component> t = new java.util.ArrayDeque<>();
        t.push(akar);
        while (!t.isEmpty()) {
            java.awt.Component c = t.pop();
            if (c instanceof javax.swing.JComboBox) return (javax.swing.JComboBox<?>) c;
            if (c instanceof java.awt.Container)
                for (java.awt.Component a : ((java.awt.Container) c).getComponents()) t.push(a);
        }
        return null;
    }

    static javax.swing.JPasswordField cariPasswordField(java.awt.Component akar) {
        java.util.Deque<java.awt.Component> t = new java.util.ArrayDeque<>();
        t.push(akar);
        while (!t.isEmpty()) {
            java.awt.Component c = t.pop();
            if (c instanceof javax.swing.JPasswordField) return (javax.swing.JPasswordField) c;
            if (c instanceof java.awt.Container)
                for (java.awt.Component a : ((java.awt.Container) c).getComponents()) t.push(a);
        }
        return null;
    }

    // ---------- Dialog input satu baris ----------
    static void ujiInputDialog() {
        // kontrak 1: batal (Escape/tutup) mengembalikan null
        final String[] hasilBatal = {"BUKAN_NULL"};
        Thread penutup = new Thread(() -> {
            try { Thread.sleep(600); } catch (InterruptedException e) { return; }
            SwingUtilities.invokeLater(() -> {
                for (java.awt.Window w : java.awt.Window.getWindows()) {
                    if (w instanceof javax.swing.JDialog && w.isVisible()) {
                        w.dispatchEvent(new java.awt.event.WindowEvent(
                            w, java.awt.event.WindowEvent.WINDOW_CLOSING));
                    }
                }
            });
        });
        penutup.setDaemon(true);
        penutup.start();
        SwingUtilities.invokeLater(() -> hasilBatal[0] =
            Komponen.inputDialog(null, "Uji", "Isi sesuatu:", "teks awal"));
        tunggu(() -> !"BUKAN_NULL".equals(hasilBatal[0]), 5000);
        cek(hasilBatal[0] == null, "batal harus null, dapat: " + hasilBatal[0]);

        // kontrak 2: nilai awal terisi, dan isi terkirim apa adanya
        final String[] hasilOk = {null};
        Thread isi = new Thread(() -> {
            try { Thread.sleep(600); } catch (InterruptedException e) { return; }
            SwingUtilities.invokeLater(() -> {
                for (java.awt.Window w : java.awt.Window.getWindows()) {
                    if (!(w instanceof javax.swing.JDialog) || !w.isVisible()) continue;
                    javax.swing.JTextField tf = cariTextField(w);
                    if (tf != null) {
                        cek("teks awal".equals(tf.getText()),
                            "nilai awal tidak terisi: '" + tf.getText() + "'");
                        tf.setText("nilai baru");
                        // tekan tombol OK lewat tombol default
                        javax.swing.JButton ok = cariTombol(w, "Simpan", "OK", "Ya");
                        if (ok != null) ok.doClick();
                    }
                }
            });
        });
        isi.setDaemon(true);
        isi.start();
        SwingUtilities.invokeLater(() -> hasilOk[0] =
            Komponen.inputDialog(null, "Uji", "Isi sesuatu:", "teks awal"));
        tunggu(() -> hasilOk[0] != null, 5000);
        cek("nilai baru".equals(hasilOk[0]), "nilai tidak terkirim: " + hasilOk[0]);

        System.out.println("  input-dialog OK");
    }

    static javax.swing.JTextField cariTextField(java.awt.Component akar) {
        java.util.Deque<java.awt.Component> t = new java.util.ArrayDeque<>();
        t.push(akar);
        while (!t.isEmpty()) {
            java.awt.Component c = t.pop();
            if (c instanceof javax.swing.JTextField) return (javax.swing.JTextField) c;
            if (c instanceof java.awt.Container)
                for (java.awt.Component a : ((java.awt.Container) c).getComponents()) t.push(a);
        }
        return null;
    }

    static javax.swing.JButton cariTombol(java.awt.Component akar, String... teks) {
        java.util.Deque<java.awt.Component> t = new java.util.ArrayDeque<>();
        t.push(akar);
        while (!t.isEmpty()) {
            java.awt.Component c = t.pop();
            if (c instanceof javax.swing.JButton) {
                for (String s : teks)
                    if (s.equalsIgnoreCase(((javax.swing.JButton) c).getText()))
                        return (javax.swing.JButton) c;
            }
            if (c instanceof java.awt.Container)
                for (java.awt.Component a : ((java.awt.Container) c).getComponents()) t.push(a);
        }
        return null;
    }

    // ---------- Dialog setoran: dua kolom, tinggi wajar ----------
    static void ujiDialogSetoran() {
        Pengguna p;
        try {
            p = new PenggunaDAO().cariByUsername("kgjakarta");
        } catch (java.sql.SQLException e) {
            System.out.println("  SKIP dialog-setoran (DB tidak tersedia)");
            return;
        }
        if (p == null) { System.out.println("  SKIP dialog-setoran (user demo tidak ada)"); return; }

        final javax.swing.JDialog[] d = {null};
        try {
            SwingUtilities.invokeAndWait(() -> {
                javax.swing.JFrame induk = new javax.swing.JFrame();
                induk.setSize(1200, 720);
                DialogTransaksi dt = new DialogTransaksi(
                    new kkmkeuangan.dao.TransaksiDAO(), p, true, null);
                d[0] = dt.bangun(induk);
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        cek(d[0] != null, "dialog tidak terbangun");

        int jumlahField = 0;
        int jumlahPanelDuaKolom = 0;
        java.util.Deque<java.awt.Component> tumpukan = new java.util.ArrayDeque<>();
        tumpukan.push(d[0]);
        while (!tumpukan.isEmpty()) {
            java.awt.Component c = tumpukan.pop();
            if (c instanceof javax.swing.JTextField) jumlahField++;
            if (c instanceof javax.swing.JComboBox) jumlahField++;
            if (c instanceof javax.swing.JPanel) {
                javax.swing.JPanel pnl = (javax.swing.JPanel) c;
                // baris dua kolom = GridBagLayout dengan 2 label + 2 input
                if (pnl.getLayout() instanceof java.awt.GridBagLayout
                        && pnl.getComponentCount() == 4) {
                    int label = 0, input = 0;
                    for (java.awt.Component anak : pnl.getComponents()) {
                        if (anak instanceof javax.swing.JLabel) label++;
                        if (anak instanceof javax.swing.JTextField
                                || anak instanceof javax.swing.JComboBox) input++;
                    }
                    if (label == 2 && input == 2) jumlahPanelDuaKolom++;
                }
            }
            if (c instanceof java.awt.Container) {
                for (java.awt.Component anak : ((java.awt.Container) c).getComponents()) {
                    tumpukan.push(anak);
                }
            }
        }
        cek(jumlahField >= 6, "field input terlalu sedikit: " + jumlahField);
        cek(jumlahPanelDuaKolom >= 1,
            "tidak ada baris dua kolom; dialog setoran tetap satu kolom");

        // tinggi dialog harus berkurang dibanding versi satu kolom (820 px)
        cek(d[0].getHeight() <= 800,
            "dialog setoran terlalu tinggi: " + d[0].getHeight());
        System.out.println("  dialog-setoran OK (field=" + jumlahField
            + ", baris2kolom=" + jumlahPanelDuaKolom + ", tinggi=" + d[0].getHeight() + ")");
    }

    // ---------- Metode bayar setoran campuran ----------
    static void ujiSetoranCampuran() {
        // tunai + non-tunai harus tercatat Campuran, bukan Tunai
        cek("Campuran".equals(Komponen.metodeBayarSetoran(
                new java.math.BigDecimal("100000"), new java.math.BigDecimal("50000"))),
            "tunai+non-tunai harus Campuran");
        cek("Tunai".equals(Komponen.metodeBayarSetoran(
                new java.math.BigDecimal("100000"), java.math.BigDecimal.ZERO)),
            "hanya tunai harus Tunai");
        cek("QRIS".equals(Komponen.metodeBayarSetoran(
                java.math.BigDecimal.ZERO, new java.math.BigDecimal("50000"))),
            "hanya non-tunai harus QRIS");
        cek("Tunai".equals(Komponen.metodeBayarSetoran(
                java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO)),
            "kosong harus Tunai (bawaan)");
        System.out.println("  setoran-campuran OK");
    }

    // ---------- Alasan penolakan tersimpan ----------
    static void ujiAlasanTolak() {
        kkmkeuangan.dao.TransaksiDAO dao = new kkmkeuangan.dao.TransaksiDAO();
        // kontrak 1: alasan kosong ditolak sebelum menyentuh DB
        try {
            dao.tolak(-1, "   ");
            cek(false, "tolak() menerima alasan kosong");
        } catch (IllegalArgumentException diharapkan) {
            // benar
        } catch (java.sql.SQLException e) {
            cek(false, "tolak() melempar SQLException sebelum validasi: " + e.getMessage());
        }
        // kontrak 2: alasan benar-benar tersimpan dan status berubah
        final int[] idUji = {-1};
        try {
            java.util.List<kkmkeuangan.model.Transaksi> tunggu = dao.findMenungguVerifikasi();
            if (tunggu.isEmpty()) {
                System.out.println("  SKIP tolak-persist (tidak ada transaksi menunggu)");
                return;
            }
            int id = tunggu.get(0).getIdTransaksi();
            idUji[0] = id;
            String alasan = "Uji otomatis " + System.nanoTime();
            cek(dao.tolak(id, alasan), "tolak() mengembalikan false");

            kkmkeuangan.model.Transaksi sesudah = dao.findById(id);
            cek("Ditolak".equals(sesudah.getStatus()),
                "status tidak menjadi Ditolak: " + sesudah.getStatus());

            boolean tercatat = false;
            for (kkmkeuangan.model.RiwayatAksi r
                    : new kkmkeuangan.dao.RiwayatAksiDAO().findByEntitas("transaksi", id, 20)) {
                if (r.getAksi() != null && r.getAksi().contains(alasan)) { tercatat = true; break; }
            }
            cek(tercatat, "alasan penolakan tidak tercatat di riwayat_aksi");

            System.out.println("  tolak-persist OK");
        } catch (java.sql.SQLException e) {
            System.out.println("  SKIP tolak-persist (DB tidak tersedia: " + e.getMessage() + ")");
        } finally {
            // selalu pulihkan, termasuk saat assertion gagal di tengah
            if (idUji[0] > 0) {
                try {
                    dao.updateStatus(idUji[0], "Menunggu Verifikasi");
                } catch (java.sql.SQLException e) {
                    System.out.println("  PERINGATAN: gagal memulihkan status transaksi "
                        + idUji[0] + ": " + e.getMessage());
                }
            }
        }
    }

    // ---------- Badge status di tabel ----------
    static void ujiBadge() {
        Theme.terang();
        javax.swing.JTable tbl = new javax.swing.JTable(new Object[][]{
            {"Menunggu Verifikasi"}, {"Terverifikasi"}, {"Ditolak"}}, new Object[]{"Status"});
        Komponen.gayaTabel(tbl);
        Komponen.rendererBadge(tbl, 0);

        javax.swing.table.TableCellRenderer r = tbl.getCellRenderer(0, 0);
        cek(r != null, "renderer kolom status tidak terpasang");

        final javax.swing.JTable[] ref = {tbl};
        cek(new javax.swing.table.DefaultTableCellRenderer().getClass() != r.getClass()
                || r instanceof Komponen.RendererBadge,
            "renderer badge bukan tipe yang diharapkan: " + r.getClass().getName());

        // semua status harus menghasilkan komponen berisi teks aslinya
        for (Object[] row : new Object[][]{{"Menunggu Verifikasi"}, {"Terverifikasi"}, {"Ditolak"}}) {
            java.awt.Component c = r.getTableCellRendererComponent(
                tbl, row[0], false, false, 0, 0);
            String teks = (c instanceof javax.swing.JLabel)
                ? ((javax.swing.JLabel) c).getText() : "";
            cek(teks.equals(row[0]), "teks badge salah: '" + teks + "'");
        }

        // saat baris terpilih, latar harus tetap opaque agar seleksi terlihat
        java.awt.Component dipilih = r.getTableCellRendererComponent(
            tbl, "Ditolak", true, true, 2, 0);
        cek(dipilih.isOpaque(), "badge harus opaque agar warnanya tergambar");

        // lebarKolom harus mematikan auto-resize dan mengatur lebar
        javax.swing.JTable t2 = new javax.swing.JTable(new Object[][]{{"a", "b"}}, new Object[]{"1", "2"});
        Komponen.gayaTabel(t2);
        cek(t2.getAutoResizeMode() != javax.swing.JTable.AUTO_RESIZE_OFF,
            "sebelum lebarKolom auto-resize harus menyala");
        Komponen.lebarKolom(t2, 90, 160);
        cek(t2.getAutoResizeMode() == javax.swing.JTable.AUTO_RESIZE_OFF,
            "auto-resize tidak mati setelah lebarKolom");
        cek(t2.getColumnModel().getColumn(1).getPreferredWidth() == 160,
            "lebar kolom ke-2 salah: " + t2.getColumnModel().getColumn(1).getPreferredWidth());

        // lebarKolom tidak menimpa kolom yang disembunyikan (maxWidth 0)
        javax.swing.JTable t3 = new javax.swing.JTable(new Object[][]{{"a", "b", "c"}},
            new Object[]{"id", "nama", "status"});
        Komponen.gayaTabel(t3);
        t3.getColumnModel().getColumn(0).setMinWidth(0);
        t3.getColumnModel().getColumn(0).setMaxWidth(0);
        t3.getColumnModel().getColumn(0).setWidth(0);
        Komponen.lebarKolom(t3, 90, 120, 140);
        cek(t3.getColumnModel().getColumn(0).getMaxWidth() == 0,
            "kolom tersembunyi muncul kembali: maxWidth="
                + t3.getColumnModel().getColumn(0).getMaxWidth());

        System.out.println("  badge OK");
    }

    // ---------- Tema tersimpan bertahan melewati login ----------
    static void ujiTemaTersimpan() {
        Pengguna p;
        try {
            p = new PenggunaDAO().cariByUsername("aditya");
        } catch (java.sql.SQLException e) {
            System.out.println("  SKIP tema-tersimpan (DB tidak tersedia)");
            return;
        }
        if (p == null) { System.out.println("  SKIP tema-tersimpan (user demo tidak ada)"); return; }

        final String asli = java.util.prefs.Preferences
            .userNodeForPackage(Theme.class).get("tema", "terang");
        try {
            // 1. pengguna memilih gelap, lalu keluar
            Theme.gelap();
            Theme.simpan();
            cek(Theme.isGelap(), "tema gelap tidak aktif setelah disimpan");

            // 2. layar login selalu terang, dan tidak menimpa preferensi
            Main login = new Main();
            cek(!Theme.isGelap(), "login harus terang");
            login.dispose();
            cek("gelap".equals(java.util.prefs.Preferences
                    .userNodeForPackage(Theme.class).get("tema", "")),
                "preferensi gelap tertimpa oleh layar login");
            cek(Main.preferensiTemaUji().equals("gelap"),
                "preferensi gelap tertimpa oleh konstruktor Main");

            // 2b. keluar dari sesi tidak boleh menimpa preferensi tema
            Main.kembaliKeLogin();
            SwingUtilities.invokeAndWait(() -> { });
            cek("gelap".equals(Main.preferensiTemaUji()),
                "kembaliKeLogin menimpa preferensi tema menjadi terang");
            for (java.awt.Window w : java.awt.Window.getWindows()) {
                if (w instanceof Main) w.dispose();
            }

            // 3. membuka Dashboard memuat preferensi tersimpan -> gelap
            final Dashboard[] d = {null};
            final boolean[] gelapDiDashboard = {false};
            SwingUtilities.invokeAndWait(() -> {
                d[0] = new Dashboard(p);
                gelapDiDashboard[0] = Theme.isGelap();
            });
            cek(gelapDiDashboard[0], "Dashboard tidak memuat tema gelap tersimpan");
            cek(Theme.BG.equals(UIManager.getColor("Panel.background")),
                "UIManager tidak ikut tema gelap tersimpan");
            d[0].dispose();
            System.out.println("  tema-tersimpan OK");
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            java.util.prefs.Preferences pr =
                java.util.prefs.Preferences.userNodeForPackage(Theme.class);
            pr.put("tema", asli);
            if ("gelap".equals(asli)) Theme.gelap(); else Theme.terang();
        }
    }

    // ---------- Task 5 ----------
    static void ujiDbMati() {
        // Uji ini hanya bermakna bila basis data memang tidak dapat dihubungi.
        try (java.sql.Connection c = kkmkeuangan.util.Database.get()) {
            System.out.println("  SKIP db-mati (DB sedang berjalan)");
            return;
        } catch (Exception diharapkan) { /* DB mati: lanjutkan uji */ }
        final Main[] m = {null};
        final String[] pesan = {""};
        final boolean[] terbuka = {false};
        try {
            SwingUtilities.invokeAndWait(() -> {
                m[0] = new Main();
                m[0].setVisible(true);
                m[0].isiLoginUntukUji("aditya", "demo123");
            });
            SwingUtilities.invokeAndWait(m[0]::prosesLoginUji);
            long batas = System.currentTimeMillis() + 8000;
            while (System.currentTimeMillis() < batas) {
                final String[] p = {""};
                SwingUtilities.invokeAndWait(() -> p[0] = m[0].pesanLoginUntukUji());
                if (p[0].startsWith("Gagal terhubung")) { pesan[0] = p[0]; break; }
                try { Thread.sleep(100); } catch (InterruptedException e) { break; }
            }
            SwingUtilities.invokeAndWait(() -> terbuka[0] = m[0].isVisible());
            cek(pesan[0].startsWith("Gagal terhubung"),
                "pesan aktual: '" + pesan[0] + "'");
            cek(terbuka[0], "jendela login tertutup padahal DB gagal");
            System.out.println("  db-mati OK (" + pesan[0] + ")");
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            if (m[0] != null) SwingUtilities.invokeLater(m[0]::dispose);
        }
    }

    // ---------- Task 1 ----------
    static void ujiTema() {
        Theme.terang();
        Theme.terapkanUIManager();
        cek(Theme.BG.equals(UIManager.getColor("Panel.background")),
            "Panel.background != Theme.BG: " + UIManager.getColor("Panel.background"));
        cek(Theme.CARD.equals(UIManager.getColor("OptionPane.background")),
            "OptionPane.background != Theme.CARD");
        cek(Theme.TEXT.equals(UIManager.getColor("OptionPane.messageForeground")),
            "messageForeground != Theme.TEXT");
        cek(Theme.CARD.equals(UIManager.getColor("TextField.background")),
            "TextField.background != Theme.CARD");

        Theme.gelap();
        Theme.terapkanUIManager();
        cek(Theme.BG.equals(UIManager.getColor("Panel.background")),
            "tema gelap tidak diterapkan pada Panel.background");
        cek(!new java.awt.Color(240, 243, 246).equals(UIManager.getColor("Panel.background")),
            "warna terang tersisa setelah gelap");

        Theme.terang();
        Theme.simpan();
        System.out.println("  tema OK");
    }

    // ---------- Task 2 ----------
    static void ujiIkon() {
        for (Ikon.Jenis j : new Ikon.Jenis[]{Ikon.Jenis.MATA, Ikon.Jenis.MATA_CORET,
                Ikon.Jenis.KOPI, Ikon.Jenis.ARSIP}) {
            Ikon ik = new Ikon(j, 32, java.awt.Color.BLACK);
            java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(
                32, 32, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            ik.paintIcon(null, img.getGraphics(), 0, 0);
            int nonTransparan = 0;
            for (int x = 0; x < 32; x++) for (int y = 0; y < 32; y++)
                if ((img.getRGB(x, y) >>> 24) != 0) nonTransparan++;
            cek(nonTransparan > 20, "Ikon " + j + " kosong (" + nonTransparan + " piksel)");
        }
        System.out.println("  ikon OK");
    }

    // ---------- Task 3 ----------
    static void ujiSandi() {
        KolomSandi ks = new KolomSandi(16);
        ks.setText("rahasia");
        cek("rahasia".equals(ks.teks()), "teks() salah: " + ks.teks());
        cek(ks.field().getEchoChar() != 0, "awal harus tersembunyi");
        ks.tampilkanSandi(true);
        cek(ks.field().getEchoChar() == 0, "tampilkanSandi(true) gagal");
        ks.tampilkanSandi(false);
        cek(ks.field().getEchoChar() != 0, "tampilkanSandi(false) gagal");

        KolomSandi panjang = new KolomSandi(16);
        panjang.setText("kata-sandi-sangat-panjang-1234567890");
        panjang.field().setSize(320, 38);
        panjang.field().doLayout();
        java.awt.Insets ins = panjang.field().getInsets();
        cek(ins.right >= 34, "padding kanan < 34, ikon akan menutup teks: " + ins.right);
        cek(ins.right < 48, "padding kanan berlebihan: " + ins.right);
        System.out.println("  sandi OK");
    }

    // ---------- Task 4 ----------
    static void ujiKonfirmasi() {
        Theme.terang();
        Theme.terapkanUIManager();
        final boolean[] hasil = {true};
        final boolean[] selesai = {false};
        SwingUtilities.invokeLater(() -> {
            hasil[0] = Komponen.konfirmasi(null, "Uji", "Pesan uji", "Ya", "Batal", false);
            selesai[0] = true;
        });
        // tutup dialog dari thread lain (bukan EDT, karena EDT terblokir modal)
        Thread penutup = new Thread(() -> {
            try { Thread.sleep(700); } catch (InterruptedException ex) { return; }
            SwingUtilities.invokeLater(() -> {
                for (java.awt.Window w : java.awt.Window.getWindows()) {
                    if (w instanceof javax.swing.JDialog && w.isVisible()) {
                        w.dispatchEvent(new java.awt.event.WindowEvent(
                            w, java.awt.event.WindowEvent.WINDOW_CLOSING));
                    }
                }
            });
        });
        penutup.setDaemon(true);
        penutup.start();
        tunggu(() -> selesai[0], 5000);
        cek(selesai[0], "dialog tidak pernah tertutup");
        cek(!hasil[0], "tutup lewat X harus mengembalikan false");
        System.out.println("  konfirmasi OK");
    }

    static void tunggu(java.util.function.BooleanSupplier syarat, long batasMs) {
        long akhir = System.currentTimeMillis() + batasMs;
        while (!syarat.getAsBoolean() && System.currentTimeMillis() < akhir) {
            try { Thread.sleep(50); } catch (InterruptedException e) { return; }
        }
        cek(syarat.getAsBoolean(), "batas waktu tunggu " + batasMs + " ms terlampaui");
    }

    // ---------- Task 6 ----------
    static void ujiKeluar() {
        Pengguna p;
        try {
            p = new PenggunaDAO().cariByUsername("aditya");
        } catch (java.sql.SQLException e) {
            System.out.println("  SKIP Task 6 (DB tidak tersedia: " + e.getMessage() + ")");
            return;
        }
        if (p == null) {
            System.out.println("  SKIP Task 6 (user demo aditya tidak ada)");
            return;
        }
        final Dashboard[] d = {null};
        try {
            SwingUtilities.invokeAndWait(() -> d[0] = new Dashboard(p));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        d[0].setVisible(true);
        int sebelum = d[0].jumlahKonten();
        cek(sebelum > 0, "konten awal kosong");

        Thread penutup = new Thread(() -> {
            try { Thread.sleep(700); } catch (InterruptedException ex) { return; }
            SwingUtilities.invokeLater(() -> {
                for (java.awt.Window w : java.awt.Window.getWindows()) {
                    if (w instanceof javax.swing.JDialog && w.isVisible()) {
                        w.dispatchEvent(new java.awt.event.WindowEvent(
                            w, java.awt.event.WindowEvent.WINDOW_CLOSING));
                    }
                }
            });
        });
        penutup.setDaemon(true);
        penutup.start();

        // bukaMenu memblokir EDT selama dialog modal tampil -> jalankan async
        SwingUtilities.invokeLater(() -> d[0].bukaMenu("Keluar"));
        try { penutup.join(5000); } catch (InterruptedException ex) { }
        try { Thread.sleep(400); } catch (InterruptedException ex) { }

        cek(d[0].jumlahKonten() == sebelum,
            "konten berubah setelah Batal: " + d[0].jumlahKonten() + " != " + sebelum);
        cek(d[0].isVisible(), "dashboard tertutup padahal Batal");
        d[0].dispose();
        System.out.println("  keluar OK");
    }

    // ---------- util ----------
    static void cek(boolean syarat, String pesan) {
        if (!syarat) throw new AssertionError(pesan);
    }
}
