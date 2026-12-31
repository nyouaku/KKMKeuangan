package kkmkeuangan.util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.print.Printable;
import java.awt.print.PrinterJob;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Cetak dan ekspor PDF laporan dengan satu tata letak modern:
 * kop berwarna (hijau KKM + garis aksen), Helvetica, judul seksi beraksen,
 * nilai rata kanan, baris total disorot, dan footer bernomor halaman.
 * Mendukung lebih dari satu halaman, baik PDF maupun printer.
 */
public final class Cetak {

    /** Jumlah karakter maksimum per baris isi (API lama, tetap tersedia). */
    public static final int MAKS_KOLOM = 78;
    /** Jumlah baris isi per halaman (API lama, tetap tersedia). */
    public static final int BARIS_PER_HALAMAN = 42;

    // ---------- geometri halaman A4 (point) ----------
    private static final int W = 595;
    private static final int H = 842;
    private static final int M = 44;           // margin kiri/kanan
    private static final int BAND = 86;        // tinggi kop berwarna
    private static final int Y0 = 112;         // awal isi
    private static final int Y_MAKS = 776;     // batas bawah isi

    // ---------- palet ----------
    private static final int HIJAU = 0x0F766E;
    private static final int HIJAU_MUDA = 0xE6F4F1;
    private static final int HIJAU_GARIS = 0xBFE3DE;
    private static final int AMBER = 0xF59E0B;
    private static final int TEKS = 0x111827;
    private static final int TEKS_ABU = 0x6B7280;
    private static final int GARIS = 0xD1D5DB;
    private static final int PUTIH = 0xFFFFFF;
    private static final int PUTIH_LEMBUT = 0xD1FAE5;

    private static final int F_REG = 0;
    private static final int F_BOLD = 1;
    private static final int F_OBL = 2;

    private Cetak() { }

    // ==================================================================
    // API lama (pembungkus teks) — dipertahankan agar kode lama tetap kompilasi
    // ==================================================================

    /** Pecah teks menjadi baris-baris yang muat pada lebar cetak. */
    public static List<String> bungkus(String isi, int maksKolom) {
        List<String> hasil = new ArrayList<>();
        if (isi == null) return hasil;
        for (String baris : isi.replace("\r", "").split("\n", -1)) {
            if (baris.length() <= maksKolom) {
                hasil.add(baris);
                continue;
            }
            String sisa = baris;
            while (sisa.length() > maksKolom) {
                int potong = sisa.lastIndexOf(' ', maksKolom);
                if (potong <= 0) potong = maksKolom;
                String depan = sisa.substring(0, potong);
                int spasi = depan.length();
                while (depan.endsWith(" ")) depan = depan.substring(0, depan.length() - 1);
                hasil.add(depan);
                sisa = sisa.substring(Math.min(spasi, sisa.length())).stripLeading();
            }
            hasil.add(sisa);
        }
        return hasil;
    }

    /** Jumlah halaman untuk sejumlah baris isi. */
    public static int jumlahHalaman(int baris) {
        return Math.max(1, (baris + BARIS_PER_HALAMAN - 1) / BARIS_PER_HALAMAN);
    }

    /** Baris-baris isi untuk halaman tertentu (indeks mulai 0). */
    public static List<String> barisHalaman(List<String> semua, int halaman) {
        int awal = halaman * BARIS_PER_HALAMAN;
        int akhir = Math.min(semua.size(), awal + BARIS_PER_HALAMAN);
        return awal >= semua.size() ? List.of() : semua.subList(awal, akhir);
    }

    // ==================================================================
    // Model blok: teks laporan diurai menjadi blok bergaya
    // ==================================================================

    private enum Jenis { SEKSI, ITEM, TOTAL, TEKS, KOSONG, GARIS }

    private static final class Blok {
        final Jenis jenis;
        final String kiri;
        final String kanan;
        Blok(Jenis jenis, String kiri, String kanan) {
            this.jenis = jenis;
            this.kiri = kiri;
            this.kanan = kanan;
        }
    }

