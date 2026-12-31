package kkmkeuangan.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import kkmkeuangan.dao.GeraiDAO;
import kkmkeuangan.dao.KaryawanDAO;
import kkmkeuangan.model.Gerai;
import kkmkeuangan.model.Karyawan;
import kkmkeuangan.model.Pengguna;
import kkmkeuangan.util.Theme;

/** Panel CRUD karyawan. */
public class PanelKaryawan extends JPanel {

    private final Pengguna pengguna;

    private static final KaryawanDAO DAO = new KaryawanDAO();
    private final GeraiDAO geraiDAO = new GeraiDAO();
    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"ID", "Nama", "Jabatan", "Gerai", "Gaji Pokok", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    private final JTable tabel = new JTable(model);

    public PanelKaryawan(Pengguna pengguna) {
        this.pengguna = pengguna;
        setLayout(new BorderLayout(8, 8));
        setOpaque(false);

        JButton tambah = Komponen.tombolUtama("+ Tambah Karyawan");
        JButton ubah = Komponen.tombolSekunder("Ubah");
        JButton nonaktif = Komponen.tombolSekunder("Nonaktifkan");
        JButton aktifkan = Komponen.tombolSekunder("Aktifkan");
        JButton muat = Komponen.tombolSekunder("Muat Ulang");
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksi.setOpaque(false);
        aksi.add(tambah); aksi.add(ubah); aksi.add(nonaktif); aksi.add(aktifkan); aksi.add(muat);
        aksi.add(Komponen.pencarianTabel(tabel));
        add(aksi, BorderLayout.NORTH);
        add(Komponen.scrollTabel(tabel, "Belum ada karyawan",
            "Klik + Tambah Karyawan untuk menambah data."), BorderLayout.CENTER);
        tabel.getColumnModel().getColumn(0).setMinWidth(0);
        tabel.getColumnModel().getColumn(0).setMaxWidth(0);
        tabel.getColumnModel().getColumn(0).setWidth(0);
        Komponen.lebarKolom(tabel, 0, 180, 130, 160, 140, 110);
        Komponen.rendererBadge(tabel, 5);
        Komponen.kolomPenuh(tabel);
        Komponen.rataKanan(tabel, 4);

        tambah.addActionListener(e -> bukaForm(null));
        ubah.addActionListener(e -> { Karyawan k = pilih(); if (k != null) bukaForm(k); });
        nonaktif.addActionListener(e -> {
            Karyawan k = pilih();
            if (k == null) return;
            if (!Komponen.konfirmasi(
                    javax.swing.SwingUtilities.getWindowAncestor(this),
                    "Nonaktifkan karyawan?",
                    "Karyawan " + k.getNama() + " tidak akan muncul di pilihan "
                        + "penggajian. Riwayat gajinya tetap utuh dan bisa "
                        + "diaktifkan kembali.",
                    "Nonaktifkan", "Batal", true)) return;
            try {
                if (DAO.nonaktifkan(k.getIdKaryawan())) { info("Karyawan dinonaktifkan."); muat(); }
            } catch (Exception ex) { pesanError(ex); }
        });
        aktifkan.addActionListener(e -> {
            Karyawan k = pilih();
            if (k == null) return;
            try {
                if (DAO.aktifkan(k.getIdKaryawan())) {
                    info("Karyawan diaktifkan kembali.");
                    muat();
                }
            } catch (Exception ex) { pesanError(ex); }
        });
        muat.addActionListener(e -> muat());
        muat();
    }

    private Karyawan pilih() {
        int r = tabel.getSelectedRow();
        if (r < 0) { info("Pilih baris terlebih dahulu."); return null; }
        try {
            for (Karyawan k : DAO.findAll()) {
                if (k.getIdKaryawan() == (int) model.getValueAt(Komponen.barisModel(tabel, r), 0)) return k;
            }
        } catch (Exception ex) { pesanError(ex); }
        return null;
    }

    // ---------- Panel samping: tambah / ubah karyawan ----------
    private JPanel panelForm;
    private JTextField kfNama, kfGaji;
    private JComboBox<String> kfJabatan, kfGerai;
    private JLabel kfNotif;
    private Karyawan kfUbah;

    private void bukaForm(Karyawan existing) {
        if (bangunForm(existing)) Komponen.tampilkanPanelSamping(this, panelForm);
    }

