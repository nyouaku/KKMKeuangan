package kkmkeuangan.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import kkmkeuangan.util.Database;

/**
 * Pengaturan koneksi basis data untuk mode hybrid (online/offline).
 *
 * <p>Beberapa profil koneksi disimpan di {@code db.properties}:
 * <pre>
 *   db.profil=&lt;nama profil aktif&gt;
 *   db.profil.&lt;nama&gt;.url=jdbc:mysql://host:port/kkm_keuangan?...
 *   db.profil.&lt;nama&gt;.user=...
 *   db.profil.&lt;nama&gt;.pass=...
 * </pre>
 * Kunci lama {@code db.url/db.user/db.pass} tetap dibaca sebagai profil
 * "Utama" agar konfigurasi lama tidak hilang.
 */
public final class PengaturanDatabase {

    private static final String AWALAN = "db.profil.";
    private static final String KUNCI_AKTIF = "db.profil";

    private PengaturanDatabase() { }

    // ------------------------------------------------------------ baca/tulis
    /** Lokasi berkas konfigurasi yang dibaca dan ditulis. */
    public static File berkas() {
        return Database.berkasKonfigurasi();
    }

    /** Semua profil tersimpan (nama -> url/user/pass). */
    public static Map<String, Properties> semuaProfil() {
        Map<String, Properties> hasil = new LinkedHashMap<>();
        Map<String, Properties> lainnya = new LinkedHashMap<>();
        Properties p = baca();
        String aktif = p.getProperty(KUNCI_AKTIF, "Utama");
        if (p.getProperty("db.url") != null) {
            Properties lama = new Properties();
            lama.setProperty("url", p.getProperty("db.url"));
            lama.setProperty("user", p.getProperty("db.user", "root"));
            lama.setProperty("pass", p.getProperty("db.pass", ""));
            ("Utama".equals(aktif) ? hasil : lainnya).put("Utama", lama);
        }
        for (String k : p.stringPropertyNames()) {
            if (k.startsWith(AWALAN) && k.endsWith(".url")) {
                String nama = k.substring(AWALAN.length(), k.length() - 4);
                Properties satu = new Properties();
                satu.setProperty("url", p.getProperty(k));
                satu.setProperty("user", p.getProperty(AWALAN + nama + ".user", "root"));
                satu.setProperty("pass", p.getProperty(AWALAN + nama + ".pass", ""));
                (nama.equals(aktif) ? hasil : lainnya).put(nama, satu);
            }
        }
        hasil.putAll(lainnya);
        return hasil;
    }

    /** Nama profil yang sedang aktif. */
    public static String profilAktif() {
        return baca().getProperty(KUNCI_AKTIF, "Utama");
    }

    /** Simpan seluruh profil lalu muat ulang koneksi tanpa restart. */
    public static void simpan(Map<String, Properties> profil, String aktif) throws Exception {
        Properties baru = new Properties();
        for (String k : baca().stringPropertyNames()) {
            if (k.equals("db.url") || k.equals("db.user") || k.equals("db.pass")
                    || k.equals(KUNCI_AKTIF) || k.startsWith(AWALAN)) {
                continue;
            }
            baru.setProperty(k, baca().getProperty(k));
        }
        baru.setProperty(KUNCI_AKTIF, aktif);
        for (Map.Entry<String, Properties> e : profil.entrySet()) {
            String k = AWALAN + e.getKey();
            baru.setProperty(k + ".url", e.getValue().getProperty("url", ""));
            baru.setProperty(k + ".user", e.getValue().getProperty("user", ""));
            baru.setProperty(k + ".pass", e.getValue().getProperty("pass", ""));
        }
        File f = berkas();
        try (OutputStream os = new FileOutputStream(f)) {
            baru.store(os, "Koneksi KKMKeuangan - rahasia, jangan dibagikan (memuat sandi DB)");
        }
        batasiAkses(f);
        Database.muatUlang();
    }

