package kkmkeuangan.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hash kata sandi memakai PBKDF2-HMAC-SHA256 + salt acak.
 * Format tersimpan: pbkdf2$<iterasi>$<base64 salt>$<base64 hash>
 *
 * Hash lama (SHA-256) berbentuk "hex(salt)$hex" masih bisa diverifikasi agar
 * akun lama tetap dapat login, lalu diganti otomatis ke format baru
 * (lihat {@link #perluUpgrade(String)}).
 */
public final class PasswordUtil {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String PREFIX = "pbkdf2";
    private static final int ITERASI = 210_000;
    private static final int PANJANG_KUNCI = 256;   // bit
    private static final int PANJANG_SALT = 16;     // byte

    private PasswordUtil() { }

    /** Hash baru dengan PBKDF2. */
    public static String hash(String sandi) {
        byte[] salt = new byte[PANJANG_SALT];
        RANDOM.nextBytes(salt);
        byte[] h = pbkdf2(sandi, salt, ITERASI);
        Base64.Encoder b64 = Base64.getEncoder();
        return PREFIX + "$" + ITERASI + "$" + b64.encodeToString(salt) + "$" + b64.encodeToString(h);
    }

    /** Cek sandi terhadap hash tersimpan, format lama maupun baru. */
    public static boolean verify(String sandi, String tersimpan) {
        if (sandi == null || tersimpan == null || !tersimpan.contains("$")) {
            return false;
        }
        if (tersimpan.startsWith(PREFIX + "$")) {
            String[] p = tersimpan.split("\\$");
            if (p.length != 4) return false;
            int iterasi;
            byte[] salt, hashTersimpan;
            try {
                iterasi = Integer.parseInt(p[1]);
                salt = Base64.getDecoder().decode(p[2]);
                hashTersimpan = Base64.getDecoder().decode(p[3]);
            } catch (RuntimeException e) {
                return false;
            }
            return MessageDigest.isEqual(pbkdf2(sandi, salt, iterasi), hashTersimpan);
        }
        // format lama: hex(salt)$hex(sha256(salt+sandi))
        String[] p = tersimpan.split("\\$", 2);
        try {
            return MessageDigest.isEqual(
                sha256(sandi, fromHex(p[0])), fromHex(p[1]));
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** True bila hash masih format lama dan perlu diganti setelah login. */
    public static boolean perluUpgrade(String tersimpan) {
        return tersimpan != null && !tersimpan.startsWith(PREFIX + "$");
    }

    private static byte[] pbkdf2(String sandi, byte[] salt, int iterasi) {
        try {
            PBEKeySpec spec = new PBEKeySpec(sandi.toCharArray(), salt, iterasi, PANJANG_KUNCI);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("PBKDF2 tidak tersedia", e);
        }
    }

    private static byte[] sha256(String sandi, byte[] salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            return md.digest(sandi.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia", e);
        }
    }

    private static byte[] fromHex(String hex) {
        byte[] b = new byte[hex.length() / 2];
        for (int i = 0; i < b.length; i++) {
            b[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        }
        return b;
    }
}
