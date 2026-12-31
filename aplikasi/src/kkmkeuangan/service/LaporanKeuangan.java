package kkmkeuangan.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import kkmkeuangan.dao.PenggajianDAO;
import kkmkeuangan.dao.TransaksiDAO;
import kkmkeuangan.model.Transaksi;

/**
 * Menyusun ringkasan keuangan dari data terverifikasi (F6, RB-11).
 * Penerimaan = Penerimaan terverifikasi.
 * Pengeluaran = Pengeluaran terverifikasi + gaji periode.
 */
public class LaporanKeuangan {

    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private final PenggajianDAO gajiDAO = new PenggajianDAO();

    private final LocalDate awal;
    private final LocalDate akhir;

    private BigDecimal penerimaan;
    private BigDecimal pengeluaran;
    private BigDecimal gaji;
    private List<Transaksi> daftar;

    public LaporanKeuangan(LocalDate awal, LocalDate akhir) {
        this.awal = awal;
        this.akhir = akhir;
    }

    public LaporanKeuangan hitung() throws Exception {
        penerimaan = transaksiDAO.totalTerverifikasi("Penerimaan", awal, akhir);
        daftar = transaksiDAO.findByPeriode(null, awal, akhir);
        BigDecimal pengeluaranTransaksi =
            transaksiDAO.totalTerverifikasi("Pengeluaran", awal, akhir);
        // gaji bulan berjalan (asumsi periode YYYY-MM dari awal bulan)
        String periode = awal.toString().substring(0, 7); // YYYY-MM
        gaji = gajiDAO.totalPeriode(periode);
        pengeluaran = pengeluaranTransaksi.add(gaji);
        return this;
    }

    public BigDecimal getPenerimaan() { return penerimaan; }
    public BigDecimal getPengeluaran() { return pengeluaran; }
    public BigDecimal getGaji() { return gaji; }
    public List<Transaksi> getDaftar() { return daftar; }
    public BigDecimal getLabaKotor() { return penerimaan.subtract(pengeluaran); }

    /** Format laporan laba rugi dalam teks. */
    public String formatTeks(java.text.NumberFormat nf) {
        StringBuilder sb = new StringBuilder();
        sb.append("Periode: ").append(awal).append(" s/d ").append(akhir).append("\n\n");
        sb.append("PENDAPATAN\n");
        sb.append("  Penjualan terverifikasi : ").append(nf.format(penerimaan)).append("\n\n");
        sb.append("BEBAN\n");
        sb.append("  Beban operasional       : ").append(nf.format(pengeluaran.subtract(gaji))).append("\n");
        sb.append("  Beban gaji              : ").append(nf.format(gaji)).append("\n");
        sb.append("  Total beban             : ").append(nf.format(pengeluaran)).append("\n\n");
        sb.append("LABA BERSIH : ").append(nf.format(getLabaKotor())).append("\n");
        return sb.toString();
    }

    /** Format laporan arus kas: penerimaan, pengeluaran, arus bersih (KF-07). */
    public String formatArusKas(java.text.NumberFormat nf) {
        StringBuilder sb = new StringBuilder();
        sb.append("LAPORAN ARUS KAS\n");
        sb.append("Periode: ").append(awal).append(" s/d ").append(akhir).append("\n\n");
        sb.append("ARUS KAS MASUK (Penerimaan terverifikasi)\n");
        // rincian penerimaan per kategori
        java.util.Map<String, BigDecimal> masuk = new java.util.LinkedHashMap<>();
        java.util.Map<String, BigDecimal> keluar = new java.util.LinkedHashMap<>();
        if (daftar != null) {
            for (Transaksi t : daftar) {
                String kategori = t.getKategori() == null ? "Lain-lain" : t.getKategori();
                if ("Penerimaan".equals(t.getJenis())) {
                    masuk.merge(kategori, t.getJumlah(), BigDecimal::add);
                } else {
                    keluar.merge(kategori, t.getJumlah(), BigDecimal::add);
                }
            }
        }
        for (var e : masuk.entrySet()) {
            sb.append("  ").append(pad(e.getKey(), 24)).append(": ")
              .append(nf.format(e.getValue())).append("\n");
        }
        sb.append("  ").append(pad("Total kas masuk", 24)).append(": ")
          .append(nf.format(penerimaan)).append("\n\n");

        sb.append("ARUS KAS KELUAR\n");
        for (var e : keluar.entrySet()) {
            sb.append("  ").append(pad(e.getKey(), 24)).append(": ")
              .append(nf.format(e.getValue())).append("\n");
        }
        sb.append("  ").append(pad("Beban gaji", 24)).append(": ")
          .append(nf.format(gaji)).append("\n");
        sb.append("  ").append(pad("Total kas keluar", 24)).append(": ")
          .append(nf.format(pengeluaran)).append("\n\n");

        BigDecimal bersih = getLabaKotor();
        sb.append("ARUS KAS BERSIH : ").append(nf.format(bersih)).append("\n");
        sb.append(bersih.signum() >= 0 ? "(Surplus)" : "(Defisit)").append("\n");
        return sb.toString();
    }

    private static String pad(String s, int n) {
        return s.length() >= n ? s : s + " ".repeat(n - s.length());
    }
}
