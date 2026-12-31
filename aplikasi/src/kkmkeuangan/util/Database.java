package kkmkeuangan.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Koneksi ke basis data MySQL.
 * Konfigurasi dibaca dari file db.properties di folder kerja aplikasi;
 * jika tidak ada, dipakai nilai bawaan localhost.
 */
public final class Database {

    private static final Properties PROP = new Properties();
    private static final String DEFAULT_URL =
        "jdbc:mysql://localhost:3306/kkm_keuangan?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";

    static {
        muatUlang();
    }

    /**
     * Muat ulang konfigurasi dari db.properties (dipakai setelah pengaturan
     * koneksi diubah, tanpa perlu menutup aplikasi).
     *
     * Urutan pemilihan profil:
     *   1. db.profil.<aktif>.url  (kunci db.profil menentukan profil aktif)
     *   2. db.url                (konfigurasi lama)
     *   3. nilai bawaan localhost
     */
    public static synchronized void muatUlang() {
        PROP.clear();
        java.io.File f = cariBerkas();
        boolean termuat = false;
        if (f != null) {
            try (InputStream in = new FileInputStream(f)) {
                Properties berkas = new Properties();
                berkas.load(in);
                String aktif = berkas.getProperty("db.profil");
                String awalan = aktif == null ? null : "db.profil." + aktif + ".";
                if (awalan != null && berkas.getProperty(awalan + "url") != null) {
                    PROP.setProperty("db.url", berkas.getProperty(awalan + "url"));
                    PROP.setProperty("db.user", berkas.getProperty(awalan + "user", "root"));
                    PROP.setProperty("db.pass", berkas.getProperty(awalan + "pass", ""));
                } else {
                    PROP.setProperty("db.url", berkas.getProperty("db.url", DEFAULT_URL));
                    PROP.setProperty("db.user", berkas.getProperty("db.user", "root"));
                    PROP.setProperty("db.pass", berkas.getProperty("db.pass", ""));
                }
                termuat = true;
            } catch (IOException e) { /* jatuh ke bawaan */ }
        }
        if (!termuat) {
            PROP.setProperty("db.url", DEFAULT_URL);
            PROP.setProperty("db.user", "root");
            PROP.setProperty("db.pass", "");
        }
    }

    /** Berkas konfigurasi yang akan dipakai (boleh belum ada). */
    public static java.io.File berkasKonfigurasi() {
        java.io.File f = cariBerkas();
        return f != null ? f : new java.io.File("db.properties");
    }

    private static java.io.File cariBerkas() {
        java.io.File kerja = new java.io.File("db.properties");
        if (kerja.isFile()) return kerja;
        // lokasi .jar/.exe yang sedang berjalan
        try {
            java.io.File diri = new java.io.File(Database.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI());
            java.io.File dir = diri.isDirectory() ? diri : diri.getParentFile();
            java.io.File diSamping = new java.io.File(dir, "db.properties");
            if (diSamping.isFile()) return diSamping;
            // jpackage app-image: <app>/app/*.jar -> naik dua level
            java.io.File induk = dir.getParentFile();
            if (induk != null) {
                java.io.File naik = new java.io.File(induk, "db.properties");
                if (naik.isFile()) return naik;
            }
        } catch (Exception e) { /* abaikan */ }
        return null;
    }

    private Database() { }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(
            PROP.getProperty("db.url", DEFAULT_URL),
            PROP.getProperty("db.user", "root"),
            PROP.getProperty("db.pass", ""));
    }

    /** URL aktif saat ini (untuk ditampilkan di pengaturan). */
    public static String urlAktif() {
        return PROP.getProperty("db.url", DEFAULT_URL);
    }
}
