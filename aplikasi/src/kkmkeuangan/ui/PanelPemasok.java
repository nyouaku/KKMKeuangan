package kkmkeuangan.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.JOptionPane;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import kkmkeuangan.dao.PemasokDAO;
import kkmkeuangan.model.Pemasok;
import kkmkeuangan.model.Pengguna;
import kkmkeuangan.util.Theme;

/** Panel CRUD pemasok. */
public class PanelPemasok extends JPanel {

    private final PemasokDAO dao = new PemasokDAO();
    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"ID", "Nama", "Kontak", "Kategori", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    private final JTable tabel = new JTable(model);

    public PanelPemasok(Pengguna pengguna) {
        setLayout(new BorderLayout(8, 8));
        setOpaque(false);

        JButton tambah = Komponen.tombolUtama("+ Tambah Pemasok");
        JButton ubah = Komponen.tombolSekunder("Ubah");
        JButton nonaktif = Komponen.tombolSekunder("Nonaktifkan");
        JButton aktifkan = Komponen.tombolSekunder("Aktifkan");
        JButton muat = Komponen.tombolSekunder("Muat Ulang");
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksi.setOpaque(false);
        aksi.add(tambah); aksi.add(ubah); aksi.add(nonaktif); aksi.add(aktifkan); aksi.add(muat);
        aksi.add(Komponen.pencarianTabel(tabel));
        add(aksi, BorderLayout.NORTH);
        add(Komponen.scrollTabel(tabel, "Belum ada pemasok",
            "Klik + Tambah Pemasok untuk menambah data."), BorderLayout.CENTER);
        tabel.getColumnModel().getColumn(0).setMinWidth(0);
        tabel.getColumnModel().getColumn(0).setMaxWidth(0);
        tabel.getColumnModel().getColumn(0).setWidth(0);
        Komponen.lebarKolom(tabel, 0, 200, 180, 160, 110);
        Komponen.rendererBadge(tabel, 4);
        Komponen.kolomPenuh(tabel);

        tambah.addActionListener(e -> bukaForm(null));
        ubah.addActionListener(e -> { Pemasok p = pilih(); if (p != null) bukaForm(p); });
        nonaktif.addActionListener(e -> {
            Pemasok p = pilih();
            if (p == null) return;
            if (!Komponen.konfirmasi(
                    javax.swing.SwingUtilities.getWindowAncestor(this),
                    "Nonaktifkan pemasok?",
                    "Pemasok " + p.getNama() + " tidak akan muncul di pilihan "
                        + "pembelian. Data lamanya tetap utuh dan bisa "
                        + "diaktifkan kembali.",
                    "Nonaktifkan", "Batal", true)) return;
            try {
                if (dao.nonaktifkan(p.getIdPemasok())) { info("Pemasok dinonaktifkan."); muat(); }
            } catch (Exception ex) { pesanError(ex); }
        });
        aktifkan.addActionListener(e -> {
            Pemasok p = pilih();
            if (p == null) return;
            try {
                if (dao.aktifkan(p.getIdPemasok())) {
                    info("Pemasok diaktifkan kembali.");
                    muat();
                }
            } catch (Exception ex) { pesanError(ex); }
        });
        muat.addActionListener(e -> muat());
        muat();
    }

    private Pemasok pilih() {
        int r = tabel.getSelectedRow();
        if (r < 0) { info("Pilih baris terlebih dahulu."); return null; }
        try {
            for (Pemasok p : dao.findAll()) {
                if (p.getIdPemasok() == (int) model.getValueAt(Komponen.barisModel(tabel, r), 0)) return p;
            }
        } catch (Exception ex) { pesanError(ex); }
        return null;
    }

    // ---------- Panel samping: tambah / ubah pemasok ----------
    private JPanel panelForm;
    private JTextField pfNama, pfKontak, pfKategori;
    private JLabel pfNotif;
    private Pemasok pfUbah;

    private void bukaForm(Pemasok existing) {
        pfUbah = existing;
        panelForm = Komponen.panelSamping(
            existing == null ? "Tambah Pemasok" : "Ubah Pemasok", this::tutupForm);
        JPanel isi = Komponen.isiPanelSamping(panelForm);
        if (isi == null) return;

        pfNama = new JTextField(existing == null ? "" : existing.getNama());
        pfKontak = new JTextField(existing == null ? "" : existing.getKontak());
        pfKategori = new JTextField(existing == null ? "" : existing.getKategori());
        for (JTextField f : new JTextField[]{pfNama, pfKontak, pfKategori}) {
            f.setFont(Theme.F_BODY);
            f.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        }

        isi.add(Komponen.barisField("Nama", pfNama));
        isi.add(Komponen.barisField("Kontak", pfKontak));
        isi.add(Komponen.barisField("Kategori", pfKategori));
        isi.add(javax.swing.Box.createVerticalStrut(Theme.S2));

        pfNotif = Komponen.kecil(" ");
        pfNotif.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        isi.add(pfNotif);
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
        if (pfNama == null) return;
        pfUbah = null;
        pfNama.setText("");
        pfKontak.setText("");
        pfKategori.setText("");
        pfNotif.setText(" ");
    }

    private void simpanForm() {
        if (pfNama.getText().isBlank()) {
            pfNotif.setForeground(Theme.DANGER);
            pfNotif.setText("Nama pemasok wajib diisi.");
            return;
        }
        try {
            Pemasok p = pfUbah == null ? new Pemasok() : pfUbah;
            p.setNama(pfNama.getText().trim());
            p.setKontak(pfKontak.getText().trim());
            p.setKategori(pfKategori.getText().trim());
            if (pfUbah == null) dao.insert(p);
            else dao.update(p);
            pfNotif.setForeground(Theme.SUCCESS);
            pfNotif.setText("Pemasok tersimpan.");
            kosongkanForm();
            muat();
        } catch (Exception ex) {
            pfNotif.setForeground(Theme.DANGER);
            pfNotif.setText("Gagal: " + ex.getMessage());
        }
    }

    private void muat() {
        model.setRowCount(0);
        try {
            for (Pemasok p : dao.findAll()) {
                model.addRow(new Object[]{p.getIdPemasok(), p.getNama(), p.getKontak(),
                    p.getKategori(), p.getStatus()});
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
