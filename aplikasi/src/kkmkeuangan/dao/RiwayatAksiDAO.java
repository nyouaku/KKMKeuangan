package kkmkeuangan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import kkmkeuangan.model.RiwayatAksi;
import kkmkeuangan.util.Database;

/**
 * Pencatatan jejak aksi pengguna (F7, KNF-04).
 * Setiap operasi penting wajib memanggil catat().
 */
public class RiwayatAksiDAO {

    public void catat(int idPengguna, String entitas, Integer idEntitas, String aksi)
            throws SQLException {
        String sql = "INSERT INTO riwayat_aksi (id_pengguna, entitas, id_entitas, aksi) VALUES (?,?,?,?)";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            ps.setString(2, entitas);
            if (idEntitas != null) ps.setInt(3, idEntitas);
            else ps.setNull(3, java.sql.Types.INTEGER);
            ps.setString(4, aksi);
            ps.executeUpdate();
        }
    }

    /** Riwayat terbaru untuk entitas tertentu. */
    public List<RiwayatAksi> findByEntitas(String entitas, Integer idEntitas, int batas)
            throws SQLException {
        String sql = "SELECT r.*, p.nama AS nama_pengguna FROM riwayat_aksi r "
                   + "JOIN pengguna p ON p.id_pengguna=r.id_pengguna "
                   + "WHERE r.entitas=? AND r.id_entitas=? "
                   + "ORDER BY r.waktu DESC LIMIT ?";
        List<RiwayatAksi> hasil = new ArrayList<>();
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, entitas);
            ps.setInt(2, idEntitas);
            ps.setInt(3, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(map(rs));
            }
        }
        return hasil;
    }

    public List<RiwayatAksi> findTerbaru(int batas) throws SQLException {
        String sql = "SELECT r.*, p.nama AS nama_pengguna FROM riwayat_aksi r "
                   + "JOIN pengguna p ON p.id_pengguna=r.id_pengguna "
                   + "ORDER BY r.waktu DESC LIMIT ?";
        List<RiwayatAksi> hasil = new ArrayList<>();
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(map(rs));
            }
        }
        return hasil;
    }

    private RiwayatAksi map(ResultSet rs) throws SQLException {
        RiwayatAksi r = new RiwayatAksi();
        r.setIdRiwayat(rs.getInt("id_riwayat"));
        r.setIdPengguna(rs.getInt("id_pengguna"));
        r.setNamaPengguna(rs.getString("nama_pengguna"));
        java.sql.Timestamp t = rs.getTimestamp("waktu");
        r.setWaktu(t == null ? null : t.toLocalDateTime());
        r.setEntitas(rs.getString("entitas"));
        int e = rs.getInt("id_entitas");
        r.setIdEntitas(rs.wasNull() ? null : e);
        r.setAksi(rs.getString("aksi"));
        return r;
    }
}
