package kkmkeuangan.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import kkmkeuangan.model.Pengguna;
import kkmkeuangan.model.Transaksi;
import kkmkeuangan.service.LaporanKeuangan;
import kkmkeuangan.service.NeracaKeuangan;
import kkmkeuangan.service.KonsolidasiKeuangan;
import kkmkeuangan.util.FormatUtil;
import kkmkeuangan.util.Theme;

/** Laporan penerimaan/pengeluaran + laba + ekspor CSV (F6, KF-08). */
public class PanelLaporan extends JPanel {

    private final Pengguna pengguna;
    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"Tanggal", "Bukti", "Gerai", "Jenis", "Kategori", "Jumlah"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    private final JTable tabel = new JTable(model);
    private final JTextField dari = new JTextField(YearMonth.now().atDay(1).toString(), 10);
    private final JTextField sampai = new JTextField(YearMonth.now().atEndOfMonth().toString(), 10);
    private LaporanKeuangan laporanTerakhir;

    public PanelLaporan(Pengguna pengguna) {
        this.pengguna = pengguna;
        setLayout(new BorderLayout(0, Theme.S3));
        setOpaque(false);

        // kartu putih berisi konten tab; pill tab di atasnya
        final JPanel isi = new JPanel(new BorderLayout());
        isi.setOpaque(false);
        final JPanel[] halaman = {tabLabaRugi(), tabNeraca(), tabKonsolidasi()};
        final String[] nama = {"Laba Rugi / Arus Kas", "Neraca", "Konsolidasi Gerai"};

        JPanel kartu = Komponen.kartuModern(new BorderLayout());
        kartu.add(isi, BorderLayout.CENTER);

        JPanel pill = Komponen.pillFilter(nama, 0, idx -> {
            isi.removeAll();
            isi.add(halaman[idx], BorderLayout.CENTER);
            isi.revalidate();
            isi.repaint();
        });
        isi.add(halaman[0], BorderLayout.CENTER);

        JPanel tengah = new JPanel(new BorderLayout(0, Theme.S3));
        tengah.setOpaque(false);
        tengah.add(pill, BorderLayout.NORTH);
        tengah.add(kartu, BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);
    }

