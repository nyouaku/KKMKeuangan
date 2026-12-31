package kkmkeuangan.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kkmkeuangan.dao.TransaksiDAO;
import kkmkeuangan.model.Transaksi;

/**
 * Menyusun Neraca (balance sheet) sederhana dari transaksi terverifikasi.
 * Neraca = Aset = Kewajiban + Ekuitas.
 * Aset    = kas (penerimaan - pengeluaran) + perlengkapan/bahan (kategori persediaan)
 * Kewajiban = utang pemasok (pengeluaran kategori utang belum tercatat lunas)
 * Ekuitas = modal awal + laba bersih periode berjalan
 *
 * Catatan: penyusunan ini disederhanakan karena transaksi KKM hanya mencatat
 * kas masuk/keluar, bukan jurnal berpasangan. Neraca disusun dengan memetakan
 * kategori transaksi ke pos neraca.
 */
public class NeracaKeuangan {

    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private final LocalDate perTanggal;
    private final Integer idGerai;   // null = konsolidasi semua gerai

    private BigDecimal totalAset;
    private BigDecimal totalKewajiban;
    private BigDecimal totalEkuitas;

    public NeracaKeuangan(LocalDate perTanggal, Integer idGerai) {
        this.perTanggal = perTanggal;
        this.idGerai = idGerai;
    }

    public NeracaKeuangan hitung() throws Exception {
        // ambil seluruh transaksi terverifikasi s.d. tanggal
        List<Transaksi> all = transaksiDAO.findByPeriode(null, LocalDate.of(2000, 1, 1), perTanggal);
        BigDecimal kas = BigDecimal.ZERO;
        // kategori yang dianggap pos kewajiban
        Map<String, BigDecimal> kewajibanPos = new LinkedHashMap<>();

        for (Transaksi t : all) {
            if (idGerai != null && !idGerai.equals(t.getIdGerai())) continue;
            String kat = t.getKategori() == null ? "" : t.getKategori().toLowerCase();
            boolean utang = kat.contains("utang") || kat.contains("piutang");
            if ("Penerimaan".equals(t.getJenis())) {
                if (!utang) kas = kas.add(t.getJumlah());
                else kewajibanPos.merge("Utang/Piutang", t.getJumlah(), BigDecimal::add);
            } else {
                if (!utang) kas = kas.subtract(t.getJumlah());
                else kewajibanPos.merge("Utang/Piutang", t.getJumlah().negate(), BigDecimal::add);
            }
        }

        totalAset = kas.max(BigDecimal.ZERO);
        BigDecimal kew = kewajibanPos.values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add).max(BigDecimal.ZERO);
        totalKewajiban = kew;
        totalEkuitas = totalAset.subtract(totalKewajiban);
        return this;
    }

    public BigDecimal getTotalAset() { return totalAset; }
    public BigDecimal getTotalKewajiban() { return totalKewajiban; }
    public BigDecimal getTotalEkuitas() { return totalEkuitas; }

    /** Teks neraca untuk dicetak/ditampilkan. */
    public String formatTeks(java.text.NumberFormat nf) {
        StringBuilder sb = new StringBuilder();
        sb.append("NERACA SEDERHANA\n");
        sb.append("Per tanggal: ").append(perTanggal);
        sb.append(idGerai == null ? "  (Konsolidasi semua gerai)\n" : "  (Gerai)\n\n");
        sb.append("ASET\n");
        sb.append("  Kas dan setara kas : ").append(nf.format(totalAset)).append("\n\n");
        sb.append("KEWAJIBAN\n");
        sb.append("  Utang usaha        : ").append(nf.format(totalKewajiban)).append("\n\n");
        sb.append("EKUITAS\n");
        sb.append("  Ekuitas pemilik    : ").append(nf.format(totalEkuitas)).append("\n\n");
        sb.append("Aset = Kewajiban + Ekuitas\n");
        return sb.toString();
    }

    /** Baris untuk tabel UI: [Pos, Nilai]. */
    public List<Object[]> barisTabel(java.text.NumberFormat nf) {
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{"ASET", ""});
        rows.add(new Object[]{"  Kas dan setara kas", nf.format(totalAset)});
        rows.add(new Object[]{"  Total Aset", nf.format(totalAset)});
        rows.add(new Object[]{"", ""});
        rows.add(new Object[]{"KEWAJIBAN", ""});
        rows.add(new Object[]{"  Utang usaha", nf.format(totalKewajiban)});
        rows.add(new Object[]{"  Total Kewajiban", nf.format(totalKewajiban)});
        rows.add(new Object[]{"", ""});
        rows.add(new Object[]{"EKUITAS", ""});
        rows.add(new Object[]{"  Ekuitas pemilik", nf.format(totalEkuitas)});
        rows.add(new Object[]{"", ""});
        rows.add(new Object[]{"Kewajiban + Ekuitas", nf.format(totalKewajiban.add(totalEkuitas))});
        return rows;
    }
}
