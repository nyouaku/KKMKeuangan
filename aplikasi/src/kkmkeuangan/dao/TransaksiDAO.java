package kkmkeuangan.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import kkmkeuangan.model.Transaksi;
import kkmkeuangan.util.Database;
import kkmkeuangan.dao.RiwayatAksiDAO;

/**
 * Akses data transaksi keuangan (CRUD + verifikasi + audit).
 */
public class TransaksiDAO {

    private final RiwayatAksiDAO audit = new RiwayatAksiDAO();

    public int insert(Transaksi t) throws SQLException {
        String sql = "INSERT INTO transaksi (nomor_bukti, tanggal, jenis, kategori, jumlah, "
                   + "tunai, non_tunai, metode_bayar, penerima, keterangan, status, id_gerai, id_pengguna) "
                   + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
        int id = -1;
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getNomorBukti());
            ps.setDate(2, java.sql.Date.valueOf(t.getTanggal()));
            ps.setString(3, t.getJenis());
            ps.setString(4, t.getKategori());
            ps.setBigDecimal(5, t.getJumlah());
            ps.setBigDecimal(6, t.getTunai());
            ps.setBigDecimal(7, t.getNonTunai());
            ps.setString(8, t.getMetodeBayar());
            ps.setString(9, t.getPenerima());
            ps.setString(10, t.getKeterangan());
            ps.setString(11, t.getStatus());
            if (t.getIdGerai() != null) ps.setInt(12, t.getIdGerai());
            else ps.setNull(12, java.sql.Types.INTEGER);
            ps.setInt(13, t.getIdPengguna());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) id = keys.getInt(1);
            }
        }
        if (id > 0) {
            audit.catat(t.getIdPengguna(), "transaksi", id, "INSERT " + t.getNomorBukti());
        }
        return id;
    }

    /** Perbarui transaksi yang sudah ada (koreksi data). */
    public boolean update(Transaksi t) throws SQLException {
        String sql = "UPDATE transaksi SET tanggal=?, jenis=?, kategori=?, jumlah=?, "
                   + "tunai=?, non_tunai=?, keterangan=?, id_gerai=? "
                   + "WHERE id_transaksi=?";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(t.getTanggal()));
            ps.setString(2, t.getJenis());
            ps.setString(3, t.getKategori());
            ps.setBigDecimal(4, t.getJumlah());
            ps.setBigDecimal(5, t.getTunai());
            ps.setBigDecimal(6, t.getNonTunai());
            ps.setString(7, t.getKeterangan());
            if (t.getIdGerai() != null) ps.setInt(8, t.getIdGerai());
            else ps.setNull(8, java.sql.Types.INTEGER);
            ps.setInt(9, t.getIdTransaksi());
            boolean ok = ps.executeUpdate() > 0;
            if (ok) {
                audit.catat(t.getIdPengguna(), "transaksi", t.getIdTransaksi(),
                    "UPDATE " + t.getNomorBukti());
            }
            return ok;
        }
    }

    public Transaksi findById(int id) throws SQLException {
        String sql = "SELECT t.*, g.nama_gerai, p.nama AS nama_pengguna FROM transaksi t "
                   + "LEFT JOIN gerai g ON g.id_gerai = t.id_gerai "
                   + "LEFT JOIN pengguna p ON p.id_pengguna = t.id_pengguna "
                   + "WHERE t.id_transaksi = ?";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public List<Transaksi> findAll(String jenis, String status) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT t.*, g.nama_gerai, p.nama AS nama_pengguna FROM transaksi t "
          + "LEFT JOIN gerai g ON g.id_gerai = t.id_gerai "
          + "LEFT JOIN pengguna p ON p.id_pengguna = t.id_pengguna WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (jenis != null && !jenis.isBlank()) { sql.append(" AND t.jenis=?"); params.add(jenis); }
        if (status != null && !status.isBlank()) { sql.append(" AND t.status=?"); params.add(status); }
        sql.append(" ORDER BY t.tanggal DESC, t.id_transaksi DESC");
        List<Transaksi> hasil = new ArrayList<>();
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(map(rs));
            }
        }
        return hasil;
    }

    public List<Transaksi> findMenungguVerifikasi() throws SQLException {
        return findAll(null, "Menunggu Verifikasi");
    }

    public List<Transaksi> findByPeriode(String jenis, LocalDate dari, LocalDate sampai) throws SQLException {
        String sql = "SELECT t.*, g.nama_gerai, p.nama AS nama_pengguna FROM transaksi t "
                   + "LEFT JOIN gerai g ON g.id_gerai=t.id_gerai "
                   + "LEFT JOIN pengguna p ON p.id_pengguna=t.id_pengguna "
                   + "WHERE t.status='Terverifikasi' AND t.tanggal BETWEEN ? AND ?";
        if (jenis != null && !jenis.isBlank()) { sql += " AND t.jenis=?"; }
        sql += " ORDER BY t.tanggal";
        List<Transaksi> hasil = new ArrayList<>();
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(dari));
            ps.setDate(2, java.sql.Date.valueOf(sampai));
            if (jenis != null && !jenis.isBlank()) ps.setString(3, jenis);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(map(rs));
            }
        }
        return hasil;
    }

    public BigDecimal totalTerverifikasi(String jenis, LocalDate dari, LocalDate sampai)
            throws SQLException {
        String sql = "SELECT COALESCE(SUM(jumlah),0) FROM transaksi "
                   + "WHERE jenis=? AND status='Terverifikasi' AND tanggal BETWEEN ? AND ?";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, jenis);
            ps.setDate(2, java.sql.Date.valueOf(dari));
            ps.setDate(3, java.sql.Date.valueOf(sampai));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    /** Total terverifikasi untuk satu gerai (untuk konsolidasi per gerai). */
    public BigDecimal totalTerverifikasiGerai(String jenis, LocalDate dari, LocalDate sampai,
                                              Integer idGerai) throws SQLException {
        if (idGerai == null) return totalTerverifikasi(jenis, dari, sampai);
        String sql = "SELECT COALESCE(SUM(jumlah),0) FROM transaksi "
                   + "WHERE jenis=? AND status='Terverifikasi' AND tanggal BETWEEN ? AND ? "
                   + "AND id_gerai=?";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, jenis);
            ps.setDate(2, java.sql.Date.valueOf(dari));
            ps.setDate(3, java.sql.Date.valueOf(sampai));
            ps.setInt(4, idGerai);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    /**
     * Ubah status tanpa pemeriksaan wewenang.
     *
     * <p>Jangan dipanggil dari UI untuk status "Terverifikasi": gunakan
     * {@link #verifikasi(int, kkmkeuangan.model.Pengguna)} agar RB-07/RB-08
     * tetap diperiksa. Dibiarkan publik untuk alat uji dan pemeliharaan.
     */
    public boolean updateStatus(int id, String statusBaru) throws SQLException {
        String sql = "UPDATE transaksi SET status=? WHERE id_transaksi=?";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Tandai transaksi Terverifikasi dengan memeriksa wewenang penyetuju.
     *
     * <p>Aturan diperiksa di lapisan DAO (bukan hanya UI) agar pemanggil
     * langsung tidak dapat melewati RB-07/RB-08.
     *
     * @throws SecurityException bila penyetuju tidak berwenang
     * @throws SQLException      bila transaksi tidak ditemukan
     */
    public boolean verifikasi(int idTransaksi, kkmkeuangan.model.Pengguna penyetuju)
            throws SQLException {
        Transaksi t = findById(idTransaksi);
        if (t == null) throw new SQLException("Transaksi " + idTransaksi + " tidak ditemukan.");
        String alasan = kkmkeuangan.service.AturanVerifikasi.alasanTolak(
            penyetuju, t.getIdPengguna(), t.getJenis(), t.getJumlah());
        if (alasan != null) throw new SecurityException(alasan);
        boolean ok = updateStatus(idTransaksi, "Terverifikasi");
        if (ok) {
            audit.catat(penyetuju == null ? 0 : penyetuju.getIdPengguna(),
                "transaksi", idTransaksi, "VERIFIKASI " + t.getNomorBukti());
        }
        return ok;
    }

    /**
     * Menolak transaksi beserta alasannya. Alasan wajib dan dicatat di
     * riwayat_aksi (tabel transaksi tidak punya kolom alasan), dalam satu
     * transaksi basis data agar status dan catatan tidak terpisah.
     *
     * @throws IllegalArgumentException bila alasan kosong
     */
    public boolean tolak(int id, String alasan) throws SQLException {
        if (alasan == null || alasan.isBlank()) {
            throw new IllegalArgumentException("Alasan penolakan wajib diisi.");
        }
        try (Connection c = Database.get()) {
            boolean asalOtomatis = c.getAutoCommit();
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE transaksi SET status='Ditolak' WHERE id_transaksi=?")) {
                    ps.setInt(1, id);
                    if (ps.executeUpdate() == 0) { c.rollback(); return false; }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO riwayat_aksi (id_pengguna, entitas, id_entitas, aksi) "
                      + "SELECT id_pengguna, 'transaksi', id_transaksi, ? FROM transaksi "
                      + "WHERE id_transaksi=?")) {
                    ps.setString(1, "TOLAK: " + alasan.trim());
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(asalOtomatis);
            }
        }
    }

    /** Daftar kategori baku untuk dropdown: gabungan kategori anggaran dan
     *  nama akun beban/pendapatan tanpa awalan "Beban "/"Pendapatan ".
     *  Wajib sama persis dengan anggaran.kategori agar realisasi terhitung. */
    public List<String> kategoriTersedia() throws SQLException {
        java.util.LinkedHashSet<String> set = new java.util.LinkedHashSet<>();
        String sql = "SELECT DISTINCT kategori FROM anggaran WHERE kategori IS NOT NULL "
                   + "UNION SELECT DISTINCT kategori FROM transaksi WHERE kategori IS NOT NULL "
                   + "ORDER BY 1";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) set.add(rs.getString(1));
        }
        String akunSql = "SELECT nama_akun FROM akun_keuangan WHERE status='Aktif' "
                       + "AND tipe IN ('Beban','Pendapatan') ORDER BY kode_akun";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(akunSql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String n = rs.getString(1);
                for (String awalan : new String[]{"Beban ", "Pendapatan "}) {
                    if (n.startsWith(awalan)) { n = n.substring(awalan.length()); break; }
                }
                set.add(n);
            }
        }
        return new ArrayList<>(set);
    }

    /** Daftar periode (yyyy-MM) yang punya transaksi, terbaru dulu. */
    public List<String> periodeTersedia() throws SQLException {
        String sql = "SELECT DISTINCT DATE_FORMAT(tanggal, '%Y-%m') AS p FROM transaksi ORDER BY p DESC";
        List<String> hasil = new ArrayList<>();
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(rs.getString(1));
        }
        return hasil;
    }

    public String generateNomorBukti(String jenis, LocalDate tanggal) throws SQLException {
        String prefix = "Penerimaan".equals(jenis) ? "BKM" : "BKK";
        String ym = String.format("%04d%02d", tanggal.getYear(), tanggal.getMonthValue());
        String like = prefix + "-" + ym + "-%";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT nomor_bukti FROM transaksi WHERE nomor_bukti LIKE ? ORDER BY nomor_bukti DESC LIMIT 1")) {
            ps.setString(1, like);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String last = rs.getString(1);
                    int urut = Integer.parseInt(last.substring(last.lastIndexOf('-') + 1)) + 1;
                    return String.format("%s-%s-%04d", prefix, ym, urut);
                }
            }
        }
        return String.format("%s-%s-%04d", prefix, ym, 1);
    }

    private Transaksi map(ResultSet rs) throws SQLException {
        Transaksi t = new Transaksi();
        t.setIdTransaksi(rs.getInt("id_transaksi"));
        t.setNomorBukti(rs.getString("nomor_bukti"));
        java.sql.Date d = rs.getDate("tanggal");
        t.setTanggal(d == null ? null : d.toLocalDate());
        t.setJenis(rs.getString("jenis"));
        t.setKategori(rs.getString("kategori"));
        t.setJumlah(rs.getBigDecimal("jumlah"));
        t.setTunai(rs.getBigDecimal("tunai"));
        t.setNonTunai(rs.getBigDecimal("non_tunai"));
        t.setMetodeBayar(rs.getString("metode_bayar"));
        t.setPenerima(rs.getString("penerima"));
        t.setKeterangan(rs.getString("keterangan"));
        t.setStatus(rs.getString("status"));
        int g = rs.getInt("id_gerai");
        t.setIdGerai(rs.wasNull() ? null : g);
        t.setNamaGerai(kolomOpsional(rs, "nama_gerai"));
        t.setIdPengguna(rs.getInt("id_pengguna"));
        t.setNamaPengguna(kolomOpsional(rs, "nama_pengguna"));
        return t;
    }

    /** Baca kolom hasil JOIN bila ada; null bila query tidak menyertakannya. */
    private static String kolomOpsional(ResultSet rs, String nama) {
        try {
            return rs.getString(nama);
        } catch (SQLException e) {
            return null;
        }
    }
}
