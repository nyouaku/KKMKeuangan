package kkmkeuangan.util;

import java.util.prefs.Preferences;

/**
 * Pembatasan percobaan login (RB-14).
 *
 * Setelah {@value #MAKS_GAGAL} kali gagal berturut-turut untuk username yang
 * sama, login dikunci selama {@link #JEDA_MENIT} menit (berlipat tiap kali
 * kunci terpicu lagi). Penghitung disimpan di Preferences agar kunci tetap
 * berlaku walau aplikasi ditutup-buka, dan tidak dapat direset dengan restart.
 *
 * Batasan: berbasis username di komputer lokal. Untuk kunci lintas komputer
 * pindahkan penghitung ke tabel basis data.
 */
public final class BatasLogin {

    public static final int MAKS_GAGAL = 5;
    public static final long JEDA_MENIT = 5;

    private static final Preferences P = Preferences.userNodeForPackage(BatasLogin.class);
    private static final String GAGAL = "gagal.";
    private static final String KUNCI = "kunci.";

    private BatasLogin() { }

    /** Catat satu kegagalan; kembalikan true bila sekarang terkunci. */
    public static boolean catatGagal(String username) {
        String u = kunci(username);
        int n = P.getInt(GAGAL + u, 0) + 1;
        P.putInt(GAGAL + u, n);
        if (n >= MAKS_GAGAL) {
            long menit = JEDA_MENIT * (1L << Math.min(4, (n / MAKS_GAGAL) - 1));
            P.putLong(KUNCI + u, System.currentTimeMillis() + menit * 60_000L);
            return true;
        }
        return false;
    }

    /** Login berhasil: hapus penghitung dan kunci. */
    public static void reset(String username) {
        String u = kunci(username);
        P.remove(GAGAL + u);
        P.remove(KUNCI + u);
    }

    /** Sisa detik kunci; 0 bila boleh mencoba lagi. */
    public static long sisaKunciDetik(String username) {
        String u = kunci(username);
        long selesai = P.getLong(KUNCI + u, 0L);
        long sisa = selesai - System.currentTimeMillis();
        if (sisa <= 0) {
            if (selesai != 0L) { P.remove(KUNCI + u); P.putInt(GAGAL + u, 0); }
            return 0L;
        }
        return (sisa + 999L) / 1000L;
    }

    /** Sisa percobaan sebelum terkunci. */
    public static int sisaPercobaan(String username) {
        return Math.max(0, MAKS_GAGAL - P.getInt(GAGAL + kunci(username), 0));
    }

    private static String kunci(String username) {
        return username == null ? "" : username.trim().toLowerCase();
    }

    /** Untuk uji: bersihkan semua penghitung. */
    public static void bersihkanUntukUji() {
        try {
            for (String k : P.keys()) {
                if (k.startsWith(GAGAL) || k.startsWith(KUNCI)) P.remove(k);
            }
        } catch (Exception abaikan) { }
    }
}
