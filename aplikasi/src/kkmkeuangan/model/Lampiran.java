package kkmkeuangan.model;

/** Entitas lampiran bukti transaksi (tabel lampiran). */
public class Lampiran {

    private int idLampiran;
    private int idTransaksi;
    private String namaFile;
    private String lokasiFile;

    public Lampiran() { }

    public int getIdLampiran() { return idLampiran; }
    public void setIdLampiran(int idLampiran) { this.idLampiran = idLampiran; }

    public int getIdTransaksi() { return idTransaksi; }
    public void setIdTransaksi(int idTransaksi) { this.idTransaksi = idTransaksi; }

    public String getNamaFile() { return namaFile; }
    public void setNamaFile(String namaFile) { this.namaFile = namaFile; }

    public String getLokasiFile() { return lokasiFile; }
    public void setLokasiFile(String lokasiFile) { this.lokasiFile = lokasiFile; }
}
