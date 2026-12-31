package kkmkeuangan.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import kkmkeuangan.dao.GeraiDAO;
import kkmkeuangan.model.Gerai;
import kkmkeuangan.model.Pengguna;
import kkmkeuangan.util.Theme;

/** Panel CRUD Master Data — Gerai (contoh pola; entitas lain serupa). */
public class PanelGerai extends JPanel {

    private final Pengguna pengguna;
    private final GeraiDAO dao = new GeraiDAO();
    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"ID", "Nama Gerai", "Alamat", "Kepala Gerai", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    private final JTable tabel = new JTable(model);

    public PanelGerai(Pengguna pengguna) {
        this.pengguna = pengguna;
        setLayout(new BorderLayout(8, 8));
        setOpaque(false);

        JButton tambah = Komponen.tombolUtama("+ Tambah Gerai");
        JButton ubah = Komponen.tombolSekunder("Ubah");
        JButton nonaktif = Komponen.tombolSekunder("Nonaktifkan");
        JButton aktifkan = Komponen.tombolSekunder("Aktifkan");
        JButton muat = Komponen.tombolSekunder("Muat Ulang");
        JTextField cari = Komponen.pencarianTabel(tabel);
        tambah.setPreferredSize(new Dimension(170, 40));
        ubah.setPreferredSize(new Dimension(90, 40));
        nonaktif.setPreferredSize(new Dimension(135, 40));
        aktifkan.setPreferredSize(new Dimension(105, 40));
        muat.setPreferredSize(new Dimension(120, 40));
        add(Komponen.barisAksi(tambah, ubah, nonaktif, aktifkan, muat, cari), BorderLayout.NORTH);
        add(Komponen.scrollTabel(tabel, "Belum ada gerai",
            "Klik + Tambah Gerai untuk menambah data."), BorderLayout.CENTER);
        // sembunyikan kolom ID, beri lebar dan badge status
        tabel.getColumnModel().getColumn(0).setMinWidth(0);
        tabel.getColumnModel().getColumn(0).setMaxWidth(0);
        tabel.getColumnModel().getColumn(0).setWidth(0);
        Komponen.lebarKolom(tabel, 0, 190, 300, 200, 100);
        Komponen.rendererBadge(tabel, 4);
        Komponen.kolomPenuh(tabel);

        tambah.addActionListener(e -> bukaForm(null));
        ubah.addActionListener(e -> {
            Gerai g = pilih();
            if (g != null) bukaForm(g);
        });
        nonaktif.addActionListener(e -> {
            Gerai g = pilih();
            if (g == null) return;
            if (!Komponen.konfirmasi(
                    javax.swing.SwingUtilities.getWindowAncestor(this),
                    "Nonaktifkan gerai?",
                    "Gerai " + g.getNamaGerai() + " tidak akan muncul di pilihan "
                        + "transaksi dan laporan. Data lamanya tetap utuh dan bisa "
                        + "diaktifkan kembali.",
                    "Nonaktifkan", "Batal", true)) return;
            try {
                if (dao.nonaktifkan(g.getIdGerai())) {
                    info("Gerai dinonaktifkan.");
                    muat();
                }
            } catch (Exception ex) { pesanError(ex); }
        });
        aktifkan.addActionListener(e -> {
            Gerai g = pilih();
            if (g == null) return;
            try {
                if (dao.aktifkan(g.getIdGerai())) {
                    info("Gerai diaktifkan kembali.");
                    muat();
                }
            } catch (Exception ex) { pesanError(ex); }
        });
        muat.addActionListener(e -> muat());
        muat();
    }

    private Gerai pilih() {
        int r = tabel.getSelectedRow();
        if (r < 0) { info("Pilih baris terlebih dahulu."); return null; }
        try {
            for (Gerai g : dao.findAll()) {
                if (g.getIdGerai() == (int) model.getValueAt(Komponen.barisModel(tabel, r), 0)) return g;
            }
        } catch (Exception ex) { pesanError(ex); }
        return null;
    }

    // ---------- Panel samping: tambah / ubah gerai ----------
    private JPanel panelForm;
    private JTextField gfNama, gfAlamat, gfKepala;
    private JLabel gfNotif;
    private Gerai gfUbah;

    /** Buka panel form di kanan; existing null = tambah baru. */
    private void bukaForm(Gerai existing) {
        gfUbah = existing;
        panelForm = Komponen.panelSamping(
            existing == null ? "Tambah Gerai" : "Ubah Gerai", this::tutupForm);
        JPanel isi = Komponen.isiPanelSamping(panelForm);
        if (isi == null) return;

        gfNama = new JTextField(existing == null ? "" : existing.getNamaGerai());
        gfAlamat = new JTextField(existing == null ? "" : existing.getAlamat());
        gfKepala = new JTextField(existing == null ? "" : existing.getKepalaGerai());
        for (JTextField f : new JTextField[]{gfNama, gfAlamat, gfKepala}) {
            f.setFont(Theme.F_BODY);
            f.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        }

        isi.add(Komponen.barisField("Nama gerai", gfNama));
        isi.add(Komponen.barisField("Alamat", gfAlamat));
        isi.add(Komponen.barisField("Kepala gerai", gfKepala));
        isi.add(javax.swing.Box.createVerticalStrut(Theme.S2));

        gfNotif = Komponen.kecil(" ");
        gfNotif.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        isi.add(gfNotif);
        isi.add(javax.swing.Box.createVerticalGlue());

        JButton simpan = Komponen.tombolUtama("Simpan");
        JButton batal = Komponen.tombolSekunder("Batal / Reset");
        simpan.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        batal.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        simpan.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_H));
        batal.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        isi.add(simpan);
        isi.add(javax.swing.Box.createVerticalStrut(Theme.S2));
        isi.add(batal);

        simpan.addActionListener(e -> simpanForm());
        batal.addActionListener(e -> kosongkanForm());
        Komponen.tampilkanPanelSamping(this, panelForm);
    }

    /** Untuk uji otomatis: buka form tambah tanpa jendela. */
    void bukaFormUji() { bukaForm(null); }

    private void tutupForm() {
        panelForm = null;
        Komponen.tampilkanPanelSamping(this, null);
    }

    private void kosongkanForm() {
        if (gfNama == null) return;
        gfUbah = null;
        gfNama.setText("");
        gfAlamat.setText("");
        gfKepala.setText("");
        gfNotif.setText(" ");
    }

    private void simpanForm() {
        if (gfNama.getText().isBlank()) {
            gfNotif.setForeground(Theme.DANGER);
            gfNotif.setText("Nama gerai wajib diisi.");
            return;
        }
        try {
            Gerai g = gfUbah == null ? new Gerai() : gfUbah;
            g.setNamaGerai(gfNama.getText().trim());
            g.setAlamat(gfAlamat.getText().trim());
            g.setKepalaGerai(gfKepala.getText().trim());
            if (gfUbah == null) dao.insert(g);
            else dao.update(g);
            gfNotif.setForeground(Theme.SUCCESS);
            gfNotif.setText("Gerai tersimpan.");
            kosongkanForm();
            muat();          // tabel langsung segar
        } catch (Exception ex) {
            gfNotif.setForeground(Theme.DANGER);
            gfNotif.setText("Gagal: " + ex.getMessage());
        }
    }

    private void muat() {
        model.setRowCount(0);
        try {
            for (Gerai g : dao.findAll()) {
                model.addRow(new Object[]{g.getIdGerai(), g.getNamaGerai(),
                    g.getAlamat(), g.getKepalaGerai(), g.getStatus()});
            }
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
