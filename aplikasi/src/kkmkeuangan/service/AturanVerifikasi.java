package kkmkeuangan.service;

import java.math.BigDecimal;
import kkmkeuangan.model.Pengguna;

/**
 * Aturan bisnis yang membatasi siapa boleh menyetujui sebuah transaksi.
 * Dipisah dari UI agar dapat diuji tanpa membuka dialog.
 *
 * Mencakup:
 *  - RB-07: pengaju tidak boleh menyetujui pengajuannya sendiri.
 *  - RB-08: pengeluaran di atas Rp5.000.000 hanya boleh disetujui Pemilik.
 */
public final class AturanVerifikasi {

    /** Batas nominal RB-08 (persetujuan harus Pemilik bila MELEBIHI nilai ini). */
    public static final BigDecimal BATAS_RB08 = new BigDecimal("5000000");

    private AturanVerifikasi() { }

    /**
     * Apakah {@code penyetuju} boleh memverifikasi transaksi ini.
     *
     * @param penyetuju   pengguna yang sedang login
     * @param idPengaju   id pengguna yang mengajukan transaksi
     * @param jenis       "Penerimaan" / "Pengeluaran"
     * @param jumlah      nominal transaksi (boleh null)
     */
    public static boolean bolehSetujui(Pengguna penyetuju, int idPengaju,
                                       String jenis, BigDecimal jumlah) {
        return alasanTolak(penyetuju, idPengaju, jenis, jumlah) == null;
    }

    /**
     * Alasan mengapa penyetuju tidak berwenang, atau null bila berwenang.
     * Teks siap ditampilkan ke pengguna dan menyebut kode aturannya.
     */
    public static String alasanTolak(Pengguna penyetuju, int idPengaju,
                                     String jenis, BigDecimal jumlah) {
        if (penyetuju == null) return "Pengguna tidak dikenal.";

        // RB-07 berlaku untuk semua peran, termasuk Pemilik
        if (penyetuju.getIdPengguna() == idPengaju) {
            return "Anda mengajukan transaksi ini.\n"
                 + "Sesuai aturan bisnis RB-07, persetujuan harus dilakukan "
                 + "pengguna lain.";
        }

        if ("Pengeluaran".equals(jenis) && jumlah != null
                && jumlah.compareTo(BATAS_RB08) > 0
                && !"Pemilik".equals(penyetuju.getPeran())) {
            return "Pengeluaran sebesar " + kkmkeuangan.util.FormatUtil.rupiah(jumlah)
                 + " melebihi batas " + kkmkeuangan.util.FormatUtil.rupiah(BATAS_RB08) + ".\n"
                 + "Sesuai aturan bisnis RB-08, persetujuan hanya boleh diberikan "
                 + "oleh Pemilik.";
        }

        return null;
    }

    /** Hasil penyaringan sekumpulan transaksi terhadap wewenang satu pengguna. */
    public static final class Pemilihan {
        /** Transaksi yang boleh disetujui pengguna ini. */
        public final java.util.List<kkmkeuangan.model.Transaksi> boleh = new java.util.ArrayList<>();
        /** Transaksi yang ditolak, beserta alasannya. */
        public final java.util.List<kkmkeuangan.model.Transaksi> ditolak = new java.util.ArrayList<>();

        public boolean semuaBoleh() { return ditolak.isEmpty(); }
    }

    /**
     * Pisahkan transaksi menjadi yang boleh dan tidak boleh disetujui
     * pengguna ini. Dipakai verifikasi massal: yang tidak berwenang
     * dilewati dengan laporan, bukan menggagalkan seluruh proses.
     */
    public static Pemilihan saring(java.util.List<kkmkeuangan.model.Transaksi> daftar,
                                   Pengguna penyetuju) {
        Pemilihan hasil = new Pemilihan();
        for (kkmkeuangan.model.Transaksi t : daftar) {
            if (bolehSetujui(penyetuju, t.getIdPengguna(), t.getJenis(), t.getJumlah())) {
                hasil.boleh.add(t);
            } else {
                hasil.ditolak.add(t);
            }
        }
        return hasil;
    }
}