    /** Batasi file konfigurasi ke pemilik akun Windows (memuat sandi). */
    private static void batasiAkses(File f) {
        try {
            if (!f.toPath().getFileSystem().supportedFileAttributeViews().contains("acl")) return;
            java.nio.file.attribute.AclFileAttributeView acl =
                java.nio.file.Files.getFileAttributeView(f.toPath(),
                    java.nio.file.attribute.AclFileAttributeView.class);
            java.nio.file.attribute.UserPrincipal pemilik =
                f.toPath().getFileSystem().getUserPrincipalLookupService()
                    .lookupPrincipalByName(System.getProperty("user.name"));
            java.nio.file.attribute.AclEntry hanyaPemilik =
                java.nio.file.attribute.AclEntry.newBuilder()
                    .setType(java.nio.file.attribute.AclEntryType.ALLOW)
                    .setPrincipal(pemilik)
                    .setPermissions(java.util.EnumSet.allOf(
                        java.nio.file.attribute.AclEntryPermission.class))
                    .build();
            acl.setAcl(java.util.List.of(hanyaPemilik));
        } catch (Exception abaikan) { /* disk tanpa ACL: lewati */ }
    }

    /** Uji sambungan; kembalikan pesan berhasil atau gagal. */
    public static String uji(Properties p) {
        String url = p.getProperty("url", "").trim();
        if (url.isEmpty()) return "URL koneksi kosong.";
        try (Connection c = DriverManager.getConnection(url,
                p.getProperty("user", ""), p.getProperty("pass", ""))) {
            return "Berhasil terhubung: " + c.getMetaData().getDatabaseProductName()
                + " " + c.getMetaData().getDatabaseProductVersion();
        } catch (Exception e) {
            return "Gagal terhubung: " + e.getMessage();
        }
    }

    private static Properties baca() {
        Properties p = new Properties();
        File f = berkas();
        if (!f.isFile()) return p;
        try (InputStream in = new FileInputStream(f)) {
            p.load(in);
        } catch (Exception abaikan) { }
        return p;
    }

