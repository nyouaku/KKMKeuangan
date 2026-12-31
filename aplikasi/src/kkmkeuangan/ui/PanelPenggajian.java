package kkmkeuangan.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.time.YearMonth;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import kkmkeuangan.dao.KaryawanDAO;
import kkmkeuangan.dao.PenggajianDAO;
import kkmkeuangan.model.Karyawan;
import kkmkeuangan.model.Penggajian;
import kkmkeuangan.model.Pengguna;
import kkmkeuangan.util.FormatUtil;
import kkmkeuangan.util.I18n;
import kkmkeuangan.util.Theme;

/** Pengelolaan penggajian per periode (F5, RB-09). */
public class PanelPenggajian extends JPanel {

    private final Pengguna pengguna;
    private final PenggajianDAO dao = new PenggajianDAO();
    private final KaryawanDAO karyawanDAO = new KaryawanDAO();
    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"ID", "Karyawan", "Periode", "Gaji Pokok", "Tunjangan", "Potongan", "Bersih", "Status", "Diajukan Oleh"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    private final JTable tabel = new JTable(model);
    private final JComboBox<String> periode = new JComboBox<>();

    public PanelPenggajian(Pengguna pengguna) {
        this.pengguna = pengguna;
        setLayout(new BorderLayout(0, Theme.S3));
        setOpaque(false);

        // ---- baris periode + aksi ----
        JPanel barPeriode = new JPanel(new BorderLayout());
        barPeriode.setOpaque(false);
        JPanel kiri = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, Theme.S2, 0));
        kiri.setOpaque(false);
        kiri.add(Komponen.label(I18n.t("lapor.periode")));
        periode.setFont(Theme.F_BODY);
        periode.setPreferredSize(new Dimension(140, Theme.CTRL_HS));
        kiri.add(periode);
        JButton muat = Komponen.tombolSekunder(I18n.t("trans.muat"));
        muat.setPreferredSize(new Dimension(110, Theme.CTRL_HS));
        kiri.add(muat);

        JPanel kanan = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, Theme.S2, 0));
        kanan.setOpaque(false);
        JButton slip = Komponen.tombolSekunder(I18n.t("gaji.slip"));
        JButton slipPdf = Komponen.tombolSekunder("Slip PDF");
        JButton setujui = Komponen.tombolSekunder(I18n.t("gaji.setujui"));
        JButton bayar = Komponen.tombolSekunder(I18n.t("gaji.bayar"));
        JButton tambah = Komponen.tombolUtama(I18n.t("gaji.buat"));
        slip.setPreferredSize(new Dimension(90, Theme.CTRL_HS));
        slipPdf.setPreferredSize(new Dimension(90, Theme.CTRL_HS));
        setujui.setPreferredSize(new Dimension(90, Theme.CTRL_HS));
        bayar.setPreferredSize(new Dimension(125, Theme.CTRL_HS));
        tambah.setPreferredSize(new Dimension(130, Theme.CTRL_HS));
        kanan.add(slip); kanan.add(slipPdf); kanan.add(setujui); kanan.add(bayar); kanan.add(tambah);

        barPeriode.add(kiri, BorderLayout.WEST);
        barPeriode.add(kanan, BorderLayout.EAST);
        add(barPeriode, BorderLayout.NORTH);

        // ---- KPI ----
        final JPanel kpi = new JPanel(new java.awt.GridLayout(1, 4, Theme.S3, 0));
        kpi.setOpaque(false);

        // ---- kartu tabel ----
        JPanel kartu = Komponen.kartuModern(new BorderLayout(0, Theme.S2));
        JPanel kepalaKartu = new JPanel(new BorderLayout());
        kepalaKartu.setOpaque(false);
        kepalaKartu.add(Komponen.judulKartu(I18n.t("gaji.daftar")), BorderLayout.WEST);
        kartu.add(kepalaKartu, BorderLayout.NORTH);
        kartu.add(Komponen.scrollTabel(tabel, "Belum ada data gaji",
            "Klik tombol buat gaji untuk menambah data periode ini."), BorderLayout.CENTER);

        JPanel tengah = new JPanel(new BorderLayout(0, Theme.S3));
        tengah.setOpaque(false);
        tengah.add(kpi, BorderLayout.NORTH);
        tengah.add(kartu, BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        muat.addActionListener(e -> muatPeriode());
        tambah.addActionListener(e -> bukaFormGaji());
        setujui.addActionListener(e -> ubahStatusTerpilih("Disetujui"));
        bayar.addActionListener(e -> ubahStatusTerpilih("Dibayar"));
        slip.addActionListener(e -> cetakSlip());
        slipPdf.addActionListener(e -> eksporPdfSlip());
        isiPeriode();
        muatPeriode();
        kpiDash = kpi;
    }

    /** Panel KPI yang diisi ulang setiap kali data dimuat. */
    private JPanel kpiDash;

    /** Perbarui 4 kartu KPI: karyawan, kotor, potongan, bersih. */
    private void perbaruiKpi(int jumlah, BigDecimal kotor, BigDecimal potongan,
                             BigDecimal bersih) {
        if (kpiDash == null) return;
        kpiDash.removeAll();
        kpiDash.add(Komponen.kartuKpi(I18n.t("gaji.karyawan"),
                String.valueOf(jumlah), Theme.PRIMARY, periode.getSelectedItem() == null
                    ? "-" : periode.getSelectedItem().toString()));
        kpiDash.add(Komponen.kartuKpi(I18n.t("gaji.kotor"),
                FormatUtil.rupiah(kotor), Theme.ACCENT, "sebelum potongan"));
        kpiDash.add(Komponen.kartuKpi(I18n.t("gaji.potongan"),
                FormatUtil.rupiah(potongan), Theme.DANGER, "potongan"));
        kpiDash.add(Komponen.kartuKpi(I18n.t("gaji.bersih"),
                FormatUtil.rupiah(bersih), Theme.SUCCESS, "dibayarkan"));
        kpiDash.revalidate();
        kpiDash.repaint();
    }

    /** Cetak slip gaji untuk baris karyawan terpilih (F5, KF-06). */
    /** Susun teks slip gaji untuk baris terpilih; null bila tidak ada. */
    private String[] teksSlip() {
        int r = tabel.getSelectedRow();
        if (r < 0) { info("Pilih baris karyawan terlebih dahulu."); return null; }
        String nama = model.getValueAt(r, 1).toString();
        String per = model.getValueAt(r, 2).toString();
        String pokok = model.getValueAt(r, 3).toString();
        String tunj = model.getValueAt(r, 4).toString();
        String pot = model.getValueAt(r, 5).toString();
        String bersih = model.getValueAt(r, 6).toString();
        String status = model.getValueAt(r, 7).toString();
        StringBuilder sb = new StringBuilder();
        sb.append("Kala Kopi Menggoda\n");
        sb.append("SLIP GAJI - Periode ").append(per).append("\n\n");
        sb.append("Nama Karyawan : ").append(nama).append("\n");
        sb.append("Gaji Pokok    : ").append(pokok).append("\n");
        sb.append("Tunjangan     : ").append(tunj).append("\n");
        sb.append("Potongan      : ").append(pot).append("\n");
        sb.append("----------------------------------------\n");
        sb.append("GAJI BERSIH   : ").append(bersih).append("\n");
        sb.append("Status        : ").append(status).append("\n");
        return new String[]{nama + " " + per, sb.toString()};
    }

    private void cetakSlip() {
        String[] t = teksSlip();
        if (t == null) return;
        try {
            if (kkmkeuangan.util.Cetak.kePrinter("Slip Gaji " + t[0], "Slip Gaji", t[1])) {
                info("Slip gaji dikirim ke printer.");
            }
        } catch (Exception ex) { pesanError(ex); }
    }

    private void eksporPdfSlip() {
        String[] t = teksSlip();
        if (t == null) return;
        javax.swing.JFileChooser fc = new javax.swing.JFileChooser();
        fc.setSelectedFile(new java.io.File("slip_gaji_" + t[0].replace(' ', '_') + ".pdf"));
        if (fc.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) return;
        try {
            kkmkeuangan.util.Cetak.tulisPdf(fc.getSelectedFile(), "Slip Gaji", t[1]);
            info("Slip PDF tersimpan: " + fc.getSelectedFile());
        } catch (Exception ex) { pesanError(ex); }
    }

    private void isiPeriode() {
        try {
            periode.removeAllItems();
            periode.addItem(YearMonth.now().toString());
            for (String p : dao.periodeTersedia()) periode.addItem(p);
        } catch (Exception ex) { /* abaikan */ }
    }

    private void muatPeriode() {
        String p = periode.getSelectedItem() == null ? YearMonth.now().toString()
                 : periode.getSelectedItem().toString();
        model.setRowCount(0);
        BigDecimal kotor = BigDecimal.ZERO, potongan = BigDecimal.ZERO, bersih = BigDecimal.ZERO;
        int jumlah = 0;
        try {
            for (Penggajian g : dao.findByPeriode(p)) {
                model.addRow(new Object[]{g.getIdGaji(), g.getNamaKaryawan(), g.getPeriode(),
                    FormatUtil.rupiah(g.getGajiPokok()), FormatUtil.rupiah(g.getTunjangan()),
                    FormatUtil.rupiah(g.getPotongan()), FormatUtil.rupiah(g.getGajiBersih()),
                    g.getStatus(),
                    g.getNamaPengguna() == null ? "-" : g.getNamaPengguna()});
                jumlah++;
                if (g.getGajiPokok() != null) kotor = kotor.add(g.getGajiPokok());
                if (g.getTunjangan() != null) kotor = kotor.add(g.getTunjangan());
                if (g.getPotongan() != null) potongan = potongan.add(g.getPotongan());
                if (g.getGajiBersih() != null) bersih = bersih.add(g.getGajiBersih());
            }
        } catch (Exception ex) { pesanError(ex); }
        perbaruiKpi(jumlah, kotor, potongan, bersih);
        Komponen.rendererBadge(tabel, 7);
        Komponen.rataKanan(tabel, 6);
    }

    // ---------- Form panel samping: buat / ubah data gaji ----------
    private JPanel panelFormGaji;
    private JTextField gfPeriode, gfTunjangan, gfPotongan;
    private JComboBox<String> gfKaryawan;
    private JLabel gfNotif;
    private int gfUbahId = -1;

    /** Buka panel form di kanan (gaya "+ Catat Transaksi"). */
    private void bukaFormGaji() {
        panelFormGaji = Komponen.panelSamping("Buat Data Gaji", () -> tutupFormGaji());
        JPanel isi = Komponen.isiPanelSamping(panelFormGaji);
        if (isi == null) return;

        gfKaryawan = new JComboBox<>();
        gfKaryawan.setFont(Theme.F_BODY);
        gfKaryawan.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        try {
            for (Karyawan k : karyawanDAO.findAktif()) {
                gfKaryawan.addItem(k.getIdKaryawan() + " - " + k.getNama()
                    + " (pokok " + k.getGajiPokok().toPlainString() + ")");
            }
        } catch (Exception ex) { pesanError(ex); }
        if (gfKaryawan.getItemCount() == 0) {
            info("Belum ada karyawan aktif.");
            return;
        }

        gfPeriode = new JTextField(periode.getSelectedItem() == null
            ? YearMonth.now().toString() : periode.getSelectedItem().toString());
        gfPeriode.setFont(Theme.F_BODY);
        gfPeriode.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));

        JPanel dua = new JPanel(new java.awt.GridLayout(1, 2, Theme.S2, 0));
        dua.setOpaque(false);
        gfTunjangan = new JTextField("0");
        gfTunjangan.setFont(Theme.F_BODY);
        gfPotongan = new JTextField("0");
        gfPotongan.setFont(Theme.F_BODY);
        Komponen.formatRupiah(gfTunjangan);
        Komponen.formatRupiah(gfPotongan);
        Komponen.pasangTooltipRupiah(gfTunjangan);
        Komponen.pasangTooltipRupiah(gfPotongan);
        gfTunjangan.setText("0");
        gfPotongan.setText("0");
        dua.add(Komponen.barisField("Tunjangan (Rp)", gfTunjangan));
        dua.add(Komponen.barisField("Potongan (Rp)", gfPotongan));
        dua.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        dua.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));

        isi.add(Komponen.barisField("Karyawan", gfKaryawan));
        isi.add(Komponen.barisField("Periode (YYYY-MM)", gfPeriode));
        isi.add(dua);
        isi.add(javax.swing.Box.createVerticalStrut(Theme.S2));

        gfNotif = Komponen.kecil(" ");
        gfNotif.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        isi.add(gfNotif);
        isi.add(javax.swing.Box.createVerticalGlue());

        JButton simpan = Komponen.tombolUtama("Simpan Gaji");
        JButton batal = Komponen.tombolSekunder("Batal / Reset");
        simpan.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        batal.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        simpan.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_H));
        batal.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        isi.add(simpan);
        isi.add(javax.swing.Box.createVerticalStrut(Theme.S2));
        isi.add(batal);

        simpan.addActionListener(e -> simpanFormGaji());
        batal.addActionListener(e -> kosongkanFormGaji());
        Komponen.pasangEnterEscape(panelFormGaji, simpan::doClick, batal::doClick);

        pasangPanelSamping(panelFormGaji);
    }

    /** Pasang panel form ke sisi kanan jendela induk. */
    private void pasangPanelSamping(JPanel baru) {
        java.awt.Container induk = javax.swing.SwingUtilities.getRootPane(this) == null
            ? null : javax.swing.SwingUtilities.getRootPane(this).getContentPane();
        if (induk instanceof JPanel) {
            ((JPanel) induk).putClientProperty("panelEast", baru);
        }
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (w instanceof kkmkeuangan.ui.Dashboard) {
            ((kkmkeuangan.ui.Dashboard) w).pasangPanelKanan(baru);
        } else if (w != null) {
            w.setSize(w.getWidth() + 350, w.getHeight());
        }
    }

    private void tutupFormGaji() {
        panelFormGaji = null;
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (w instanceof kkmkeuangan.ui.Dashboard) {
            ((kkmkeuangan.ui.Dashboard) w).pasangPanelKanan(null);
        }
    }

    private void kosongkanFormGaji() {
        if (gfPeriode == null) return;
        gfUbahId = -1;
        gfTunjangan.setText("0");
        gfPotongan.setText("0");
        gfNotif.setText(" ");
    }

    private void simpanFormGaji() {
        Komponen.jalankanSibuk(this, this::simpanFormGajiInti);
    }

    private void simpanFormGajiInti() {
        try {
            BigDecimal tunjangan, potongan;
            try {
                tunjangan = new BigDecimal(gfTunjangan.getText().replaceAll("[^0-9]", ""));
                potongan = new BigDecimal(gfPotongan.getText().replaceAll("[^0-9]", ""));
            } catch (NumberFormatException nfe) {
                gfNotif.setForeground(Theme.DANGER);
                gfNotif.setText("Tunjangan dan potongan harus berupa angka.");
                return;
            }
            int idKar = Integer.parseInt(gfKaryawan.getSelectedItem().toString().split(" - ")[0]);
            Karyawan kar = karyawanDAO.findById(idKar);
            Penggajian g = new Penggajian();
            g.setIdKaryawan(idKar);
            g.setPeriode(gfPeriode.getText().trim());
            g.setGajiPokok(kar.getGajiPokok());
            g.setTunjangan(tunjangan);
            g.setPotongan(potongan);
            g.setStatus("Draft");
            dao.insert(g, pengguna.getIdPengguna());
            gfNotif.setForeground(Theme.SUCCESS);
            gfNotif.setText("Data gaji tersimpan.");
            kosongkanFormGaji();
            isiPeriode();
            muatPeriode();          // tabel + KPI langsung segar, tanpa Muat Ulang
        } catch (Exception ex) {
            gfNotif.setForeground(Theme.DANGER);
            gfNotif.setText("Gagal: " + ex.getMessage());
        }
    }

    private void ubahStatusTerpilih(String status) {
        int r = tabel.getSelectedRow();
        if (r < 0) { info("Pilih baris terlebih dahulu."); return; }
        int id = (int) model.getValueAt(r, 0);
        try {
            String periodeSekarang = model.getValueAt(r, 2).toString();
            for (Penggajian x : dao.findByPeriode(periodeSekarang)) {
                if (x.getIdGaji() != id) continue;
                // RB-07: pengaju tidak boleh menyetujui gajinya sendiri
                if ("Disetujui".equals(status) && x.getIdPengguna() == pengguna.getIdPengguna()) {
                    JOptionPane.showMessageDialog(this,
                        "Anda mengajukan gaji ini.\n"
                        + "Sesuai aturan bisnis RB-07, persetujuan harus "
                        + "dilakukan pengguna lain (Pemilik atau Staf Keuangan).",
                        "Ditolak oleh RB-07",
                        JOptionPane.WARNING_MESSAGE);
                    return;
                }
                // RB-08: hanya Pemilik boleh menandai sudah dibayar
                if ("Dibayar".equals(status)
                        && !"Pemilik".equals(pengguna.getPeran())) {
                    JOptionPane.showMessageDialog(this,
                        "Menandai gaji sebagai Dibayar hanya boleh dilakukan "
                        + "oleh Pemilik.",
                        "Ditolak oleh RB-08",
                        JOptionPane.WARNING_MESSAGE);
                    return;
                }
                x.setStatus(status);
                dao.update(x, pengguna.getIdPengguna());
                break;
            }
            muatPeriode();
        } catch (Exception ex) { pesanError(ex); }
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
