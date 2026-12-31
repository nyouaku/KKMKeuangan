package kkmkeuangan.model;

/**
 * Entitas pengguna sistem (tabel pengguna).
 */
public class Pengguna {

    private int idPengguna;
    private String nama;
    private String username;
    private String hashSandi;
    private String peran;   // Kepala Gerai / Staf Keuangan / Pemilik
    private Integer idGerai;
    private String status;

    public Pengguna() { }

    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getHashSandi() { return hashSandi; }
    public void setHashSandi(String hashSandi) { this.hashSandi = hashSandi; }

    public String getPeran() { return peran; }
    public void setPeran(String peran) { this.peran = peran; }

    public Integer getIdGerai() { return idGerai; }
    public void setIdGerai(Integer idGerai) { this.idGerai = idGerai; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