    // ------------------------------------------------------------------- dialog
    /**
     * Dialog pengaturan profil koneksi.
     *
     * @return true bila sesuatu disimpan (koneksi mungkin berubah, data perlu dimuat ulang)
     */
    public static boolean tampilkan(Window induk) {
        Map<String, Properties> profil = semuaProfil();
        if (profil.isEmpty()) {
            Properties awal = new Properties();
            awal.setProperty("url", "jdbc:mysql://127.0.0.1:3399/kkm_keuangan?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta");
            awal.setProperty("user", "kkm_app");
            awal.setProperty("pass", "");
            profil.put("Lokal", awal);
        }
        String aktifAwal = profil.containsKey(profilAktif()) ? profilAktif()
            : profil.keySet().iterator().next();
        final String[] aktif = {aktifAwal};
        final boolean[] tersimpan = {false};
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JList<String> daftar = new JList<>(profil.keySet().toArray(new String[0]));
        daftar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        daftar.setSelectedValue(aktifAwal, true);
        daftar.setVisibleRowCount(8);
        panel.add(daftar, BorderLayout.WEST);

        JTextField url = new JTextField(44);
        JTextField user = new JTextField(18);
        KolomSandi pass = new KolomSandi(18);
        JLabel status = Komponen.kecil(" ");
        JLabel ketAktif = Komponen.kecil("Aktif: " + aktifAwal);

        JPanel isi = new JPanel();
        isi.setLayout(new javax.swing.BoxLayout(isi, javax.swing.BoxLayout.Y_AXIS));
        isi.add(Komponen.barisField("URL JDBC", url));
        isi.add(Komponen.barisField("Nama pengguna DB", user));
        isi.add(Komponen.barisField("Sandi DB", pass));
        isi.add(ketAktif);
        isi.add(status);
        panel.add(isi, BorderLayout.CENTER);

        Runnable isiKolom = () -> {
            Properties p = profil.get(daftar.getSelectedValue());
            if (p == null) return;
            url.setText(p.getProperty("url", ""));
            user.setText(p.getProperty("user", ""));
            pass.setText(p.getProperty("pass", ""));
            status.setText(" ");
        };
        Runnable simpanIsian = () -> {
            String nama = daftar.getSelectedValue();
            if (nama == null) return;
            Properties p = profil.get(nama);
            p.setProperty("url", url.getText().trim());
            p.setProperty("user", user.getText().trim());
            p.setProperty("pass", pass.teks());
        };
        daftar.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) isiKolom.run(); });
        isiKolom.run();

        JButton tambah = Komponen.tombolSekunder("Baru");
        JButton hapus = Komponen.tombolSekunder("Hapus");
        JButton uji = Komponen.tombolSekunder("Uji Koneksi");
        JButton pakai = Komponen.tombolUtama("Jadikan Aktif");
        JButton simpan = Komponen.tombolUtama("Simpan");
        JButton cadang = Komponen.tombolSekunder("Cadangkan");
        cadang.setToolTipText("Buat berkas .zip di folder backup/ (otomatis tiap 24 jam)");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        for (JButton b : new JButton[]{tambah, hapus, uji, pakai, simpan, cadang}) tombol.add(b);
        panel.add(tombol, BorderLayout.SOUTH);
        cadang.addActionListener(e -> {
            status.setText("Mencadangkan...");
            try {
                java.io.File f = kkmkeuangan.util.Backup.buat();
                status.setText("Cadangan tersimpan: " + f.getName()
                    + " (" + (f.length() / 1024) + " KB)");
            } catch (Exception ex) {
                status.setText("Cadangan gagal: " + ex.getMessage());
            }
        });

        final javax.swing.JDialog[] dlg = {null};
        tambah.addActionListener(e -> {
            String nama = Komponen.inputDialog(induk, "Profil Baru", "Nama profil:", "");
            if (nama == null || nama.isBlank() || profil.containsKey(nama.trim())) return;
            Properties p = new Properties();
            p.setProperty("url", url.getText().trim());
            p.setProperty("user", user.getText().trim());
            p.setProperty("pass", pass.teks());
            profil.put(nama.trim(), p);
            daftar.setListData(profil.keySet().toArray(new String[0]));
            daftar.setSelectedValue(nama.trim(), true);
        });
        hapus.addActionListener(e -> {
            String nama = daftar.getSelectedValue();
            if (nama == null || nama.equals(aktif[0])) {
                status.setText("Profil aktif tidak dapat dihapus.");
                return;
            }
            if (!Komponen.konfirmasi(induk, "Hapus Profil",
                    "Profil \"" + nama + "\" akan dihapus. Lanjutkan?", "Hapus", "Batal", true)) return;
            profil.remove(nama);
            daftar.setListData(profil.keySet().toArray(new String[0]));
            daftar.setSelectedIndex(0);
        });
        uji.addActionListener(e -> {
            simpanIsian.run();
            status.setText(uji(profil.get(daftar.getSelectedValue())));
        });
        pakai.addActionListener(e -> {
            simpanIsian.run();
            aktif[0] = daftar.getSelectedValue().toString();
            ketAktif.setText("Aktif: " + aktif[0]);
            status.setText("Profil aktif: " + aktif[0] + " (klik Simpan agar berlaku).");
        });
        simpan.addActionListener(e -> {
            simpanIsian.run();
            try {
                simpan(profil, aktif[0]);
                tersimpan[0] = true;
                status.setText("Tersimpan di " + berkas());
            } catch (Exception ex) {
                status.setText("Gagal menyimpan: " + ex.getMessage());
            }
        });
        panel.setPreferredSize(new java.awt.Dimension(940, 300));
        dlg[0] = new javax.swing.JOptionPane(panel, javax.swing.JOptionPane.PLAIN_MESSAGE,
            javax.swing.JOptionPane.DEFAULT_OPTION, null, new Object[]{}, null)
            .createDialog(induk, "Pengaturan Database (online / offline)");
        dlg[0].setModal(true);
        dlg[0].setVisible(true);
        dlg[0].dispose();
        return tersimpan[0];
    }
}
