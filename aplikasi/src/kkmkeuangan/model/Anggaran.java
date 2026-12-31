package kkmkeuangan.model;

import java.math.BigDecimal;

/** Entitas anggaran bulanan per kategori (tabel anggaran). */
public class Anggaran {

    private int idAnggaran;
    private Integer idGerai;      // null = gabungan semua gerai
    private String namaGerai;     // untuk tampilan
    private String periode;       // YYYY-MM
    private String kategori;
    private BigDecimal nominal;   // anggaran yang ditetapkan
    private BigDecimal realisasi; // hasil agregasi pengeluaran
    private String catatan;

    public Anggaran() { }

    public int getIdAnggaran() { return idAnggaran; }
    public void setIdAnggaran(int idAnggaran) { this.idAnggaran = idAnggaran; }

    public Integer getIdGerai() { return idGerai; }
    public void setIdGerai(Integer idGerai) { this.idGerai = idGerai; }

    public String getNamaGerai() { return namaGerai; }
    public void setNamaGerai(String namaGerai) { this.namaGerai = namaGerai; }

    public String getPeriode() { return periode; }
    public void setPeriode(String periode) { this.periode = periode; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public BigDecimal getNominal() { return nominal; }
    public void setNominal(BigDecimal nominal) { this.nominal = nominal; }

    public BigDecimal getRealisasi() { return realisasi; }
    public void setRealisasi(BigDecimal realisasi) { this.realisasi = realisasi; }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    /** Selisih = anggaran - realisasi (positif = hemat, negatif = lebih). */
    public BigDecimal getSelisih() {
        BigDecimal n = nominal == null ? BigDecimal.ZERO : nominal;
        BigDecimal r = realisasi == null ? BigDecimal.ZERO : realisasi;
        return n.subtract(r);
    }

    /** Persen terpakai (0-999). */
    public int getPersenTerpakai() {
        BigDecimal n = nominal == null ? BigDecimal.ZERO : nominal;
        BigDecimal r = realisasi == null ? BigDecimal.ZERO : realisasi;
        if (n.signum() == 0) return r.signum() > 0 ? 999 : 0;
        return r.multiply(new BigDecimal("100")).divide(n, 0, java.math.RoundingMode.HALF_UP)
                .min(new BigDecimal(999)).intValue();
    }
}
