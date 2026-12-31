package kkmkeuangan.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.time.YearMonth;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import kkmkeuangan.dao.AnggaranDAO;
import kkmkeuangan.dao.GeraiDAO;
import kkmkeuangan.model.Anggaran;
import kkmkeuangan.model.Gerai;
import kkmkeuangan.model.Pengguna;
import kkmkeuangan.util.FormatUtil;
import kkmkeuangan.util.I18n;
import kkmkeuangan.util.Theme;

/** Anggaran bulanan + realisasi per kategori (fitur anggaran). */
public class PanelAnggaran extends JPanel {

    private final Pengguna pengguna;
    private final AnggaranDAO dao = new AnggaranDAO();
    private final GeraiDAO geraiDAO = new GeraiDAO();
    private final JComboBox<String> periode = new JComboBox<>();
    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"Gerai", "Kategori", "Anggaran", "Realisasi", "Sisa", "%", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    private final JTable tabel = new JTable(model);

    public PanelAnggaran(Pengguna pengguna) {
        this.pengguna = pengguna;
        setLayout(new BorderLayout(Theme.S2, Theme.S2));
        setOpaque(false);

        // kolom "%" ditampilkan sebagai progress bar (warna mengikuti tingkat terpakai)
        tabel.getColumnModel().getColumn(5).setCellRenderer(
            (tbl, nilai, terpilih, fokus, baris, kolom) -> {
                int persen = 0;
                try {
                    persen = Integer.parseInt(nilai.toString().replace("%", "").trim());
                } catch (Exception ex) { /* abaikan */ }
                Color warna = persen > 100 ? Theme.DANGER
                            : (persen >= 80 ? Theme.WARNING : Theme.SUCCESS);
                javax.swing.JProgressBar pb = Komponen.progressBar(0, 100, warna);
                pb.setValue(Math.min(100, persen));
                pb.setString(nilai.toString());
                pb.setFont(Theme.F_SMALL);
                return pb;
            });

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        JPanel kiri = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, Theme.S2, 0));
        kiri.setOpaque(false);
        kiri.add(Komponen.label(I18n.t("lapor.periode")));
        periode.setFont(Theme.F_BODY);
        periode.setPreferredSize(new java.awt.Dimension(130, Theme.CTRL_HS));
        kiri.add(periode);
        JButton muat = Komponen.tombolSekunder(I18n.t("trans.muat"));
        muat.setPreferredSize(new java.awt.Dimension(110, Theme.CTRL_HS));
        kiri.add(muat);

        JPanel kanan = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, Theme.S2, 0));
        kanan.setOpaque(false);
        JButton ubah = Komponen.tombolSekunder(I18n.t("komponen.ubah"));
        JButton hapus = Komponen.tombolBahaya(I18n.t("komponen.hapus"));
        JButton tambah = Komponen.tombolUtama(I18n.t("anggaran.buat"));
        ubah.setPreferredSize(new java.awt.Dimension(90, Theme.CTRL_HS));
        hapus.setPreferredSize(new java.awt.Dimension(90, Theme.CTRL_HS));
        tambah.setPreferredSize(new java.awt.Dimension(150, Theme.CTRL_HS));
        kanan.add(ubah); kanan.add(hapus); kanan.add(tambah);

        atas.add(kiri, BorderLayout.WEST);
        atas.add(kanan, BorderLayout.EAST);

        JPanel kartu = Komponen.kartuModern(new BorderLayout(0, Theme.S2));
        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(Komponen.judulKartu(I18n.t("anggaran.judul")), BorderLayout.WEST);
        JTextField cari = Komponen.input(I18n.t("anggaran.cari"));
        cari.setPreferredSize(new java.awt.Dimension(230, Theme.CTRL_HS));
        kepala.add(cari, BorderLayout.EAST);
        kartu.add(kepala, BorderLayout.NORTH);
        kartu.add(Komponen.scrollTabel(tabel, "Belum ada anggaran",
            "Klik + Buat Anggaran untuk menetapkan pagu."), BorderLayout.CENTER);

        JPanel tengah = new JPanel(new BorderLayout(0, Theme.S3));
        tengah.setOpaque(false);
        tengah.add(atas, BorderLayout.NORTH);
        tengah.add(kartu, BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        muat.addActionListener(e -> muat());
        tambah.addActionListener(e -> bukaForm(null));
        ubah.addActionListener(e -> { Anggaran a = pilih(); if (a != null) bukaForm(a); });
        hapus.addActionListener(e -> hapus());
        isiPeriode();
        muat();
    }

    private void isiPeriode() {
        periode.removeAllItems();
        periode.addItem(YearMonth.now().toString());
        periode.addItem(YearMonth.now().minusMonths(1).toString());
    }

    private void muat() {
        String p = periode.getSelectedItem() == null ? YearMonth.now().toString()
                 : periode.getSelectedItem().toString();
        model.setRowCount(0);
        try {
            for (Anggaran a : dao.findByPeriode(p)) {
                int persen = a.getPersenTerpakai();
                String status = persen > 100 ? "Melebihi" : (persen >= 80 ? "Hampir" : "Aman");
                model.addRow(new Object[]{
                    a.getIdGerai() == null ? "Semua Gerai" : a.getNamaGerai(),
                    a.getKategori(), FormatUtil.rupiah(a.getNominal()),
                    FormatUtil.rupiah(a.getRealisasi()), FormatUtil.rupiah(a.getSelisih()),
                    persen + "%", status});
            }
        } catch (Exception ex) { pesanError(ex); }
    }

    private Anggaran pilih() {
        int r = tabel.getSelectedRow();
        if (r < 0) { info("Pilih baris terlebih dahulu."); return null; }
        try {
            String p = periode.getSelectedItem().toString();
            for (Anggaran a : dao.findByPeriode(p)) {
                String geraiTampil = a.getIdGerai() == null ? "Semua Gerai" : a.getNamaGerai();
                if (geraiTampil.equals(model.getValueAt(r, 0))
                        && a.getKategori().equals(model.getValueAt(r, 1))) return a;
            }
        } catch (Exception ex) { pesanError(ex); }
        return null;
    }

    // ---------- Form panel samping: tambah / ubah anggaran ----------
    private JPanel panelForm;
    private JComboBox<String> afGerai;
    private JTextField afPeriode, afNom, afCat;
    private JComboBox<String> afKat;
    private JLabel afNotif;
    private Anggaran afUbah;   // null = tambah baru

    /** Buka panel form di kanan; existing null berarti tambah baru. */
    private void bukaForm(Anggaran existing) {
        afUbah = existing;
        panelForm = Komponen.panelSamping(
            existing == null ? I18n.t("anggaran.buat") : I18n.t("komponen.ubah"),
            () -> tutupForm());
        JPanel isi = Komponen.isiPanelSamping(panelForm);
        if (isi == null) return;

        afGerai = new JComboBox<>();
        afGerai.addItem("Semua Gerai");
        try { for (Gerai g : geraiDAO.findAktif()) afGerai.addItem(g.getNamaGerai()); }
        catch (Exception ex) { pesanError(ex); }
        afGerai.setFont(Theme.F_BODY);
        afGerai.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));

        afPeriode = new JTextField(existing == null
            ? (periode.getSelectedItem() == null ? YearMonth.now().toString()
               : periode.getSelectedItem().toString())
            : existing.getPeriode());
        afKat = new JComboBox<>();
        afKat.setEditable(true);
        try { for (String k : new kkmkeuangan.dao.TransaksiDAO().kategoriTersedia()) afKat.addItem(k); }
        catch (Exception ex) { /* dropdown tetap bisa diketik */ }
        if (existing != null && existing.getKategori() != null) afKat.setSelectedItem(existing.getKategori());
        else afKat.setSelectedItem("");
        afCat = new JTextField(existing == null ? "" : existing.getCatatan());
        afNom = new JTextField(Komponen.teksRupiah(
            existing == null ? null : existing.getNominal()));
        Komponen.formatRupiah(afNom);
        Komponen.pasangTooltipRupiah(afNom);
        afKat.setFont(Theme.F_BODY);
        afKat.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        for (JTextField f : new JTextField[]{afPeriode, afCat, afNom}) {
            f.setFont(Theme.F_BODY);
            f.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        }

        isi.add(Komponen.barisField("Gerai", afGerai));
        isi.add(Komponen.barisField("Periode (YYYY-MM)", afPeriode));
        isi.add(Komponen.barisField("Kategori", afKat));
        isi.add(Komponen.barisField("Nominal (Rp)", afNom));
        isi.add(Komponen.barisField("Catatan", afCat));
        isi.add(javax.swing.Box.createVerticalStrut(Theme.S2));

        afNotif = Komponen.kecil(" ");
        afNotif.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        isi.add(afNotif);
        isi.add(javax.swing.Box.createVerticalGlue());

        JButton simpan = Komponen.tombolUtama(I18n.t("komponen.simpan"));
        JButton batal = Komponen.tombolSekunder(I18n.t("komponen.batal"));
        simpan.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        batal.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        simpan.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_H));
        batal.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        isi.add(simpan);
        isi.add(javax.swing.Box.createVerticalStrut(Theme.S2));
        isi.add(batal);

        if (existing != null) {
            String cur = existing.getIdGerai() == null ? "Semua Gerai" : existing.getNamaGerai();
            for (int i = 0; i < afGerai.getItemCount(); i++)
                if (afGerai.getItemAt(i).equals(cur)) afGerai.setSelectedIndex(i);
        }

        simpan.addActionListener(e -> simpanForm());
        batal.addActionListener(e -> kosongkanForm());
        Komponen.pasangEnterEscape(panelForm, simpan::doClick, batal::doClick);
        pasangPanelSamping(panelForm);
    }

    /** Pasang panel form ke sisi kanan jendela induk. */
    private void pasangPanelSamping(JPanel baru) {
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (w instanceof kkmkeuangan.ui.Dashboard) {
            ((kkmkeuangan.ui.Dashboard) w).pasangPanelKanan(baru);
        }
    }

    private void tutupForm() {
        panelForm = null;
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (w instanceof kkmkeuangan.ui.Dashboard) {
            ((kkmkeuangan.ui.Dashboard) w).pasangPanelKanan(null);
        }
    }

    private void kosongkanForm() {
        if (afPeriode == null) return;
        afUbah = null;
        afKat.setSelectedItem("");
        afNom.setText("");
        afCat.setText("");
        afNotif.setText(" ");
        afGerai.setSelectedIndex(0);
    }

    private void simpanForm() {
        Komponen.jalankanSibuk(this, this::simpanFormInti);
    }

    private void simpanFormInti() {
        BigDecimal nominal;
        try { nominal = new BigDecimal(afNom.getText().replaceAll("[^0-9]", "")); }
        catch (Exception ex) {
            afNotif.setForeground(Theme.DANGER);
            afNotif.setText("Nominal harus berupa angka.");
            return;
        }
        String kat = afKat.getEditor().getItem() == null
            ? "" : afKat.getEditor().getItem().toString().trim();
        for (int i = 0; i < afKat.getItemCount(); i++) {
            String ada = afKat.getItemAt(i);
            if (ada != null && ada.equalsIgnoreCase(kat)) { kat = ada; break; }
        }
        if (kat.isEmpty() || nominal.signum() <= 0) {
            afNotif.setForeground(Theme.DANGER);
            afNotif.setText("Kategori dan nominal (>0) wajib diisi.");
            return;
        }
        try {
            Anggaran a = afUbah == null ? new Anggaran() : afUbah;
            String g = afGerai.getSelectedItem().toString();
            if ("Semua Gerai".equals(g)) a.setIdGerai(null);
            else for (Gerai x : geraiDAO.findAktif())
                if (x.getNamaGerai().equals(g)) { a.setIdGerai(x.getIdGerai()); break; }
            a.setPeriode(afPeriode.getText().trim());
            a.setKategori(kat);
            a.setNominal(nominal);
            a.setCatatan(afCat.getText().trim());
            int abaikan = afUbah == null ? -1 : afUbah.getIdAnggaran();
            if (dao.sudahAda(a.getIdGerai(), a.getPeriode(), a.getKategori(), abaikan)) {
                afNotif.setForeground(Theme.DANGER);
                afNotif.setText("Anggaran untuk gerai/periode/kategori itu sudah ada.");
                return;
            }
            if (afUbah == null) dao.insert(a, pengguna.getIdPengguna());
            else dao.update(a, pengguna.getIdPengguna());
            afNotif.setForeground(Theme.SUCCESS);
            afNotif.setText("Anggaran tersimpan.");
            kosongkanForm();
            muat();      // tabel langsung segar, tanpa klik Muat Ulang
        } catch (Exception ex) {
            afNotif.setForeground(Theme.DANGER);
            afNotif.setText("Gagal: " + ex.getMessage());
        }
    }

    private void hapus() {
        Anggaran a = pilih();
        if (a == null) return;
        boolean ok = Komponen.konfirmasi(
            javax.swing.SwingUtilities.getWindowAncestor(this),
            "Hapus anggaran?",
            "Anggaran kategori " + a.getKategori() + " akan dihapus permanen.",
            "Hapus", "Batal", true);
        if (!ok) return;
        try {
            dao.delete(a.getIdAnggaran(), pengguna.getIdPengguna());
            muat();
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
