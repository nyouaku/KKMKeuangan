package kkmkeuangan.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import kkmkeuangan.dao.GeraiDAO;
import kkmkeuangan.dao.RekonsiliasiDAO;
import kkmkeuangan.model.Gerai;
import kkmkeuangan.model.Pengguna;
import kkmkeuangan.model.Rekonsiliasi;
import kkmkeuangan.util.FormatUtil;
import kkmkeuangan.util.I18n;
import kkmkeuangan.util.Theme;

/** Rekonsiliasi kas: bandingkan saldo buku vs fisik (fitur rekonsiliasi). */
public class PanelRekonsiliasi extends JPanel {

    private final Pengguna pengguna;
    private final RekonsiliasiDAO dao = new RekonsiliasiDAO();
    private final GeraiDAO geraiDAO = new GeraiDAO();
    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"Tanggal", "Gerai", "Saldo Buku", "Saldo Fisik", "Selisih", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    private final JTable tabel = new JTable(model);

    public PanelRekonsiliasi(Pengguna pengguna) {
        this.pengguna = pengguna;
        setLayout(new BorderLayout(Theme.S3, 0));
        setOpaque(false);

        // ---------- KPI strip ----------
        JPanel kpi = new JPanel(new java.awt.GridLayout(1, 4, Theme.S3, 0));
        kpi.setOpaque(false);
        kpi.add(Komponen.kartuKpi(I18n.t("rekon.saldoSistem"), "-", Theme.PRIMARY, "buku"));
        kpi.add(Komponen.kartuKpi(I18n.t("rekon.saldoFisik"), "-", Theme.ACCENT, "hitung kas"));
        kpi.add(Komponen.kartuKpi(I18n.t("rekon.selisih"), "-", Theme.DANGER, "buku vs fisik"));
        kpi.add(Komponen.kartuKpi(I18n.t("rekon.cocok"), "0", Theme.SUCCESS, "sesuai"));
        kpiStrip = kpi;

        // ---------- kartu tabel ----------
        JPanel kartu = Komponen.kartuModern(new BorderLayout(0, Theme.S2));
        JPanel kepala = new JPanel(new BorderLayout(Theme.S2, 0));
        kepala.setOpaque(false);
        kepala.add(Komponen.judulKartu(I18n.t("rekon.judul")), BorderLayout.WEST);
        JPanel kanan = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, Theme.S2, 0));
        kanan.setOpaque(false);
        JButton muat = Komponen.tombolSekunder(I18n.t("trans.muat"));
        muat.setPreferredSize(new Dimension(110, Theme.CTRL_HS));
        JButton rekon = Komponen.tombolUtama(I18n.t("rekon.proses"));
        rekon.setPreferredSize(new Dimension(170, Theme.CTRL_HS));
        kanan.add(muat); kanan.add(rekon);
        kepala.add(kanan, BorderLayout.EAST);
        kartu.add(kepala, BorderLayout.NORTH);
        kartu.add(Komponen.scrollTabel(tabel, "Belum ada rekonsiliasi",
            "Klik Proses Rekonsiliasi untuk membandingkan saldo buku dan fisik."),
            BorderLayout.CENTER);
        Komponen.lebarKolom(tabel, 110, 160, 140, 140, 120, 120);
        Komponen.rataKanan(tabel, 2);
        Komponen.rataKanan(tabel, 3);
        Komponen.rataKanan(tabel, 4);
        Komponen.rendererBadge(tabel, 5);
        Komponen.kolomPenuh(tabel);

        JPanel tengah = new JPanel(new BorderLayout(0, Theme.S3));
        tengah.setOpaque(false);
        tengah.add(kpi, BorderLayout.NORTH);
        tengah.add(kartu, BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        // ---------- ringkasan kanan ----------
        add(ringkasanKanan(), BorderLayout.EAST);

        rekon.addActionListener(e -> dialog());
        muat.addActionListener(e -> muat());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiRingkasan();
        });
        muat();
    }

    private JPanel kpiStrip;
    private final JLabel[] rincian = {new JLabel("-"), new JLabel("-"),
                                      new JLabel("-"), new JLabel("-")};

    /** Panel ringkasan selisih di sisi kanan. */
    private JPanel ringkasanKanan() {
        JPanel card = Komponen.kartuModern(new BorderLayout(0, Theme.S3));
        card.setPreferredSize(new Dimension(320, 0));

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new javax.swing.BoxLayout(isi, javax.swing.BoxLayout.Y_AXIS));

        JLabel judul = Komponen.judulKartu(I18n.t("rekon.ringkasan"));
        judul.setAlignmentX(LEFT_ALIGNMENT);
        isi.add(judul);
        isi.add(javax.swing.Box.createVerticalStrut(Theme.S3));

        String[] label = {"Saldo Buku", "Saldo Fisik", "Selisih", "Status"};
        for (int i = 0; i < label.length; i++) {
            isi.add(baris(label[i], rincian[i]));
            isi.add(javax.swing.Box.createVerticalStrut(Theme.S1));
        }

        isi.add(javax.swing.Box.createVerticalStrut(Theme.S3));
        JLabel labelCatatan = Komponen.label("Catatan");
        labelCatatan.setAlignmentX(LEFT_ALIGNMENT);
        isi.add(labelCatatan);
        isi.add(javax.swing.Box.createVerticalStrut(Theme.S1));
        catatan = new JLabel("<html><body style='width:250px'>"
            + "Pilih baris rekonsiliasi untuk melihat rincian selisih."
            + "</body></html>");
        catatan.setFont(Theme.F_SMALL);
        catatan.setForeground(Theme.TEXT_MUTED);
        catatan.setAlignmentX(LEFT_ALIGNMENT);
        isi.add(catatan);
        isi.add(javax.swing.Box.createVerticalGlue());

        JButton ajukan = Komponen.tombolUtama(I18n.t("rekon.ajukan"));
        JButton reset = Komponen.tombolSekunder(I18n.t("rekon.tandaiCocok"));
        ajukan.setAlignmentX(LEFT_ALIGNMENT);
        reset.setAlignmentX(LEFT_ALIGNMENT);
        ajukan.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        reset.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        isi.add(ajukan);
        isi.add(javax.swing.Box.createVerticalStrut(Theme.S2));
        isi.add(reset);

        ajukan.addActionListener(e -> ajukanPenyesuaian());
        reset.addActionListener(e -> tandaiCocok());

        card.add(isi, BorderLayout.CENTER);
        return card;
    }

    private JLabel catatan;

    /** Ambil rekonsiliasi pada baris terpilih (null bila belum ada pilihan). */
    private Rekonsiliasi terpilih() {
        int r = tabel.getSelectedRow();
        if (r < 0) { info("Pilih baris rekonsiliasi terlebih dahulu."); return null; }
        int m = Komponen.barisModel(tabel, r);
        try {
            for (Rekonsiliasi x : dao.findTerakhir(30)) {
                if (String.valueOf(x.getTanggal()).equals(String.valueOf(model.getValueAt(m, 0)))
                        && x.getNamaGerai().equals(String.valueOf(model.getValueAt(m, 1)))) {
                    return x;
                }
            }
        } catch (Exception ex) { pesanError(ex); }
        return null;
    }

    /** Buat transaksi penyesuaian dari selisih baris terpilih (menunggu verifikasi). */
    private void ajukanPenyesuaian() {
        Rekonsiliasi r = terpilih();
        if (r == null) return;
        if (r.getSelisih() == null || r.getSelisih().signum() == 0) {
            info("Tidak ada selisih; gunakan Tandai Cocok.");
            return;
        }
        boolean yakin = Komponen.konfirmasi(
            javax.swing.SwingUtilities.getWindowAncestor(this),
            "Ajukan Penyesuaian",
            "Selisih " + FormatUtil.rupiah(r.getSelisih()) + " (" + r.getNamaGerai() + ", "
                + r.getTanggal() + ") akan dicatat sebagai transaksi penyesuaian "
                + "berstatus Menunggu Verifikasi. Lanjutkan?",
            "Ajukan", "Batal", true);
        if (!yakin) return;
        try {
            int idTrans = dao.ajukanPenyesuaian(r, pengguna.getIdPengguna());
            if (idTrans > 0) {
                info("Penyesuaian diajukan sebagai transaksi #" + idTrans + " (menunggu verifikasi).");
                muat();
            } else {
                info("Penyesuaian tidak dibuat.");
            }
        } catch (Exception ex) { pesanError(ex); }
    }

    /** Tandai baris terpilih sebagai Cocok dengan alasan (selisih sudah dijelaskan). */
    private void tandaiCocok() {
        Rekonsiliasi r = terpilih();
        if (r == null) return;
        String alasan = Komponen.inputDialog(
            javax.swing.SwingUtilities.getWindowAncestor(this),
            "Tandai Cocok",
            "Alasan selisih " + FormatUtil.rupiah(r.getSelisih()) + " sudah dijelaskan adalah wajib diisi:",
            "");
        if (alasan == null || alasan.isBlank()) {
            info("Alasan wajib diisi.");
            return;
        }
        try {
            if (dao.tandaiCocok(r.getIdRekon(), alasan.trim(), pengguna.getIdPengguna())) {
                info("Rekonsiliasi ditandai Cocok.");
                muat();
            }
        } catch (Exception ex) { pesanError(ex); }
    }

    private JPanel baris(String label, JLabel nilai) {
        JPanel p = new JPanel(new BorderLayout(Theme.S2, 0));
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        JLabel l = Komponen.label(label);
        l.setPreferredSize(new Dimension(95, 20));
        nilai.setFont(Theme.F_SMALL);
        nilai.setForeground(Theme.TEXT);
        p.add(l, BorderLayout.WEST);
        p.add(nilai, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        return p;
    }

    private void isiRingkasan() {
        int r = tabel.getSelectedRow();
        if (r < 0) return;
        int m = Komponen.barisModel(tabel, r);
        rincian[0].setText(String.valueOf(model.getValueAt(m, 2)));
        rincian[1].setText(String.valueOf(model.getValueAt(m, 3)));
        rincian[2].setText(String.valueOf(model.getValueAt(m, 4)));
        rincian[3].setText(String.valueOf(model.getValueAt(m, 5)));
    }

    private void muat() {
        model.setRowCount(0);
        try {
            List<Rekonsiliasi> list = dao.findTerakhir(30);
            BigDecimal totalBuku = BigDecimal.ZERO, totalFisik = BigDecimal.ZERO;
            BigDecimal totalSelisih = BigDecimal.ZERO;
            int cocok = 0;
            for (Rekonsiliasi r : list) {
                model.addRow(new Object[]{r.getTanggal(), r.getNamaGerai(),
                    FormatUtil.rupiah(r.getSaldoBuku()), FormatUtil.rupiah(r.getSaldoFisik()),
                    FormatUtil.rupiah(r.getSelisih()), r.getStatus()});
                if (r.getSaldoBuku() != null) totalBuku = totalBuku.add(r.getSaldoBuku());
                if (r.getSaldoFisik() != null) totalFisik = totalFisik.add(r.getSaldoFisik());
                if (r.getSelisih() != null) totalSelisih = totalSelisih.add(r.getSelisih());
                if (r.getSelisih() != null && r.getSelisih().compareTo(BigDecimal.ZERO) == 0) cocok++;
            }
            perbaruiKpi(list.size(), totalBuku, totalFisik, totalSelisih, cocok);
        } catch (Exception ex) { pesanError(ex); }
    }

    private void perbaruiKpi(int jumlah, BigDecimal buku, BigDecimal fisik,
                             BigDecimal selisih, int cocok) {
        if (kpiStrip == null) return;
        kpiStrip.removeAll();
        kpiStrip.add(Komponen.kartuKpi(I18n.t("rekon.saldoSistem"),
                FormatUtil.rupiah(buku), Theme.PRIMARY, "buku"));
        kpiStrip.add(Komponen.kartuKpi(I18n.t("rekon.saldoFisik"),
                FormatUtil.rupiah(fisik), Theme.ACCENT, "hitung kas"));
        kpiStrip.add(Komponen.kartuKpi(I18n.t("rekon.selisih"),
                FormatUtil.rupiah(selisih), Theme.DANGER, "buku vs fisik"));
        kpiStrip.add(Komponen.kartuKpi(I18n.t("rekon.cocok"),
                cocok + " / " + jumlah, Theme.SUCCESS, "sesuai"));
        kpiStrip.revalidate();
        kpiStrip.repaint();
    }

    private void dialog() {
        Komponen.FormDialog fd = new Komponen.FormDialog(
            javax.swing.SwingUtilities.getWindowAncestor(this), "Rekonsiliasi Kas");
        JComboBox<String> gerai = new JComboBox<>();
        try { for (Gerai g : geraiDAO.findAktif()) gerai.addItem(g.getIdGerai() + " - " + g.getNamaGerai()); }
        catch (Exception ex) { pesanError(ex); return; }
        if (gerai.getItemCount() == 0) { info("Belum ada gerai aktif."); return; }
        fd.baris("Gerai", gerai);
        JTextField fTgl = fd.field("Tanggal hitung", FormatUtil.hariIniInput());
        JTextField fFisik = fd.field("Saldo fisik (hasil hitung kas, Rp)");
        Komponen.formatRupiah(fFisik);
        Komponen.pasangTooltipRupiah(fFisik);

        // tampilkan saldo buku otomatis untuk gerai terpilih
        JLabel saldoBukuLbl = (JLabel) fd.baris("Saldo buku (dari sistem)",
            Komponen.kecil("pilih gerai & tanggal lalu tekan Enter untuk memuat"));
        Runnable muatBuku = () -> {
            try {
                int idGerai = Integer.parseInt(gerai.getSelectedItem().toString().split(" - ")[0]);
                LocalDate tgl = FormatUtil.parseTanggal(fTgl.getText());
                BigDecimal buku = dao.saldoBuku(idGerai, tgl);
                saldoBukuLbl.setText(FormatUtil.rupiah(buku));
                saldoBukuLbl.putClientProperty("buku", buku);
            } catch (Exception ex) {
                saldoBukuLbl.setText("Gagal memuat: " + ex.getMessage());
            }
        };
        Runnable[] ref = new Runnable[]{muatBuku};
        gerai.addActionListener(e -> ref[0].run());
        fTgl.addActionListener(e -> ref[0].run());
        muatBuku.run();

        fd.saatSimpan(() -> {
            if (saldoBukuLbl.getClientProperty("buku") == null) {
                fd.pesan("Saldo buku belum termuat. Pilih gerai & tanggal valid.");
                throw new Komponen.ValidasiGagal("Buku belum termuat");
            }
            BigDecimal fisik;
            try { fisik = new BigDecimal(fFisik.getText().replaceAll("[^0-9]", "")); }
            catch (Exception ex) {
                fd.pesan("Saldo fisik harus berupa angka.");
                throw new Komponen.ValidasiGagal("Fisik invalid");
            }
            try {
                Rekonsiliasi r = new Rekonsiliasi();
                int idGerai = Integer.parseInt(gerai.getSelectedItem().toString().split(" - ")[0]);
                r.setIdGerai(idGerai);
                r.setTanggal(FormatUtil.parseTanggal(fTgl.getText()));
                r.setSaldoBuku((BigDecimal) saldoBukuLbl.getClientProperty("buku"));
                r.setSaldoFisik(fisik);
                r.hitungSelisih();
                r.setKeterangan(null);
                dao.insert(r, pengguna.getIdPengguna());
            } catch (Exception ex) {
                fd.pesan("Gagal menyimpan: " + ex.getMessage());
                throw new Komponen.ValidasiGagal("DB error", ex);
            }
        });
        if (fd.tampilkan()) muat();
    }

    private void info(String m) { Komponen.toastSukses(
            javax.swing.SwingUtilities.getWindowAncestor(this), m); }

    private void pesanError(Exception e) {
        // Toast non-modal: kegagalan (mis. DB putus) tidak boleh memblokir EDT.
        e.printStackTrace();
        Komponen.toastGagal(javax.swing.SwingUtilities.getWindowAncestor(this),
            "Kesalahan: " + e.getMessage());
    }
}
