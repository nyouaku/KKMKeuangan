package kkmkeuangan.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import kkmkeuangan.dao.RiwayatAksiDAO;
import kkmkeuangan.model.Pengguna;
import kkmkeuangan.model.RiwayatAksi;
import kkmkeuangan.util.I18n;
import kkmkeuangan.util.Theme;

/**
 * Audit & Log Aktivitas (F7, KNF-04).
 *
 * Layout (mengikuti Dashboard):
 *  - NORTH : KPI strip 4 kartu (GridLayout 1x4).
 *  - CENTER: kartu putih berisi bar filter + tabel log.
 *  - EAST  : panel inspektur detail log terpilih (BorderLayout + BoxLayout).
 *
 * Event seleksi baris tabel (ListSelectionListener) mengisi panel inspektur.
 */
public class PanelAudit extends JPanel {

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final RiwayatAksiDAO dao = new RiwayatAksiDAO();
    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"Waktu", "Pengguna", "Entitas", "ID", "Aksi"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    private final JTable tabel = new JTable(model);
    private JTextField cari;
    private JComboBox<String> filterPengguna;
    private boolean sedangIsiFilter = false;
    private boolean muatDijadwalkan = false;
    private Komponen.BarMuat barMuat;

    // inspektur kanan
    private final JLabel detailAksi = new JLabel("-");
    private final JLabel detailWaktu = new JLabel("-");
    private final JLabel detailPengguna = new JLabel("-");
    private final JLabel detailEntitas = new JLabel("-");
    private final JLabel detailId = new JLabel("-");

