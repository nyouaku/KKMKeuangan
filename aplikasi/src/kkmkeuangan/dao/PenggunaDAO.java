package kkmkeuangan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import kkmkeuangan.model.Pengguna;
import kkmkeuangan.util.Database;
import kkmkeuangan.util.PasswordUtil;

/**
 * Akses data pengguna + autentikasi login + kelola akun.
 */
public class PenggunaDAO {

    private static final String SELECT =
        "SELECT id_pengguna, nama, username, hash_sandi, peran, id_gerai, status FROM pengguna ";

    /** Mencari pengguna berdasar username. Mengembalikan null jika tidak ada. */
    public Pengguna cariByUsername(String username) throws SQLException {
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public List<Pengguna> findAll() throws SQLException {
        List<Pengguna> hasil = new ArrayList<>();
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(SELECT + "ORDER BY nama");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(map(rs));
        }
        return hasil;
    }

    public int insert(Pengguna p, String sandi) throws SQLException {
        String sql = "INSERT INTO pengguna (nama, username, hash_sandi, peran, id_gerai, status) "
                   + "VALUES (?,?,?,?,?,?)";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, p, sandi);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean update(Pengguna p) throws SQLException {
        String sql = "UPDATE pengguna SET nama=?, username=?, peran=?, id_gerai=?, status=? "
                   + "WHERE id_pengguna=?";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getUsername());
            ps.setString(3, p.getPeran());
            if (p.getIdGerai() != null) ps.setInt(4, p.getIdGerai());
            else ps.setNull(4, java.sql.Types.INTEGER);
            ps.setString(5, p.getStatus());
            ps.setInt(6, p.getIdPengguna());
            return ps.executeUpdate() > 0;
        }
    }

    /** Mengganti kata sandi seorang pengguna. */
    public boolean gantiSandi(int idPengguna, String sandiBaru) throws SQLException {
        String sql = "UPDATE pengguna SET hash_sandi=? WHERE id_pengguna=?";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hash(sandiBaru));
            ps.setInt(2, idPengguna);
            return ps.executeUpdate() > 0;
        }
    }

    private void isi(PreparedStatement ps, Pengguna p, String sandi) throws SQLException {
        ps.setString(1, p.getNama());
        ps.setString(2, p.getUsername());
        ps.setString(3, PasswordUtil.hash(sandi));
        ps.setString(4, p.getPeran());
        if (p.getIdGerai() != null) ps.setInt(5, p.getIdGerai());
        else ps.setNull(5, java.sql.Types.INTEGER);
        ps.setString(6, p.getStatus() == null ? "Aktif" : p.getStatus());
    }

    private Pengguna map(ResultSet rs) throws SQLException {
        Pengguna p = new Pengguna();
        p.setIdPengguna(rs.getInt("id_pengguna"));
        p.setNama(rs.getString("nama"));
        p.setUsername(rs.getString("username"));
        p.setHashSandi(rs.getString("hash_sandi"));
        p.setPeran(rs.getString("peran"));
        int g = rs.getInt("id_gerai");
        p.setIdGerai(rs.wasNull() ? null : g);
        p.setStatus(rs.getString("status"));
        return p;
    }
}