    /** Isi panel form; false bila prasyarat gagal (mis. belum ada gerai). */
    private boolean bangunForm(Karyawan existing) {
        kfUbah = existing;
        panelForm = Komponen.panelSamping(
            existing == null ? "Tambah Karyawan" : "Ubah Karyawan", this::tutupForm);
        JPanel isi = Komponen.isiPanelSamping(panelForm);
        if (isi == null) return false;

        kfNama = new JTextField(existing == null ? "" : existing.getNama());
        kfNama.setFont(Theme.F_BODY);
        kfNama.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));

        kfJabatan = new JComboBox<>(new String[]{"Kasir", "Barista", "Kepala Gerai"});
        kfJabatan.setFont(Theme.F_BODY);
        kfJabatan.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        if (existing != null) kfJabatan.setSelectedItem(existing.getJabatan());

        kfGerai = new JComboBox<>();
        kfGerai.setFont(Theme.F_BODY);
        kfGerai.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        try {
            for (Gerai g : new GeraiDAO().findAktif()) {
                kfGerai.addItem(g.getIdGerai() + " - " + g.getNamaGerai());
            }
        } catch (Exception ex) { pesanError(ex); }
        if (kfGerai.getItemCount() == 0) {
            pesanError(new Exception("Belum ada gerai aktif."));
            return false;
        }
        if (existing != null && existing.getIdGerai() != null) {
            for (int i = 0; i < kfGerai.getItemCount(); i++) {
                if (kfGerai.getItemAt(i).startsWith(existing.getIdGerai() + " -")) {
                    kfGerai.setSelectedIndex(i); break;
                }
            }
        }

        kfGaji = new JTextField(existing == null ? ""
            : Komponen.teksRupiah(existing.getGajiPokok()));
        Komponen.formatRupiah(kfGaji);
        Komponen.pasangTooltipRupiah(kfGaji);
        kfGaji.setFont(Theme.F_BODY);
        kfGaji.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));

        isi.add(Komponen.barisField("Nama", kfNama));
        isi.add(Komponen.barisField("Jabatan", kfJabatan));
        isi.add(Komponen.barisField("Gerai", kfGerai));
        isi.add(Komponen.barisField("Gaji pokok (Rp)", kfGaji));
        isi.add(javax.swing.Box.createVerticalStrut(Theme.S2));

        kfNotif = Komponen.kecil(" ");
        kfNotif.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        isi.add(kfNotif);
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
        Komponen.pasangEnterEscape(panelForm, simpan::doClick, batal::doClick);
        return true;
    }

    /** Untuk uji otomatis: bangun form tambah tanpa menampilkan jendela. */
    void bukaFormUji() { bangunForm(null); }

    /** Untuk uji otomatis: panel form yang baru dibangun. */
    javax.swing.JComponent panelFormUji() { return panelForm; }

    private void tutupForm() {
        panelForm = null;
        Komponen.tampilkanPanelSamping(this, null);
    }

    private void kosongkanForm() {
        if (kfNama == null) return;
        kfUbah = null;
        kfNama.setText("");
        kfGaji.setText("");
        kfJabatan.setSelectedIndex(0);
        kfNotif.setText(" ");
    }

    private void simpanForm() {
        Komponen.jalankanSibuk(this, this::simpanFormInti);
    }

    private void simpanFormInti() {
        if (kfNama.getText().isBlank()) {
            kfNotif.setForeground(Theme.DANGER);
            kfNotif.setText("Nama karyawan wajib diisi.");
            return;
        }
        java.math.BigDecimal gaji;
        try {
            gaji = kkmkeuangan.util.FormatUtil.parseNominal(kfGaji.getText().replaceAll("[^0-9]", ""));
            if (gaji.signum() <= 0) throw new NumberFormatException("nol");
        } catch (NumberFormatException nfe) {
            kfNotif.setForeground(Theme.DANGER);
            kfNotif.setText("Gaji pokok harus angka lebih dari nol.");
            return;
        }
        try {
            Karyawan k = kfUbah == null ? new Karyawan() : kfUbah;
            k.setNama(kfNama.getText().trim());
            k.setJabatan(String.valueOf(kfJabatan.getSelectedItem()));
            k.setIdGerai(Integer.valueOf(
                String.valueOf(kfGerai.getSelectedItem()).split(" - ")[0]));
            k.setGajiPokok(gaji);
            k.setStatus(kfUbah == null ? "Aktif" : k.getStatus());
            if (kfUbah == null) DAO.insert(k);
            else DAO.update(k);
            kfNotif.setForeground(Theme.SUCCESS);
            kfNotif.setText("Karyawan tersimpan.");
            kosongkanForm();
            muat();
        } catch (Exception ex) {
            kfNotif.setForeground(Theme.DANGER);
            kfNotif.setText("Gagal: " + ex.getMessage());
        }
    }

    private void muat() {
        model.setRowCount(0);
        try {
            for (Karyawan k : DAO.findAll()) {
                model.addRow(new Object[]{k.getIdKaryawan(), k.getNama(), k.getJabatan(),
                    k.getNamaGerai(), k.getGajiPokok(), k.getStatus()});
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
