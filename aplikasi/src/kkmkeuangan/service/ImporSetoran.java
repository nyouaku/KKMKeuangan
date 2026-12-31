package kkmkeuangan.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kkmkeuangan.model.Transaksi;
import kkmkeuangan.dao.TransaksiDAO;

/**
 * Impor setoran harian dari berkas CSV hasil ekspor POS.
 *
 * Format kolom minimal (header bersifat fleksibel nama, urutan bebas):
 *   tanggal;gerai;kategori;tunai;non_tunai;keterangan
 *
 * Aturan pembacaan:
 *   - Pemisah kolom: ; atau ,
 *   - Baris berawalan '#' dianggap komentar dan dilewati
 *   - Tanggal diterima dalam format yyyy-MM-dd, dd-MM-yyyy, atau dd/MM/yyyy
 *   - Nominal menerima "Rp", titik ribuan, koma desimal, spasi
 *   - Gerai dicocokkan lewat daftar (id_gerai, nama) yang dikirim pemanggil
 *   - Baris tidak valid tidak menghentikan impor; kumpul di daftar kesalahan
 */
public class ImporSetoran {

    /** Satu baris hasil impor: berhasil atau gagal. */
    public static class Hasil {
        public final int barisCsv;
        public final Transaksi data;
        public final String pesan;
        public final boolean sukses;
        public Hasil(int barisCsv, Transaksi data, String pesan, boolean sukses) {
            this.barisCsv = barisCsv;
            this.data = data;
            this.pesan = pesan;
            this.sukses = sukses;
        }
        public static Hasil gagal(int baris, String pesan) {
            return new Hasil(baris, null, pesan, false);
        }
        public static Hasil ok(int baris, Transaksi t) {
            return new Hasil(baris, t, null, true);
        }
    }

    /** Ringkasan akhir proses impor. */
    public static class Ringkasan {
        public int total, berhasil, gagal;
        public final List<Hasil> kesalahan = new ArrayList<>();
        public final List<Hasil> valid = new ArrayList<>();
        public void tambah(Hasil h) {
            total++;
            if (h.sukses) { berhasil++; valid.add(h); }
            else { gagal++; kesalahan.add(h); }
        }
        public String ringkas() {
            return "Total " + total + " baris — " + berhasil + " berhasil, "
                 + gagal + " gagal.";
        }
    }

    private static final DateTimeFormatter[] FORMAT_TGL = {
        DateTimeFormatter.ofPattern("yyyy-MM-dd"),
        DateTimeFormatter.ofPattern("dd-MM-yyyy"),
        DateTimeFormatter.ofPattern("dd/MM/yyyy"),
    };

    /** Nama alternatif yang diterima untuk setiap kolom. */
    private static final Map<String, String[]> ALIAS;
    static {
        ALIAS = new LinkedHashMap<>();
        ALIAS.put("tanggal", new String[]{"tanggal", "tgl", "date", "waktu"});
        ALIAS.put("gerai",   new String[]{"gerai", "outlet", "cabang", "store"});
        ALIAS.put("kategori",new String[]{"kategori", "category"});
        ALIAS.put("tunai",   new String[]{"tunai", "cash", "penjualan_tunai", "penjualan tunai"});
        ALIAS.put("non_tunai", new String[]{"non_tunai", "non-tunai", "nontunai",
            "non tunai", "cashless", "digital", "qr", "qris", "kartu"});
        ALIAS.put("keterangan", new String[]{"keterangan", "catatan", "note", "notes"});
        ALIAS.put("jenis",   new String[]{"jenis", "type", "tipe"});
    }

