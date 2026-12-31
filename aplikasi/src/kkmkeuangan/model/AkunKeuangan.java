package kkmkeuangan.model;

import java.math.BigDecimal;

/** Entitas akun keuangan (tabel akun_keuangan). */
public class AkunKeuangan {

    private int idAkun;
    private String kodeAkun;
    private String namaAkun;
    private String tipe;   // Aset / Kewajiban / Pendapatan / Beban
    private String status;
    private BigDecimal saldo; // hasil agregasi, bukan kolom tabel

    public AkunKeuangan() { }

    public int getIdAkun() { return idAkun; }
    public void setIdAkun(int idAkun) { this.idAkun = idAkun; }

    public String getKodeAkun() { return kodeAkun; }
    public void setKodeAkun(String kodeAkun) { this.kodeAkun = kodeAkun; }

    public String getNamaAkun() { return namaAkun; }
    public void setNamaAkun(String namaAkun) { this.namaAkun = namaAkun; }

    public String getTipe() { return tipe; }
    public void setTipe(String tipe) { this.tipe = tipe; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getSaldo() { return saldo; }
    public void setSaldo(BigDecimal saldo) { this.saldo = saldo; }
}
