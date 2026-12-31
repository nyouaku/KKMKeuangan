package kkmkeuangan.model;

import java.math.BigDecimal;

/** Entitas karyawan (tabel karyawan). */
public class Karyawan {

    private int idKaryawan;
    private String nama;
    private String jabatan;
    private Integer idGerai;
    private String namaGerai; // untuk tampilan
    private BigDecimal gajiPokok;
    private String status;

    public Karyawan() { }

    public int getIdKaryawan() { return idKaryawan; }
    public void setIdKaryawan(int idKaryawan) { this.idKaryawan = idKaryawan; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getJabatan() { return jabatan; }
    public void setJabatan(String jabatan) { this.jabatan = jabatan; }

    public Integer getIdGerai() { return idGerai; }
    public void setIdGerai(Integer idGerai) { this.idGerai = idGerai; }

    public String getNamaGerai() { return namaGerai; }
    public void setNamaGerai(String namaGerai) { this.namaGerai = namaGerai; }

    public BigDecimal getGajiPokok() { return gajiPokok; }
    public void setGajiPokok(BigDecimal gajiPokok) { this.gajiPokok = gajiPokok; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
