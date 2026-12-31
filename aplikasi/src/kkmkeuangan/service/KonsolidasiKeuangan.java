package kkmkeuangan.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import kkmkeuangan.dao.GeraiDAO;
import kkmkeuangan.dao.TransaksiDAO;
import kkmkeuangan.model.Gerai;

/**
 * Konsolidasi keuangan multi-gerai: gabungan seluruh gerai + rincian tiap gerai
 * untuk perbandingan (KF konsolidasi).
 */
public class KonsolidasiKeuangan {

    /** Satu baris ringkasan: gabungan atau satu gerai. */
    public static final class Baris {
        public final String namaGerai;
        public final BigDecimal penerimaan;
        public final BigDecimal pengeluaran;
        public final BigDecimal laba;

        public Baris(String namaGerai, BigDecimal penerimaan, BigDecimal pengeluaran) {
            this.namaGerai = namaGerai;
            this.penerimaan = penerimaan;
            this.pengeluaran = pengeluaran;
            this.laba = penerimaan.subtract(pengeluaran);
        }
    }

    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private final GeraiDAO geraiDAO = new GeraiDAO();

    private final LocalDate awal;
    private final LocalDate akhir;
    private final List<Baris> barisGerai = new ArrayList<>();
    private Baris konsolidasi;

    public KonsolidasiKeuangan(LocalDate awal, LocalDate akhir) {
        this.awal = awal;
        this.akhir = akhir;
    }

    /** Hitung tiap gerai, lalu jumlahkan jadi konsolidasi. */
    public KonsolidasiKeuangan hitung() throws Exception {
        BigDecimal totMasuk = BigDecimal.ZERO;
        BigDecimal totKeluar = BigDecimal.ZERO;
        for (Gerai g : geraiDAO.findAktif()) {
            BigDecimal masuk = transaksiDAO.totalTerverifikasiGerai(
                "Penerimaan", awal, akhir, g.getIdGerai());
            BigDecimal keluar = transaksiDAO.totalTerverifikasiGerai(
                "Pengeluaran", awal, akhir, g.getIdGerai());
            barisGerai.add(new Baris(g.getNamaGerai(), masuk, keluar));
            totMasuk = totMasuk.add(masuk);
            totKeluar = totKeluar.add(keluar);
        }
        konsolidasi = new Baris("KONSOLIDASI (semua gerai)", totMasuk, totKeluar);
        return this;
    }

    public List<Baris> getBarisGerai() { return barisGerai; }
    public Baris getKonsolidasi() { return konsolidasi; }

    /** Semua baris (per gerai + baris konsolidasi) untuk tabel. */
    public List<Baris> semuaBaris() {
        List<Baris> all = new ArrayList<>(barisGerai);
        if (konsolidasi != null) all.add(konsolidasi);
        return all;
    }
}