    /** Urai teks laporan menjadi blok berjenis. */
    private static List<Blok> urai(String isi) {
        List<Blok> hasil = new ArrayList<>();
        if (isi == null) return hasil;
        boolean awal = true;
        for (String mentah : isi.replace("\r", "").split("\n", -1)) {
            String t = mentah.trim();
            if (t.isEmpty()) {
                if (!hasil.isEmpty() && hasil.get(hasil.size() - 1).jenis != Jenis.KOSONG) {
                    hasil.add(new Blok(Jenis.KOSONG, null, null));
                }
                continue;
            }
            if (t.matches("[-=_]{3,}")) {
                hasil.add(new Blok(Jenis.GARIS, null, null));
                continue;
            }
            if (awal && t.toLowerCase().startsWith("kala kopi")) { awal = false; continue; }
            awal = false;

            int c = t.indexOf(" : ");
            if (c < 0) c = t.indexOf(':');
            if (c > 0 && c < t.length() - 1) {
                String kiri = t.substring(0, c).trim();
                String kanan = t.substring(c == t.indexOf(" : ") && c >= 0 ? c + 3 : c + 1).trim();
                if (!t.contains(" : ") && c == t.indexOf(':') && kiri.equalsIgnoreCase("Periode")) {
                    // "Periode: 2026-12-01 s/d 2026-12-31" -> baris keterangan
                    hasil.add(new Blok(Jenis.TEKS, t, null));
                    continue;
                }
                boolean total = kiri.regionMatches(true, 0, "total", 0, 5)
                    || kiri.toUpperCase(Locale.ROOT).contains("BERSIH");
                hasil.add(new Blok(total ? Jenis.TOTAL : Jenis.ITEM, kiri, kanan));
                continue;
            }
            if (t.length() >= 3 && t.equals(t.toUpperCase(Locale.ROOT))
                    && t.matches(".*[A-Z].*")) {
                hasil.add(new Blok(Jenis.SEKSI, t, null));
            } else {
                hasil.add(new Blok(Jenis.TEKS, t, null));
            }
        }
        while (!hasil.isEmpty() && hasil.get(hasil.size() - 1).jenis == Jenis.KOSONG) {
            hasil.remove(hasil.size() - 1);
        }
        return hasil;
    }

    private static double tinggi(Jenis j) {
        switch (j) {
            case SEKSI: return 30;
            case ITEM: return 19;
            case TOTAL: return 42;
            case TEKS: return 17;
            case GARIS: return 15;
            default: return 8;
        }
    }

    /** Bagi blok ke dalam halaman agar tidak melewati batas bawah. */
    private static List<List<Blok>> tata(String isi) {
        List<Blok> semua = urai(isi);
        List<List<Blok>> hasil = new ArrayList<>();
        List<Blok> hal = new ArrayList<>();
        double y = 0;
        double maks = Y_MAKS - Y0;
        for (Blok b : semua) {
            double h = tinggi(b.jenis);
            if (y + h > maks && !hal.isEmpty()) {
                // pindah halaman di batas seksi bila mungkin (hindari seksi
                // terbelah sehingga baris total yatim di puncak halaman)
                int j = -1;
                for (int i = hal.size() - 1; i >= 0; i--) {
                    if (hal.get(i).jenis == Jenis.SEKSI) { j = i; break; }
                }
                List<Blok> lanjut = new ArrayList<>();
                if (j > 0 && !hal.isEmpty() && b.jenis != Jenis.SEKSI) {
                    lanjut.addAll(hal.subList(j, hal.size()));
                    hal = new ArrayList<>(hal.subList(0, j));
                }
                hasil.add(hal);
                hal = new ArrayList<>(lanjut);
                y = 0;
                for (Blok x : hal) y += tinggi(x.jenis);
                if (b.jenis == Jenis.KOSONG && hal.isEmpty()) continue;
            }
            hal.add(b);
            y += h;
        }
        if (!hal.isEmpty()) hasil.add(hal);
        if (hasil.isEmpty()) hasil.add(new ArrayList<>());
        return hasil;
    }

    // ==================================================================
    // Kanvas abstrak: dua implementasi (PDF operator + Graphics2D printer)
    // ==================================================================

    private interface Kanvas {
        void rect(double x, double y, double w, double h, int warna);
        void garis(double x1, double y1, double x2, double y2, int warna, double tebal);
        void teks(double x, double y, String s, int font, double ukuran, int warna);
    }

