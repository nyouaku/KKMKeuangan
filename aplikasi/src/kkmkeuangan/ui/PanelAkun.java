package kkmkeuangan.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import kkmkeuangan.dao.AkunKeuanganDAO;
import kkmkeuangan.model.AkunKeuangan;
import kkmkeuangan.model.Pengguna;
import kkmkeuangan.util.Theme;

/** Panel CRUD akun keuangan. */
public class PanelAkun extends JPanel {

    private final AkunKeuanganDAO dao = new AkunKeuanganDAO();
    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"ID", "Kode", "Nama Akun", "Tipe", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    private final JTable tabel = new JTable(model);

    public PanelAkun(Pengguna pengguna) {
        setLayout(new BorderLayout(8, 8));
        setOpaque(false);

        JButton tambah = Komponen.tombolUtama("+ Tambah Akun");
        JButton ubah = Komponen.tombolSekunder("Ubah");
        JButton muat = Komponen.tombolSekunder("Muat Ulang");
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksi.setOpaque(false);
        aksi.add(tambah); aksi.add(ubah); aksi.add(muat);
        aksi.add(Komponen.pencarianTabel(tabel));
        add(aksi, BorderLayout.NORTH);
        add(Komponen.scrollTabel(tabel, "Belum ada akun keuangan",
            "Klik + Tambah Akun untuk menambah data."), BorderLayout.CENTER);
        tabel.getColumnModel().getColumn(0).setMinWidth(0);
        tabel.getColumnModel().getColumn(0).setMaxWidth(0);
        tabel.getColumnModel().getColumn(0).setWidth(0);
        Komponen.lebarKolom(tabel, 0, 100, 240, 130, 110);
        Komponen.rendererBadge(tabel, 4);
        Komponen.kolomPenuh(tabel);

        tambah.addActionListener(e -> bukaForm(null));
        ubah.addActionListener(e -> { AkunKeuangan a = pilih(); if (a != null) bukaForm(a); });
        muat.addActionListener(e -> muat());
        muat();
    }

    private AkunKeuangan pilih() {
        int r = tabel.getSelectedRow();
        if (r < 0) { info("Pilih baris terlebih dahulu."); return null; }
        try {
            for (AkunKeuangan a : dao.findAll()) {
                if (a.getIdAkun() == (int) model.getValueAt(Komponen.barisModel(tabel, r), 0)) return a;
            }
        } catch (Exception ex) { pesanError(ex); }
        return null;
    }

    // ---------- Panel samping: tambah / ubah akun ----------
    private JPanel panelForm;
    private JTextField afKode, afNama;
    private JComboBox<String> afTipe;
    private JLabel afNotif;
    private AkunKeuangan afUbah;

    private void bukaForm(AkunKeuangan existing) {
        afUbah = existing;
        panelForm = Komponen.panelSamping(
            existing == null ? "Tambah Akun" : "Ubah Akun", this::tutupForm);
        JPanel isi = Komponen.isiPanelSamping(panelForm);
        if (isi == null) return;

        afKode = new JTextField(existing == null ? "" : existing.getKodeAkun());
        afNama = new JTextField(existing == null ? "" : existing.getNamaAkun());
        for (JTextField f : new JTextField[]{afKode, afNama}) {
            f.setFont(Theme.F_BODY);
            f.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        }
        afTipe = new JComboBox<>(new String[]{"Aset", "Kewajiban", "Pendapatan", "Beban"});
        afTipe.setFont(Theme.F_BODY);
        afTipe.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        if (existing != null) afTipe.setSelectedItem(existing.getTipe());

        isi.add(Komponen.barisField("Kode akun", afKode));
        isi.add(Komponen.barisField("Nama akun", afNama));
        isi.add(Komponen.barisField("Tipe", afTipe));
        isi.add(javax.swing.Box.createVerticalStrut(Theme.S2));

        afNotif = Komponen.kecil(" ");
        afNotif.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        isi.add(afNotif);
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
        if (afKode == null) return;
        afUbah = null;
        afKode.setText("");
        afNama.setText("");
        afTipe.setSelectedIndex(0);
        afNotif.setText(" ");
    }

    private void simpanForm() {
        if (afKode.getText().isBlank() || afNama.getText().isBlank()) {
            afNotif.setForeground(Theme.DANGER);
            afNotif.setText("Kode dan nama akun wajib diisi.");
            return;
        }
        try {
            AkunKeuangan a = afUbah == null ? new AkunKeuangan() : afUbah;
            a.setKodeAkun(afKode.getText().trim());
            a.setNamaAkun(afNama.getText().trim());
            a.setTipe(String.valueOf(afTipe.getSelectedItem()));
            if (afUbah == null) dao.insert(a);
            else dao.update(a);
            afNotif.setForeground(Theme.SUCCESS);
            afNotif.setText("Akun tersimpan.");
            kosongkanForm();
            muat();
        } catch (Exception ex) {
            afNotif.setForeground(Theme.DANGER);
            afNotif.setText("Gagal: " + ex.getMessage());
        }
    }

    private void muat() {
        model.setRowCount(0);
        try {
            for (AkunKeuangan a : dao.findAll()) {
                model.addRow(new Object[]{a.getIdAkun(), a.getKodeAkun(), a.getNamaAkun(),
                    a.getTipe(), a.getStatus()});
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
