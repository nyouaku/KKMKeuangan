package kkmkeuangan.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import kkmkeuangan.model.Anggaran;
import kkmkeuangan.util.Database;

/** Akses data anggaran + hitung realisasi (fitur anggaran & realisasi). */
public class AnggaranDAO {

    /** Ambil anggaran satu periode (semua gerai + per gerai) dengan realisasi. */
    public List<Anggaran> findByPeriode(String periode) throws SQLException {
        String sql = "SELECT a.*, g.nama_gerai FROM anggaran a "
                   + "LEFT JOIN gerai g ON g.id_gerai=a.id_gerai "
                   + "WHERE a.periode=? ORDER BY a.id_gerai, a.kategori";
        List<Anggaran> hasil = new ArrayList<>();
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, periode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Anggaran a = map(rs);
                    a.setRealisasi(realisasi(c, a));
                    hasil.add(a);
                }
            }
        }
        return hasil;
    }

    /** Realisasi = total pengeluaran terverifikasi pada kategori + periode + gerai. */
    private BigDecimal realisasi(Connection c, Anggaran a) throws SQLException {
        java.time.YearMonth ym;
        try {
            ym = java.time.YearMonth.parse(a.getPeriode());
        } catch (Exception ex) {
            return BigDecimal.ZERO; // periode tak valid, anggap 0
        }
        String awal = ym.atDay(1).toString();
        String akhir = ym.atEndOfMonth().toString();
        StringBuilder sql = new StringBuilder(
            "SELECT COALESCE(SUM(jumlah),0) FROM transaksi "
          + "WHERE jenis='Pengeluaran' AND status='Terverifikasi' "
          + "AND kategori=? AND tanggal BETWEEN ? AND ?");
        if (a.getIdGerai() != null) sql.append(" AND id_gerai=?");
        try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
            ps.setString(1, a.getKategori());
            ps.setString(2, awal);
            ps.setString(3, akhir);
            if (a.getIdGerai() != null) ps.setInt(4, a.getIdGerai());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    /** Cek apakah sudah ada anggaran untuk kombinasi gerai+periode+kategori.
     *  Penting: UNIQUE KEY MySQL mengabaikan NULL, jadi duplikat "Semua Gerai"
     *  harus dicek manual. abaikanId dipakai saat update. */
    public boolean sudahAda(Integer idGerai, String periode, String kategori, int abaikanId)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM anggaran WHERE periode=? AND kategori=? "
                   + (idGerai == null ? "AND id_gerai IS NULL " : "AND id_gerai=? ")
                   + "AND id_anggaran<>?";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, periode);
            ps.setString(2, kategori);
            int idx = 3;
            if (idGerai != null) ps.setInt(idx++, idGerai);
            ps.setInt(idx, abaikanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    public int insert(Anggaran a, int idPengguna) throws SQLException {
        String sql = "INSERT INTO anggaran (id_gerai, periode, kategori, nominal, catatan, id_pengguna) "
                   + "VALUES (?,?,?,?,?,?)";
        int id = -1;
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, a);
            ps.setInt(6, idPengguna);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) id = keys.getInt(1);
            }
        }
        if (id > 0) new RiwayatAksiDAO().catat(idPengguna, "anggaran", id,
            "INSERT " + a.getPeriode() + " " + a.getKategori());
        return id;
    }

    public boolean update(Anggaran a, int idPengguna) throws SQLException {
        String sql = "UPDATE anggaran SET id_gerai=?, periode=?, kategori=?, nominal=?, catatan=? "
                   + "WHERE id_anggaran=?";
        boolean ok;
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, a);
            ps.setInt(6, a.getIdAnggaran());
            ok = ps.executeUpdate() > 0;
        }
        if (ok) new RiwayatAksiDAO().catat(idPengguna, "anggaran", a.getIdAnggaran(),
            "UPDATE " + a.getPeriode() + " " + a.getKategori());
        return ok;
    }

    public boolean delete(int id, int idPengguna) throws SQLException {
        boolean ok;
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM anggaran WHERE id_anggaran=?")) {
            ps.setInt(1, id);
            ok = ps.executeUpdate() > 0;
        }
        if (ok) new RiwayatAksiDAO().catat(idPengguna, "anggaran", id, "DELETE");
        return ok;
    }

    private void isi(PreparedStatement ps, Anggaran a) throws SQLException {
        if (a.getIdGerai() != null) ps.setInt(1, a.getIdGerai());
        else ps.setNull(1, java.sql.Types.INTEGER);
        ps.setString(2, a.getPeriode());
        ps.setString(3, a.getKategori());
        ps.setBigDecimal(4, a.getNominal() == null ? BigDecimal.ZERO : a.getNominal());
        ps.setString(5, a.getCatatan());
    }

    private Anggaran map(ResultSet rs) throws SQLException {
        Anggaran a = new Anggaran();
        a.setIdAnggaran(rs.getInt("id_anggaran"));
        int g = rs.getInt("id_gerai");
        a.setIdGerai(rs.wasNull() ? null : g);
        a.setNamaGerai(rs.getString("nama_gerai"));
        a.setPeriode(rs.getString("periode"));
        a.setKategori(rs.getString("kategori"));
        a.setNominal(rs.getBigDecimal("nominal"));
        a.setCatatan(rs.getString("catatan"));
        return a;
    }
}
