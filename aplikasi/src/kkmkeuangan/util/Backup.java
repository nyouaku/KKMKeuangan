package kkmkeuangan.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Pencadangan basis data otomatis (perbaikan ke-8).
 *
 * <p>Paket distribusi tidak membawa {@code mysqldump}, jadi cadangan dibuat
 * lewat JDBC: seluruh tabel aplikasi ditulis sebagai pernyataan
 * {@code INSERT} ke dalam satu berkas .sql, lalu dimampatkan menjadi .zip di
 * folder {@code backup/} di samping aplikasi.
 *
 * <p>Pemulihan:
 * <pre>
 *   mysql.exe -u kkm_app -p --port=3399 kkm_keuangan &lt; kkm_keuangan_....sql
 * </pre>
 *
 * <p>Berkas cadangan memuat data lengkap, termasuk hash kata sandi. Akses
 * berkas dibatasi ke pemilik akun Windows (lihat {@code PengaturanDatabase}).
 */
public final class Backup {

    /** Cadangan otomatis dibuat bila cadangan terakhir lebih tua dari ini. */
    public static final long JEDA_JAM = 24;
    /** Jumlah berkas cadangan yang disimpan; yang tertua dihapus. */
    public static final int SIMPAN_MAKS = 14;

    private static final String AWALAN = "kkm_keuangan_";
    private static final DateTimeFormatter CAP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private Backup() { }

    /** Folder cadangan: {@code backup} di samping db.properties. */
    public static File folder() {
        File cfg = Database.berkasKonfigurasi();
        File induk = cfg.getAbsoluteFile().getParentFile();
        return new File(induk, "backup");
    }

    /** Cadangan terbaru, atau null bila belum ada. */
    public static File terbaru() {
        File[] semua = semua();
        return semua.length == 0 ? null : semua[semua.length - 1];
    }

    /** Semua berkas cadangan, terlama lebih dulu. */
    public static File[] semua() {
        File[] f = folder().listFiles((d, n) -> n.startsWith(AWALAN) && n.endsWith(".zip"));
        if (f == null) return new File[0];
        java.util.Arrays.sort(f);
        return f;
    }

    /**
     * Jalankan cadangan otomatis bila sudah lewat {@link #JEDA_JAM}.
     *
     * @return berkas yang baru dibuat, atau null bila belum waktunya / gagal
     */
    public static synchronized File otomatis() {
        File t = terbaru();
        if (t != null) {
            long umurJam = (System.currentTimeMillis() - t.lastModified()) / 3_600_000L;
            if (umurJam < JEDA_JAM) return null;
        }
        try {
            return buat();
        } catch (Exception e) {
            return null;   // cadangan gagal tidak boleh menghentikan aplikasi
        }
    }

    /** Buat satu berkas cadangan sekarang. */
    public static synchronized File buat() throws Exception {
        File dir = folder();
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new java.io.IOException("Folder cadangan tidak dapat dibuat: " + dir);
        }
        String nama = AWALAN + LocalDateTime.now().format(CAP) + ".zip";
        File keluar = new File(dir, nama);
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(keluar));
             Writer w = new BufferedWriter(new OutputStreamWriter(zip, StandardCharsets.UTF_8));
             Connection c = Database.get()) {

            zip.putNextEntry(new ZipEntry(nama.replace(".zip", ".sql")));
            w.write("-- Cadangan KKMKeuangan " + LocalDateTime.now() + "\n");
            w.write("-- Pulihkan: mysql -u <user> -p <db> < berkas.sql\n");
            w.write("SET FOREIGN_KEY_CHECKS=0;\n\n");
            List<String> tabel = daftarTabel(c);
            for (String t : tabel) tulisTabel(c, w, t);
            w.write("\nSET FOREIGN_KEY_CHECKS=1;\n");
            w.flush();
            zip.closeEntry();
        }
        batasiAkses(keluar);
        bersihkanLama();
        return keluar;
    }

    private static List<String> daftarTabel(Connection c) throws SQLException {
        List<String> hasil = new ArrayList<>();
        DatabaseMetaData md = c.getMetaData();
        try (ResultSet rs = md.getTables(c.getCatalog(), null, "%", new String[]{"TABLE"})) {
            while (rs.next()) {
                String t = rs.getString("TABLE_NAME");
                if (!t.toLowerCase().startsWith("mysql")) hasil.add(t);
            }
        }
        return hasil;
    }

    private static void tulisTabel(Connection c, Writer w, String tabel) throws Exception {
        StringBuilder sisip = new StringBuilder();
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM `" + tabel + "`");
             ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData md = rs.getMetaData();
            int n = md.getColumnCount();
            w.write("-- " + tabel + "\n");
            w.write("DELETE FROM `" + tabel + "`;\n");
            while (rs.next()) {
                sisip.setLength(0);
                sisip.append("INSERT INTO `").append(tabel).append("` VALUES (");
                for (int i = 1; i <= n; i++) {
                    if (i > 1) sisip.append(',');
                    sisip.append(nilai(rs, i));
                }
                sisip.append(");\n");
                w.write(sisip.toString());
            }
            w.write("\n");
        }
    }

    private static String nilai(ResultSet rs, int i) throws SQLException {
        Object v = rs.getObject(i);
        if (v == null) return "NULL";
        if (v instanceof Number) return v.toString();
        if (v instanceof byte[]) return "x'" + hex((byte[]) v) + "'";
        String s = v instanceof java.time.LocalDate || v instanceof java.time.LocalDateTime
            ? v.toString().replace('T', ' ') : v.toString();
        return "'" + s.replace("\\", "\\\\").replace("'", "''")
            .replace("\r", "\\r").replace("\n", "\\n") + "'";
    }

    private static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder(b.length * 2);
        for (byte x : b) sb.append(String.format("%02X", x));
        return sb.toString();
    }

    /** Sisakan {@link #SIMPAN_MAKS} berkas terbaru. */
    private static void bersihkanLama() {
        File[] f = semua();
        for (int i = 0; i < f.length - SIMPAN_MAKS; i++) f[i].delete();
    }

    private static void batasiAkses(File f) {
        try {
            if (!f.toPath().getFileSystem().supportedFileAttributeViews().contains("acl")) return;
            java.nio.file.attribute.AclFileAttributeView acl =
                java.nio.file.Files.getFileAttributeView(f.toPath(),
                    java.nio.file.attribute.AclFileAttributeView.class);
            java.nio.file.attribute.UserPrincipal pemilik =
                f.toPath().getFileSystem().getUserPrincipalLookupService()
                    .lookupPrincipalByName(System.getProperty("user.name"));
            java.nio.file.attribute.AclEntry hanya =
                java.nio.file.attribute.AclEntry.newBuilder()
                    .setType(java.nio.file.attribute.AclEntryType.ALLOW)
                    .setPrincipal(pemilik)
                    .setPermissions(java.util.EnumSet.allOf(
                        java.nio.file.attribute.AclEntryPermission.class))
                    .build();
            acl.setAcl(java.util.List.of(hanya));
        } catch (Exception abaikan) { }
    }
}
