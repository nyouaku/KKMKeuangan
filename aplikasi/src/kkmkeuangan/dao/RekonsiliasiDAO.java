package kkmkeuangan.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import kkmkeuangan.model.Rekonsiliasi;
import kkmkeuangan.util.Database;

/** Akses data rekonsiliasi kas (fitur rekonsiliasi). */
public class RekonsiliasiDAO {

    /** Saldo kas menurut sistem = penerimaan - pengeluaran terverifikasi (kumulatif s.d. tanggal). */
    public BigDecimal saldoBuku(int idGerai, java.time.LocalDate sampai) throws SQLException {
        String sql = "SELECT COALESCE(SUM(CASE WHEN jenis='Penerimaan' THEN jumlah "
                   + "WHEN jenis='Pengeluaran' THEN -jumlah ELSE 0 END),0) "
                   + "FROM transaksi WHERE status='Terverifikasi' AND id_gerai=? AND tanggal<=?";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idGerai);
            ps.setDate(2, java.sql.Date.valueOf(sampai));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    public List<Rekonsiliasi> findTerakhir(int batas) throws SQLException {
        String sql = "SELECT r.*, g.nama_gerai FROM rekonsiliasi r "
                   + "JOIN gerai g ON g.id_gerai=r.id_gerai "
                   + "ORDER BY r.tanggal DESC, r.id_rekon DESC LIMIT ?";
        List<Rekonsiliasi> hasil = new ArrayList<>();
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(map(rs));
            }
        }
        return hasil;
    }

    public int insert(Rekonsiliasi r, int idPengguna) throws SQLException {
        String sql = "INSERT INTO rekonsiliasi (id_gerai, tanggal, saldo_buku, saldo_fisik, "
                   + "selisih, keterangan, status, id_pengguna) VALUES (?,?,?,?,?,?,?,?)";
        int id = -1;
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getIdGerai());
            ps.setDate(2, java.sql.Date.valueOf(r.getTanggal()));
            ps.setBigDecimal(3, r.getSaldoBuku());
            ps.setBigDecimal(4, r.getSaldoFisik());
            ps.setBigDecimal(5, r.getSelisih());
            ps.setString(6, r.getKeterangan());
            ps.setString(7, r.getStatus());
            ps.setInt(8, idPengguna);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) id = keys.getInt(1);
            }
        }
        if (id > 0) new RiwayatAksiDAO().catat(idPengguna, "rekonsiliasi", id,
            "INSERT " + r.getTanggal() + " " + r.getStatus());
        return id;
    }

    /**
     * Tandai satu baris rekonsiliasi sebagai Cocok walaupun ada selisih,
     * dengan alasan yang disimpan pada kolom keterangan.
     */
    public boolean tandaiCocok(int idRekon, String alasan, int idPengguna) throws SQLException {
        String sql = "UPDATE rekonsiliasi SET status='Cocok', keterangan=? WHERE id_rekon=?";
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, alasan);
            ps.setInt(2, idRekon);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) new RiwayatAksiDAO().catat(idPengguna, "rekonsiliasi", idRekon,
                "TANDAI COCOK " + alasan);
            return ok;
        }
    }

    /**
     * Buat transaksi penyesuaian (koreksi) untuk selisih rekonsiliasi sebagai
     * Menunggu Verifikasi, lalu catat tautannya ke baris rekonsiliasi.
     * Jumlah negatif (saldo fisik kurang) dicatat sebagai Pengeluaran.
     */
    public int ajukanPenyesuaian(Rekonsiliasi r, int idPengguna) throws SQLException {
        BigDecimal selisih = r.getSelisih() == null ? BigDecimal.ZERO : r.getSelisih();
        if (selisih.signum() == 0) return -1;
        boolean kurang = selisih.signum() < 0;
        kkmkeuangan.model.Transaksi t = new kkmkeuangan.model.Transaksi();
        t.setTanggal(java.time.LocalDate.now());
        t.setJenis(kurang ? "Pengeluaran" : "Penerimaan");
        t.setKategori(kurang ? "Penyesuaian Kas Kurang" : "Penyesuaian Kas Lebih");
        t.setJumlah(selisih.abs());
        t.setMetodeBayar("Tunai");
        t.setPenerima("Penyesuaian Rekonsiliasi #" + r.getIdRekon());
        t.setKeterangan("Penyesuaian selisih rekonsiliasi #" + r.getIdRekon()
            + " (" + r.getNamaGerai() + ", " + r.getTanggal() + ")");
        t.setStatus("Menunggu Verifikasi");
        t.setIdGerai(r.getIdGerai());
        t.setIdPengguna(idPengguna);
        TransaksiDAO tdao = new TransaksiDAO();
        t.setNomorBukti(tdao.generateNomorBukti(t.getJenis(), t.getTanggal()));
        int idTrans = tdao.insert(t);
        if (idTrans > 0) {
            try (Connection c = Database.get();
                 PreparedStatement ps = c.prepareStatement(
                     "UPDATE rekonsiliasi SET keterangan=? WHERE id_rekon=?")) {
                ps.setString(1, "Diajukan penyesuaian: transaksi #" + idTrans);
                ps.setInt(2, r.getIdRekon());
                ps.executeUpdate();
            }
            new RiwayatAksiDAO().catat(idPengguna, "rekonsiliasi", r.getIdRekon(),
                "AJUKAN PENYESUAIAN transaksi #" + idTrans);
        }
        return idTrans;
    }

    private Rekonsiliasi map(ResultSet rs) throws SQLException {
        Rekonsiliasi r = new Rekonsiliasi();
        r.setIdRekon(rs.getInt("id_rekon"));
        int g = rs.getInt("id_gerai");
        r.setIdGerai(rs.wasNull() ? null : g);
        r.setNamaGerai(rs.getString("nama_gerai"));
        java.sql.Date d = rs.getDate("tanggal");
        r.setTanggal(d == null ? null : d.toLocalDate());
        r.setSaldoBuku(rs.getBigDecimal("saldo_buku"));
        r.setSaldoFisik(rs.getBigDecimal("saldo_fisik"));
        r.setSelisih(rs.getBigDecimal("selisih"));
        r.setKeterangan(rs.getString("keterangan"));
        r.setStatus(rs.getString("status"));
        return r;
    }
}
