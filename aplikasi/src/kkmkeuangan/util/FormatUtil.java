package kkmkeuangan.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Utilitas terpusat untuk memformat dan mengurai tanggal serta mata uang.
 * Dipakai oleh seluruh panel agar format konsisten dan mudah diubah dari
 * satu tempat (prinsip DRY).
 *
 * Format tanggal:
 *   - Tampilan (tabel, laporan): "12 Nov 2026"  (ramah dibaca)
 *   - Input / penyimpanan:       "2026-11-12"   (ISO, mudah diketik & diurai)
 *
 * Format mata uang: "Rp 1.234.567,89" (locale Indonesia).
 */
public final class FormatUtil {

    /** Locale Indonesia untuk tanggal dan mata uang. */
    private static final Locale LOCALE_ID = new Locale("id", "ID");

    /** Formatter tanggal untuk tampilan: 12 Nov 2026. */
    private static final DateTimeFormatter TGL_PANJANG =
        DateTimeFormatter.ofPattern("dd MMM yyyy", LOCALE_ID);

    /** Formatter tanggal untuk input & basis data: 2026-11-12. */
    private static final DateTimeFormatter TGL_ISO =
        DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /** Formatter angka bulat dengan pemisah ribuan: 1.234.567. */
    private static final NumberFormat ANGKA =
        NumberFormat.getIntegerInstance(new Locale("id"));

    private static final NumberFormat RUPIAH =
        NumberFormat.getCurrencyInstance(LOCALE_ID);

    private FormatUtil() { }

    /** Formatter rupiah untuk kelas yang membutuhkan NumberFormat langsung. */
    public static NumberFormat formatterRupiah() {
        return RUPIAH;
    }

    // ================= TANGGAL =================

    /** Tanggal untuk tampilan (tabel/laporan): "12 Nov 2026". */
    public static String tanggalPanjang(LocalDate tgl) {
        return tgl == null ? "" : tgl.format(TGL_PANJANG);
    }

    /** Tanggal untuk input field: "2026-11-12". */
    public static String tanggalInput(LocalDate tgl) {
        return tgl == null ? "" : tgl.format(TGL_ISO);
    }

    /** Tanggal ISO untuk bandingan periode: "2026-11". */
    public static String tanggalISO(LocalDate tgl) {
        return tgl == null ? null : tgl.format(TGL_ISO).substring(0, 7);
    }

    /** Nama bulan Indonesia: 1 = Januari ... 12 = Desember. */
    public static String namaBulan(int bulan) {
        String[] n = {"Januari", "Februari", "Maret", "April", "Mei", "Juni",
                      "Juli", "Agustus", "September", "Oktober", "November", "Desember"};
        return (bulan >= 1 && bulan <= 12) ? n[bulan - 1] : "";
    }

    /** Format tanggal yang diterima pada input pengguna. */
    private static final DateTimeFormatter[] TGL_INPUT = {
        TGL_ISO,
        DateTimeFormatter.ofPattern("dd-MM-yyyy"),
        DateTimeFormatter.ofPattern("dd/MM/yyyy"),
        DateTimeFormatter.ofPattern("d-M-yyyy"),
        DateTimeFormatter.ofPattern("d/M/yyyy"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd"),
    };

    /**
     * Mengurai teks tanggal menjadi LocalDate. Menerima format ISO
     * "2026-11-12" maupun format Indonesia "12-11-2026" dan "12/11/2026".
     */
    public static LocalDate parseTanggal(String teks) {
        if (teks == null || teks.isBlank()) return null;
        String s = teks.trim();
        for (DateTimeFormatter f : TGL_INPUT) {
            try { return LocalDate.parse(s, f); }
            catch (DateTimeParseException ex) { /* coba format berikutnya */ }
        }
        throw new DateTimeParseException(
            "Format tanggal tidak dikenali: " + s + ". Gunakan 2026-11-12 atau 12-11-2026.", s, 0);
    }

    /** Mengurai teks tanggal, mengembalikan null bila tidak valid (tanpa melempar). */
    public static LocalDate parseTanggalAman(String teks) {
        try {
            return parseTanggal(teks);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    /** Tanggal hari ini untuk input field: "2026-11-17". */
    public static String hariIniInput() {
        return tanggalInput(LocalDate.now());
    }

    // ================= MATA UANG =================

    /** Format rupiah lengkap: "Rp 1.234.567,89". */
    public static String rupiah(BigDecimal nilai) {
        if (nilai == null) return RUPIAH.format(0);
        return RUPIAH.format(nilai);
    }

    /** Format rupiah dari double (untuk grafik/tooltip). */
    public static String rupiah(double nilai) {
        return RUPIAH.format(nilai);
    }

    /** Angka bulat dengan pemisah ribuan: "1.234.567". */
    public static String angka(long nilai) {
        return ANGKA.format(nilai);
    }

    /**
     * Mengurai teks nominal yang diketik pengguna menjadi BigDecimal.
     *
     * Menerima format yang lazim diketik orang Indonesia:
     *   "1500000", "1.500.000", "Rp 1.500.000", "1500000.00", "1.500.000,50"
     * Titik dipakai sebagai pemisah ribuan, koma sebagai pemisah desimal.
     * Bila hanya ada satu titik dan dua digit di belakangnya, titik itu
     * dianggap desimal ("1500000.00"), bukan ribuan.
     */
    public static BigDecimal parseNominal(String teks) {
        if (teks == null) return BigDecimal.ZERO;
        String s = teks.trim().replaceAll("[^0-9.,]", "");
        if (s.isEmpty()) return BigDecimal.ZERO;

        int koma = s.lastIndexOf(',');
        if (koma >= 0) {
            // "1.500.000,50" -> titik ribuan dibuang, koma jadi desimal
            String bulat = s.substring(0, koma).replace(".", "");
            String desimal = s.substring(koma + 1).replaceAll("[^0-9]", "");
            String gabung = bulat.isEmpty() ? "0" : bulat;
            if (!desimal.isEmpty()) gabung += "." + desimal;
            return new BigDecimal(gabung);
        }

        int titik = s.lastIndexOf('.');
        if (titik >= 0) {
            String kanan = s.substring(titik + 1);
            String kiri = s.substring(0, titik);
            boolean titikDesimal = kanan.length() <= 2 && !kanan.contains(".");
            if (titikDesimal) {
                return new BigDecimal(kiri.replace(".", "") + "." + kanan);
            }
            // "1.500.000" -> titik ribuan
            return new BigDecimal(s.replace(".", ""));
        }

        return new BigDecimal(s);
    }
}