    /** Lebar teks Helvetica (AFM) — dipakai untuk rata kanan yang rapi. */
    private static final int[] LEBAR_HELV = {
        278, 278, 355, 556, 556, 889, 667, 191, 333, 333, 389, 584, 278, 333, 278, 278,
        556, 556, 556, 556, 556, 556, 556, 556, 556, 556, 278, 278, 584, 584, 584, 556,
        1015, 667, 667, 722, 722, 667, 611, 778, 722, 278, 500, 667, 556, 833, 722, 778,
        667, 778, 722, 667, 611, 722, 667, 944, 667, 667, 611, 278, 278, 278, 469, 556,
        333, 556, 556, 500, 556, 556, 278, 556, 556, 222, 222, 500, 222, 833, 556, 556,
        556, 556, 333, 500, 278, 556, 500, 722, 500, 500, 500, 334, 260, 334, 584
    };

    private static double lebarHelv(String s, int font, double ukuran) {
        String a = ascii(s);
        double total = 0;
        for (int i = 0; i < a.length(); i++) {
            int c = a.charAt(i);
            total += (c >= 32 && c <= 126) ? LEBAR_HELV[c - 32] : 556;
        }
        if (font == F_BOLD) total *= 1.04;
        return total * ukuran / 1000.0;
    }

    private static void teksKanan(Kanvas k, double xKanan, double y, String s,
                                  int font, double ukuran, int warna) {
        k.teks(xKanan - lebarHelv(s, font, ukuran), y, s, font, ukuran, warna);
    }

    private static String angka(double v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }

    private static String rgb(int warna) {
        return angka((warna >> 16 & 255) / 255.0) + " "
            + angka((warna >> 8 & 255) / 255.0) + " "
            + angka((warna & 255) / 255.0);
    }

    /** Gambar satu halaman (kop, isi, footer) ke kanvas. */
    private static void gambar(Kanvas k, String judul, List<Blok> blok, int page, int total) {
        // ---- kop ----
        k.rect(0, 0, W, BAND, HIJAU);
        k.rect(0, BAND, W, 3, AMBER);
        k.rect(M, 24, 38, 38, PUTIH);
        k.teks(M + 11.5, 50, "K", F_BOLD, 22, HIJAU);
        k.teks(M + 50, 43, "KALA KOPI MENGGODA", F_BOLD, 14, PUTIH);
        k.teks(M + 50, 59, "Sistem Keuangan Gerai Kopi", F_REG, 8.5, PUTIH_LEMBUT);
        double ukuran = 12;
        while (ukuran > 7.5 && lebarHelv(judul, F_BOLD, ukuran) > 300) ukuran -= 0.5;
        teksKanan(k, W - M, 41, "DOKUMEN", F_BOLD, 7.5, PUTIH_LEMBUT);
        teksKanan(k, W - M, 60, judul, F_BOLD, ukuran, PUTIH);

        // ---- isi ----
        double y = Y0;
        for (Blok b : blok) {
            switch (b.jenis) {
                case SEKSI:
                    y += 10;
                    k.teks(M, y + 11, b.kiri.toUpperCase(Locale.ROOT), F_BOLD, 10.5, HIJAU);
                    k.garis(M, y + 16, W - M, y + 16, HIJAU_GARIS, 0.75);
                    y += 20;
                    break;
                case ITEM:
                    k.teks(M + 4, y + 13, b.kiri, F_REG, 10.5, TEKS);
                    teksKanan(k, W - M - 4, y + 13, b.kanan, F_BOLD, 10.5, TEKS);
                    y += 19;
                    break;
                case TOTAL:
                    y += 8;
                    k.rect(M, y, W - 2 * M, 26, HIJAU_MUDA);
                    k.rect(M, y, 3, 26, HIJAU);
                    k.teks(M + 12, y + 17, b.kiri, F_BOLD, 10.5, HIJAU);
                    teksKanan(k, W - M - 10, y + 17, b.kanan, F_BOLD, 10.5, HIJAU);
                    y += 34;
                    break;
                case TEKS:
                    k.teks(M + 4, y + 12, b.kiri, F_REG, 9.5, TEKS_ABU);
                    y += 17;
                    break;
                case GARIS:
                    y += 6;
                    k.garis(M, y, W - M, y, GARIS, 0.75);
                    y += 9;
                    break;
                default:
                    y += 8;
                    break;
            }
        }

        // ---- footer ----
        k.garis(M, 786, W - M, 786, GARIS, 0.75);
        k.teks(M, 802, "Kala Kopi Menggoda  -  Sistem Keuangan", F_REG, 8, TEKS_ABU);
        double lapang = W - 2 * M;
        String tengah = "Dicetak " + FormatUtil.tanggalPanjang(LocalDate.now());
        k.teks(M + (lapang - lebarHelv(tengah, F_REG, 8)) / 2, 802, tengah, F_REG, 8, TEKS_ABU);
        teksKanan(k, W - M, 802, "Halaman " + (page + 1) + " / " + total,
            F_REG, 8, TEKS_ABU);
    }

