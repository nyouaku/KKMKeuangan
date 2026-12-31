package kkmkeuangan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import kkmkeuangan.model.Pemasok;
import kkmkeuangan.util.Database;

/** Akses data pemasok (CRUD). */
public class PemasokDAO {

    private static final String SELECT = "SELECT * FROM pemasok ";

    public List<Pemasok> findAktif() throws SQLException {
        return cari("WHERE status='Aktif' ORDER BY nama");
    }

    public List<Pemasok> findAll() throws SQLException {
        return cari("ORDER BY nama");
    }

    private List<Pemasok> cari(String tambahan) throws SQLException {
        List<Pemasok> hasil = new ArrayList<>();
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(SELECT + tambahan);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(map(rs));
        }
        return hasil;
    }

    public Pemasok findById(int id) throws SQLException {
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE id_pemasok=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public int insert(Pemasok p) throws SQLException {
        String sql = "INSERT INTO pemasok (nama, kontak, kategori, status) VALUES (?,?,?,?)";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, p);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean update(Pemasok p) throws SQLException {
        String sql = "UPDATE pemasok SET nama=?, kontak=?, kategori=?, status=? WHERE id_pemasok=?";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, p);
            ps.setInt(5, p.getIdPemasok());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean nonaktifkan(int id) throws SQLException {
        return ubahStatus(id, "Nonaktif");
    }

    /** Aktifkan kembali pemasok yang pernah dinonaktifkan. */
    public boolean aktifkan(int id) throws SQLException {
        return ubahStatus(id, "Aktif");
    }

    private boolean ubahStatus(int id, String status) throws SQLException {
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE pemasok SET status=? WHERE id_pemasok=?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void isi(PreparedStatement ps, Pemasok p) throws SQLException {
        ps.setString(1, p.getNama());
        ps.setString(2, p.getKontak());
        ps.setString(3, p.getKategori());
        ps.setString(4, p.getStatus() == null ? "Aktif" : p.getStatus());
    }

    private Pemasok map(ResultSet rs) throws SQLException {
        Pemasok p = new Pemasok();
        p.setIdPemasok(rs.getInt("id_pemasok"));
        p.setNama(rs.getString("nama"));
        p.setKontak(rs.getString("kontak"));
        p.setKategori(rs.getString("kategori"));
        p.setStatus(rs.getString("status"));
        return p;
    }
}