    /** Tab laba rugi + arus kas + ekspor + cetak (implementasi lama). */
    private JPanel tabLabaRugi() {
        JPanel p = new JPanel(new BorderLayout(Theme.S2, Theme.S2));
        p.setOpaque(false);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.S2, 0));
        filter.setOpaque(false);
        filter.add(Komponen.label("Dari:"));
        filter.add(dari);
        filter.add(Komponen.label("s/d:"));
        filter.add(sampai);
        JButton tampil = Komponen.tombolUtama("Tampilkan");
        JButton jenisLaporan = Komponen.tombolSekunder("Jenis: Laba Rugi");
        JButton ekspor = Komponen.tombolSekunder("Ekspor CSV");
        JButton cetak = Komponen.tombolSekunder("Cetak");
        JButton pdf = Komponen.tombolSekunder("Ekspor PDF");
        filter.add(tampil);
        filter.add(jenisLaporan);
        filter.add(ekspor);
        filter.add(pdf);
        filter.add(cetak);
        p.add(filter, BorderLayout.NORTH);

        p.add(Komponen.scrollTabel(tabel), BorderLayout.CENTER);

        JLabel ringkasan = new JLabel(" ");
        ringkasan.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.setOpaque(false);
        bawah.add(ringkasan);
        p.add(bawah, BorderLayout.SOUTH);

        tampil.addActionListener(e -> tampilkan(ringkasan));
        jenisLaporan.addActionListener(e -> {
            modeArusKas = !modeArusKas;
            jenisLaporan.setText(modeArusKas ? "Jenis: Arus Kas" : "Jenis: Laba Rugi");
            tampilkan(ringkasan);
        });
        ekspor.addActionListener(e -> ekspor());
        pdf.addActionListener(e -> eksporPdfLaporan());
        cetak.addActionListener(e -> cetak());
        tampilkan(ringkasan);
        return p;
    }

    /** Tab neraca sederhana (Aset = Kewajiban + Ekuitas). */
    private JPanel tabNeraca() {
        JPanel p = new JPanel(new BorderLayout(Theme.S2, Theme.S2));
        p.setOpaque(false);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.S2, 0));
        filter.setOpaque(false);
        filter.add(Komponen.label("Per tanggal:"));
        JTextField fTanggal = new JTextField(FormatUtil.hariIniInput(), 10);
        JComboBox<String> fGerai = new JComboBox<>();
        fGerai.addItem("Semua Gerai");
        try {
            for (kkmkeuangan.model.Gerai g : new kkmkeuangan.dao.GeraiDAO().findAktif())
                fGerai.addItem(g.getNamaGerai());
        } catch (Exception ignored) { }
        JButton tampil = Komponen.tombolUtama("Tampilkan");
        JButton cetak = Komponen.tombolSekunder("Cetak");
        JButton pdf = Komponen.tombolSekunder("Ekspor PDF");
        filter.add(fTanggal);
        filter.add(fGerai);
        filter.add(tampil);
        filter.add(pdf);
        filter.add(cetak);
        p.add(filter, BorderLayout.NORTH);

        DefaultTableModel mNeraca = new DefaultTableModel(
            new Object[]{"Pos", "Nilai"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
        JTable tNeraca = new JTable(mNeraca);
        p.add(Komponen.scrollTabel(tNeraca), BorderLayout.CENTER);

        JLabel catatan = new JLabel(" ");
        catatan.setFont(Theme.F_SMALL);
        catatan.setForeground(Theme.TEXT_MUTED);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.setOpaque(false);
        bawah.add(catatan);
        p.add(bawah, BorderLayout.SOUTH);

        final NeracaKeuangan[] terakhir = new NeracaKeuangan[1];
        Runnable jalankan = () -> {
            try {
                LocalDate tgl = FormatUtil.parseTanggal(fTanggal.getText());
                Integer idGerai = null;
                if (fGerai.getSelectedIndex() > 0) {
                    for (kkmkeuangan.model.Gerai g : new kkmkeuangan.dao.GeraiDAO().findAktif())
                        if (g.getNamaGerai().equals(fGerai.getSelectedItem())) { idGerai = g.getIdGerai(); break; }
                }
                NeracaKeuangan n = new NeracaKeuangan(tgl, idGerai).hitung();
                terakhir[0] = n;
                mNeraca.setRowCount(0);
                for (Object[] baris : n.barisTabel(FormatUtil.formatterRupiah())) mNeraca.addRow(baris);
                boolean balance = n.getTotalAset().compareTo(
                    n.getTotalKewajiban().add(n.getTotalEkuitas())) == 0;
                catatan.setText(balance
                    ? "Seimbang: Aset = Kewajiban + Ekuitas ✓"
                    : "Peringatan: neraca tidak seimbang.");
            } catch (Exception ex) { pesanError(ex); }
        };
        tampil.addActionListener(e -> jalankan.run());
        cetak.addActionListener(e -> {
            if (terakhir[0] == null) { info("Tampilkan neraca terlebih dahulu."); return; }
            cetakTeks("Neraca " + fTanggal.getText().trim(), terakhir[0].formatTeks(FormatUtil.formatterRupiah()));
        });
        pdf.addActionListener(e -> {
            if (terakhir[0] == null) { info("Tampilkan neraca terlebih dahulu."); return; }
            eksporPdf("Neraca " + fTanggal.getText().trim(),
                terakhir[0].formatTeks(FormatUtil.formatterRupiah()),
                "neraca_" + fTanggal.getText().trim() + ".pdf");
        });
        jalankan.run();
        return p;
    }

    /** Tab konsolidasi: ringkasan per gerai + total gabungan. */
    private JPanel tabKonsolidasi() {
        JPanel p = new JPanel(new BorderLayout(Theme.S2, Theme.S2));
        p.setOpaque(false);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.S2, 0));
        filter.setOpaque(false);
        filter.add(Komponen.label("Dari:"));
        JTextField kDari = new JTextField(YearMonth.now().atDay(1).toString(), 10);
        JTextField kSampai = new JTextField(YearMonth.now().atEndOfMonth().toString(), 10);
        filter.add(kDari);
        filter.add(Komponen.label("s/d:"));
        filter.add(kSampai);
        JButton tampil = Komponen.tombolUtama("Tampilkan");
        JButton ekspor = Komponen.tombolSekunder("Ekspor CSV");
        JButton cetak = Komponen.tombolSekunder("Cetak");
        JButton pdf = Komponen.tombolSekunder("Ekspor PDF");
        filter.add(tampil);
        filter.add(ekspor);
        filter.add(pdf);
        filter.add(cetak);
        p.add(filter, BorderLayout.NORTH);

        DefaultTableModel mKon = new DefaultTableModel(
            new Object[]{"Gerai", "Penerimaan", "Pengeluaran", "Laba"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
        JTable tKon = new JTable(mKon);
        p.add(Komponen.scrollTabel(tKon), BorderLayout.CENTER);

        JLabel ringkasan = new JLabel(" ");
        ringkasan.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.setOpaque(false);
        bawah.add(ringkasan);
        p.add(bawah, BorderLayout.SOUTH);

        final KonsolidasiKeuangan[] terakhir = new KonsolidasiKeuangan[1];
        Runnable jalankan = () -> {
            try {
                LocalDate a = FormatUtil.parseTanggal(kDari.getText());
                LocalDate s = FormatUtil.parseTanggal(kSampai.getText());
                if (s.isBefore(a)) { info("Tanggal sampai sebelum tanggal dari."); return; }
                KonsolidasiKeuangan k = new KonsolidasiKeuangan(a, s).hitung();
                terakhir[0] = k;
                mKon.setRowCount(0);
                for (KonsolidasiKeuangan.Baris b : k.semuaBaris()) {
                    mKon.addRow(new Object[]{b.namaGerai, FormatUtil.rupiah(b.penerimaan),
                        FormatUtil.rupiah(b.pengeluaran), FormatUtil.rupiah(b.laba)});
                }
                KonsolidasiKeuangan.Baris tot = k.getKonsolidasi();
                ringkasan.setText(String.format(
                    "Konsolidasi: Penerimaan %s   Pengeluaran %s   Laba %s",
                    FormatUtil.rupiah(tot.penerimaan), FormatUtil.rupiah(tot.pengeluaran),
                    FormatUtil.rupiah(tot.laba)));
            } catch (Exception ex) { pesanError(ex); }
        };
        tampil.addActionListener(e -> jalankan.run());
        ekspor.addActionListener(e -> {
            if (terakhir[0] == null) { info("Tampilkan konsolidasi terlebih dahulu."); return; }
            javax.swing.JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new java.io.File("konsolidasi_"
                + kDari.getText().trim() + "_" + kSampai.getText().trim() + ".csv"));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            try (BufferedWriter w = Files.newBufferedWriter(
                    fc.getSelectedFile().toPath(), StandardCharsets.UTF_8)) {
                w.write("Gerai,Penerimaan,Pengeluaran,Laba"); w.newLine();
                for (KonsolidasiKeuangan.Baris b : terakhir[0].semuaBaris()) {
                    w.write(String.join(",", aman(b.namaGerai),
                        b.penerimaan.toPlainString(), b.pengeluaran.toPlainString(),
                        b.laba.toPlainString()));
                    w.newLine();
                }
                Komponen.toastSukses(
                    javax.swing.SwingUtilities.getWindowAncestor(this),
                    "Konsolidasi tersimpan: " + fc.getSelectedFile());
            } catch (IOException ex) { pesanError(ex); }
        });
        java.util.function.Supplier<String> teksKonsolidasi = () -> {
            StringBuilder sb = new StringBuilder();
            sb.append("KONSOLIDASI KEUANGAN\n");
            sb.append("Periode: ").append(kDari.getText().trim())
              .append(" s/d ").append(kSampai.getText().trim()).append("\n\n");
            for (KonsolidasiKeuangan.Baris b : terakhir[0].semuaBaris()) {
                sb.append(String.format("%-28s P:%s  K:%s  Laba:%s%n", b.namaGerai,
                    FormatUtil.rupiah(b.penerimaan), FormatUtil.rupiah(b.pengeluaran),
                    FormatUtil.rupiah(b.laba)));
            }
            return sb.toString();
        };
        cetak.addActionListener(e -> {
            if (terakhir[0] == null) { info("Tampilkan konsolidasi terlebih dahulu."); return; }
            cetakTeks("Konsolidasi " + kDari.getText().trim(), teksKonsolidasi.get());
        });
        pdf.addActionListener(e -> {
            if (terakhir[0] == null) { info("Tampilkan konsolidasi terlebih dahulu."); return; }
            eksporPdf("Konsolidasi " + kDari.getText().trim(), teksKonsolidasi.get(),
                "konsolidasi_" + kDari.getText().trim() + "_" + kSampai.getText().trim() + ".pdf");
        });
        jalankan.run();
        return p;
    }

    /** Cetak teks laporan ke printer (dipakai neraca & konsolidasi). */
    private void cetakTeks(String judul, String isi) {
        try {
            if (kkmkeuangan.util.Cetak.kePrinter("KKM " + judul, judul, isi)) {
                info("Laporan dikirim ke printer.");
            }
        } catch (Exception ex) { pesanError(ex); }
    }

    /** Simpan teks laporan sebagai berkas PDF. */
    private void eksporPdf(String judul, String isi, String namaSaran) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File(namaSaran));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            kkmkeuangan.util.Cetak.tulisPdf(fc.getSelectedFile(), judul, isi);
            Komponen.toastSukses(javax.swing.SwingUtilities.getWindowAncestor(this),
                "PDF tersimpan: " + fc.getSelectedFile());
        } catch (Exception ex) { pesanError(ex); }
    }

    private boolean modeArusKas = false;

    private void tampilkan(JLabel ringkasan) {
        try {
            LocalDate a = FormatUtil.parseTanggal(dari.getText());
            LocalDate s = FormatUtil.parseTanggal(sampai.getText());
            if (s.isBefore(a)) { info("Tanggal sampai sebelum tanggal dari."); return; }
            laporanTerakhir = new LaporanKeuangan(a, s).hitung();
            model.setRowCount(0);
            for (Transaksi t : laporanTerakhir.getDaftar()) {
                model.addRow(new Object[]{FormatUtil.tanggalPanjang(t.getTanggal()), t.getNomorBukti(), t.getNamaGerai(),
                    t.getJenis(), t.getKategori(), FormatUtil.rupiah(t.getJumlah())});
            }
            ringkasan.setText(String.format(
                "Penerimaan: %s   Pengeluaran (termasuk gaji): %s   Laba: %s",
                FormatUtil.rupiah(laporanTerakhir.getPenerimaan()),
                FormatUtil.rupiah(laporanTerakhir.getPengeluaran()),
                FormatUtil.rupiah(laporanTerakhir.getLabaKotor())));
        } catch (java.time.format.DateTimeParseException ex) {
            info("Tanggal harus berformat 2026-11-12 atau 12-11-2026.");
        } catch (Exception ex) {
            pesanError(ex);
        }
    }

    private void ekspor() {
        if (laporanTerakhir == null || laporanTerakhir.getDaftar() == null) {
            info("Tampilkan laporan terlebih dahulu.");
            return;
        }
        javax.swing.JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("laporan_keuangan_"
            + dari.getText().trim() + "_" + sampai.getText().trim() + ".csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path target = fc.getSelectedFile().toPath();
        List<Transaksi> daftar = laporanTerakhir.getDaftar();
        try (BufferedWriter w = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
            w.write("Tanggal,No Bukti,Gerai,Jenis,Kategori,Jumlah");
            w.newLine();
            for (Transaksi t : daftar) {
                w.write(String.join(",",
                    t.getTanggal() == null ? "" : FormatUtil.tanggalPanjang(t.getTanggal()),
                    aman(t.getNomorBukti()),
                    aman(t.getNamaGerai()),
                    aman(t.getJenis()),
                    aman(t.getKategori()),
                    t.getJumlah() == null ? "0" : t.getJumlah().toPlainString()));
                w.newLine();
            }
            w.write(String.format("TOTAL PENERIMAAN,,,%s", laporanTerakhir.getPenerimaan().toPlainString()));
            w.newLine();
            w.write(String.format("TOTAL PENGELUARAN,,,%s", laporanTerakhir.getPengeluaran().toPlainString()));
            w.newLine();
            w.write(String.format("LABA,,,%s", laporanTerakhir.getLabaKotor().toPlainString()));
            w.newLine();
            JOptionPane.showMessageDialog(this, "Laporan tersimpan di: " + target);
        } catch (IOException ex) {
            pesanError(ex);
        }
    }

    /** Escape nilai CSV sederhana (koma dan tanda kutip). */
    private String aman(String v) {
        if (v == null) return "";
        if (v.contains(",") || v.contains("\"") || v.contains("\n")) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }

    /** Cetak laporan lewat dialog printer sistem (KF-08). */
    private void cetak() {
        if (laporanTerakhir == null || laporanTerakhir.getDaftar() == null) {
            info("Tampilkan laporan terlebih dahulu.");
            return;
        }
        String isi = modeArusKas
            ? laporanTerakhir.formatArusKas(FormatUtil.formatterRupiah())
            : laporanTerakhir.formatTeks(FormatUtil.formatterRupiah());
        String judul = (modeArusKas ? "Arus Kas " : "Laba Rugi ")
            + dari.getText().trim() + " s/d " + sampai.getText().trim();
        cetakTeks(judul, isi);
    }

    /** Ekspor laporan laba rugi / arus kas ke PDF. */
    private void eksporPdfLaporan() {
        if (laporanTerakhir == null || laporanTerakhir.getDaftar() == null) {
            info("Tampilkan laporan terlebih dahulu.");
            return;
        }
        String isi = modeArusKas
            ? laporanTerakhir.formatArusKas(FormatUtil.formatterRupiah())
            : laporanTerakhir.formatTeks(FormatUtil.formatterRupiah());
        String judul = (modeArusKas ? "Arus Kas " : "Laba Rugi ")
            + dari.getText().trim() + " s/d " + sampai.getText().trim();
        eksporPdf(judul, isi, "laporan_" + (modeArusKas ? "arus_kas_" : "laba_rugi_")
            + dari.getText().trim() + "_" + sampai.getText().trim() + ".pdf");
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
