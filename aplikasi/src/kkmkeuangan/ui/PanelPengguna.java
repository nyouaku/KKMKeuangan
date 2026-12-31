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
import kkmkeuangan.dao.GeraiDAO;
import kkmkeuangan.dao.PenggunaDAO;
import kkmkeuangan.model.Gerai;
import kkmkeuangan.model.Pengguna;
import kkmkeuangan.util.Theme;

/** Panel kelola akun pengguna (hanya Pemilik). */
public class PanelPengguna extends JPanel {

    private final Pengguna penggunaLogin;
    private final PenggunaDAO dao = new PenggunaDAO();
    private final GeraiDAO geraiDAO = new GeraiDAO();
    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"ID", "Nama", "Username", "Peran", "Gerai", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    private final JTable tabel = new JTable(model);

    public PanelPengguna(Pengguna penggunaLogin) {
        this.penggunaLogin = penggunaLogin;
        setLayout(new BorderLayout(8, 8));
        setOpaque(false);

        JButton tambah = Komponen.tombolUtama("+ Tambah");
        JButton ubah = Komponen.tombolSekunder("Ubah");
        JButton resetSandi = Komponen.tombolSekunder("Reset Sandi");
        JButton nonaktif = Komponen.tombolSekunder("Nonaktifkan");
        JButton aktifkan = Komponen.tombolSekunder("Aktifkan");
        JButton muat = Komponen.tombolSekunder("Muat Ulang");
        // FlowLayout membungkus ke baris kedua bila jendela menyempit
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        aksi.setOpaque(false);
        aksi.add(tambah); aksi.add(ubah); aksi.add(resetSandi);
        aksi.add(nonaktif); aksi.add(aktifkan); aksi.add(muat);
        // kolom pencarian diletakkan di baris sendiri: enam tombol sudah
        // memenuhi lebar, dan BorderLayout NORTH memotong baris yang membungkus
        JPanel barisAtas = new JPanel(new BorderLayout(0, 4));
        barisAtas.setOpaque(false);
        barisAtas.add(aksi, BorderLayout.NORTH);
        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        cari.setOpaque(false);
        cari.add(Komponen.pencarianTabel(tabel));
        barisAtas.add(cari, BorderLayout.CENTER);
        add(barisAtas, BorderLayout.NORTH);
        add(Komponen.scrollTabel(tabel, "Belum ada pengguna",
            "Klik + Tambah untuk menambah data."), BorderLayout.CENTER);
        tabel.getColumnModel().getColumn(0).setMinWidth(0);
        tabel.getColumnModel().getColumn(0).setMaxWidth(0);
        tabel.getColumnModel().getColumn(0).setWidth(0);
        Komponen.lebarKolom(tabel, 0, 190, 150, 140, 150, 110);
        Komponen.rendererBadge(tabel, 5);
        Komponen.kolomPenuh(tabel);

        tambah.addActionListener(e -> bukaForm(null));
        ubah.addActionListener(e -> { Pengguna p = pilih(); if (p != null) bukaForm(p); });
        resetSandi.addActionListener(e -> {
            Pengguna p = pilih();
            if (p == null) return;
            String baru = Komponen.inputSandiDialog(
                javax.swing.SwingUtilities.getWindowAncestor(this),
                "Reset Password", "Kata sandi baru untuk " + p.getNama()
                    + " (minimal 6 karakter):");
            if (baru == null || baru.length() < 6) {
                info("Kata sandi minimal 6 karakter.");
                return;
            }
            boolean yakin = Komponen.konfirmasi(
                javax.swing.SwingUtilities.getWindowAncestor(this),
                "Konfirmasi Reset Password",
                "Kata sandi akun " + p.getNama() + " (" + p.getUsername()
                    + ") akan diganti dan tidak dapat dikembalikan. Lanjutkan?",
                "Ganti Sandi", "Batal", true);
            if (!yakin) return;
            try {
                if (dao.gantiSandi(p.getIdPengguna(), baru)) {
                    info("Kata sandi diperbarui.");
                }
            } catch (Exception ex) { pesanError(ex); }
        });
        muat.addActionListener(e -> muat());
        nonaktif.addActionListener(e -> ubahStatus("Nonaktif"));
        aktifkan.addActionListener(e -> ubahStatus("Aktif"));
        muat();
    }

    private Pengguna pilih() {        int r = tabel.getSelectedRow();
        if (r < 0) { info("Pilih baris terlebih dahulu."); return null; }
        try {
            for (Pengguna p : dao.findAll()) {
                if (p.getIdPengguna() == (int) model.getValueAt(Komponen.barisModel(tabel, r), 0)) return p;
            }
        } catch (Exception ex) { pesanError(ex); }
        return null;
    }

    /** Aktifkan / nonaktifkan akun terpilih (tanpa hapus permanen). */
    private void ubahStatus(String statusBaru) {
        Pengguna p = pilih();
        if (p == null) return;
        if (p.getIdPengguna() == penggunaLogin.getIdPengguna() && "Nonaktif".equals(statusBaru)) {
            info("Tidak dapat menonaktifkan akun yang sedang dipakai.");
            return;
        }
        boolean yakin = Komponen.konfirmasi(
            javax.swing.SwingUtilities.getWindowAncestor(this),
            "Ubah Status Pengguna",
            "Akun " + p.getNama() + " (" + p.getUsername() + ") akan di" +
                statusBaru.toLowerCase() + "kan. Lanjutkan?",
            "Lanjutkan", "Batal", true);
        if (!yakin) return;
        try {
            p.setStatus(statusBaru);
            if (dao.update(p)) {
                info("Status pengguna: " + statusBaru + ".");
                muat();
            }
        } catch (Exception ex) { pesanError(ex); }
    }