    public PanelAudit(Pengguna pengguna) {
        setLayout(new BorderLayout(Theme.S3, 0));
        setOpaque(false);

        // ---------- KPI strip ----------
        JPanel kpi = new JPanel(new java.awt.GridLayout(1, 4, Theme.S3, 0));
        kpi.setOpaque(false);
        kpi.setBorder(BorderFactory.createEmptyBorder(0, 0, Theme.S3, 0));
        kpi.add(Komponen.kartuKpi(I18n.t("audit.total"), "0", Theme.PRIMARY, "log tercatat"));
        kpi.add(Komponen.kartuKpi(I18n.t("audit.ubah"), "0", Theme.ACCENT, "update/insert"));
        kpi.add(Komponen.kartuKpi(I18n.t("audit.tinjau"), "0", Theme.WARNING, "belum diperiksa"));
        kpi.add(Komponen.kartuKpi(I18n.t("audit.anomali"), "0", Theme.DANGER, "perlu atensi"));
        kpiStrip = kpi;

        // ---------- kartu tabel ----------
        JPanel kartu = Komponen.kartuModern(new BorderLayout(0, Theme.S2));

        JPanel kepala = new JPanel(new BorderLayout(Theme.S2, 0));
        kepala.setOpaque(false);
        kepala.add(Komponen.judulKartu(I18n.t("audit.judul")), BorderLayout.WEST);

        JPanel kanan = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, Theme.S2, 0));
        kanan.setOpaque(false);
        filterPengguna = new JComboBox<>(new String[]{"Semua pengguna"});
        filterPengguna.setFont(Theme.F_BODY);
        filterPengguna.setPreferredSize(new Dimension(150, Theme.CTRL_HS));
        cari = Komponen.input("Cari pengguna / entitas");
        cari.setPreferredSize(new Dimension(190, Theme.CTRL_HS));
        JButton muat = Komponen.tombolSekunder(I18n.t("trans.muat"));
        muat.setPreferredSize(new Dimension(110, Theme.CTRL_HS));
        JButton ekspor = Komponen.tombolUtama(I18n.t("audit.ekspor"));
        ekspor.setPreferredSize(new Dimension(120, Theme.CTRL_HS));
        kanan.add(filterPengguna); kanan.add(cari); kanan.add(muat); kanan.add(ekspor);
        kepala.add(kanan, BorderLayout.EAST);

        kartu.add(kepala, BorderLayout.NORTH);
        // bar tipis berjalan selama query berlangsung
        barMuat = new Komponen.BarMuat();
        JPanel isiTabel = new JPanel(new BorderLayout());
        isiTabel.setOpaque(false);
        isiTabel.add(barMuat, BorderLayout.NORTH);
        isiTabel.add(Komponen.scrollTabel(tabel, "Belum ada log audit",
            "Setiap perubahan data akan tercatat di sini."), BorderLayout.CENTER);
        kartu.add(isiTabel, BorderLayout.CENTER);
        kartu.add(Komponen.paginasi(tabel, 10), BorderLayout.SOUTH);
        // Waktu, Pengguna, Entitas, ID, Aksi — kolom "Aksi" paling lebar
        Komponen.lebarKolom(tabel, 145, 110, 95, 50, 260);
        Komponen.kolomPenuh(tabel);   // isi lebar kartu, tanpa kolom kosong di kanan

        JPanel tengah = new JPanel(new BorderLayout(0, Theme.S3));
        tengah.setOpaque(false);
        tengah.add(kpi, BorderLayout.NORTH);
        tengah.add(kartu, BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        // ---------- inspektur kanan ----------
        add(inspektur(), BorderLayout.EAST);

        muat.addActionListener(e -> muat());
        ekspor.addActionListener(e -> eksporCsv());
        Komponen.cariLive(cari, this::muat);
        filterPengguna.addActionListener(e -> {
            if (sedangIsiFilter || muatDijadwalkan) return;
            // tunda ke akhir EDT: muat() mengisi ulang filterPengguna secara async
            muatDijadwalkan = true;
            javax.swing.SwingUtilities.invokeLater(() -> { muatDijadwalkan = false; muat(); });
        });
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiInspektur();
        });
        muat();
    }

    private JPanel kpiStrip;

    /** Panel inspektur detail di sisi kanan. */
    private JPanel inspektur() {
        JPanel card = Komponen.kartuModern(new BorderLayout(0, Theme.S3));
        card.setPreferredSize(new Dimension(320, 0));

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        JLabel judul = Komponen.judulKartu(I18n.t("audit.inspektur"));
        judul.setAlignmentX(LEFT_ALIGNMENT);
        isi.add(judul);
        isi.add(Box.createVerticalStrut(Theme.S3));

        detailAksi.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));
        detailAksi.setForeground(Theme.TEXT);
        detailAksi.setAlignmentX(LEFT_ALIGNMENT);
        isi.add(detailAksi);
        isi.add(Box.createVerticalStrut(Theme.S3));

        isi.add(baris("Waktu", detailWaktu));
        isi.add(baris("Pengguna", detailPengguna));
        isi.add(baris("Entitas", detailEntitas));
        isi.add(baris("ID", detailId));
        isi.add(Box.createVerticalStrut(Theme.S3));

        JLabel labelBanding = Komponen.label("Catatan");
        labelBanding.setAlignmentX(LEFT_ALIGNMENT);
        isi.add(labelBanding);
        isi.add(Box.createVerticalStrut(Theme.S1));
        JLabel catatan = new JLabel("<html><body style='width:250px'>"
            + "Pilih satu baris log pada tabel untuk menampilkan rincian perubahan."
            + "</body></html>");
        catatan.setFont(Theme.F_SMALL);
        catatan.setForeground(Theme.TEXT_MUTED);
        catatan.setAlignmentX(LEFT_ALIGNMENT);
        isi.add(catatan);

        isi.add(Box.createVerticalGlue());

        JButton tandai = Komponen.tombolUtama(I18n.t("audit.tandai"));
        JButton salin = Komponen.tombolSekunder(I18n.t("audit.salin"));
        tandai.setAlignmentX(LEFT_ALIGNMENT);
        salin.setAlignmentX(LEFT_ALIGNMENT);
        tandai.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        salin.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        isi.add(tandai);
        isi.add(Box.createVerticalStrut(Theme.S2));
        isi.add(salin);

        card.add(isi, BorderLayout.CENTER);
        return card;
    }

    private JPanel baris(String label, JLabel nilai) {
        JPanel p = new JPanel(new BorderLayout(Theme.S2, 0));
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        JLabel l = Komponen.label(label);
        l.setPreferredSize(new Dimension(80, 20));
        nilai.setFont(Theme.F_SMALL);
        nilai.setForeground(Theme.TEXT);
        p.add(l, BorderLayout.WEST);
        p.add(nilai, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        return p;
    }

    private void isiInspektur() {
        int r = tabel.getSelectedRow();
        if (r < 0) return;
        int m = Komponen.barisModel(tabel, r);
        detailWaktu.setText(String.valueOf(model.getValueAt(m, 0)));
        detailPengguna.setText(String.valueOf(model.getValueAt(m, 1)));
        detailEntitas.setText(String.valueOf(model.getValueAt(m, 2)));
        detailId.setText(String.valueOf(model.getValueAt(m, 3)));
        detailAksi.setText(String.valueOf(model.getValueAt(m, 4)));
    }

    /** Muat log audit di latar belakang agar jendela tidak beku saat query lambat. */
    private void muat() {
        final String kunci = cari == null ? "" : cari.getText().trim().toLowerCase();
        final String peng = filterPengguna == null || filterPengguna.getSelectedItem() == null
            ? "Semua pengguna" : filterPengguna.getSelectedItem().toString();
        final boolean semuaPengguna = peng.startsWith("Semua");
        if (barMuat != null) barMuat.mulai();
        Komponen.muatAsync(
            () -> {
                List<RiwayatAksi> list = dao.findTerbaru(100);
                java.util.List<RiwayatAksi> hasil = new java.util.ArrayList<>();
                for (RiwayatAksi r : list) {
                    String gabung = (r.getNamaPengguna() == null ? "" : r.getNamaPengguna())
                        + " " + (r.getEntitas() == null ? "" : r.getEntitas())
                        + " " + (r.getAksi() == null ? "" : r.getAksi());
                    if (!semuaPengguna && !peng.equals(r.getNamaPengguna())) continue;
                    if (!kunci.isEmpty() && !gabung.toLowerCase().contains(kunci)) continue;
                    hasil.add(r);
                }
                return hasil;
            },
            (java.util.List<RiwayatAksi> tersaring) -> {
                model.setRowCount(0);
                for (RiwayatAksi r : tersaring) {
                    model.addRow(new Object[]{
                        r.getWaktu() == null ? "" : r.getWaktu().format(FMT),
                        r.getNamaPengguna(), r.getEntitas(),
                        r.getIdEntitas() == null ? "" : r.getIdEntitas(),
                        r.getAksi()});
                }
                perbaruiFilterPengguna();
                perbaruiKpi(tersaring);
                if (barMuat != null) barMuat.selesai();
            },
            (Exception ex) -> {
                if (barMuat != null) barMuat.selesai();
                ex.printStackTrace();
                Komponen.toastGagal(javax.swing.SwingUtilities.getWindowAncestor(this),
                    "Kesalahan: " + ex.getMessage());
            });
    }

    /** Isi ulang pilihan pengguna tanpa memicu muat ulang. */
    private void perbaruiFilterPengguna() {
        if (filterPengguna == null) return;
        String terpilih = filterPengguna.getSelectedItem() == null
            ? "Semua pengguna" : filterPengguna.getSelectedItem().toString();
        sedangIsiFilter = true;
        try {
            filterPengguna.removeAllItems();
            filterPengguna.addItem("Semua pengguna");
            java.util.TreeSet<String> nama = new java.util.TreeSet<>();
            for (int i = 0; i < model.getRowCount(); i++) {
                Object v = model.getValueAt(i, 1);
                if (v != null && !v.toString().isBlank()) nama.add(v.toString());
            }
            for (String n : nama) filterPengguna.addItem(n);
            filterPengguna.setSelectedItem(terpilih);
            if (!terpilih.equals(filterPengguna.getSelectedItem())) {
                filterPengguna.setSelectedIndex(0);
            }
        } finally {
            sedangIsiFilter = false;
        }
    }

    /** Ekspor log audit yang tampil ke berkas CSV. */
    private void eksporCsv() {
        javax.swing.JFileChooser fc = new javax.swing.JFileChooser();
        fc.setDialogTitle("Simpan log audit sebagai CSV");
        fc.setSelectedFile(new java.io.File("audit_log.csv"));
        if (fc.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) return;
        try (java.io.BufferedWriter w = java.nio.file.Files.newBufferedWriter(
                fc.getSelectedFile().toPath(), java.nio.charset.StandardCharsets.UTF_8)) {
            w.write("Waktu,Pengguna,Entitas,ID,Aksi");
            w.newLine();
            for (int i = 0; i < model.getRowCount(); i++) {
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < model.getColumnCount(); j++) {
                    if (j > 0) sb.append(',');
                    String v = String.valueOf(model.getValueAt(i, j));
                    sb.append(v.contains(",") || v.contains("\"")
                        ? "\"" + v.replace("\"", "\"\"") + "\"" : v);
                }
                w.write(sb.toString());
                w.newLine();
            }
            Komponen.toastSukses(
                javax.swing.SwingUtilities.getWindowAncestor(this),
                "Log audit diekspor: " + model.getRowCount() + " baris.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengekspor: " + ex.getMessage(),
                "Kesalahan", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void perbaruiKpi(List<RiwayatAksi> list) {
        if (kpiStrip == null) return;
        int ubah = 0;
        for (RiwayatAksi r : list) {
            String a = r.getAksi() == null ? "" : r.getAksi().toLowerCase();
            if (a.contains("ubah") || a.contains("update") || a.contains("simpan")
                    || a.contains("insert") || a.contains("hapus") || a.contains("delete")) ubah++;
        }
        kpiStrip.removeAll();
        kpiStrip.add(Komponen.kartuKpi(I18n.t("audit.total"),
                String.valueOf(list.size()), Theme.PRIMARY, "log tercatat"));
        kpiStrip.add(Komponen.kartuKpi(I18n.t("audit.ubah"),
                String.valueOf(ubah), Theme.ACCENT, "update/insert"));
        kpiStrip.add(Komponen.kartuKpi(I18n.t("audit.tinjau"),
                String.valueOf(list.size() - ubah), Theme.WARNING, "belum diperiksa"));
        kpiStrip.add(Komponen.kartuKpi(I18n.t("audit.anomali"), "0", Theme.DANGER, "perlu atensi"));
        kpiStrip.revalidate();
        kpiStrip.repaint();
    }
}
