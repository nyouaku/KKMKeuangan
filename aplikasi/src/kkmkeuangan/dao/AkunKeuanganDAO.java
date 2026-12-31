package kkmkeuangan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import kkmkeuangan.model.AkunKeuangan;
import kkmkeuangan.util.Database;

/** Akses data akun keuangan (CRUD + saldo). */
public class AkunKeuanganDAO {

    public List<AkunKeuangan> findAktif() throws SQLException {
        return cari("WHERE status='Aktif' ORDER BY kode_akun", false);
    }

    public List<AkunKeuangan> findAll() throws SQLException {
        return cari("ORDER BY kode_akun", true);
    }

    private List<AkunKeuangan> cari(String tambahan, boolean hitungSaldo) throws SQLException {
        List<AkunKeuangan> hasil = new ArrayList<>();
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM akun_keuangan " + tambahan);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                AkunKeuangan a = map(rs);
                if (hitungSaldo) a.setSaldo(hitungSaldo(c, a.getIdAkun()));
                hasil.add(a);
            }
        }
        return hasil;
    }

    public AkunKeuangan findById(int id) throws SQLException {
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM akun_keuangan WHERE id_akun=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    /** Saldo akun = debit - kredit dari detail transaksi terverifikasi. */
    public java.math.BigDecimal hitungSaldo(Connection c, int idAkun) throws SQLException {
        String sql = "SELECT COALESCE(SUM(d.jumlah),0) FROM detail_transaksi d "
                   + "JOIN transaksi t ON t.id_transaksi=d.id_transaksi "
                   + "WHERE d.id_akun=? AND t.status='Terverifikasi'";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idAkun);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        }
        return java.math.BigDecimal.ZERO;
    }

    public int insert(AkunKeuangan a) throws SQLException {
        String sql = "INSERT INTO akun_keuangan (kode_akun, nama_akun, tipe, status) VALUES (?,?,?,?)";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, a);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean update(AkunKeuangan a) throws SQLException {
        String sql = "UPDATE akun_keuangan SET kode_akun=?, nama_akun=?, tipe=?, status=? WHERE id_akun=?";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, a);
            ps.setInt(5, a.getIdAkun());
            return ps.executeUpdate() > 0;
        }
    }

    private void isi(PreparedStatement ps, AkunKeuangan a) throws SQLException {
        ps.setString(1, a.getKodeAkun());
        ps.setString(2, a.getNamaAkun());
        ps.setString(3, a.getTipe());
        ps.setString(4, a.getStatus() == null ? "Aktif" : a.getStatus());
    }

    private AkunKeuangan map(ResultSet rs) throws SQLException {
        AkunKeuangan a = new AkunKeuangan();
        a.setIdAkun(rs.getInt("id_akun"));
        a.setKodeAkun(rs.getString("kode_akun"));
        a.setNamaAkun(rs.getString("nama_akun"));
        a.setTipe(rs.getString("tipe"));
        a.setStatus(rs.getString("status"));
        return a;
    }
}