    // ---------- Panel samping: tambah / ubah pengguna ----------
    private JPanel panelForm;
    private JTextField ufNama, ufUsername;
    private JComboBox<String> ufPeran, ufGerai;
    private KolomSandi ufSandi;
    private JLabel ufNotif;
    private Pengguna ufUbah;

    private void bukaForm(Pengguna existing) {
        ufUbah = existing;
        panelForm = Komponen.panelSamping(
            existing == null ? "Tambah Pengguna" : "Ubah Pengguna", this::tutupForm);
        JPanel isi = Komponen.isiPanelSamping(panelForm);
        if (isi == null) return;

        ufNama = new JTextField(existing == null ? "" : existing.getNama());
        ufUsername = new JTextField(existing == null ? "" : existing.getUsername());
        for (JTextField f : new JTextField[]{ufNama, ufUsername}) {
            f.setFont(Theme.F_BODY);
            f.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        }

        ufPeran = new JComboBox<>(new String[]{"Kepala Gerai", "Staf Keuangan", "Pemilik"});
        ufPeran.setFont(Theme.F_BODY);
        ufPeran.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        if (existing != null) ufPeran.setSelectedItem(existing.getPeran());

        ufGerai = new JComboBox<>();
        ufGerai.addItem("(tidak ada)");
        ufGerai.setFont(Theme.F_BODY);
        ufGerai.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        try {
            for (Gerai g : geraiDAO.findAktif()) {
                ufGerai.addItem(g.getIdGerai() + " - " + g.getNamaGerai());
            }
            if (existing != null && existing.getIdGerai() != null) {
                for (int i = 1; i < ufGerai.getItemCount(); i++) {
                    if (ufGerai.getItemAt(i).startsWith(existing.getIdGerai() + " -")) {
                        ufGerai.setSelectedIndex(i); break;
                    }
                }
            }
        } catch (Exception ex) { pesanError(ex); }

        isi.add(Komponen.barisField("Nama", ufNama));
        isi.add(Komponen.barisField("Username", ufUsername));
        isi.add(Komponen.barisField("Peran", ufPeran));
        isi.add(Komponen.barisField("Gerai", ufGerai));

        // kata sandi hanya untuk pengguna baru
        if (existing == null) {
            ufSandi = new KolomSandi(16);
            ufSandi.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
            isi.add(Komponen.barisField("Kata sandi awal (min 6)", ufSandi));
        } else {
            ufSandi = null;
        }
        isi.add(javax.swing.Box.createVerticalStrut(Theme.S2));

        ufNotif = Komponen.kecil(" ");
        ufNotif.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        isi.add(ufNotif);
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
        if (ufNama == null) return;
        ufUbah = null;
        ufNama.setText("");
        ufUsername.setText("");
        ufPeran.setSelectedIndex(0);
        ufGerai.setSelectedIndex(0);
        if (ufSandi != null) ufSandi.setText("");
        ufNotif.setText(" ");
    }

    private void simpanForm() {
        if (ufNama.getText().isBlank() || ufUsername.getText().isBlank()) {
            ufNotif.setForeground(Theme.DANGER);
            ufNotif.setText("Nama dan username wajib diisi.");
            return;
        }
        if (ufUbah == null && (ufSandi == null || ufSandi.teks().length() < 6)) {
            ufNotif.setForeground(Theme.DANGER);
            ufNotif.setText("Kata sandi minimal 6 karakter.");
            return;
        }
        try {
            Pengguna p = ufUbah == null ? new Pengguna() : ufUbah;
            p.setNama(ufNama.getText().trim());
            p.setUsername(ufUsername.getText().trim());
            p.setPeran(String.valueOf(ufPeran.getSelectedItem()));
            String gp = String.valueOf(ufGerai.getSelectedItem());
            p.setIdGerai(gp.startsWith("(") ? null : Integer.valueOf(gp.split(" - ")[0]));
            if (ufUbah == null) dao.insert(p, ufSandi.teks());
            else dao.update(p);
            ufNotif.setForeground(Theme.SUCCESS);
            ufNotif.setText("Pengguna tersimpan.");
            kosongkanForm();
            muat();
        } catch (Exception ex) {
            ufNotif.setForeground(Theme.DANGER);
            ufNotif.setText("Gagal: " + ex.getMessage());
        }
    }

    private void muat() {
        model.setRowCount(0);
        try {
            for (Pengguna p : dao.findAll()) {
                String geraiNama = "";
                if (p.getIdGerai() != null) {
                    for (Gerai g : geraiDAO.findAktif()) {
                        if (g.getIdGerai() == p.getIdGerai()) { geraiNama = g.getNamaGerai(); break; }
                    }
                }
                model.addRow(new Object[]{p.getIdPengguna(), p.getNama(), p.getUsername(),
                    p.getPeran(), geraiNama, p.getStatus()});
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
