package kkmkeuangan.ui;

import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import kkmkeuangan.dao.GeraiDAO;
import kkmkeuangan.dao.LampiranDAO;
import kkmkeuangan.dao.TransaksiDAO;
import kkmkeuangan.model.Gerai;
import kkmkeuangan.model.Lampiran;
import kkmkeuangan.model.Pengguna;
import kkmkeuangan.model.Transaksi;
import kkmkeuangan.util.Berkas;
import kkmkeuangan.util.FormatUtil;
import kkmkeuangan.util.Theme;

/**
 * Dialog tambah transaksi / input setoran gerai.
 *
 * Dua mode:
 *  - setoran = false → transaksi biasa: satu kolom jumlah + dropdown kategori
 *    (berisi akun keuangan aktif) + dropdown metode bayar.
 *  - setoran = true  → setoran harian gerai: dua kolom Tunai dan Non-Tunai.
 *    Kolom jumlah otomatis terisi penjumlahan keduanya, tidak dapat diedit.
 *    Kolom metode bayar turut dihitung dari rincian.
 */
public class DialogTransaksi {

    private final TransaksiDAO dao;
    private final Pengguna pengguna;
    private final boolean setoran;
    private final Runnable reload;

    private JDialog dialog;
    private Komponen.PemilihTanggal tanggal;
    private JComboBox<String> jenis;
    private JComboBox<String> gerai;
    private JComboBox<String> kategori;
    private JTextField jumlah;
    private JTextField tunai;
    private JTextField nonTunai;
    private JComboBox<String> metode;
    private JTextField penerima;
    private JTextField keterangan;
    private JLabel lblFile;
    private JButton btnBukaBukti;
    private java.io.File fileBukti;
    private boolean sedangFormat = false;

    public DialogTransaksi(TransaksiDAO dao, Pengguna pengguna,
                           boolean setoran, Runnable reload) {
        this.dao = dao;
        this.pengguna = pengguna;
        this.setoran = setoran;
        this.reload = reload;
    }

    /** Menampilkan dialog. Dipanggil dari Dashboard. */
    public void tampilkan(JFrame induk) {
        JDialog d = bangun(induk);
        d.setVisible(true);
    }

