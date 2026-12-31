package kkmkeuangan.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Entitas rekonsiliasi kas (tabel rekonsiliasi). */
public class Rekonsiliasi {

    private int idRekon;
    private Integer idGerai;
    private String namaGerai;   // untuk tampilan
    private LocalDate tanggal;
    private BigDecimal saldoBuku;
    private BigDecimal saldoFisik;
    private BigDecimal selisih;
    private String keterangan;
    private String status;      // Cocok / Selisih

    public Rekonsiliasi() { }

    public int getIdRekon() { return idRekon; }
    public void setIdRekon(int idRekon) { this.idRekon = idRekon; }

    public Integer getIdGerai() { return idGerai; }
    public void setIdGerai(Integer idGerai) { this.idGerai = idGerai; }

    public String getNamaGerai() { return namaGerai; }
    public void setNamaGerai(String namaGerai) { this.namaGerai = namaGerai; }

    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }

    public BigDecimal getSaldoBuku() { return saldoBuku; }
    public void setSaldoBuku(BigDecimal saldoBuku) { this.saldoBuku = saldoBuku; }

    public BigDecimal getSaldoFisik() { return saldoFisik; }
    public void setSaldoFisik(BigDecimal saldoFisik) { this.saldoFisik = saldoFisik; }

    public BigDecimal getSelisih() { return selisih; }
    public void setSelisih(BigDecimal selisih) { this.selisih = selisih; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    /** Hitung selisih = fisik - buku, dan status otomatis. */
    public void hitungSelisih() {
        BigDecimal b = saldoBuku == null ? BigDecimal.ZERO : saldoBuku;
        BigDecimal f = saldoFisik == null ? BigDecimal.ZERO : saldoFisik;
        selisih = f.subtract(b);
        status = selisih.signum() == 0 ? "Cocok" : "Selisih";
    }
}