    /**
     * Baca dan parse CSV.
     * @param berkas        berkas CSV
     * @param daftarGerai   id -> nama gerai, untuk pencocokan
     * @param kategoriBaku  bila kategori kosong, dipakai nilai ini
     * @param kategoriSet   set kategori yang dikenal (untuk peringatan)
     * @return ringkasan hasil
     */
    public Ringkasan proses(File berkas,
                            Map<Integer, String> daftarGerai,
                            String kategoriBaku,
                            java.util.Set<String> kategoriSet) {
        Ringkasan ring = new Ringkasan();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(berkas), StandardCharsets.UTF_8))) {
            String baris;
            int no = 0;
            String[] kolom = null;
            while ((baris = br.readLine()) != null) {
                no++;
                baris = baris.strip();
                if (baris.isEmpty() || baris.startsWith("#")) continue;
                String[] cell = pecah(baris);
                if (kolom == null) {
                    kolom = petakanHeader(cell);
                    if (kolom == null) {
                        ring.tambah(Hasil.gagal(no, "Baris header tidak dikenal"));
                        return ring;
                    }
                    continue;
                }
                ring.tambah(prosesBaris(no, cell, kolom, daftarGerai,
                                        kategoriBaku, kategoriSet));
            }
            if (kolom == null) {
                ring.tambah(Hasil.gagal(no, "Berkas tidak memuat baris data"));
            }
        } catch (Exception e) {
            ring.tambah(Hasil.gagal(0, "Gagal membaca berkas: " + e.getMessage()));
        }
        return ring;
    }

    /** Pecah satu baris CSV dengan dukungan tanda kutip. */
    static String[] pecah(String baris) {
        List<String> out = new ArrayList<>();
        boolean dalamKutip = false;
        StringBuilder sb = new StringBuilder();
        String sep = baris.contains(";") ? ";" : ",";
        for (int i = 0; i < baris.length(); i++) {
            char c = baris.charAt(i);
            if (c == '"') {
                dalamKutip = !dalamKutip;
            } else if (!dalamKutip && c == sep.charAt(0)) {
                out.add(sb.toString().strip());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        out.add(sb.toString().strip());
        return out.toArray(new String[0]);
    }

    /** Susun pemetaan kolom ke nama baku; null bila header tak dikenal. */
    static String[] petakanHeader(String[] cell) {
        String[] out = new String[8];
        boolean cocok = false;
        for (int i = 0; i < cell.length && i < 8; i++) {
            String baku = baku(cell[i]);
            for (Map.Entry<String, String[]> e : ALIAS.entrySet()) {
                for (String alias : e.getValue()) {
                    if (baku(alias).equals(baku)) {
                        out[i] = e.getKey();
                        cocok = true;
                    }
                }
            }
        }
        // wajib ada tanggal
        for (String k : out) if ("tanggal".equals(k)) return out;
        return cocok ? out : null;
    }

    private static String baku(String s) {
        return s == null ? "" : s.toLowerCase().replace("_", " ").replace("-", " ").strip();
    }

    /** Proses satu baris data menjadi Transaksi; kembalikan hasilnya. */
    private Hasil prosesBaris(int no, String[] cell, String[] kolom,
                              Map<Integer, String> daftarGerai,
                              String kategoriBaku,
                              java.util.Set<String> kategoriSet) {
        LocalDate tanggal = null;
        Integer idGerai = null;
        String kategori = null, keterangan = "", jenis = "Penerimaan";
        BigDecimal tunai = null, nonTunai = null;
        for (int i = 0; i < kolom.length && i < cell.length; i++) {
            String k = kolom[i];
            String v = cell[i];
            if (k == null || v == null) continue;
            switch (k) {
                case "tanggal":
                    tanggal = parseTanggal(v); break;
                case "gerai":
                    idGerai = cocokGerai(v, daftarGerai); break;
                case "kategori":
                    kategori = v.strip(); break;
                case "tunai":
                    tunai = parseNominal(v); break;
                case "non_tunai":
                    nonTunai = parseNominal(v); break;
                case "keterangan":
                    keterangan = v.strip(); break;
                case "jenis":
                    if (v.toLowerCase().contains("pengeluaran")) jenis = "Pengeluaran";
                    break;
            }
        }
        if (tanggal == null) return Hasil.gagal(no, "Tanggal tidak valid");
        if (tunai == null && nonTunai == null)
            return Hasil.gagal(no, "Kolom tunai dan non_tunai keduanya kosong");
        if (idGerai == null) return Hasil.gagal(no, "Nama gerai tidak dikenal");
        if (kategori == null || kategori.isEmpty()) kategori = kategoriBaku;
        if (kategoriBaku != null && !kategoriSet.contains(kategori)) {
            // tetap lanjut, tapi ditandai supaya penguji tahu
            keterangan = "[kategori tak dikenal] " + keterangan;
        }
        BigDecimal t = tunai == null ? BigDecimal.ZERO : tunai;
        BigDecimal nt = nonTunai == null ? BigDecimal.ZERO : nonTunai;
        BigDecimal total = t.add(nt);
        if (total.signum() <= 0) return Hasil.gagal(no, "Total nominal tidak boleh nol");

        Transaksi tr = new Transaksi();
        tr.setTanggal(tanggal);
        tr.setJenis(jenis);
        tr.setKategori(kategori);
        tr.setJumlah(total);
        tr.setTunai(t);
        tr.setNonTunai(nt);
        tr.setMetodeBayar(nt.signum() == 0 ? "Tunai"
                        : (t.signum() == 0 ? "QRIS" : "Campuran"));
        tr.setPenerima("Kas Gerai");
        tr.setKeterangan(keterangan);
        tr.setStatus("Menunggu Verifikasi");
        tr.setIdGerai(idGerai);
        return Hasil.ok(no, tr);
    }

    /** Cari id gerai dari teks nama; kembalikan null bila tak cocok. */
    private Integer cocokGerai(String teks, Map<Integer, String> daftar) {
        if (teks == null) return null;
        String target = teks.toLowerCase().strip();
        for (Map.Entry<Integer, String> e : daftar.entrySet()) {
            String nama = e.getValue() == null ? "" : e.getValue().toLowerCase();
            if (nama.contains(target) || target.contains(nama)) return e.getKey();
        }
        // cocokkan kata kunci kota umum
        for (Map.Entry<Integer, String> e : daftar.entrySet()) {
            String[] parts = e.getValue() == null ? new String[0]
                            : e.getValue().toLowerCase().split("\\s+");
            for (String p : parts) {
                if (p.length() > 3 && target.contains(p)) return e.getKey();
            }
        }
        return null;
    }

    static LocalDate parseTanggal(String v) {
        String s = v.trim();
        for (DateTimeFormatter f : FORMAT_TGL) {
            try { return LocalDate.parse(s, f); } catch (Exception ignored) {}
        }
        return null;
    }

    /** Uraikan "Rp 1.234.567,50" atau "1234567" menjadi BigDecimal. */
    static BigDecimal parseNominal(String v) {
        if (v == null) return null;
        String s = v.trim();
        if (s.isEmpty()) return null;
        s = s.replace("Rp", "").replace("Rp ", "").strip();
        s = s.replace(" ", " ");
        boolean adaDesimal = s.contains(",");
        s = s.replace(".", "").replace(",", adaDesimal ? "." : "");
        s = s.replaceAll("[^0-9.]", "");
        if (s.isEmpty() || s.equals(".")) return null;
        try { return new BigDecimal(s); } catch (Exception e) { return null; }
    }

    /** Nama berkas yang disarankan untuk PC tujuan (periode berjalan). */
    public static String namaSaranCsv() {
        return "setoran_" + YearMonth.now() + ".csv";
    }
}