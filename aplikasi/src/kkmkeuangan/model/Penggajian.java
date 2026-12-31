package kkmkeuangan.model;

import java.math.BigDecimal;

/**
 * Entitas penggajian (tabel penggajian).
 */
public class Penggajian {

    private int idGaji;
    private int idKaryawan;
    private String namaKaryawan; // untuk tampilan
    private String periode;      // YYYY-MM
    private BigDecimal gajiPokok;
    private BigDecimal tunjangan;
    private BigDecimal potongan;
    private String status;       // Draft / Disetujui / Dibayar
    private int idPengguna;      // pengaju (RB-07)
    private String namaPengguna; // untuk tampilan

    public Penggajian() { }

    public int getIdGaji() { return idGaji; }
    public void setIdGaji(int idGaji) { this.idGaji = idGaji; }

    public int getIdKaryawan() { return idKaryawan; }
    public void setIdKaryawan(int idKaryawan) { this.idKaryawan = idKaryawan; }

    public String getNamaKaryawan() { return namaKaryawan; }
    public void setNamaKaryawan(String namaKaryawan) { this.namaKaryawan = namaKaryawan; }

    public String getPeriode() { return periode; }
    public void setPeriode(String periode) { this.periode = periode; }

    public BigDecimal getGajiPokok() { return gajiPokok; }
    public void setGajiPokok(BigDecimal gajiPokok) { this.gajiPokok = gajiPokok; }

    public BigDecimal getTunjangan() { return tunjangan; }
    public void setTunjangan(BigDecimal tunjangan) { this.tunjangan = tunjangan; }

    public BigDecimal getPotongan() { return potongan; }
    public void setPotongan(BigDecimal potongan) { this.potongan = potongan; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }

    public String getNamaPengguna() { return namaPengguna; }
    public void setNamaPengguna(String namaPengguna) { this.namaPengguna = namaPengguna; }

    /** Gaji bersih = pokok + tunjangan - potongan. */
    public BigDecimal getGajiBersih() {
        BigDecimal pokok = gajiPokok == null ? BigDecimal.ZERO : gajiPokok;
        BigDecimal tunj = tunjangan == null ? BigDecimal.ZERO : tunjangan;
        BigDecimal pot = potongan == null ? BigDecimal.ZERO : potongan;
        return pokok.add(tunj).subtract(pot);
    }
}