    /**
     * Membangun dialog tanpa menampilkannya — dipakai tampilkan() dan uji
     * otomatis (render ke PNG).
     */
    public JDialog bangun(JFrame induk) {
        dialog = new JDialog(induk,
            setoran ? "Input Setoran Gerai" : "Tambah Transaksi", true);
        // setoran pakai dua kolom -> butuh tinggi lebih sedikit
        dialog.setSize(620, setoran ? 700 : 780);
        dialog.setMinimumSize(new java.awt.Dimension(580, setoran ? 620 : 720));
        dialog.setLocationRelativeTo(induk);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BG);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 0, 4, 0);

        tanggal = new Komponen.PemilihTanggal(LocalDate.now());
        jenis = new JComboBox<>(new String[]{"Penerimaan", "Pengeluaran"});
        gerai = new JComboBox<>();
        kategori = new JComboBox<>();
        kategori.setEditable(true);   // pengguna boleh mengetik kategori lain
        jumlah = new JTextField();
        tunai = new JTextField();
        nonTunai = new JTextField();
        Komponen.formatRupiah(tunai);
        Komponen.formatRupiah(nonTunai);
        Komponen.pasangTooltipRupiah(tunai);
        Komponen.pasangTooltipRupiah(nonTunai);
        metode = new JComboBox<>(new String[]{"Tunai", "Transfer", "QRIS", "Campuran"});
        penerima = new JTextField();
        keterangan = new JTextField();
        lblFile = new JLabel("Belum ada berkas dipilih");
        lblFile.setFont(new java.awt.Font("SansSerif",
            java.awt.Font.PLAIN, 11));
        lblFile.setForeground(Theme.TEXT_MUTED);

        try {
            for (Gerai gr : new GeraiDAO().findAktif()) {
                gerai.addItem(gr.getIdGerai() + " - " + gr.getNamaGerai());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(induk,
                "Gagal memuat gerai: " + ex.getMessage());
        }

        try {
            for (String k : dao.kategoriTersedia()) kategori.addItem(k);
            kategori.setSelectedItem(null);
        } catch (Exception ex) {
            kategori.setSelectedItem("");
        }

        if (setoran) {
            jenis.setSelectedItem("Penerimaan");
            jenis.setEnabled(false);
            if (pengguna.getIdGerai() != null) {
                for (int i = 0; i < gerai.getItemCount(); i++) {
                    if (gerai.getItemAt(i).startsWith(
                            pengguna.getIdGerai() + " -")) {
                        gerai.setSelectedIndex(i);
                    }
                }
                gerai.setEnabled(false);
            }
            // kategori baku: setoran adalah pendapatan penjualan
            pilihKategoriMengandung("Penjualan");
            penerima.setText("Kas Gerai");
            penerima.setEnabled(false);
        }

        barisTanggal(form, g);
        if (setoran) {
            // setoran: dua kolom agar dialog tidak terlalu tinggi
            barisDuaKolom(form, g, "Jenis", jenis, "Gerai", gerai);
            baris(form, g, "Kategori", kategori);
            barisBersamaSetoran(form, g);
            barisDuaKolom(form, g, "Penerima / pemasok", penerima, "Metode bayar", metode);
        } else {
            baris(form, g, "Jenis", jenis);
            baris(form, g, "Gerai", gerai);
            baris(form, g, "Kategori", kategori);
            barisJumlah(form, g);
            baris(form, g, "Metode bayar", metode);
            baris(form, g, "Penerima / pemasok", penerima);
        }
        baris(form, g, "Keterangan", keterangan);
        barisBukti(form, g);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.S2, 0));
        aksi.setOpaque(false);
        JButton batal = Komponen.tombolSekunder("Batal");
        JButton simpan = Komponen.tombolUtama("Simpan");
        aksi.add(batal);
        aksi.add(simpan);
        g.gridy++;
        g.insets = new Insets(16, 0, 0, 0);
        form.add(aksi, g);

        batal.addActionListener(e -> dialog.dispose());
        simpan.addActionListener(e -> simpan(dialog));
        dialog.getRootPane().setDefaultButton(simpan);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
            javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        dialog.setContentPane(scroll);
        return dialog;
    }

    /** Baris tanggal dengan tombol -1 hari / +1 hari. */
    private void barisTanggal(JPanel form, GridBagConstraints g) {
        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        baris.setOpaque(false);
        JButton kurang = tombolKecil("-");
        JButton tambah = tombolKecil("+");
        kurang.setPreferredSize(new java.awt.Dimension(36, 28));
        tambah.setPreferredSize(new java.awt.Dimension(36, 28));
        tanggal.setPreferredSize(new java.awt.Dimension(240, 30));
        baris.add(tanggal);
        baris.add(kurang);
        baris.add(tambah);
        tambahBaris(form, g, baris);
        kurang.addActionListener(e -> geserTanggal(-1));
        tambah.addActionListener(e -> geserTanggal(1));
    }

    /** Dua kolom Tunai + Non-Tunai, plus baris total terhitung. */
    private void barisBersamaSetoran(JPanel form, GridBagConstraints g) {
        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        baris.setOpaque(false);
        tunai.setFont(new java.awt.Font("SansSerif",
            java.awt.Font.PLAIN, 13));
        tunai.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        tunai.setBackground(Theme.CARD);
        nonTunai.setFont(new java.awt.Font("SansSerif",
            java.awt.Font.PLAIN, 13));
        nonTunai.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        nonTunai.setBackground(Theme.CARD);
        JLabel lblT = Komponen.label("Tunai (Rp)");
        lblT.setFont(new java.awt.Font("SansSerif",
            java.awt.Font.PLAIN, 12));
        lblT.setForeground(Theme.TEXT_MUTED);
        JLabel lblN = Komponen.label("Non-Tunai (Rp)");
        lblN.setFont(new java.awt.Font("SansSerif",
            java.awt.Font.PLAIN, 12));
        lblN.setForeground(Theme.TEXT_MUTED);
        JPanel kiri = new JPanel(new java.awt.GridBagLayout());
        kiri.setOpaque(false);
        GridBagConstraints lg = new GridBagConstraints();
        lg.gridx = 0; lg.fill = java.awt.GridBagConstraints.HORIZONTAL;
        lg.weightx = 1; lg.insets = new Insets(0, 0, 2, 0);
        kiri.add(lblT, lg);
        lg.gridy = 1; lg.insets = new Insets(0, 0, 0, 0);
        kiri.add(tunai, lg);
        JPanel kanan = new JPanel(new java.awt.GridBagLayout());
        kanan.setOpaque(false);
        GridBagConstraints rg = new GridBagConstraints();
        rg.gridx = 0; rg.fill = java.awt.GridBagConstraints.HORIZONTAL;
        rg.weightx = 1; rg.insets = new Insets(0, 0, 2, 0);
        kanan.add(lblN, rg);
        rg.gridy = 1; rg.insets = new Insets(0, 0, 0, 0);
        kanan.add(nonTunai, rg);
        baris.add(kiri);
        baris.add(kanan);
        kiri.setPreferredSize(new java.awt.Dimension(240, 52));
        kanan.setPreferredSize(new java.awt.Dimension(240, 52));
        tambahBaris(form, g, baris);

        // total terhitung otomatis — tidak boleh diedit
        jumlah.setEditable(false);
        jumlah.setText("Rp 0");
        jumlah.setBackground(Theme.BG);
        tunai.getDocument().addDocumentListener(sederhanaDoc(this::perbaruiTotal));
        nonTunai.getDocument().addDocumentListener(sederhanaDoc(this::perbaruiTotal));
        barisJumlah(form, g);
        baris(form, g, "Metode bayar", metode);
        metode.setEnabled(false);
        perbaruiTotal();
    }

    private javax.swing.event.DocumentListener sederhanaDoc(Runnable r) {
        return new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
        };
    }

    /** Baris jumlah dengan pemformat ribuan otomatis. */
    private void barisJumlah(JPanel form, GridBagConstraints g) {
        if (jumlah.isEditable()) {
            Komponen.formatRupiah(jumlah);
            Komponen.pasangTooltipRupiah(jumlah);
        }
        baris(form, g, "Jumlah (Rp)", jumlah);
    }

    /** Baris bukti dengan tombol pilih berkas dan (setelah simpan) buka. */
    private void barisBukti(JPanel form, GridBagConstraints g) {
        JButton pilihBukti = tombolKecil("Lampirkan Bukti (opsional)");
        btnBukaBukti = tombolKecil("Lihat Bukti");
        btnBukaBukti.setEnabled(false);
        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        baris.setOpaque(false);
        baris.add(pilihBukti);
        baris.add(btnBukaBukti);
        baris.add(lblFile);
        tambahBaris(form, g, baris);
        pilihBukti.addActionListener(e -> pilihBerkas());
        btnBukaBukti.addActionListener(e -> bukaBukti());
    }

    /** Pilih item kategori yang mengandung kata; biarkan bila tidak ketemu. */
    private void pilihKategoriMengandung(String kata) {
        for (int i = 0; i < kategori.getItemCount(); i++) {
            String s = kategori.getItemAt(i);
            if (s != null && s.toLowerCase().contains(kata.toLowerCase())) {
                kategori.setSelectedIndex(i);
                return;
            }
        }
    }

    /** Format ribuan otomatis pada kolom jumlah (transaksi biasa). */
    private void formatRibuan() {
        if (sedangFormat) return;
        sedangFormat = true;
        try {
            String raw = jumlah.getText().replaceAll("[^0-9]", "");
            if (!raw.isEmpty()) {
                long n = Long.parseLong(raw);
                jumlah.setText(FormatUtil.angka(n));
            }
        } catch (Exception ex) { }
        sedangFormat = false;
    }

    /** Hitung tunai + non-tunai menjadi total dan tetapkan metode bayar. */
    private void perbaruiTotal() {
        BigDecimal t = parseAman(tunai.getText());
        BigDecimal n = parseAman(nonTunai.getText());
        jumlah.setText(FormatUtil.rupiah(t.add(n)));
        metode.setSelectedItem(Komponen.metodeBayarSetoran(t, n));
    }

    private static BigDecimal parseAman(String teks) {
        if (teks == null) return BigDecimal.ZERO;
        String s = teks.replaceAll("[^0-9]", "");
        if (s.isEmpty()) return BigDecimal.ZERO;
        try { return new BigDecimal(s); } catch (Exception e) { return BigDecimal.ZERO; }
    }

    /** Menggeser tanggal -1 atau +1 hari. */
    private void geserTanggal(int delta) {
        try {
            tanggal.setTanggal(tanggal.getTanggal().plusDays(delta));
        } catch (Exception ex) { }
    }

    /** Memilih berkas bukti dari disk. */
    private void pilihBerkas() {
        javax.swing.JFileChooser fc = new javax.swing.JFileChooser();
        fc.setFileSelectionMode(javax.swing.JFileChooser.FILES_ONLY);
        if (fc.showOpenDialog(dialog) == javax.swing.JFileChooser.APPROVE_OPTION) {
            fileBukti = fc.getSelectedFile();
            lblFile.setText(fileBukti.getName());
        }
    }

    /** Buka daftar bukti milik transaksi terakhir yang tersimpan. */
    private void bukaBukti() {
        try {
            List<Lampiran> lampiran = new LampiranDAO().findByTransaksi(idTerakhir);
            if (lampiran.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Transaksi ini belum memiliki bukti.");
                return;
            }
            if (lampiran.size() == 1) {
                new LampiranDAO().bukaBerkas(lampiran.get(0));
                return;
            }
            // lebih dari satu — biarkan pemilik memilih
            String[] pilihan = lampiran.stream()
                .map(Lampiran::getNamaFile).toArray(String[]::new);
            String dipilih = Komponen.pilihDialog(dialog, "Lihat Bukti",
                "Pilih bukti yang ingin dibuka:", pilihan);
            if (dipilih != null) {
                for (Lampiran l : lampiran) {
                    if (l.getNamaFile().equals(dipilih)) {
                        new LampiranDAO().bukaBerkas(l);
                        break;
                    }
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(dialog,
                "Gagal membuka bukti: " + ex.getMessage(),
                "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int idTerakhir = -1;

    /** Menyimpan transaksi beserta bukti (jika ada). */
    private void simpan(JDialog dialog) {
        try {
            LocalDate tgl = tanggal.getTanggal();
            BigDecimal nilai;
            if (setoran) {
                nilai = parseAman(tunai.getText()).add(parseAman(nonTunai.getText()));
            } else {
                String angka = jumlah.getText().replaceAll("[^0-9]", "");
                nilai = angka.isEmpty()
                    ? BigDecimal.ZERO : new BigDecimal(angka);
            }
            if (nilai.signum() <= 0) {
                throw new IllegalArgumentException(
                    "Jumlah harus lebih dari nol.");
            }
            String kategoriDipilih = kategori.getSelectedItem() == null
                ? "" : kategori.getSelectedItem().toString().trim();
            for (int i = 0; i < kategori.getItemCount(); i++) {
                String ada = kategori.getItemAt(i);
                if (ada != null && ada.equalsIgnoreCase(kategoriDipilih)) { kategoriDipilih = ada; break; }
            }
            if (kategoriDipilih.isEmpty()) {
                throw new IllegalArgumentException(
                    "Kategori wajib diisi (RB-02).");
            }
            Integer idGerai = gerai.getSelectedItem() == null ? null
                : Integer.valueOf(
                    gerai.getSelectedItem().toString().split(" - ")[0]);

            Transaksi t = new Transaksi();
            t.setTanggal(tgl);
            t.setJenis(jenis.getSelectedItem().toString());
            t.setKategori(kategoriDipilih);
            t.setJumlah(nilai);
            t.setMetodeBayar(metode.getSelectedItem().toString());
            t.setPenerima(penerima.getText().trim());
            t.setKeterangan(keterangan.getText().trim());
            t.setStatus("Menunggu Verifikasi");
            t.setIdGerai(idGerai);
            t.setIdPengguna(pengguna.getIdPengguna());
            t.setNomorBukti(dao.generateNomorBukti(t.getJenis(), tgl));
            if (setoran) {
                t.setTunai(parseAman(tunai.getText()));
                t.setNonTunai(parseAman(nonTunai.getText()));
            }

            int id = dao.insert(t);
            if (id > 0) {
                simpanBukti(id);
                idTerakhir = id;
                btnBukaBukti.setEnabled(true);
                JOptionPane.showMessageDialog(dialog,
                    "Tersimpan. Nomor bukti: " + t.getNomorBukti());
                dialog.dispose();
                if (reload != null) reload.run();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(dialog,
                "Data tidak valid: " + ex.getMessage(),
                "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Menyimpan berkas bukti ke folder bukti/ dan tabel lampiran. */
    private void simpanBukti(int idTransaksi) {
        if (fileBukti == null) return;
        try {
            java.io.File folder = Berkas.folderBukti();
            String aman = System.currentTimeMillis()
                + "_" + fileBukti.getName();
            java.io.File target = new java.io.File(folder, aman);
            java.nio.file.Files.copy(
                fileBukti.toPath(), target.toPath());
            Lampiran l = new Lampiran();
            l.setIdTransaksi(idTransaksi);
            l.setNamaFile(fileBukti.getName());
            l.setLokasiFile(target.getAbsolutePath());
            new LampiranDAO().insert(l);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(dialog,
                "Transaksi tersimpan, tetapi bukti gagal dilampirkan: "
                + ex.getMessage(),
                "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Helper: label + input dalam satu baris. */
    private void baris(JPanel form, GridBagConstraints g, String label,
                       JComponent input) {
        JLabel l = new JLabel(label);
        l.setFont(new java.awt.Font("SansSerif",
            java.awt.Font.PLAIN, 12));
        l.setForeground(Theme.TEXT_MUTED);
        g.gridy++;
        g.insets = new Insets(4, 0, 2, 0);
        form.add(l, g);
        g.gridy++;
        g.insets = new Insets(0, 0, 4, 0);
        input.setFont(new java.awt.Font("SansSerif",
            java.awt.Font.PLAIN, 13));
        input.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        input.setBackground(Theme.CARD);
        form.add(input, g);
    }

    /** Helper: menambahkan panel dalam satu baris. */
    private void tambahBaris(JPanel form, GridBagConstraints g,
                             JPanel baris) {
        g.gridy++;
        g.insets = new Insets(0, 0, 4, 0);
        form.add(baris, g);
    }

    /** Helper: dua field berdampingan (label di atas masing-masing). */
    private void barisDuaKolom(JPanel form, GridBagConstraints g,
                               String labelKiri, JComponent kiri,
                               String labelKanan, JComponent kanan) {
        JPanel sel = new JPanel(new java.awt.GridBagLayout());
        sel.setOpaque(false);
        java.awt.GridBagConstraints gc = new java.awt.GridBagConstraints();
        gc.fill = java.awt.GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 1;
        gc.insets = new Insets(4, 0, 2, 4);
        sel.add(labelKecil(labelKiri), gc);
        gc.gridx = 1; gc.insets = new Insets(4, 4, 2, 0);
        sel.add(labelKecil(labelKanan), gc);

        gc.gridy = 1;
        gc.gridx = 0; gc.insets = new Insets(0, 0, 0, 4);
        gayaInput(kiri);
        sel.add(kiri, gc);
        gc.gridx = 1; gc.insets = new Insets(0, 4, 0, 0);
        gayaInput(kanan);
        sel.add(kanan, gc);

        tambahBaris(form, g, sel);
    }

    private JLabel labelKecil(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        l.setForeground(Theme.TEXT_MUTED);
        return l;
    }

    /** Gaya seragam untuk semua input dialog. */
    private void gayaInput(JComponent input) {
        input.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
        input.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        input.setBackground(Theme.CARD);
    }

    /** Helper: tombol kecil untuk kontrol tanggal. */
    private JButton tombolKecil(String t) {
        JButton b = new JButton(t);
        b.setFont(new java.awt.Font("SansSerif",
            java.awt.Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        return b;
    }
}