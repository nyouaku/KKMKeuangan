package kkmkeuangan.model;

import java.time.LocalDateTime;

/** Baris riwayat aksi (tabel riwayat_aksi). */
public class RiwayatAksi {

    private int idRiwayat;
    private int idPengguna;
    private String namaPengguna; // untuk tampilan
    private LocalDateTime waktu;
    private String entitas;
    private Integer idEntitas;
    private String aksi;

    public RiwayatAksi() { }

    public int getIdRiwayat() { return idRiwayat; }
    public void setIdRiwayat(int idRiwayat) { this.idRiwayat = idRiwayat; }

    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }

    public String getNamaPengguna() { return namaPengguna; }
    public void setNamaPengguna(String namaPengguna) { this.namaPengguna = namaPengguna; }

    public LocalDateTime getWaktu() { return waktu; }
    public void setWaktu(LocalDateTime waktu) { this.waktu = waktu; }

    public String getEntitas() { return entitas; }
    public void setEntitas(String entitas) { this.entitas = entitas; }

    public Integer getIdEntitas() { return idEntitas; }
    public void setIdEntitas(Integer idEntitas) { this.idEntitas = idEntitas; }

    public String getAksi() { return aksi; }
    public void setAksi(String aksi) { this.aksi = aksi; }
}
