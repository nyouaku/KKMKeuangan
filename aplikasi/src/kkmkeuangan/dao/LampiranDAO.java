package kkmkeuangan.dao;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import kkmkeuangan.model.Lampiran;
import kkmkeuangan.util.Berkas;
import kkmkeuangan.util.Database;

/** Penyimpanan dan pembacaan berkas bukti transaksi (RB-03, RB-06, KF-05). */
public class LampiranDAO {

    public int insert(Lampiran l) throws SQLException {
        String sql = "INSERT INTO lampiran (id_transaksi, nama_file, lokasi_file) VALUES (?,?,?)";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, l.getIdTransaksi());
            ps.setString(2, l.getNamaFile());
            ps.setString(3, l.getLokasiFile());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    /** Daftar bukti milik satu transaksi. */
    public List<Lampiran> findByTransaksi(int idTransaksi) throws SQLException {
        String sql = "SELECT * FROM lampiran WHERE id_transaksi=? ORDER BY id_lampiran";
        List<Lampiran> hasil = new ArrayList<>();
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(map(rs));
            }
        }
        return hasil;
    }

    /** Buka berkas bukti dengan aplikasi bawaan Windows (mis. penampil PDF/foto). */
    public void bukaBerkas(Lampiran l) throws IOException {
        File berkas = new File(l.getLokasiFile());
        if (!berkas.isAbsolute()) {
            berkas = new File(Berkas.folderBukti(), l.getLokasiFile());
        }
        if (!berkas.isFile()) {
            throw new IOException("Berkas tidak ditemukan: " + berkas);
        }
        java.awt.Desktop.getDesktop().open(berkas);
    }

    /**
     * Buka bukti milik satu transaksi. Bila lebih dari satu, pengguna memilih
     * lewat dialog bergaya aplikasi. Menampilkan pesan sendiri bila kosong
     * atau gagal — pemanggil tidak perlu menangani apa pun.
     *
     * @param idTransaksi id transaksi
     * @param induk       jendela pemilik pesan/dialog
     * @param label       teks penanda transaksi untuk judul pesan
     */
    public void bukaBukti(int idTransaksi, java.awt.Component induk, String label) {
        try {
            List<Lampiran> lampiran = findByTransaksi(idTransaksi);
            if (lampiran.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(induk,
                    "Transaksi " + label + " belum memiliki bukti terlampir.",
                    "Bukti tidak ada", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            Lampiran pilih = lampiran.get(0);
            if (lampiran.size() > 1) {
                String[] opsi = lampiran.stream()
                    .map(Lampiran::getNamaFile)
                    .toArray(String[]::new);
                String dipilih = kkmkeuangan.ui.Komponen.pilihDialog(
                    javax.swing.SwingUtilities.getWindowAncestor(induk),
                    "Lihat Bukti", "Transaksi " + label + " memiliki "
                        + lampiran.size() + " bukti. Pilih yang akan dibuka:", opsi);
                if (dipilih == null) return;
                for (Lampiran l : lampiran) {
                    if (l.getNamaFile().equals(dipilih)) { pilih = l; break; }
                }
            }
            bukaBerkas(pilih);
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(induk,
                "Gagal membuka bukti: " + e.getMessage(),
                "Kesalahan", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private Lampiran map(ResultSet rs) throws SQLException {
        Lampiran l = new Lampiran();
        l.setIdLampiran(rs.getInt("id_lampiran"));
        l.setIdTransaksi(rs.getInt("id_transaksi"));
        l.setNamaFile(rs.getString("nama_file"));
        l.setLokasiFile(rs.getString("lokasi_file"));
        return l;
    }
}
