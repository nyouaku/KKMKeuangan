package kkmkeuangan.model;

/** Entitas pemasok (tabel pemasok). */
public class Pemasok {

    private int idPemasok;
    private String nama;
    private String kontak;
    private String kategori;
    private String status;

    public Pemasok() { }

    public int getIdPemasok() { return idPemasok; }
    public void setIdPemasok(int idPemasok) { this.idPemasok = idPemasok; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getKontak() { return kontak; }
    public void setKontak(String kontak) { this.kontak = kontak; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
