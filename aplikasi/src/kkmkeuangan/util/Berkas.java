package kkmkeuangan.util;

import java.io.File;

/**
 * Lokasi berkas pendamping aplikasi.
 * Saat dijalankan dari dist/, folder .jar; saat dari .exe jpackage,
 * folder induk yang memuat KKMKeuangan.exe dan db.properties.
 */
public final class Berkas {

    private Berkas() { }

    /** Folder aplikasi (samping .jar, atau induk .exe jpackage). */
    public static File dirAplikasi() {
        try {
            File diri = new File(Berkas.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI());
            File dir = diri.isDirectory() ? diri : diri.getParentFile();
            // jpackage app-image menaruh jar di <app>/app/
            if (dir != null && "app".equals(dir.getName()) && dir.getParentFile() != null) {
                return dir.getParentFile();
            }
            return dir != null ? dir : new File(".").getAbsoluteFile();
        } catch (Exception e) {
            return new File(".").getAbsoluteFile();
        }
    }

    /** Folder penyimpanan bukti transaksi; dibuat bila belum ada. */
    public static File folderBukti() {
        File f = new File(dirAplikasi(), "bukti");
        if (!f.exists()) f.mkdirs();
        return f;
    }
}