    // ==================================================================
    // PDF
    // ==================================================================

    /** Ubah karakter non-Latin1 (mis. em dash) menjadi padanan ASCII. */
    static String ascii(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\u2014' || c == '\u2013') sb.append('-');
            else if (c == '\u2264' || c == '\u2265') sb.append(c == '\u2264' ? "<=" : ">=");
            else if (c == '\u2713') sb.append('v');
            else if (c >= 32 && c <= 126) sb.append(c);
            else if (c < 32) sb.append(' ');
            else sb.append('?');
        }
        return sb.toString();
    }

    private static String esc(String s) {
        return ascii(s).replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    /** Kanvas PDF: menulis operator halaman ke StringBuilder. */
    private static final class PdfKanvas implements Kanvas {
        final StringBuilder sb = new StringBuilder();

        private double py(double y) { return H - y; }

        @Override public void rect(double x, double y, double w, double h, int warna) {
            sb.append(rgb(warna)).append(" rg ").append(angka(x)).append(' ')
              .append(angka(py(y + h))).append(' ').append(angka(w)).append(' ')
              .append(angka(h)).append(" re f\n");
        }

        @Override public void garis(double x1, double y1, double x2, double y2,
                                    int warna, double tebal) {
            sb.append(rgb(warna)).append(" RG ").append(angka(tebal)).append(" w ")
              .append(angka(x1)).append(' ').append(angka(py(y1))).append(" m ")
              .append(angka(x2)).append(' ').append(angka(py(y2))).append(" l S\n");
        }

        @Override public void teks(double x, double y, String s, int font,
                                   double ukuran, int warna) {
            String fn = font == F_BOLD ? "F2" : font == F_OBL ? "F3" : "F1";
            sb.append("BT /").append(fn).append(' ').append(angka(ukuran))
              .append(" Tf ").append(rgb(warna)).append(" rg 1 0 0 1 ")
              .append(angka(x)).append(' ').append(angka(py(y))).append(" Tm (")
              .append(esc(s)).append(") Tj ET\n");
        }
    }

    /**
     * Tulis laporan sebagai berkas PDF A4 multi-halaman tanpa pustaka luar.
     * Tata letak: kop hijau, Helvetica, seksi bergaris, nilai rata kanan,
     * baris total disorot, footer bernomor halaman.
     */
    public static void tulisPdf(File berkas, String judul, String isi) throws IOException {
        List<List<Blok>> halaman = tata(isi);
        int total = halaman.size();

        List<byte[]> objek = new ArrayList<>();
        objek.add(null); // indeks 0 = objek 1
        objek.add("<< /Type /Catalog /Pages 2 0 R >>".getBytes(StandardCharsets.ISO_8859_1));
        StringBuilder kids = new StringBuilder("[");
        int idKontenPertama = 6;
        int idHalamanPertama = idKontenPertama + total;
        for (int i = 0; i < total; i++) {
            if (i > 0) kids.append(" ");
            kids.append(idHalamanPertama + i).append(" 0 R");
        }
        kids.append("]");
        objek.add(("<< /Type /Pages /Kids " + kids + " /Count " + total + " >>")
            .getBytes(StandardCharsets.ISO_8859_1));
        objek.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>"
            .getBytes(StandardCharsets.ISO_8859_1));
        objek.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>"
            .getBytes(StandardCharsets.ISO_8859_1));
        objek.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Oblique >>"
            .getBytes(StandardCharsets.ISO_8859_1));
        for (int i = 0; i < total; i++) {
            PdfKanvas k = new PdfKanvas();
            gambar(k, judul, halaman.get(i), i, total);
            String isiHal = k.sb.toString();
            byte[] b = isiHal.getBytes(StandardCharsets.ISO_8859_1);
            objek.add(("<< /Length " + b.length + " >>\nstream\n" + isiHal + "endstream")
                .getBytes(StandardCharsets.ISO_8859_1));
        }
        for (int i = 0; i < total; i++) {
            objek.add(("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + W + " " + H + "] "
                + "/Resources << /Font << /F1 3 0 R /F2 4 0 R /F3 5 0 R >> >> /Contents "
                + (idKontenPertama + i) + " 0 R >>").getBytes(StandardCharsets.ISO_8859_1));
        }
        int totalObjek = 5 + total * 2;

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] kepala = "%PDF-1.4\n".getBytes(StandardCharsets.ISO_8859_1);
        out.write(kepala, 0, kepala.length);
        out.write(new byte[]{(byte) '%', (byte) 0xE2, (byte) 0xE3, (byte) 0xCF,
            (byte) 0xD3, '\n'}, 0, 6);
        List<Integer> offset = new ArrayList<>();
        offset.add(0);
        for (int i = 1; i <= totalObjek; i++) {
            offset.add(out.size());
            out.write((i + " 0 obj\n").getBytes(StandardCharsets.ISO_8859_1));
            byte[] b = objek.get(i);
            out.write(b, 0, b.length);
            out.write("\nendobj\n".getBytes(StandardCharsets.ISO_8859_1));
        }
        int xrefPos = out.size();
        StringBuilder xref = new StringBuilder();
        xref.append("xref\n0 ").append(totalObjek + 1).append("\n");
        xref.append("0000000000 65535 f \n");
        for (int i = 1; i <= totalObjek; i++) {
            xref.append(String.format(Locale.ROOT, "%010d 00000 n \n", offset.get(i)));
        }
        xref.append("trailer\n<< /Size ").append(totalObjek + 1)
            .append(" /Root 1 0 R >>\nstartxref\n").append(xrefPos).append("\n%%EOF\n");
        byte[] xb = xref.toString().getBytes(StandardCharsets.ISO_8859_1);
        out.write(xb, 0, xb.length);
        try (FileOutputStream fos = new FileOutputStream(berkas)) {
            fos.write(out.toByteArray());
        }
    }

    // ==================================================================
    // Printer
    // ==================================================================

    /** Kanvas printer: menggambar ke Graphics2D dengan koordinat halaman A4. */
    private static final class G2dKanvas implements Kanvas {
        private final Graphics2D g;
        G2dKanvas(Graphics2D g) { this.g = g; }

        @Override public void rect(double x, double y, double w, double h, int warna) {
            g.setColor(new Color(warna));
            g.fill(new Rectangle2D.Double(x, y, w, h));
        }

        @Override public void garis(double x1, double y1, double x2, double y2,
                                    int warna, double tebal) {
            g.setColor(new Color(warna));
            g.setStroke(new BasicStroke((float) tebal));
            g.draw(new Line2D.Double(x1, y1, x2, y2));
        }

        @Override public void teks(double x, double y, String s, int font,
                                   double ukuran, int warna) {
            int gaya = font == F_BOLD ? Font.BOLD : font == F_OBL ? Font.ITALIC : Font.PLAIN;
            g.setFont(new Font("SansSerif", gaya, (int) Math.round(ukuran)));
            g.setColor(new Color(warna));
            g.drawString(ascii(s), (float) x, (float) y);
        }
    }

    /** Printable multi-halaman dengan tata letak yang sama seperti PDF. */
    public static Printable printable(String judul, String isi) {
        final List<List<Blok>> halaman = tata(isi);
        final int total = halaman.size();
        return (g, pf, page) -> {
            if (page >= total) return Printable.NO_SUCH_PAGE;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            double s = Math.min(pf.getImageableWidth() / W, pf.getImageableHeight() / H);
            g2.translate(pf.getImageableX(), pf.getImageableY());
            g2.scale(s, s);
            gambar(new G2dKanvas(g2), judul, halaman.get(page), page, total);
            g2.dispose();
            return Printable.PAGE_EXISTS;
        };
    }

    /** Tampilkan dialog printer lalu cetak; mengembalikan false bila dibatalkan. */
    public static boolean kePrinter(String namaJob, String judul, String isi) throws Exception {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName(namaJob);
        job.setPrintable(printable(judul, isi));
        if (!job.printDialog()) return false;
        job.print();
        return true;
    }
}
