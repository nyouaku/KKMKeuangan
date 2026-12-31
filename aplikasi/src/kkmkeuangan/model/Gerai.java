package kkmkeuangan.model;

/**
 * Entitas gerai (tabel gerai).
 */
public class Gerai {

    private int idGerai;
    private String namaGerai;
    private String alamat;
    private String kepalaGerai;
    private String status;

    public Gerai() { }

    public int getIdGerai() { return idGerai; }
    public void setIdGerai(int idGerai) { this.idGerai = idGerai; }

    public String getNamaGerai() { return namaGerai; }
    public void setNamaGerai(String namaGerai) { this.namaGerai = namaGerai; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    public String getKepalaGerai() { return kepalaGerai; }
    public void setKepalaGerai(String kepalaGerai) { this.kepalaGerai = kepalaGerai; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
