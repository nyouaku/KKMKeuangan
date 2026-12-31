package kkmkeuangan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import kkmkeuangan.model.Gerai;
import kkmkeuangan.util.Database;

/** Akses data gerai (CRUD). */
public class GeraiDAO {

    private static final String SELECT =
        "SELECT id_gerai, nama_gerai, alamat, kepala_gerai, status FROM gerai ";

    public List<Gerai> findAktif() throws SQLException {
        return cari("WHERE status='Aktif' ORDER BY nama_gerai");
    }

    public List<Gerai> findAll() throws SQLException {
        return cari("ORDER BY nama_gerai");
    }

    private List<Gerai> cari(String tambahan) throws SQLException {
        List<Gerai> hasil = new ArrayList<>();
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(SELECT + tambahan);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(map(rs));
        }
        return hasil;
    }

    public Gerai findById(int id) throws SQLException {
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE id_gerai=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public int insert(Gerai g) throws SQLException {
        String sql = "INSERT INTO gerai (nama_gerai, alamat, kepala_gerai, status) VALUES (?,?,?,?)";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, g);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean update(Gerai g) throws SQLException {
        String sql = "UPDATE gerai SET nama_gerai=?, alamat=?, kepala_gerai=?, status=? WHERE id_gerai=?";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, g);
            ps.setInt(5, g.getIdGerai());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean nonaktifkan(int id) throws SQLException {
        return ubahStatus(id, "Tutup");
    }

    /** Aktifkan kembali gerai yang pernah dinonaktifkan. */
    public boolean aktifkan(int id) throws SQLException {
        return ubahStatus(id, "Aktif");
    }

    private boolean ubahStatus(int id, String status) throws SQLException {
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE gerai SET status=? WHERE id_gerai=?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void isi(PreparedStatement ps, Gerai g) throws SQLException {
        ps.setString(1, g.getNamaGerai());
        ps.setString(2, g.getAlamat());
        ps.setString(3, g.getKepalaGerai());
        ps.setString(4, g.getStatus() == null ? "Aktif" : g.getStatus());
    }

    private Gerai map(ResultSet rs) throws SQLException {
        Gerai g = new Gerai();
        g.setIdGerai(rs.getInt("id_gerai"));
        g.setNamaGerai(rs.getString("nama_gerai"));
        g.setAlamat(rs.getString("alamat"));
        g.setKepalaGerai(rs.getString("kepala_gerai"));
        g.setStatus(rs.getString("status"));
        return g;
    }
}
