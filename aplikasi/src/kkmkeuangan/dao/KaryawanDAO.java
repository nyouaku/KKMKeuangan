package kkmkeuangan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import kkmkeuangan.model.Karyawan;
import kkmkeuangan.util.Database;

/** Akses data karyawan (CRUD). */
public class KaryawanDAO {

    private static final String SELECT =
        "SELECT k.*, g.nama_gerai FROM karyawan k "
      + "LEFT JOIN gerai g ON g.id_gerai = k.id_gerai ";

    public List<Karyawan> findAktif() throws SQLException {
        return cari("WHERE k.status = 'Aktif' ORDER BY k.nama");
    }

    public List<Karyawan> findAll() throws SQLException {
        return cari("ORDER BY k.nama");
    }

    private List<Karyawan> cari(String tambahan) throws SQLException {
        List<Karyawan> hasil = new ArrayList<>();
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(SELECT + tambahan);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(map(rs));
            }
        }
        return hasil;
    }

    public Karyawan findById(int id) throws SQLException {
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE k.id_karyawan = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public int insert(Karyawan k) throws SQLException {
        String sql = "INSERT INTO karyawan (nama, jabatan, id_gerai, gaji_pokok, status) VALUES (?,?,?,?,?)";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, k);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean update(Karyawan k) throws SQLException {
        String sql = "UPDATE karyawan SET nama=?, jabatan=?, id_gerai=?, gaji_pokok=?, status=? WHERE id_karyawan=?";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, k);
            ps.setInt(6, k.getIdKaryawan());
            return ps.executeUpdate() > 0;
        }
    }

    /** Hapus nonaktif: ubah status, bukan hapus baris. */
    public boolean nonaktifkan(int id) throws SQLException {
        return ubahStatus(id, "Nonaktif");
    }

    /** Aktifkan kembali karyawan yang pernah dinonaktifkan. */
    public boolean aktifkan(int id) throws SQLException {
        return ubahStatus(id, "Aktif");
    }

    private boolean ubahStatus(int id, String status) throws SQLException {
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE karyawan SET status=? WHERE id_karyawan=?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void isi(PreparedStatement ps, Karyawan k) throws SQLException {
        ps.setString(1, k.getNama());
        ps.setString(2, k.getJabatan());
        if (k.getIdGerai() != null) ps.setInt(3, k.getIdGerai());
        else ps.setNull(3, java.sql.Types.INTEGER);
        ps.setBigDecimal(4, k.getGajiPokok() == null ? java.math.BigDecimal.ZERO : k.getGajiPokok());
        ps.setString(5, k.getStatus() == null ? "Aktif" : k.getStatus());
    }

    private Karyawan map(ResultSet rs) throws SQLException {
        Karyawan k = new Karyawan();
        k.setIdKaryawan(rs.getInt("id_karyawan"));
        k.setNama(rs.getString("nama"));
        k.setJabatan(rs.getString("jabatan"));
        int g = rs.getInt("id_gerai");
        k.setIdGerai(rs.wasNull() ? null : g);
        k.setNamaGerai(rs.getString("nama_gerai"));
        k.setGajiPokok(rs.getBigDecimal("gaji_pokok"));
        k.setStatus(rs.getString("status"));
        return k;
    }
}
