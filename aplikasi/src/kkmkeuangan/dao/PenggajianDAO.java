package kkmkeuangan.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import kkmkeuangan.model.Penggajian;
import kkmkeuangan.model.Karyawan;
import kkmkeuangan.util.Database;

/** Akses data penggajian + audit. */
public class PenggajianDAO {

    private final RiwayatAksiDAO audit = new RiwayatAksiDAO();

    public int insert(Penggajian p, int idPengguna) throws SQLException {
        String sql = "INSERT INTO penggajian (id_karyawan, periode, gaji_pokok, tunjangan, potongan, "
                   + "status, id_pengguna) VALUES (?,?,?,?,?,?,?)";
        int id = -1;
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, p);
            ps.setInt(7, idPengguna);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) id = keys.getInt(1);
            }
        }
        if (id > 0) {
            audit.catat(idPengguna, "penggajian", id, "INSERT periode " + p.getPeriode());
        }
        return id;
    }

    /**
     * Simpan perubahan penggajian dengan pemeriksaan wewenang (RB-07, RB-08).
     *
     * @throws SecurityException bila status "Disetujui" dilakukan oleh pengaju
     *                           sendiri, atau "Dibayar" oleh selain Pemilik
     */
    public boolean update(Penggajian p, int idPengguna) throws SQLException {
        periksaWewenang(p, idPengguna);
        String sql = "UPDATE penggajian SET gaji_pokok=?, tunjangan=?, potongan=?, status=? "
                   + "WHERE id_gaji=?";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBigDecimal(1, p.getGajiPokok() == null ? BigDecimal.ZERO : p.getGajiPokok());
            ps.setBigDecimal(2, p.getTunjangan() == null ? BigDecimal.ZERO : p.getTunjangan());
            ps.setBigDecimal(3, p.getPotongan() == null ? BigDecimal.ZERO : p.getPotongan());
            ps.setString(4, p.getStatus());
            ps.setInt(5, p.getIdGaji());
            boolean ok = ps.executeUpdate() > 0;
            if (ok) {
                audit.catat(idPengguna, "penggajian", p.getIdGaji(), "UPDATE status " + p.getStatus());
            }
            return ok;
        }
    }

    /**
     * Periksa RB-07 (pengaju tidak boleh menyetujui gajinya sendiri) dan
     * RB-08 (hanya Pemilik yang menandai Dibayar). Wewenang diperiksa di
     * lapisan DAO agar pemanggil langsung tidak dapat melewatinya.
     */
    private void periksaWewenang(Penggajian p, int idPengguna) throws SQLException {
        String status = p.getStatus();
        boolean setuju = "Disetujui".equals(status);
        boolean bayar = "Dibayar".equals(status);
        if (!setuju && !bayar) return;
        try (Connection c = Database.get()) {
            Integer pengaju = kolomInt(c, "SELECT id_pengguna FROM penggajian WHERE id_gaji=?", p.getIdGaji());
            String peran = kolomTeks(c, "SELECT peran FROM pengguna WHERE id_pengguna=?", idPengguna);
            if (setuju && pengaju != null && pengaju == idPengguna) {
                throw new SecurityException(
                    "Anda mengajukan gaji ini. Sesuai aturan bisnis RB-07, "
                  + "persetujuan harus dilakukan pengguna lain (Pemilik atau Staf Keuangan).");
            }
            if (bayar && !"Pemilik".equals(peran)) {
                throw new SecurityException(
                    "Menandai gaji sebagai Dibayar hanya boleh dilakukan oleh Pemilik (RB-08).");
            }
        }
    }

    private static Integer kolomInt(Connection c, String sql, int param) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    private static String kolomTeks(Connection c, String sql, int param) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    public List<Penggajian> findByPeriode(String periode) throws SQLException {
        String sql = "SELECT pg.*, k.nama AS nama_karyawan, u.nama AS nama_pengguna "
                   + "FROM penggajian pg "
                   + "JOIN karyawan k ON k.id_karyawan = pg.id_karyawan "
                   + "LEFT JOIN pengguna u ON u.id_pengguna = pg.id_pengguna "
                   + "WHERE pg.periode = ? ORDER BY k.nama";
        List<Penggajian> hasil = new ArrayList<>();
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, periode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(map(rs));
            }
        }
        return hasil;
    }

    public List<Penggajian> findByKaryawan(int idKaryawan) throws SQLException {
        String sql = "SELECT pg.*, k.nama AS nama_karyawan FROM penggajian pg "
                   + "JOIN karyawan k ON k.id_karyawan = pg.id_karyawan "
                   + "WHERE pg.id_karyawan = ? ORDER BY pg.periode DESC";
        List<Penggajian> hasil = new ArrayList<>();
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idKaryawan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(map(rs));
            }
        }
        return hasil;
    }

    /** Total gaji bersih pada periode (untuk laporan). */
    public BigDecimal totalPeriode(String periode) throws SQLException {
        String sql = "SELECT COALESCE(SUM(gaji_pokok+tunjangan-potongan),0) "
                   + "FROM penggajian WHERE periode=? AND status IN ('Disetujui','Dibayar')";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, periode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    /** Periode gaji yang sudah ada. */
    public List<String> periodeTersedia() throws SQLException {
        String sql = "SELECT DISTINCT periode FROM penggajian ORDER BY periode DESC";
        List<String> hasil = new ArrayList<>();
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(rs.getString("periode"));
        }
        return hasil;
    }

    /** Gaji bersih satu baris (pokok + tunjangan - potongan). */
    public static BigDecimal gajiBersih(Penggajian p) {
        BigDecimal pokok = p.getGajiPokok() == null ? BigDecimal.ZERO : p.getGajiPokok();
        BigDecimal tunj = p.getTunjangan() == null ? BigDecimal.ZERO : p.getTunjangan();
        BigDecimal pot = p.getPotongan() == null ? BigDecimal.ZERO : p.getPotongan();
        return pokok.add(tunj).subtract(pot);
    }

    private void isi(PreparedStatement ps, Penggajian p) throws SQLException {
        ps.setInt(1, p.getIdKaryawan());
        ps.setString(2, p.getPeriode());
        ps.setBigDecimal(3, p.getGajiPokok() == null ? BigDecimal.ZERO : p.getGajiPokok());
        ps.setBigDecimal(4, p.getTunjangan() == null ? BigDecimal.ZERO : p.getTunjangan());
        ps.setBigDecimal(5, p.getPotongan() == null ? BigDecimal.ZERO : p.getPotongan());
        ps.setString(6, p.getStatus() == null ? "Draft" : p.getStatus());
    }

    private Penggajian map(ResultSet rs) throws SQLException {
        Penggajian p = new Penggajian();
        p.setIdGaji(rs.getInt("id_gaji"));
        p.setIdKaryawan(rs.getInt("id_karyawan"));
        p.setNamaKaryawan(rs.getString("nama_karyawan"));
        p.setPeriode(rs.getString("periode"));
        p.setGajiPokok(rs.getBigDecimal("gaji_pokok"));
        p.setTunjangan(rs.getBigDecimal("tunjangan"));
        p.setPotongan(rs.getBigDecimal("potongan"));
        p.setStatus(rs.getString("status"));
        p.setIdPengguna(rs.getInt("id_pengguna"));
        p.setNamaPengguna(rs.getString("nama_pengguna"));
        return p;
    }
}
