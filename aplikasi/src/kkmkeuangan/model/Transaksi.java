package kkmkeuangan.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entitas transaksi keuangan (tabel transaksi).
 */
public class Transaksi {

    private int idTransaksi;
    private String nomorBukti;
    private LocalDate tanggal;
    private String jenis;        // Penerimaan / Pengeluaran
    private String kategori;
    private BigDecimal jumlah;
    private BigDecimal tunai;      // rincian setoran gerai (null = bukan setoran)
    private BigDecimal nonTunai;   // rincian setoran gerai
    private String metodeBayar;
    private String penerima;
    private String keterangan;
    private String status;       // Menunggu Verifikasi / Terverifikasi / Ditolak
    private Integer idGerai;
    private String namaGerai;    // untuk tampilan
    private int idPengguna;
    private String namaPengguna; // untuk tampilan

    public Transaksi() { }

    public int getIdTransaksi() { return idTransaksi; }
    public void setIdTransaksi(int idTransaksi) { this.idTransaksi = idTransaksi; }

    public String getNomorBukti() { return nomorBukti; }
    public void setNomorBukti(String nomorBukti) { this.nomorBukti = nomorBukti; }

    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }

    public String getJenis() { return jenis; }
    public void setJenis(String jenis) { this.jenis = jenis; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public BigDecimal getJumlah() { return jumlah; }
    public void setJumlah(BigDecimal jumlah) { this.jumlah = jumlah; }

    public BigDecimal getTunai() { return tunai; }
    public void setTunai(BigDecimal tunai) { this.tunai = tunai; }

    public BigDecimal getNonTunai() { return nonTunai; }
    public void setNonTunai(BigDecimal nonTunai) { this.nonTunai = nonTunai; }

    public String getMetodeBayar() { return metodeBayar; }
    public void setMetodeBayar(String metodeBayar) { this.metodeBayar = metodeBayar; }

    public String getPenerima() { return penerima; }
    public void setPenerima(String penerima) { this.penerima = penerima; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getIdGerai() { return idGerai; }
    public void setIdGerai(Integer idGerai) { this.idGerai = idGerai; }

    public String getNamaGerai() { return namaGerai; }
    public void setNamaGerai(String namaGerai) { this.namaGerai = namaGerai; }

    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }

    public String getNamaPengguna() { return namaPengguna; }
    public void setNamaPengguna(String namaPengguna) { this.namaPengguna = namaPengguna; }
}
