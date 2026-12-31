package kkmkeuangan.ui;

import java.awt.BorderLayout;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.util.List;
import java.time.YearMonth;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import kkmkeuangan.dao.TransaksiDAO;
import kkmkeuangan.model.Pengguna;
import kkmkeuangan.model.Transaksi;
import kkmkeuangan.util.Database;
import kkmkeuangan.util.FormatUtil;
import kkmkeuangan.util.I18n;
import kkmkeuangan.util.Theme;

/**
 * Jendela utama — sidebar navigasi (WEST) + konten tengah (CENTER) + panel kanan (EAST).
 * Layout asimetris sesuai referensi dashboard:
 *   WEST: sidebar gelap, 220 px.
 *   CENTER: header, greeting, 4 KPI cards, chart card, bottom table card.
 *   EAST: profil + donut + agenda, 320 px.
 */
public class Dashboard extends JFrame {

    // ---- Palet warna mengikuti tema (token di Theme.java) ----
    // Nilai diambil dari Theme agar mode gelap otomatis mengikuti.
    private static Color LATAR()    { return Theme.BG; }         // background konten
    private static Color GELAP()    { return Theme.SIDEBAR; }    // sidebar gelap
    private static Color TEAL()     { return Theme.PRIMARY; }    // aksen dekoratif #0F766E
    private static Color BIRU()     { return Theme.ACCENT; }     // biru tombol #0E7490
    private static Color TEKS()     { return Theme.TEXT; }       // teks utama #111827
    private static Color TEKS_MATA(){ return Theme.TEXT_MUTED; } // teks sekunder #6B7280
    private static Color PUTIH()    { return Theme.CARD; }       // kartu #FFFFFF
    private static Color GARIS()    { return Theme.BORDER; }     // border halus #E2E8F0
    private static Color ORANGE()   { return Theme.WARNING; }    // aksen pengeluaran
    private static Color SUKSES_TXT(){ return Theme.SUCCESS; }   // teks persen naik
    private static Color BAHAYA_TXT(){ return Theme.DANGER; }    // teks persen turun

    private final Pengguna pengguna;
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private final JPanel konten = new JPanel(new BorderLayout());

    public Dashboard(Pengguna p) {
        this.pengguna = p;
        Theme.muat();
        Theme.terapkanUIManager();
        setTitle("Sistem Keuangan — Kala Kopi Menggoda");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 760);                   // ukuran desktop lega
        setMinimumSize(new Dimension(1024, 640));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        // pulihkan preferensi sidebar ciut
        sidebarCiut = java.util.prefs.Preferences
            .userNodeForPackage(Dashboard.class).getBoolean("sidebarCiut", false);
        bangunKerangka();
    }

    /**
     * Bangun ulang seluruh jendela: sidebar WEST + konten CENTER.
     * Dipanggil saat start, ganti menu, ganti tema, dan ganti bahasa agar
     * semua bagian (termasuk sidebar) membaca token tema terbaru.
     */
    private void bangunKerangka() {
        getContentPane().removeAll();
        getContentPane().setBackground(Theme.BG);
        konten.removeAll();
        add(sidebar(), BorderLayout.WEST);       // sidebar ikut tema
        add(konten, BorderLayout.CENTER);
        tampilkanHalaman();                      // memasang EAST sesuai halaman aktif
        revalidate();
        repaint();
    }

    // ---------- Sidebar ----------
    /** Sidebar diciutkan (hanya ikon) — disimpan antar sesi. */
    private boolean sidebarCiut;

    private JPanel sidebar() {
        final int lebarBuka = 220, lebarCiut = 64;
        final JPanel s = new JPanel();
        s.setBackground(GELAP());
        s.setPreferredSize(new Dimension(sidebarCiut ? lebarCiut : lebarBuka, 760));
        s.setLayout(new BorderLayout());
        s.setBorder(BorderFactory.createEmptyBorder(Theme.S4, 0, Theme.S4, 0));

        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        atas.setBorder(BorderFactory.createEmptyBorder(0,
            sidebarCiut ? Theme.S3 : Theme.S5,
            Theme.S3,
            sidebarCiut ? Theme.S3 : Theme.S5));
        JLabel logo = new JLabel(new Ikon(Ikon.Jenis.KOPI, 34, Color.WHITE));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel nama = new JLabel("Kala Kopi");
        nama.setFont(new Font("SansSerif", Font.BOLD, 20));
        nama.setForeground(Color.WHITE);
        nama.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel tag = new JLabel("Sistem Keuangan");
        tag.setFont(Theme.F_SMALL);
        tag.setForeground(Theme.SIDEBAR_TXT);
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);
        atas.add(logo);
        atas.add(Box.createVerticalStrut(Theme.S1));
        if (!sidebarCiut) { atas.add(nama); atas.add(tag); }

        // tombol ciutkan / lebarkan
        JButton btnCiut = new JButton(sidebarCiut ? "»" : "«");
        btnCiut.setFont(Theme.F_BTN);
        btnCiut.setForeground(Theme.SIDEBAR_TXT);
        btnCiut.setContentAreaFilled(false);
        btnCiut.setBorderPainted(false);
        btnCiut.setFocusPainted(false);
        btnCiut.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCiut.setToolTipText(sidebarCiut ? "Lebarkan menu" : "Ciutkan menu");
        btnCiut.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnCiut.addActionListener(e -> {
            sidebarCiut = !sidebarCiut;
            java.util.prefs.Preferences.userNodeForPackage(Dashboard.class)
                .putBoolean("sidebarCiut", sidebarCiut);
            bangunKerangka();
        });
        atas.add(Box.createVerticalStrut(Theme.S2));
        atas.add(btnCiut);
        atas.add(Box.createVerticalStrut(Theme.S3));
        s.add(atas, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(BorderFactory.createEmptyBorder(0, Theme.S3, 0, Theme.S3));
        tambahMenu(menu, "Dashboard", Ikon.Jenis.DASHBOARD);
        tambahMenu(menu, "Transaksi", Ikon.Jenis.TRANSAKSI);
        if (bolehVerifikasi()) tambahMenu(menu, "Verifikasi", Ikon.Jenis.VERIFIKASI);
        if (bolehKelola()) tambahMenu(menu, "Penggajian", Ikon.Jenis.PENGGAJIAN);
        tambahMenu(menu, "Laporan", Ikon.Jenis.LAPORAN);   // semua peran: KG lihat laporan gerainya (RB-13)
        if (bolehKelola()) tambahMenu(menu, "Anggaran", Ikon.Jenis.ANGGARAN);
        if (bolehKelola()) tambahMenu(menu, "Rekonsiliasi", Ikon.Jenis.REKONSILIASI);
        if (bolehKelola()) tambahMenu(menu, "Master Data", Ikon.Jenis.MASTERDATA);
        if (bolehKelola()) tambahMenu(menu, "Audit", Ikon.Jenis.AUDIT);
        if ("Pemilik".equals(pengguna.getPeran())) tambahMenu(menu, "Pengaturan", Ikon.Jenis.MASTERDATA);
        tambahMenu(menu, "Keluar", Ikon.Jenis.KELUAR);
        s.add(menu, BorderLayout.CENTER);
        // saat ciut: menu hanya ikon, tooltip berisi nama (lihat tambahMenu)

        // dasar sidebar: profil pengguna (tombol tema & bahasa dipindah ke top bar)
        JPanel dasar = new JPanel();
        dasar.setOpaque(false);
        dasar.setLayout(new BoxLayout(dasar, BoxLayout.Y_AXIS));
        dasar.setBorder(BorderFactory.createEmptyBorder(Theme.S3, Theme.S3, 0, Theme.S3));

        JPanel profil = new JPanel(new BorderLayout(Theme.S3, 0));
        profil.setOpaque(false);
        profil.setBorder(BorderFactory.createEmptyBorder(Theme.S3, Theme.S2, 0, Theme.S2));
        JLabel avatar = new JLabel(initial(pengguna.getNama()), SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(TEAL());
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setFont(new Font("SansSerif", Font.BOLD, 16));
        avatar.setForeground(PUTIH());
        avatar.setPreferredSize(new Dimension(40, 40));
        avatar.setOpaque(false);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel nm = new JLabel(pengguna.getNama());
        nm.setFont(new Font("SansSerif", Font.BOLD, 13));
        nm.setForeground(PUTIH());
        JLabel pr = new JLabel(pengguna.getPeran());
        pr.setFont(Theme.F_SMALL);
        pr.setForeground(Theme.SIDEBAR_TXT);
        nm.setAlignmentX(Component.LEFT_ALIGNMENT);
        pr.setAlignmentX(Component.LEFT_ALIGNMENT);
        teks.add(nm); teks.add(pr);
        profil.add(avatar, BorderLayout.WEST);
        if (!sidebarCiut) profil.add(teks, BorderLayout.CENTER);
        profil.setToolTipText(pengguna.getNama() + " — " + pengguna.getPeran());
        dasar.add(profil);

        s.add(dasar, BorderLayout.SOUTH);
        return s;
    }

    /** Inisial avatar: huruf pertama saja (tanpa nickname). */
    private String initial(String nama) {
        if (nama == null || nama.isBlank()) return "?";
        return nama.trim().substring(0, 1).toUpperCase();
    }

    private void tambahMenu(JPanel menu, String teks, Ikon.Jenis jenis) {
        JButton b = Komponen.sidebarItem(teks, jenis, teks.equals(menuAktif), sidebarCiut);
        b.addActionListener(e -> pilihMenu(teks));
        b.putClientProperty("nama", teks);
        menu.add(b);
        menu.add(Box.createVerticalStrut(Theme.S1));
    }

    private String menuAktif = "Dashboard";

    /** Jumlah panel di area konten — dipakai uji otomatis. */
    int jumlahKonten() { return konten.getComponentCount(); }

    /** Buka menu dari luar (uji otomatis). */
    void bukaMenu(String nama) { pilihMenu(nama); }

    private void tandaiMenuAktif() {
        JPanel s = (JPanel) getContentPane().getComponent(0);
        for (Component comp : s.getComponents()) {
            if (comp instanceof JPanel) {
                for (java.awt.Component cc : ((JPanel) comp).getComponents()) {
                    if (cc instanceof JButton
                            && ((JButton) cc).getClientProperty("nama") != null) {
                        JButton b = (JButton) cc;
                        String nm = (String) b.getClientProperty("nama");
                        boolean aktif = nm.equals(menuAktif);
                        // warna ikon + teks mengikuti status aktif
                        Color warna = aktif ? Theme.TEXT_LIGHT : Theme.SIDEBAR_TXT;
                        Ikon ikon = (Ikon) b.getIcon();
                        if (ikon != null) ikon.setWarna(warna);
                        b.setFont(aktif ? Theme.F_BTN : Theme.F_BODY);
                        b.setForeground(warna);
                    }
                }
            }
        }
    }

    private void pilihMenu(String nama) {
        if ("Keluar".equals(nama)) { prosesKeluar(); return; }
        if (nama.equals(menuAktif) && konten.getComponentCount() > 0) return;
        menuAktif = nama;
        tandaiMenuAktif();
        tampilkanHalaman();
    }

    /** Bangun ulang seluruh jendela (tema/bahasa berubah): sidebar + konten. */
    private void muatUlangHalaman() {
        bangunKerangka();
    }

    /**
     * Ganti isi area konten dengan halaman milik {@code menuAktif} dan pasang
     * panel EAST yang sesuai:
     *  - Dashboard    : profil + donut + agenda.
     *  - Transaksi    : form input transaksi.
     *  - Verifikasi   : inspektur keputusan.
     *  - halaman lain : tanpa panel EAST.
     */
    private void tampilkanHalaman() {
        konten.removeAll();
        JComponent halaman;
        JComponent kanan = null;
        try {
            switch (menuAktif) {
                // Transaksi dibuka tanpa panel form; form muncul lewat
                // "+ Catat Transaksi" / "Koreksi" (dan bisa ditutup lewat X).
                case "Transaksi": halaman = panelTransaksi(); break;
                case "Verifikasi": halaman = panelVerifikasi(); kanan = inspekturVerifikasi(); break;
                case "Penggajian": halaman = halamanBerpanel(I18n.t("gaji.judul"),
                        I18n.t("gaji.sub"), new PanelPenggajian(pengguna)); break;
                case "Laporan": halaman = halamanBerpanel(I18n.t("lapor.judul"),
                        I18n.t("lapor.sub"), new PanelLaporan(pengguna)); break;
                case "Anggaran": halaman = halamanBerpanel(I18n.t("anggaran.judul"),
                        I18n.t("anggaran.sub"), new PanelAnggaran(pengguna)); break;
                case "Rekonsiliasi": halaman = halamanBerpanel(I18n.t("rekon.judul"),
                        I18n.t("rekon.sub"), new PanelRekonsiliasi(pengguna)); break;
                case "Master Data": halaman = panelMaster(); break;
                case "Audit": halaman = halamanBerpanel(I18n.t("audit.judul"),
                        I18n.t("audit.sub"), new PanelAudit(pengguna)); break;
                case "Pengaturan":
                    boolean berubah = PengaturanDatabase.tampilkan(this);
                    menuAktif = "Dashboard";
                    halaman = panelDashboard();
                    kanan = panelKanan();
                    if (berubah) {
                        Komponen.toastSukses(this,
                            "Koneksi database diperbarui: " + Database.urlAktif());
                    }
                    break;
                default: halaman = panelDashboard(); kanan = panelKanan();
            }
        } catch (Exception ex) {
            // Jangan biarkan halaman kosong diam-diam; tampilkan sebabnya agar mudah dilacak.
            ex.printStackTrace();
            halaman = halamanKesalahan(ex);
        }
        konten.add(Komponen.fadeIn(halaman, 200));
        pasangPanelKanan(kanan);
        konten.revalidate();
        konten.repaint();
    }

    /** Pasang/ganti panel EAST (null = tidak ada panel kanan), dengan animasi. */
    void pasangPanelKanan(JComponent baru) {
        if (panelEast != null) {
            getContentPane().remove(panelEast);
            panelEast = null;
        }
        if (baru != null) {
            // panel form tambah/ubah muncul dengan animasi gulir + pudar
            panelEast = Komponen.animasiMasukSamping(baru, 180);
            add(panelEast, BorderLayout.EAST);
        }
        getContentPane().revalidate();
        getContentPane().repaint();
    }

    /** Panel EAST halaman aktif (null bila halaman tidak punya panel kanan). */
    private JComponent panelEast;

    /** Panel fallback bila sebuah halaman gagal dibangun. */
    private JPanel halamanKesalahan(Exception ex) {
        JPanel p = halamanBerpanel(menuAktif, "Halaman gagal dimuat", new JPanel());
        JPanel kartu = kartuPutih(new BorderLayout(0, Theme.S2));
        JLabel msg = new JLabel("<html><body style='width:640px'>"
            + "<b>Gagal memuat halaman " + menuAktif + ".</b><br>"
            + ex.getClass().getSimpleName() + ": " + ex.getMessage() + "</body></html>");
        msg.setFont(Theme.F_BODY);
        msg.setForeground(BAHAYA_TXT());
        kartu.add(msg, BorderLayout.CENTER);
        p.add(kartu, BorderLayout.CENTER);
        return p;
    }


    // ---------- Keluar ----------
    private void prosesKeluar() {
        boolean keluar = Komponen.konfirmasi(this, "Keluar dari aplikasi?",
            "Sesi Anda akan berakhir. Pastikan semua pekerjaan sudah tersimpan.",
            "Keluar", "Batal", true);
        if (!keluar) {
            // sorotan menu kembali ke halaman yang sedang terbuka
            tandaiMenuAktif();
            return;
        }
        dispose();
        Main.kembaliKeLogin();
    }

    // ---------- Dashboard ----------
    private JPanel panelDashboard() {
        JPanel p = new JPanel(new BorderLayout(0, Theme.S3));
        p.setBackground(LATAR());
        p.setBorder(BorderFactory.createEmptyBorder(Theme.S4, Theme.S4, Theme.S4, Theme.S4));

        p.add(headerTopBar(I18n.t("dashboard.judul"), I18n.t("dashboard.sub")), BorderLayout.NORTH);

        JPanel kartuChart = chartCard();
        kartuChart.setPreferredSize(new Dimension(0, 250));

        JPanel kartuTabel = bottomTableCard();
        kartuTabel.setPreferredSize(new Dimension(0, 280));

        JPanel tengah = new JPanel(new BorderLayout(0, Theme.S3));
        tengah.setOpaque(false);
        tengah.add(kpiRow(), BorderLayout.NORTH);
        tengah.add(kartuChart, BorderLayout.CENTER);

        JPanel badan = new JPanel();
        badan.setOpaque(false);
        badan.setLayout(new BoxLayout(badan, BoxLayout.Y_AXIS));
        badan.add(greetingRow());
        badan.add(tengah);
        badan.add(Box.createVerticalStrut(Theme.S3));
        badan.add(kartuTabel);
        p.add(badan, BorderLayout.CENTER);
        return p;
    }

    /**
     * Membangun panel grafik tren 6 bulan terakhir (penerimaan vs pengeluaran).
     * Data diambil dari total transaksi terverifikasi per bulan.
     */
    private JPanel grafikTren() {
        YearMonth kini = YearMonth.now();
        String[] label = new String[6];
        double[] masuk = new double[6];
        double[] keluar = new double[6];
        try {
            for (int i = 0; i < 6; i++) {
                YearMonth ym = kini.minusMonths(5 - i);
                label[i] = bulanPendek(ym.getMonthValue());
                masuk[i] = transaksiDAO.totalTerverifikasi(
                    "Penerimaan", ym.atDay(1), ym.atEndOfMonth()).doubleValue();
                keluar[i] = transaksiDAO.totalTerverifikasi(
                    "Pengeluaran", ym.atDay(1), ym.atEndOfMonth()).doubleValue();
            }
        } catch (Exception e) { /* tampilkan grafik kosong bila gagal */ }
        return new PanelGrafik(label, masuk, keluar);
    }

    /** Grafik batang ganda: teal = penerimaan, oranye = pengeluaran. */
    private final class PanelGrafik extends JPanel {
        private final String[] label;
        private final double[] masuk;
        private final double[] keluar;

        PanelGrafik(String[] label, double[] masuk, double[] keluar) {
            this.label = label;
            this.masuk = masuk;
            this.keluar = keluar;
            setOpaque(false);
            setPreferredSize(new Dimension(0, 220));
            setToolTipText("");
        }

        /** Nilai batang di bawah kursor (untuk tooltip). */
        @Override public String getToolTipText(java.awt.event.MouseEvent e) {
            if (label == null || label.length == 0) return null;
            int kiri = 64, kanan = 12;
            int gw = getWidth() - kiri - kanan;
            if (e.getX() < kiri || gw <= 0) return null;
            int slot = gw / label.length;
            int i = Math.min(label.length - 1, (e.getX() - kiri) / Math.max(1, slot));
            return label[i] + " — " + I18n.t("dashboard.penerimaan") + " "
                 + FormatUtil.rupiah(java.math.BigDecimal.valueOf(masuk[i]))
                 + " · " + I18n.t("dashboard.pengeluaran") + " "
                 + FormatUtil.rupiah(java.math.BigDecimal.valueOf(keluar[i]));
        }

        @Override protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                               RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                               RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            int kiri = 64, kanan = 12, atas = 12, bawah = 26;
            int gw = Math.max(1, w - kiri - kanan);
            int gh = Math.max(1, h - atas - bawah);

            double maks = 1;
            for (int i = 0; i < label.length; i++) {
                maks = Math.max(maks, Math.max(masuk[i], keluar[i]));
            }

            // kisi + label sumbu Y
            g.setFont(Theme.F_SMALL);
            java.awt.FontMetrics fm = g.getFontMetrics();
            int tingkat = 4;
            for (int i = 0; i <= tingkat; i++) {
                int y = atas + (int) Math.round((double) gh * i / tingkat);
                g.setColor(GARIS());
                g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, 0, 1, new float[]{3, 3}, 0));
                g.drawLine(kiri, y, kiri + gw, y);
                String lbl = ringkasAngka(maks * (tingkat - i) / tingkat);
                g.setColor(TEKS_MATA());
                g.drawString(lbl, kiri - 8 - fm.stringWidth(lbl), y + fm.getAscent() / 2 - 2);
            }

            int slot = gw / Math.max(1, label.length);
            int lebar = Math.max(6, Math.min(18, slot / 3));
            for (int i = 0; i < label.length; i++) {
                int cx = kiri + i * slot + slot / 2;
                int hMasuk = (int) Math.round(gh * (masuk[i] / maks));
                int hKeluar = (int) Math.round(gh * (keluar[i] / maks));

                g.setColor(TEAL());
                g.fillRoundRect(cx - lebar - 2, atas + gh - hMasuk, lebar, hMasuk, 4, 4);
                g.setColor(ORANGE());
                g.fillRoundRect(cx + 2, atas + gh - hKeluar, lebar, hKeluar, 4, 4);

                g.setColor(TEKS_MATA());
                int tw = fm.stringWidth(label[i]);
                g.drawString(label[i], cx - tw / 2, h - 8);
            }

            // garis dasar
            g.setColor(GARIS());
            g.setStroke(new BasicStroke(1f));
            g.drawLine(kiri, atas + gh, kiri + gw, atas + gh);
            g.dispose();
        }
    }

    /** Nama bulan singkat dalam bahasa Indonesia. */
    private String bulanPendek(int bulan) {
        String[] nama = {"", "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
                         "Jul", "Agu", "Sep", "Okt", "Nov", "Des"};
        return nama[bulan];
    }

    /** Ringkas angka besar menjadi format pendek (mis. 4,5 jt). */
    private String ringkasAngka(double v) {
        if (v >= 1_000_000) return String.format("%.0f jt", v / 1_000_000);
        if (v >= 1_000) return String.format("%.0f rb", v / 1_000);
        return String.format("%.0f", v);
    }

    private JPanel kartuTransaksiTerbaru() {
        JPanel p = panelKartu("Transaksi Terbaru");
        DefaultTableModel m = new DefaultTableModel(
            new Object[]{"Tanggal", "No. Bukti", "Gerai", "Jenis", "Jumlah", "Status"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
        try {
            int i = 0;
            for (Transaksi t : transaksiDAO.findAll(null, null)) {
                if (batasGerai() && !batasGeraiOk(t)) continue;
                m.addRow(new Object[]{FormatUtil.tanggalPanjang(t.getTanggal()), t.getNomorBukti(), t.getNamaGerai(),
                    t.getJenis(), FormatUtil.rupiah(t.getJumlah()), t.getStatus()});
                if (++i >= 8) break;
            }
        } catch (Exception e) { /* diam */ }
        JTable tbl = new JTable(m);
        tampilanTabel(tbl);
        p.add(Komponen.scrollTabel(tbl, "Belum ada transaksi terbaru",
            "Transaksi terbaru akan tampil di sini."), BorderLayout.CENTER);
        return p;
    }

    // ---------- Transaksi ----------
    /**
     * Halaman Transaksi.
     *
     * Layout:
     *  - NORTH : top bar (judul + cari + ikon) lalu KPI strip 1x4.
     *  - CENTER: kartu putih berisi tab aliran + toolbar aksi + tabel + paginasi.
     *  - EAST  : form input transaksi (lihat formTransaksi()).
     *
     * Warna mengikuti token Theme: latar #F4F6F8, kartu #FFFFFF, aksen #0F766E,
     * tombol biru #0E7490, teks utama #111827.
     */
    private JPanel panelTransaksi() {
        JPanel p = new JPanel(new BorderLayout(0, Theme.S3));
        p.setBackground(LATAR());
        p.setBorder(BorderFactory.createEmptyBorder(Theme.S4, Theme.S4, Theme.S4, Theme.S4));

        // ---------- header + KPI strip ----------
        JPanel atas = new JPanel(new BorderLayout(0, Theme.S3));
        atas.setOpaque(false);
        atas.add(headerTopBar(I18n.t("trans.judul"), I18n.t("trans.sub")),
                 BorderLayout.NORTH);
        kpiTransaksiPanel = kpiTransaksi();
        atas.add(kpiTransaksiPanel, BorderLayout.CENTER);
        p.add(atas, BorderLayout.NORTH);

        // ---------- tabel ----------
        final DefaultTableModel m = modelTransaksi();
        final JTable tbl = new JTable(m);
        tampilanTabel(tbl);
        // Tanggal, No. Bukti, Gerai, Jenis, Kategori, Jumlah, Tunai, Non-Tunai, Status
        Komponen.lebarKolom(tbl, 110, 140, 130, 100, 150, 140, 120, 120, 150);
        Komponen.kolomPenuh(tbl);          // kolom mengisi lebar kartu (tanpa kolom kosong)
        Komponen.rendererBadge(tbl, 8);
        Komponen.rataKanan(tbl, 5);
        Komponen.rataKanan(tbl, 6);
        Komponen.rataKanan(tbl, 7);

        JButton tambah = Komponen.tombolUtama(I18n.t("trans.tambah"));
        JButton koreksi = Komponen.tombolSekunder(I18n.t("trans.koreksi"));
        JButton lihatBukti = Komponen.tombolSekunder(I18n.t("trans.bukti"));
        JButton muat = Komponen.tombolSekunder(I18n.t("trans.muat"));
        JButton setoran = Komponen.tombolSekunder(I18n.t("trans.setoran"));
        JButton impor = Komponen.tombolSekunder(I18n.t("trans.impor"));
        tambah.setPreferredSize(new Dimension(170, Theme.CTRL_HS));
        koreksi.setPreferredSize(new Dimension(100, Theme.CTRL_HS));
        lihatBukti.setPreferredSize(new Dimension(115, Theme.CTRL_HS));
        muat.setPreferredSize(new Dimension(115, Theme.CTRL_HS));
        setoran.setPreferredSize(new Dimension(140, Theme.CTRL_HS));
        impor.setPreferredSize(new Dimension(120, Theme.CTRL_HS));

        // toolbar: aksi kiri + filter + cari; WrapLayout supaya turun ke baris
        // baru saat jendela sempit dan tidak menumpuk komponen lain
        JPanel toolbar = new JPanel(new Komponen.WrapLayout(java.awt.FlowLayout.LEFT, Theme.S2, Theme.S1));
        toolbar.setOpaque(false);
        toolbar.add(tambah);
        if ("Kepala Gerai".equals(pengguna.getPeran())) toolbar.add(setoran);
        if (!"Kepala Gerai".equals(pengguna.getPeran())) toolbar.add(impor);
        toolbar.add(koreksi);
        toolbar.add(lihatBukti);
        JComboBox<String> filterAliran = new JComboBox<>(new String[]{
            I18n.t("trans.semua"), I18n.t("trans.tabMasuk"), I18n.t("trans.tabKeluar"),
            I18n.t("trans.tabMenunggu")});
        filterAliran.setFont(Theme.F_BODY);
        filterAliran.setSelectedIndex(transTab);
        filterAliran.setPreferredSize(new Dimension(165, Theme.CTRL_HS));
        filterPeriode = new JComboBox<>();
        filterPeriode.setFont(Theme.F_BODY);
        filterPeriode.setPreferredSize(new Dimension(120, Theme.CTRL_HS));
        filterPeriode.setToolTipText("Filter periode (YYYY-MM)");
        isiPeriodeTransaksi();
        filterPeriode.addActionListener(e -> muatUlangTransaksiFilter());
        JTextField cari = Komponen.input(I18n.t("trans.cari"));
        cari.setPreferredSize(new Dimension(210, Theme.CTRL_HS));
        this.cariTransaksiAktif = cari;
        toolbar.add(filterAliran);
        toolbar.add(filterPeriode);
        toolbar.add(cari);
        toolbar.add(muat);
        // lebar berubah → WrapLayout hitung ulang tinggi baris
        toolbar.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) {
                toolbar.revalidate();
            }
        });

        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(toolbar, BorderLayout.CENTER);

        JPanel kartu = Komponen.kartuModern(new BorderLayout(0, Theme.S3));
        kartu.add(kepala, BorderLayout.NORTH);
        kartu.add(Komponen.scrollTabel(tbl, I18n.t("trans.kosongJudul"),
            I18n.t("trans.kosongKet"), I18n.t("trans.tambah"), () -> {
                pasangPanelKanan(formTransaksi());
                kosongkanFormTransaksi();
            }), BorderLayout.CENTER);
        kartu.add(Komponen.paginasi(tbl, 10), BorderLayout.SOUTH);
        p.add(kartu, BorderLayout.CENTER);

        final Runnable reload = () -> muatTabel(m, transTab,
            cariTransaksiAktif == null ? "" : cariTransaksiAktif.getText().trim());
        filterAliran.addActionListener(e -> {
            transTab = filterAliran.getSelectedIndex();
            reload.run();
        });

        // "+ Catat Transaksi" & "Koreksi" membuka panel form di kanan (bukan dialog).
        tambah.addActionListener(e -> {
            pasangPanelKanan(formTransaksi());
            kosongkanFormTransaksi();
            if (fJenis != null) fJenis.requestFocusInWindow();
        });
        koreksi.addActionListener(e -> {
            int r = tbl.getSelectedRow();
            if (r < 0) { info("Pilih transaksi terlebih dahulu."); return; }
            pasangPanelKanan(formTransaksi());
            isiFormTransaksi(tbl);
        });
        setoran.addActionListener(e -> {
            pasangPanelKanan(formTransaksi());
            kosongkanFormTransaksi();
            if (fJenis != null) fJenis.setSelectedItem("Penerimaan");
        });
        impor.addActionListener(e -> imporSetoranCsv(reload));
        lihatBukti.addActionListener(e -> bukaBuktiTransaksi(tbl));
        muat.addActionListener(e -> reload.run());
        Komponen.cariLive(cari, reload);   // debounce 300 ms: tidak query tiap ketikan
        tbl.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiFormTransaksi(tbl);
        });
        pasangPintasanHalaman(p, muat);

        // simpan referensi agar simpanFormTransaksi() bisa memuat ulang otomatis
        reloadTransaksiAktif = reload;
        // saat transaksi baru disimpan, daftar periode bisa berubah
        Runnable reloadLama = reload;
        reloadTransaksiAktif = () -> { isiPeriodeTransaksi(); reloadLama.run(); };
        tabelTransaksiAktif = tbl;
        reload.run();
        return p;
    }

    private DefaultTableModel modelTransaksiAktif() {
        return tabelTransaksiAktif == null ? null : (DefaultTableModel) tabelTransaksiAktif.getModel();
    }

    /** Muat ulang tabel transaksi sesuai filter aliran, periode, dan cari. */
    private void muatUlangTransaksiFilter() {
        DefaultTableModel m = modelTransaksiAktif();
        if (m == null) return;
        muatTabel(m, transTab, cariTransaksiAktif == null ? "" : cariTransaksiAktif.getText().trim());
        tampilkanKpiTransaksi();
    }

    /** Isi combo periode dari data transaksi yang ada. */
    private void isiPeriodeTransaksi() {
        try {
            String lama = filterPeriode.getSelectedItem() == null ? null
                : filterPeriode.getSelectedItem().toString();
            filterPeriode.removeAllItems();
            filterPeriode.addItem(I18n.t("trans.semua"));
            for (String p : transaksiDAO.periodeTersedia()) filterPeriode.addItem(p);
            if (lama != null) filterPeriode.setSelectedItem(lama);
        } catch (Exception ex) { /* abaikan */ }
    }

    /** F5 = muat ulang, Ctrl+S = simpan form (bila panel form terbuka). */
    private void pasangPintasanHalaman(JComponent akar, JButton muat) {
        akar.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
            .put(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F5, 0), "muat");
        akar.getActionMap().put("muat", new javax.swing.AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { muat.doClick(); }
        });
        akar.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
            .put(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_S,
                java.awt.Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()), "simpan");
        akar.getActionMap().put("simpan", new javax.swing.AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                if (formTerbuka) simpanFormTransaksi();
            }
        });
    }

    private DefaultTableModel modelTransaksi() {
        return new DefaultTableModel(
            new Object[]{"Tanggal", "No. Bukti", "Gerai", "Jenis", "Kategori",
                         "Jumlah", "Tunai", "Non-Tunai", "Status"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
    }

    /** Cari transaksi berdasarkan nomor bukti. */
    private Transaksi cariByBukti(String noBukti) throws Exception {
        for (Transaksi t : transaksiDAO.findAll(null, null)) {
            if (noBukti.equals(t.getNomorBukti())) return t;
        }
        return null;
    }

    /** Buka lampiran bukti milik transaksi terpilih di panel Transaksi. */
    private void bukaBuktiTransaksi(JTable tbl) {
        int r = tbl.getSelectedRow();
        if (r < 0) { info("Pilih transaksi terlebih dahulu."); return; }
        String noBukti = tbl.getValueAt(r, 1).toString();
        try {
            Transaksi t = cariByBukti(noBukti);
            if (t == null) { info("Transaksi tidak ditemukan."); return; }
            new kkmkeuangan.dao.LampiranDAO().bukaBukti(t.getIdTransaksi(), this, noBukti);
        } catch (Exception ex) {
            pesanError(this, ex);
        }
    }

    /**
     * Impor setoran harian dari CSV ekspor POS.
     * Semua baris masuk berstatus Menunggu Verifikasi sehingga tetap
     * melewati pemeriksaan Staf Keuangan (RB-04).
     */
    private void imporSetoranCsv(Runnable reload) {
        javax.swing.JFileChooser fc = new javax.swing.JFileChooser();
        fc.setDialogTitle("Pilih berkas CSV setoran dari POS");
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Berkas CSV (*.csv, *.txt)", "csv", "txt"));
        fc.setSelectedFile(new java.io.File(
            kkmkeuangan.service.ImporSetoran.namaSaranCsv()));
        if (fc.showOpenDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) return;
        java.io.File berkas = fc.getSelectedFile();
        if (berkas == null || !berkas.isFile()) {
            info("Berkas tidak ditemukan.");
            return;
        }

        java.util.Map<Integer, String> daftarGerai = new java.util.LinkedHashMap<>();
        java.util.Set<String> kategoriSet = new java.util.HashSet<>();
        try {
            for (kkmkeuangan.model.Gerai g : new kkmkeuangan.dao.GeraiDAO().findAktif()) {
                daftarGerai.put(g.getIdGerai(), g.getNamaGerai());
            }
            kategoriSet.addAll(transaksiDAO.kategoriTersedia());
        } catch (Exception ex) { pesanError(this, ex); return; }

        kkmkeuangan.service.ImporSetoran impor = new kkmkeuangan.service.ImporSetoran();
        kkmkeuangan.service.ImporSetoran.Ringkasan r =
            impor.proses(berkas, daftarGerai, "Penjualan Harian", kategoriSet);

        if (r.berhasil == 0) {
            StringBuilder pesan = new StringBuilder(r.ringkas());
            for (kkmkeuangan.service.ImporSetoran.Hasil h : r.kesalahan) {
                pesan.append("\nBaris ").append(h.barisCsv).append(": ").append(h.pesan);
            }
            javax.swing.JOptionPane.showMessageDialog(this, pesan.toString(),
                "Impor tidak menghasilkan data", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        StringBuilder konfirmasiPesan = new StringBuilder(r.ringkas());
        if (!r.kesalahan.isEmpty()) {
            konfirmasiPesan.append("\n\nBaris bermasalah (tidak diimpor):");
            int tampil = 0;
            for (kkmkeuangan.service.ImporSetoran.Hasil h : r.kesalahan) {
                if (tampil++ >= 10) { konfirmasiPesan.append("\n… dan ").append(r.gagal - 10).append(" baris lain"); break; }
                konfirmasiPesan.append("\nBaris ").append(h.barisCsv).append(": ").append(h.pesan);
            }
        }
        konfirmasiPesan.append("\n\nSimpan ").append(r.berhasil).append(" setoran sebagai ")
            .append("Menunggu Verifikasi?");
        boolean konfirmasi = Komponen.konfirmasi(this, "Konfirmasi Impor",
            konfirmasiPesan.toString(), "Simpan", "Batal", false);
        if (!konfirmasi) return;

        int tersimpan = 0;
        for (kkmkeuangan.service.ImporSetoran.Hasil h : r.valid) {
            try {
                Transaksi t = h.data;
                t.setIdPengguna(pengguna.getIdPengguna());
                t.setNomorBukti(transaksiDAO.generateNomorBukti(t.getJenis(), t.getTanggal()));
                if (transaksiDAO.insert(t) > 0) tersimpan++;
            } catch (Exception ex) { /* lanjut baris berikutnya */ }
        }
        info(tersimpan + " setoran tersimpan sebagai Menunggu Verifikasi."
            + (r.gagal > 0 ? " " + r.gagal + " baris dilewati." : ""));
        reload.run();
        if (tersimpan > 0 && Komponen.konfirmasi(this, "Impor selesai",
                r.ringkas() + "\n\n" + tersimpan + " setoran masuk sebagai "
                + "Menunggu Verifikasi.\nTampilkan tab Menunggu Persetujuan?",
                "Tampilkan", "Nanti", false)) {
            transTab = 3;
            reload.run();
        }
    }

    /**
     * Muat tabel Transaksi sesuai tab aktif.
     *
     * @param m     model tabel
     * @param tab   0=semua, 1=masuk, 2=keluar, 3=menunggu persetujuan
     * @param cari  kata kunci pencarian (boleh null)
     */
    private void muatTabel(DefaultTableModel m, int tab, String cari) {
        m.setRowCount(0);
        try {
            String jenis = tab == 1 ? "Penerimaan" : (tab == 2 ? "Pengeluaran" : null);
            String status = tab == 3 ? "Menunggu Verifikasi" : null;
            String kunci = cari == null ? "" : cari.toLowerCase();
            String periode = filterPeriode == null ? null : (String) filterPeriode.getSelectedItem();
            if (I18n.t("trans.semua").equals(periode) || periode == null || periode.isEmpty()) periode = null;
            for (Transaksi t : transaksiDAO.findAll(jenis, status)) {
                if (periode != null) {
                    String tp = FormatUtil.tanggalISO(t.getTanggal());
                    if (tp == null || !tp.startsWith(periode)) continue;
                }
                if (batasGerai() && !batasGeraiOk(t)) continue;
                if (!kunci.isEmpty()) {
                    String bukti = t.getNomorBukti() == null ? "" : t.getNomorBukti().toLowerCase();
                    String gerai = t.getNamaGerai() == null ? "" : t.getNamaGerai().toLowerCase();
                    String kategori = t.getKategori() == null ? "" : t.getKategori().toLowerCase();
                    if (!bukti.contains(kunci) && !gerai.contains(kunci)
                            && !kategori.contains(kunci)) continue;
                }
                m.addRow(new Object[]{FormatUtil.tanggalPanjang(t.getTanggal()),
                    t.getNomorBukti(), t.getNamaGerai(), t.getJenis(), t.getKategori(),
                    FormatUtil.rupiah(t.getJumlah()),
                    t.getTunai() == null ? "-" : FormatUtil.rupiah(t.getTunai()),
                    t.getNonTunai() == null ? "-" : FormatUtil.rupiah(t.getNonTunai()),
                    t.getStatus()});
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    /** Reload & tabel halaman Transaksi yang sedang aktif. */
    private Runnable reloadTransaksiAktif;
    private JTable tabelTransaksiAktif;

    /** KPI strip halaman Transaksi (GridLayout 1x4), ikut periode filter. */
    private JPanel kpiTransaksi() {
        String periode = filterPeriode == null ? null : (String) filterPeriode.getSelectedItem();
        boolean semua = periode == null || periode.isEmpty() || I18n.t("trans.semua").equals(periode);
        String namaBulan = "";
        LocalDate dari = null, sampai = null;
        if (!semua) {
            YearMonth ym = YearMonth.parse(periode);
            dari = ym.atDay(1);
            sampai = ym.atEndOfMonth();
            namaBulan = FormatUtil.namaBulan(ym.getMonthValue()) + " " + ym.getYear();
        }
        BigDecimal masuk = BigDecimal.ZERO, keluar = BigDecimal.ZERO;
        int jumlah = 0;
        try {
            for (Transaksi t : transaksiDAO.findAll(null, null)) {
                if (batasGerai() && !batasGeraiOk(t)) continue;
                if (dari != null && (t.getTanggal() == null
                        || t.getTanggal().isBefore(dari) || t.getTanggal().isAfter(sampai))) continue;
                jumlah++;
                if ("Terverifikasi".equals(t.getStatus()) && t.getJumlah() != null) {
                    if ("Penerimaan".equals(t.getJenis())) masuk = masuk.add(t.getJumlah());
                    else if ("Pengeluaran".equals(t.getJenis())) keluar = keluar.add(t.getJumlah());
                }
            }
        } catch (Exception e) { /* diam */ }

        String subPeriode = semua ? I18n.t("trans.kpiSemuaPeriode")
            : I18n.t("trans.kpiBulan") + " " + namaBulan;
        String subStatus = semua ? I18n.t("trans.kpiTotalSub") : subPeriode;
        JPanel row = new JPanel(new GridLayout(1, 4, Theme.S3, 0));
        row.setOpaque(false);
        row.add(Komponen.kartuKpi(I18n.t("trans.kpiTotal"), String.valueOf(jumlah),
                TEAL(), subStatus));
        row.add(Komponen.kartuKpi(I18n.t("trans.kpiMasuk"), FormatUtil.rupiah(masuk),
                TEAL(), subPeriode));
        row.add(Komponen.kartuKpi(I18n.t("trans.kpiKeluar"), FormatUtil.rupiah(keluar),
                BIRU(), subPeriode));
        row.add(Komponen.kartuKpi(I18n.t("trans.kpiSaldo"),
                FormatUtil.rupiah(masuk.subtract(keluar)), GELAP(),
                subPeriode));
        return row;
    }

    // ---------- Panel EAST Transaksi: form input ----------
    private Komponen.PemilihTanggal fTgl;
    private JTextField fRef, fKet, fNominal;
    private JComboBox<String> fJenis, fAkun, fKategori;
    private JComboBox<String> filterPeriode;
    private JTextField cariTransaksiAktif;
    private JLabel fNotif;
    private int fIdTransaksi = -1;   // -1 = transaksi baru, >0 = mengubah transaksi
    private boolean formTerbuka;
    private java.io.File fBukti;
    private JLabel fLabelBukti;

    /** Pilih berkas bukti dari disk untuk dilampirkan ke transaksi. */
    private void pilihBerkasBukti() {
        javax.swing.JFileChooser fc = new javax.swing.JFileChooser();
        fc.setFileSelectionMode(javax.swing.JFileChooser.FILES_ONLY);
        fc.setDialogTitle(I18n.t("trans.fBukti"));
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Gambar / PDF (*.jpg, *.jpeg, *.png, *.pdf)", "jpg", "jpeg", "png", "pdf"));
        if (fc.showOpenDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) return;
        fBukti = fc.getSelectedFile();
        if (fLabelBukti != null && fBukti != null) fLabelBukti.setText(fBukti.getName());
    }

    /** Salin berkas bukti ke folder bukti/ dan catat di tabel lampiran. */
    private void simpanBukti(int idTransaksi) {
        if (fBukti == null) return;
        try {
            java.io.File folder = kkmkeuangan.util.Berkas.folderBukti();
            String aman = System.currentTimeMillis() + "_" + fBukti.getName();
            java.io.File target = new java.io.File(folder, aman);
            java.nio.file.Files.copy(fBukti.toPath(), target.toPath());
            kkmkeuangan.model.Lampiran l = new kkmkeuangan.model.Lampiran();
            l.setIdTransaksi(idTransaksi);
            l.setNamaFile(fBukti.getName());
            l.setLokasiFile(target.getAbsolutePath());
            new kkmkeuangan.dao.LampiranDAO().insert(l);
            fBukti = null;
        } catch (Exception ex) {
            if (fNotif != null) {
                fNotif.setForeground(BAHAYA_TXT());
                fNotif.setText("Bukti gagal dilampirkan: " + ex.getMessage());
            }
        }
    }

    /** Form input transaksi di panel kanan (gaya halaman Penggajian). */
    private JComponent formTransaksi() {
        JPanel luar = new JPanel(new BorderLayout());
        luar.setBackground(LATAR());
        luar.setPreferredSize(new Dimension(350, 0));
        luar.setBorder(BorderFactory.createEmptyBorder(
            Theme.S4, 0, Theme.S4, Theme.S4));

        JPanel kartu = Komponen.kartuModern(new BorderLayout(0, Theme.S3));
        luar.add(kartu, BorderLayout.CENTER);

        // header form + tombol tutup
        JPanel head = new JPanel(new BorderLayout(Theme.S2, 0));
        head.setOpaque(false);
        JLabel judul = Komponen.judulKartu(I18n.t("trans.formJudul"));
        JButton tutup = new JButton("X");
        tutup.setFont(Theme.F_BTN);
        tutup.setForeground(TEKS_MATA());
        tutup.setContentAreaFilled(false);
        tutup.setBorderPainted(false);
        tutup.setFocusPainted(false);
        tutup.setToolTipText(I18n.t("trans.tutupPanel"));
        tutup.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        tutup.addActionListener(e -> { formTerbuka = false; pasangPanelKanan(null); });
        head.add(judul, BorderLayout.WEST);
        head.add(tutup, BorderLayout.EAST);
        kartu.add(head, BorderLayout.NORTH);

        // isi form
        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        fJenis = new JComboBox<>(new String[]{"Penerimaan", "Pengeluaran"});
        fJenis.setFont(Theme.F_BODY);
        fJenis.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        isi.add(barisForm(I18n.t("trans.fJenis"), fJenis));

        fAkun = new JComboBox<>();
        fAkun.setFont(Theme.F_BODY);
        fAkun.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        isi.add(barisForm(I18n.t("trans.fGerai"), fAkun));

        fTgl = new Komponen.PemilihTanggal(java.time.LocalDate.now());
        fTgl.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        isi.add(barisForm(I18n.t("trans.fTanggal"), fTgl));

        // baris 2 kolom: kategori + nominal
        JPanel dua = new JPanel(new GridLayout(1, 2, Theme.S2, 0));
        dua.setOpaque(false);
        fKategori = new JComboBox<>();
        fKategori.setFont(Theme.F_BODY);
        fKategori.setEditable(true);
        fNominal = new JTextField();
        fNominal.setFont(Theme.F_BODY);
        Komponen.formatRupiah(fNominal);
        Komponen.pasangTooltipRupiah(fNominal);
        dua.add(kolomForm(I18n.t("trans.fKategori"), fKategori));
        dua.add(kolomForm(I18n.t("trans.fNominal"), fNominal));
        dua.setAlignmentX(Component.LEFT_ALIGNMENT);
        dua.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        isi.add(dua);
        isi.add(Box.createVerticalStrut(Theme.S2));

        fRef = new JTextField();
        fRef.setFont(Theme.F_BODY);
        fRef.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        isi.add(barisForm(I18n.t("trans.fRef"), fRef));

        fKet = new JTextField();
        fKet.setFont(Theme.F_BODY);
        fKet.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        isi.add(barisForm(I18n.t("trans.fKet"), fKet));

        // lampiran bukti (opsional): pilih berkas dari disk
        fBukti = null;
        JPanel barisBukti = new JPanel(new BorderLayout(Theme.S2, 0));
        barisBukti.setOpaque(false);
        barisBukti.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisBukti.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        fLabelBukti = Komponen.kecil(I18n.t("trans.buktiBelum"));
        JButton pilihBukti = Komponen.tombolSekunder(I18n.t("trans.pilihBukti"));
        pilihBukti.setPreferredSize(new Dimension(120, Theme.CTRL_HS));
        pilihBukti.addActionListener(e -> pilihBerkasBukti());
        barisBukti.add(fLabelBukti, BorderLayout.CENTER);
        barisBukti.add(pilihBukti, BorderLayout.EAST);
        isi.add(barisForm(I18n.t("trans.fBukti"), barisBukti));

        fNotif = Komponen.kecil(" ");
        fNotif.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(Box.createVerticalStrut(Theme.S2));
        isi.add(fNotif);

        isi.add(Box.createVerticalGlue());

        JButton simpan = Komponen.tombolUtama(I18n.t("trans.fSimpan"));
        JButton batal = Komponen.tombolSekunder(I18n.t("trans.fBatal"));
        simpan.setAlignmentX(Component.LEFT_ALIGNMENT);
        batal.setAlignmentX(Component.LEFT_ALIGNMENT);
        simpan.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_H));
        batal.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        isi.add(simpan);
        isi.add(Box.createVerticalStrut(Theme.S2));
        isi.add(batal);
        kartu.add(isi, BorderLayout.CENTER);

        // muat pilihan gerai & kategori
        try {
            for (kkmkeuangan.model.Gerai g : new kkmkeuangan.dao.GeraiDAO().findAktif()) {
                fAkun.addItem(g.getIdGerai() + " - " + g.getNamaGerai());
            }
            for (String k : transaksiDAO.kategoriTersedia()) fKategori.addItem(k);
        } catch (Exception ex) { /* abaikan */ }

        simpan.addActionListener(e -> simpanFormTransaksi());
        batal.addActionListener(e -> kosongkanFormTransaksi());
        Komponen.pasangEnterEscape(luar, () -> simpan.doClick(), batal::doClick);
        formTerbuka = true;
        return luar;
    }

    /** Satu baris field form: label di atas, input di bawah. */
    private JPanel barisForm(String label, JComponent input) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel l = Komponen.kecil(label);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l);
        p.add(Box.createVerticalStrut(Theme.S1));
        p.add(input);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        return p;
    }

    /** Kolom form sempit (untuk GridLayout 1x2). */
    private JPanel kolomForm(String label, JComponent input) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = Komponen.kecil(label);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l);
        p.add(Box.createVerticalStrut(Theme.S1));
        p.add(input);
        return p;
    }

    /** Isi form dari baris tabel yang dipilih (mode ubah). */
    private void isiFormTransaksi(JTable tbl) {
        int r = tbl.getSelectedRow();
        if (r < 0) return;
        // form hanya diisi bila panel form sedang terbuka
        if (fJenis == null || fNominal == null || !formTerbuka) return;
        try {
            String bukti = tbl.getValueAt(r, 1).toString();
            Transaksi t = cariByBukti(bukti);
            if (t == null) return;
            fIdTransaksi = t.getIdTransaksi();
            fJenis.setSelectedItem(t.getJenis());
            fTgl.setTanggal(t.getTanggal());
            fRef.setText(t.getNomorBukti() == null ? "" : t.getNomorBukti());
            fKategori.setSelectedItem(t.getKategori() == null ? "" : t.getKategori());
            fKet.setText(t.getKeterangan() == null ? "" : t.getKeterangan());
            fNominal.setText(Komponen.teksRupiah(t.getJumlah()));
            fNotif.setText(" ");
        } catch (Exception ex) { /* abaikan */ }
    }

    /** Simpan isian form: transaksi baru, atau perbarui yang sedang diubah. */
    private void simpanFormTransaksi() {
        Komponen.jalankanSibuk(this, this::simpanFormTransaksiInti);
    }

    private void simpanFormTransaksiInti() {
        try {
            String nominal = fNominal.getText().replaceAll("[^0-9]", "");
            if (nominal.isBlank()) {
                fNotif.setForeground(BAHAYA_TXT());
                fNotif.setText(I18n.t("trans.fNominalWajib"));
                return;
            }
            BigDecimal jumlah = new BigDecimal(nominal);
            if (jumlah.signum() <= 0) {
                fNotif.setForeground(BAHAYA_TXT());
                fNotif.setText("Nominal harus lebih dari nol.");
                return;
            }
            String g = fAkun.getSelectedItem() == null ? null
                     : fAkun.getSelectedItem().toString().split(" - ")[0];
            String kategori = fKategori.getSelectedItem() == null
                ? "" : fKategori.getSelectedItem().toString().trim();
            for (int i = 0; i < fKategori.getItemCount(); i++) {
                String ada = fKategori.getItemAt(i);
                if (ada != null && ada.equalsIgnoreCase(kategori)) { kategori = ada; break; }
            }
            if (kategori.isEmpty()) {
                fNotif.setForeground(BAHAYA_TXT());
                fNotif.setText("Kategori wajib diisi (RB-02).");
                return;
            }

            java.time.LocalDate tgl = fTgl.getTanggal();
            if (fIdTransaksi > 0) {
                // ---- ubah transaksi yang sudah ada ----
                Transaksi lama = transaksiDAO.findById(fIdTransaksi);
                if (lama == null) {
                    fNotif.setForeground(BAHAYA_TXT());
                    fNotif.setText("Transaksi tidak ditemukan.");
                    return;
                }
                if (!Komponen.konfirmasi(this, "Simpan koreksi?",
                        "Perubahan transaksi " + lama.getNomorBukti() + " akan dicatat "
                        + "pada riwayat. Lanjutkan?", "Simpan", "Batal", false)) {
                    return;
                }
                lama.setJenis(String.valueOf(fJenis.getSelectedItem()));
                lama.setTanggal(tgl);
                if (g != null) lama.setIdGerai(Integer.parseInt(g));
                lama.setKategori(kategori);
                lama.setKeterangan(fKet.getText().trim());
                lama.setJumlah(jumlah);
                lama.setTunai(jumlah);
                transaksiDAO.update(lama);
                fNotif.setForeground(SUKSES_TXT());
                fNotif.setText(I18n.t("trans.fDiperbarui"));
            } else {
                // ---- transaksi baru ----
                Transaksi t = new Transaksi();
                t.setJenis(String.valueOf(fJenis.getSelectedItem()));
                t.setTanggal(tgl);
                if (g != null) t.setIdGerai(Integer.parseInt(g));
                t.setKategori(kategori);
                t.setKeterangan(fKet.getText().trim());
                t.setJumlah(jumlah);
                t.setTunai(jumlah);
                t.setIdPengguna(pengguna.getIdPengguna());
                t.setStatus("Menunggu Verifikasi");
                t.setNomorBukti(transaksiDAO.generateNomorBukti(t.getJenis(), t.getTanggal()));
                int idBaru = transaksiDAO.insert(t);
                if (idBaru > 0) simpanBukti(idBaru);   // lampiran bukti (opsional)
                fNotif.setForeground(SUKSES_TXT());
                fNotif.setText(I18n.t("trans.fTersimpan") + " " + t.getNomorBukti());
            }
            kosongkanFormTransaksi();
            // langsung segarkan tabel + KPI tanpa klik Muat Ulang
            if (reloadTransaksiAktif != null) reloadTransaksiAktif.run();
            if ("Transaksi".equals(menuAktif)) tampilkanKpiTransaksi();
        } catch (Exception ex) {
            fNotif.setForeground(BAHAYA_TXT());
            fNotif.setText("Gagal: " + ex.getMessage());
        }
    }

    /** Segarkan strip KPI halaman Transaksi setelah data berubah. */
    private void tampilkanKpiTransaksi() {
        if (kpiTransaksiPanel == null || kpiTransaksiPanel.getParent() == null) return;
        java.awt.Container induk = kpiTransaksiPanel.getParent();
        int idx = -1;
        for (int i = 0; i < induk.getComponentCount(); i++) {
            if (induk.getComponent(i) == kpiTransaksiPanel) { idx = i; break; }
        }
        induk.remove(kpiTransaksiPanel);
        kpiTransaksiPanel = kpiTransaksi();
        if (idx >= 0) induk.add(kpiTransaksiPanel, idx);
        induk.revalidate();
        induk.repaint();
    }

    private JPanel kpiTransaksiPanel;

    /** Kosongkan form (setelah simpan atau tombol Batal). */
    private void kosongkanFormTransaksi() {
        if (fRef == null) return;
        fIdTransaksi = -1;
        fRef.setText("");
        fKet.setText("");
        fNominal.setText("");
        fBukti = null;
        if (fLabelBukti != null) fLabelBukti.setText(I18n.t("trans.buktiBelum"));
        fTgl.setTanggal(java.time.LocalDate.now());
        if (fJenis != null) fJenis.setSelectedIndex(0);
        fNotif.setText(" ");
    }

    private int transTab = 0;

    // ---------- Verifikasi ----------
    /** State tabel & data mentah Verifikasi untuk inspektur kanan. */
    private JTable tabelVerif;
    private java.util.Map<Integer, Transaksi> petaVerif = new java.util.HashMap<>();
    private Runnable reloadVerif;
    private JLabel vfDok, vfTgl, vfPengaju, vfJenis, vfNominal, vfKet, vfStatus;
    private javax.swing.JTextArea vfCatatan;

    /**
     * Halaman Verifikasi & Persetujuan.
     *
     * Layout:
     *  - NORTH : top bar (judul + cari + filter) lalu KPI strip 1x4.
     *  - CENTER: kartu putih berisi tab status + tabel antrean + paginasi.
     *  - EAST  : inspektur keputusan (lihat inspekturVerifikasi()).
     */
    private JPanel panelVerifikasi() {
        JPanel p = new JPanel(new BorderLayout(0, Theme.S3));
        p.setBackground(LATAR());
        p.setBorder(BorderFactory.createEmptyBorder(Theme.S4, Theme.S4, Theme.S4, Theme.S4));

        JPanel atas = new JPanel(new BorderLayout(0, Theme.S3));
        atas.setOpaque(false);
        atas.add(headerTopBar(I18n.t("verif.judul"), I18n.t("verif.sub")),
                 BorderLayout.NORTH);
        atas.add(kpiVerifikasi(), BorderLayout.CENTER);
        p.add(atas, BorderLayout.NORTH);

        final DefaultTableModel m = new DefaultTableModel(
            new Object[]{"ID", "Tanggal", "Bukti", "Gerai", "Pengaju", "Jenis",
                         "Tunai", "Non-Tunai", "Jumlah", "Status"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
        final JTable tbl = new JTable(m);
        tabelVerif = tbl;
        tampilanTabel(tbl);
        tbl.setRowHeight(Theme.BARIS_TINGGI);
        tbl.getColumnModel().getColumn(0).setMinWidth(0);
        tbl.getColumnModel().getColumn(0).setMaxWidth(0);
        tbl.getColumnModel().getColumn(0).setWidth(0);
        Komponen.lebarKolom(tbl, 0, 110, 150, 140, 130, 100, 120, 120, 140, 180);
        Komponen.kolomPenuh(tbl);           // tanpa kolom kosong di kanan
        Komponen.rendererBadge(tbl, 9);
        tbl.setSelectionMode(javax.swing.ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        // ---- toolbar: hanya aksi pendukung (keputusan ada di panel kanan) ----
        JButton bukti = Komponen.tombolSekunder(I18n.t("verif.bukti"));
        JButton massal = Komponen.tombolSekunder(I18n.t("verif.massal"));
        JButton muat = Komponen.tombolSekunder(I18n.t("verif.muat"));
        bukti.setPreferredSize(new Dimension(120, Theme.CTRL_HS));
        massal.setPreferredSize(new Dimension(165, Theme.CTRL_HS));
        muat.setPreferredSize(new Dimension(110, Theme.CTRL_HS));

        JTextField cari = Komponen.input(I18n.t("verif.cari"));
        cari.setPreferredSize(new Dimension(230, Theme.CTRL_HS));
        JComboBox<String> filterJenis = new JComboBox<>(new String[]{
            I18n.t("verif.semua"), I18n.t("verif.penerimaan"), I18n.t("verif.pengeluaran")});
        filterJenis.setFont(Theme.F_BODY);
        filterJenis.setPreferredSize(new Dimension(150, Theme.CTRL_HS));

        JPanel kiriAksi = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT,
                                                           Theme.S2, 0));
        kiriAksi.setOpaque(false);
        kiriAksi.add(bukti); kiriAksi.add(massal); kiriAksi.add(muat);

        // filter status: Menunggu / Disetujui / Ditolak / Semua
        JComboBox<String> filterStatus = new JComboBox<>(new String[]{
            I18n.t("verif.tabMenunggu"), I18n.t("verif.tabSetuju"),
            I18n.t("verif.tabTolak"), I18n.t("verif.semua")});
        filterStatus.setFont(Theme.F_BODY);
        filterStatus.setSelectedIndex(cariVerifikasiFilter);
        filterStatus.setPreferredSize(new Dimension(150, Theme.CTRL_HS));

        JPanel kananCari = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT,
                                                             Theme.S2, 0));
        kananCari.setOpaque(false);
        kananCari.add(filterStatus);
        kananCari.add(filterJenis);
        kananCari.add(cari);
        kananCari.add(muat);
        kiriAksi.remove(muat);

        JPanel barAksi = new JPanel(new BorderLayout());
        barAksi.setOpaque(false);
        barAksi.add(kiriAksi, BorderLayout.WEST);
        barAksi.add(kananCari, BorderLayout.EAST);

        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(barAksi, BorderLayout.CENTER);

        JPanel kartu = Komponen.kartuModern(new BorderLayout(0, Theme.S3));
        kartu.add(kepala, BorderLayout.NORTH);
        kartu.add(Komponen.scrollTabel(tbl, I18n.t("verif.kosongJudul"),
            I18n.t("verif.kosongKet")), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(Komponen.paginasi(tbl, 10), BorderLayout.WEST);
        final JLabel ringkasan = Komponen.label("");
        ringkasan.setFont(Theme.F_BODY);
        ringkasan.setForeground(Theme.ACCENT_DK);
        footer.add(ringkasan, BorderLayout.CENTER);
        kartu.add(footer, BorderLayout.SOUTH);
        p.add(kartu, BorderLayout.CENTER);

        // ---- reload: tab menentukan status yang dimuat ----
        final Runnable reload = () -> {
            m.setRowCount(0);
            petaVerif.clear();
            try {
                int terlihat = 0;
                BigDecimal total = BigDecimal.ZERO;
                String jenisFilter = filterJenis.getSelectedIndex() == 0 ? null
                    : (filterJenis.getSelectedIndex() == 1 ? "Penerimaan" : "Pengeluaran");
                // tab 0=Menunggu, 1=Disetujui, 2=Ditolak, 3=Semua
                String statusFilter = cariVerifikasiFilter == 0 ? "Menunggu Verifikasi"
                    : (cariVerifikasiFilter == 1 ? "Terverifikasi"
                    : (cariVerifikasiFilter == 2 ? "Ditolak" : null));
                String kunci = cari.getText().trim().toLowerCase();
                for (Transaksi t : transaksiDAO.findAll(jenisFilter, statusFilter)) {
                    if (batasGerai() && !batasGeraiOk(t)) continue;
                    if (!kunci.isEmpty()) {
                        String gabung = (t.getNomorBukti() == null ? "" : t.getNomorBukti())
                            + " " + (t.getNamaGerai() == null ? "" : t.getNamaGerai())
                            + " " + (t.getNamaPengguna() == null ? "" : t.getNamaPengguna())
                            + " " + (t.getKategori() == null ? "" : t.getKategori());
                        if (!gabung.toLowerCase().contains(kunci)) continue;
                    }
                    terlihat++;
                    total = total.add(t.getJumlah() == null ? BigDecimal.ZERO : t.getJumlah());
                    petaVerif.put(t.getIdTransaksi(), t);
                    m.addRow(new Object[]{
                        t.getIdTransaksi(),
                        FormatUtil.tanggalPanjang(t.getTanggal()),
                        t.getNomorBukti(),
                        t.getNamaGerai(),
                        t.getNamaPengguna(),
                        t.getJenis(),
                        t.getTunai() == null ? "-" : FormatUtil.rupiah(t.getTunai()),
                        t.getNonTunai() == null ? "-" : FormatUtil.rupiah(t.getNonTunai()),
                        FormatUtil.rupiah(t.getJumlah()),
                        t.getStatus()});
                }
                String teks = terlihat == 0
                    ? I18n.t("verif.kosong")
                    : terlihat + " " + I18n.t("verif.menunggu") + "  ·  "
                        + FormatUtil.rupiah(total);
                ringkasan.setText(teks);
            } catch (Exception e) { e.printStackTrace(); }
        };
        bukti.addActionListener(e -> bukaBuktiVerifikasi(tbl, petaVerif));
        massal.addActionListener(e -> verifikasiMassal(tbl, petaVerif, reload));
        muat.addActionListener(e -> reload.run());
        filterJenis.addActionListener(e -> reload.run());
        filterStatus.addActionListener(e -> {
            cariVerifikasiFilter = filterStatus.getSelectedIndex();
            reload.run();
        });
        Komponen.cariLive(cari, reload);   // debounce 300 ms: tidak query tiap ketikan
        tbl.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiInspekturVerifikasi();
        });
        cariVerifikasiReload = reload;
        reloadVerif = reload;
        reload.run();
        return p;
    }

    /** KPI strip halaman Verifikasi (GridLayout 1x4). */
    private JPanel kpiVerifikasi() {
        int menunggu = 0, luar = 0;
        BigDecimal nominal = BigDecimal.ZERO;
        try {
            for (Transaksi t : transaksiDAO.findMenungguVerifikasi()) {
                if (batasGerai() && !batasGeraiOk(t)) continue;
                menunggu++;
                nominal = nominal.add(t.getJumlah() == null ? BigDecimal.ZERO : t.getJumlah());
                if (!kkmkeuangan.service.AturanVerifikasi.bolehSetujui(
                        pengguna, t.getIdPengguna(), t.getJenis(), t.getJumlah())) luar++;
            }
        } catch (Exception e) { /* diam */ }

        JPanel row = new JPanel(new GridLayout(1, 4, Theme.S3, 0));
        row.setOpaque(false);
        row.add(Komponen.kartuKpi(I18n.t("verif.kpiMenunggu"), String.valueOf(menunggu),
                TEAL(), I18n.t("verif.kpiMenungguSub")));
        row.add(Komponen.kartuKpi(I18n.t("verif.kpiNominal"), FormatUtil.rupiah(nominal),
                BIRU(), I18n.t("verif.kpiNominalSub")));
        row.add(Komponen.kartuKpi(I18n.t("verif.kpiLuar"), String.valueOf(luar),
                ORANGE(), I18n.t("verif.kpiLuarSub")));
        row.add(Komponen.kartuKpi(I18n.t("verif.kpiPeran"), pengguna.getPeran(),
                GELAP(), I18n.t("verif.kpiPeranSub")));
        return row;
    }

    /** Panel inspektur keputusan di sisi kanan halaman Verifikasi. */
    private JComponent inspekturVerifikasi() {
        JPanel luar = new JPanel(new BorderLayout());
        luar.setBackground(LATAR());
        luar.setPreferredSize(new Dimension(350, 0));
        luar.setBorder(BorderFactory.createEmptyBorder(Theme.S4, 0, Theme.S4, Theme.S4));

        JPanel card = Komponen.kartuModern(new BorderLayout(0, Theme.S3));
        luar.add(card, BorderLayout.CENTER);

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        JPanel head = new JPanel(new BorderLayout(Theme.S2, 0));
        head.setOpaque(false);
        head.add(Komponen.judulKartu(I18n.t("verif.inspektur")), BorderLayout.WEST);
        vfStatus = Komponen.badgeStatus("Menunggu Verifikasi");
        head.add(vfStatus, BorderLayout.EAST);
        head.setAlignmentX(Component.LEFT_ALIGNMENT);
        head.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        isi.add(head);
        isi.add(Box.createVerticalStrut(Theme.S3));

        vfDok = new JLabel("-");
        vfDok.setFont(new Font("SansSerif", Font.BOLD, 16));
        vfDok.setForeground(TEKS());
        vfDok.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(vfDok);
        isi.add(Box.createVerticalStrut(Theme.S3));

        vfTgl = new JLabel("-");
        vfPengaju = new JLabel("-");
        vfJenis = new JLabel("-");
        vfNominal = new JLabel("-");
        vfKet = new JLabel("-");
        isi.add(barisForm(I18n.t("verif.fTanggal"), vfTgl));
        isi.add(barisForm(I18n.t("verif.fPengaju"), vfPengaju));
        isi.add(barisForm(I18n.t("verif.fJenis"), vfJenis));
        isi.add(barisForm(I18n.t("verif.fNominal"), vfNominal));
        isi.add(barisForm(I18n.t("verif.fKet"), vfKet));
        for (JLabel l : new JLabel[]{vfTgl, vfPengaju, vfJenis, vfNominal, vfKet}) {
            l.setFont(Theme.F_BODY);
            l.setForeground(TEKS());
        }
        vfNominal.setFont(new Font("SansSerif", Font.BOLD, 15));

        isi.add(Box.createVerticalStrut(Theme.S3));
        JLabel lCat = Komponen.kecil(I18n.t("verif.fCatatan"));
        lCat.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(lCat);
        isi.add(Box.createVerticalStrut(Theme.S1));
        vfCatatan = new javax.swing.JTextArea(4, 20);
        vfCatatan.setFont(Theme.F_BODY);
        vfCatatan.setForeground(TEKS());
        vfCatatan.setBackground(Theme.CARD);
        vfCatatan.setLineWrap(true);
        vfCatatan.setWrapStyleWord(true);
        vfCatatan.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        javax.swing.JScrollPane scCat = new javax.swing.JScrollPane(vfCatatan);
        scCat.setBorder(BorderFactory.createEmptyBorder());
        scCat.setAlignmentX(Component.LEFT_ALIGNMENT);
        scCat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        isi.add(scCat);

        isi.add(Box.createVerticalGlue());

        JButton setuju = Komponen.tombolUtama(I18n.t("verif.setujui"));
        JButton tolak = Komponen.tombolBahaya(I18n.t("verif.tolakRevisi"));
        setuju.setAlignmentX(Component.LEFT_ALIGNMENT);
        tolak.setAlignmentX(Component.LEFT_ALIGNMENT);
        setuju.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_H));
        tolak.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_HS));
        isi.add(setuju);
        isi.add(Box.createVerticalStrut(Theme.S2));
        isi.add(tolak);

        card.add(isi, BorderLayout.CENTER);

        setuju.addActionListener(e -> {
            if (tabelVerif == null) return;
            ubahStatusTerpilih(tabelVerif, petaVerif, "Terverifikasi", reloadVerif);
        });
        tolak.addActionListener(e -> {
            if (tabelVerif == null) return;
            ubahStatusTerpilih(tabelVerif, petaVerif, "Ditolak", reloadVerif);
        });
        return luar;
    }

    /** Isi inspektur dari baris tabel Verifikasi yang dipilih. */
    private void isiInspekturVerifikasi() {
        if (tabelVerif == null || vfDok == null) return;
        int r = tabelVerif.getSelectedRow();
        if (r < 0) return;
        try {
            int id = Integer.parseInt(tabelVerif.getValueAt(r, 0).toString());
            Transaksi t = petaVerif.get(id);
            if (t == null) return;
            vfDok.setText(t.getNomorBukti() == null ? "-" : t.getNomorBukti());
            vfTgl.setText(FormatUtil.tanggalPanjang(t.getTanggal()));
            vfPengaju.setText((t.getNamaPengguna() == null ? "-" : t.getNamaPengguna())
                + " · " + (t.getNamaGerai() == null ? "-" : t.getNamaGerai()));
            vfJenis.setText(t.getJenis() + " · " + (t.getKategori() == null ? "-" : t.getKategori()));
            vfNominal.setText(FormatUtil.rupiah(t.getJumlah()));
            vfKet.setText(t.getStatus());
            vfStatus.setText(t.getStatus());
        } catch (Exception ex) { /* abaikan */ }
    }

    // state filter pill Verifikasi (0=semua, 1=penerimaan, 2=pengeluaran)
    private int cariVerifikasiFilter = 0;
    private Runnable cariVerifikasiReload;

    private void bukaBuktiVerifikasi(JTable tbl, java.util.Map<Integer, Transaksi> peta) {
        int r = tbl.getSelectedRow();
        if (r < 0) { info("Pilih transaksi terlebih dahulu."); return; }
        int id = Integer.parseInt(tbl.getValueAt(r, 0).toString());
        Transaksi t = peta.get(id);
        String label = t == null ? ("ID " + id)
            : t.getNomorBukti() + " (" + FormatUtil.rupiah(t.getJumlah()) + ")";
        new kkmkeuangan.dao.LampiranDAO().bukaBukti(id, this, label);
    }

    /**
     * Verifikasi semua baris terpilih sekaligus. Baris di luar wewenang
     * dilewati dan dilaporkan, bukan menggagalkan seluruh proses (RB-07/RB-08).
     */
    private void verifikasiMassal(JTable tbl, java.util.Map<Integer, Transaksi> peta, Runnable reload) {
        int[] baris = tbl.getSelectedRows();
        if (baris.length == 0) { info("Pilih satu atau lebih transaksi."); return; }
        if (baris.length == 1) {
            // satu baris: pakai alur biasa supaya konfirmasi & pesannya seragam
            ubahStatusTerpilih(tbl, peta, "Terverifikasi", reload);
            return;
        }

        java.util.List<Transaksi> dipilih = new java.util.ArrayList<>();
        for (int r : baris) {
            int id = Integer.parseInt(tbl.getValueAt(r, 0).toString());
            Transaksi t = peta.get(id);
            if (t != null) dipilih.add(t);
        }
        kkmkeuangan.service.AturanVerifikasi.Pemilihan p =
            kkmkeuangan.service.AturanVerifikasi.saring(dipilih, pengguna);

        if (p.boleh.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Tidak ada transaksi terpilih yang boleh Anda setujui.\n"
              + "Periksa aturan RB-07 (bukan pengajuan sendiri) dan "
              + "RB-08 (pengeluaran > Rp5.000.000 hanya oleh Pemilik).",
                "Tidak berwenang", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        StringBuilder pesan = new StringBuilder()
            .append(p.boleh.size()).append(" transaksi akan ditandai Terverifikasi");
        if (!p.ditolak.isEmpty()) {
            pesan.append("\n").append(p.ditolak.size())
                 .append(" dilewati karena di luar wewenang Anda.");
        }
        pesan.append("\n\nSetelah terverifikasi, transaksi tidak dapat dihapus (RB-10).");

        if (!Komponen.konfirmasi(this, "Verifikasi " + p.boleh.size() + " transaksi?",
                pesan.toString(), "Terverifikasi", "Batal", false)) {
            return;
        }

        int sukses = 0, gagal = 0;
        for (Transaksi t : p.boleh) {
            try {
                if (transaksiDAO.verifikasi(t.getIdTransaksi(), pengguna)) sukses++;
                else gagal++;
            } catch (Exception e) { gagal++; }
        }
        info(sukses + " transaksi terverifikasi"
            + (gagal > 0 ? ", " + gagal + " gagal" : "")
            + (p.ditolak.isEmpty() ? "" : ", " + p.ditolak.size() + " dilewati"));
        reload.run();
    }

    private void ubahStatusTerpilih(JTable tbl, java.util.Map<Integer, Transaksi> petaBaris,
                                    String status, Runnable reload) {
        final Runnable muatUlang = reload == null ? () -> { } : reload;
        int r = tbl.getSelectedRow();
        if (r < 0) { info("Pilih transaksi terlebih dahulu."); return; }
        int id = Integer.parseInt(tbl.getValueAt(r, 0).toString());
        Transaksi t = petaBaris.get(id);

        if ("Terverifikasi".equals(status)) {
            // RB-07 + RB-08 diperiksa sebelum konfirmasi
            String alasan = t == null ? null
                : kkmkeuangan.service.AturanVerifikasi.alasanTolak(
                    pengguna, t.getIdPengguna(), t.getJenis(), t.getJumlah());
            if (alasan != null) {
                javax.swing.JOptionPane.showMessageDialog(this, alasan,
                    "Tidak berwenang", javax.swing.JOptionPane.WARNING_MESSAGE);
                return;
            }
            // RB-10: transaksi terverifikasi tidak bisa dihapus
            boolean lanjut = Komponen.konfirmasi(this, "Verifikasi transaksi?",
                "Transaksi " + (t == null ? id : t.getNomorBukti())
                    + " akan ditandai Terverifikasi.\n\n"
                    + "Setelah terverifikasi, transaksi ini tidak dapat dihapus "
                    + "(RB-10). Perubahan hanya lewat transaksi koreksi.",
                "Terverifikasi", "Batal", false);
            if (!lanjut) return;
        } else {
            String alasanTolak = Komponen.inputDialog(this, "Tolak Transaksi",
                "Alasan penolakan (wajib dicatat di riwayat audit):", "");
            if (alasanTolak == null || alasanTolak.isBlank()) {
                info("Alasan penolakan wajib diisi.");
                return;
            }
            try {
                if (transaksiDAO.tolak(id, alasanTolak)) {
                    info("Transaksi ditolak.");
                    reload.run();
                }
            } catch (Exception e) { pesanError(this, e); }
            return;
        }

        try {
            if ("Terverifikasi".equals(status)
                    ? transaksiDAO.verifikasi(id, pengguna)
                    : transaksiDAO.updateStatus(id, status)) {
                info("Status diperbarui: " + status);
                reload.run();
            }
        } catch (Exception e) { pesanError(this, e); }
    }

    // ---------- Master Data ----------
    private JPanel panelMaster() {
        JPanel p = new JPanel(new BorderLayout(0, Theme.S3));
        p.setBackground(LATAR());
        p.setBorder(BorderFactory.createEmptyBorder(Theme.S4, Theme.S4, Theme.S4, Theme.S4));

        p.add(headerTopBar(I18n.t("master.judul"), I18n.t("master.sub")), BorderLayout.NORTH);

        // --- tab kategori horizontal (bukan JTabbedPane bawaan) ---
        JPanel barTab = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, Theme.S2, 0));
        barTab.setOpaque(false);

        // --- kartu besar: berisi panel CRUD dari tab aktif ---
        final JPanel isi = new JPanel(new BorderLayout());
        isi.setOpaque(false);
        final JPanel kartu = kartuPutih(new BorderLayout(0, Theme.S3));
        kartu.add(isi, BorderLayout.CENTER);

        final java.util.LinkedHashMap<String, java.util.function.Supplier<JComponent>> daftarTab =
            new java.util.LinkedHashMap<>();
        daftarTab.put(I18n.t("master.tabGerai"), () -> new PanelGerai(pengguna));
        daftarTab.put(I18n.t("master.tabKaryawan"), () -> new PanelKaryawan(pengguna));
        daftarTab.put(I18n.t("master.tabPemasok"), () -> new PanelPemasok(pengguna));
        daftarTab.put(I18n.t("master.tabAkun"), () -> new PanelAkun(pengguna));
        if ("Pemilik".equals(pengguna.getPeran())) {
            daftarTab.put(I18n.t("master.tabPengguna"), () -> new PanelPengguna(pengguna));
        }

        final java.util.List<String> kunciTab = new java.util.ArrayList<>(daftarTab.keySet());
        final java.util.List<JButton> tombolTab = new java.util.ArrayList<>();
        final String[] aktif = {kunciTab.get(0)};

        Runnable pilih = () -> {
            isi.removeAll();
            JComponent panel = daftarTab.get(aktif[0]).get();
            JScrollPane spa = cariScrollTabel(panel);
            if (spa != null) {
                JTable t = (JTable) spa.getViewport().getView();
                panel.remove(spa);
                panel.add(spa, BorderLayout.CENTER);
                panel.add(Komponen.paginasi(t, 10), BorderLayout.SOUTH);
            }
            isi.add(panel, BorderLayout.CENTER);
            for (int i = 0; i < tombolTab.size(); i++) {
                gayaTab(tombolTab.get(i), kunciTab.get(i).equals(aktif[0]));
            }
            isi.revalidate();
            isi.repaint();
        };

        for (String kunci : kunciTab) {
            JButton b = new JButton(kunci);
            gayaTab(b, kunci.equals(aktif[0]));
            b.addActionListener(e -> { aktif[0] = kunci; pilih.run(); });
            tombolTab.add(b);
            barTab.add(b);
        }

        JPanel tengah = new JPanel(new BorderLayout(0, Theme.S3));
        tengah.setOpaque(false);
        tengah.add(barTab, BorderLayout.NORTH);
        tengah.add(kartu, BorderLayout.CENTER);
        p.add(tengah, BorderLayout.CENTER);

        pilih.run();
        return p;
    }

    /** Gaya tab kategori: aktif = putih + aksen teal, non-aktif = redup. */
    private void gayaTab(JButton b, boolean aktif) {
        b.setFont(new Font("SansSerif", aktif ? Font.BOLD : Font.PLAIN, 13));
        b.setForeground(aktif ? TEKS() : TEKS_MATA());
        b.setBackground(aktif ? PUTIH() : LATAR());
        b.setOpaque(true);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 0, new Color(0, 0, 0, 0)),
            BorderFactory.createEmptyBorder(9, 18, 9, 18)));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(aktif);
        if (aktif) {
            b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, TEAL()),
                BorderFactory.createEmptyBorder(9, 18, 7, 18)));
        }
        b.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }

    /** Cari satu JScrollPane (tabel) di dalam panel secara rekursif. */
    private JScrollPane cariScrollTabel(java.awt.Container c) {
        for (java.awt.Component k : c.getComponents()) {
            if (k instanceof JScrollPane
                    && ((JScrollPane) k).getViewport().getView() instanceof JTable) {
                return (JScrollPane) k;
            }
            if (k instanceof java.awt.Container) {
                JScrollPane hasil = cariScrollTabel((java.awt.Container) k);
                if (hasil != null) return hasil;
            }
        }
        return null;
    }

    // ---------- Helper ----------
    // ---------- Header top bar (judul kiri + search kanan) ----------
    private JPanel headerTopBar(String judul, String sub) {
        JPanel p = new JPanel(new BorderLayout(Theme.S3, Theme.S3));
        p.setOpaque(false);

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel j = new JLabel(judul);
        j.setFont(new Font("SansSerif", Font.BOLD, 20));
        j.setForeground(TEKS());
        JLabel s = new JLabel(sub);
        s.setFont(new Font("SansSerif", Font.PLAIN, 13));
        s.setForeground(TEKS_MATA());
        j.setAlignmentX(Component.LEFT_ALIGNMENT);
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        teks.add(j);
        teks.add(Box.createVerticalStrut(2));
        teks.add(s);

        JPanel kanan = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, Theme.S2, 0));
        kanan.setOpaque(false);
        // Kotak pencarian mati dihapus: setiap halaman punya field cari sendiri.
        // ikon bahasa (menggantikan ikon bel): klik untuk beralih Indonesia <-> English
        JButton btnBahasa = tombolIkon(Ikon.Jenis.BAHASA);
        btnBahasa.setToolTipText(I18n.t("sidebar.bahasa") + ": " + I18n.getLocale().toUpperCase());
        btnBahasa.addActionListener(e -> {
            I18n.set("en".equals(I18n.getLocale()) ? "id" : "en");
            muatUlangHalaman();
        });
        kanan.add(btnBahasa);
        // ikon tema (dipindah dari sidebar). Ikon menunjukkan mode AKTIF:
        // mode terang = matahari, mode gelap = bulan. Klik untuk beralih.
        JButton btnTemaTop = tombolIkon(Theme.isGelap()
            ? Ikon.Jenis.BULAN : Ikon.Jenis.MATAHARI);
        btnTemaTop.setToolTipText(Theme.isGelap() ? "Mode Gelap (klik: Terang)"
                                                  : "Mode Terang (klik: Gelap)");
        btnTemaTop.addActionListener(e -> { Theme.toggle(); muatUlangHalaman(); });
        kanan.add(btnTemaTop);

        p.add(teks, BorderLayout.WEST);
        p.add(kanan, BorderLayout.EAST);
        return p;
    }

    /**
     * Kerangka halaman standar: judul + subjudul di atas, kartu putih rounded
     * berisi isi panel. Dipakai semua halaman modul agar konsisten.
     */
    private JPanel halamanBerpanel(String judul, String sub, JComponent isi) {
        JPanel p = new JPanel(new BorderLayout(0, Theme.S3));
        p.setBackground(LATAR());
        p.setBorder(BorderFactory.createEmptyBorder(Theme.S4, Theme.S4, Theme.S4, Theme.S4));
        p.add(headerTopBar(judul, sub), BorderLayout.NORTH);
        p.add(isi, BorderLayout.CENTER);
        return p;
    }

    // ---------- Greeting row: sapaan + subteks (avatar dihapus sesuai umpan balik) ----------
    private JPanel greetingRow() {
        JPanel p = new JPanel(new BorderLayout(Theme.S3, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, Theme.S4, 0));

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel sapaan = new JLabel(I18n.tf("dashboard.sapaan", pengguna.getNama()));
        sapaan.setFont(new Font("SansSerif", Font.BOLD, 16));
        sapaan.setForeground(TEKS());
        JLabel sub = new JLabel(I18n.t("dashboard.subteks"));
        sub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sub.setForeground(TEKS_MATA());
        sapaan.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        teks.add(sapaan);
        teks.add(sub);

        JButton notif = new JButton(new Ikon(Ikon.Jenis.BEL, 18, TEKS_MATA())) {
            @Override protected void paintComponent(Graphics g) {
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                super.paintComponent(g);
            }
        };
        notif.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        notif.setToolTipText("Notifikasi");

        p.add(teks, BorderLayout.CENTER);
        p.add(notif, BorderLayout.EAST);
        return p;
    }

    // ---------- KPI cards: 4 kartu sejajar ----------
    private JPanel kpiRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, Theme.S3, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(0, 0, Theme.S4, 0));

        BigDecimal masuk = BigDecimal.ZERO, keluar = BigDecimal.ZERO;
        BigDecimal masukLalu = BigDecimal.ZERO, keluarLalu = BigDecimal.ZERO;
        int jumlahBulanIni = 0;
        try {
            YearMonth ym = YearMonth.now();
            YearMonth lalu = ym.minusMonths(1);
            masuk = transaksiDAO.totalTerverifikasi("Penerimaan", ym.atDay(1), ym.atEndOfMonth());
            keluar = transaksiDAO.totalTerverifikasi("Pengeluaran", ym.atDay(1), ym.atEndOfMonth());
            masukLalu = transaksiDAO.totalTerverifikasi("Penerimaan", lalu.atDay(1), lalu.atEndOfMonth());
            keluarLalu = transaksiDAO.totalTerverifikasi("Pengeluaran", lalu.atDay(1), lalu.atEndOfMonth());
            for (Transaksi t : transaksiDAO.findAll(null, null)) {
                if (batasGerai() && !batasGeraiOk(t)) continue;
                if (t.getTanggal() != null && YearMonth.from(t.getTanggal()).equals(ym)) jumlahBulanIni++;
            }
        } catch (Exception e) { /* diam */ }

        Dimension uk = new Dimension(230, 110);
        // persentase nyata: bulan ini dibanding bulan lalu (nol bila tidak ada pembanding)
        row.add(kpiCard(Ikon.Jenis.TRANSAKSI, I18n.t("kpi.penerimaan"),
                FormatUtil.rupiah(masuk), TEAL(), persen(masuk, masukLalu),
                masuk.compareTo(masukLalu) >= 0));
        row.add(kpiCard(Ikon.Jenis.TRANSAKSI, I18n.t("kpi.pengeluaran"),
                FormatUtil.rupiah(keluar), BIRU(), persen(keluar, keluarLalu),
                keluar.compareTo(keluarLalu) >= 0));
        row.add(kpiCard(Ikon.Jenis.LAPORAN, I18n.t("kpi.selisih"),
                FormatUtil.rupiah(masuk.subtract(keluar)), TEAL(),
                I18n.t("kpi.bulanIni"), true));
        row.add(kpiCard(Ikon.Jenis.LAPORAN, I18n.t("kpi.transaksi"),
                String.valueOf(jumlahBulanIni), TEAL(), I18n.t("kpi.bulanIni"), true));

        for (int i = 0; i < row.getComponentCount(); i++) {
            row.getComponent(i).setPreferredSize(uk);
        }
        return row;
    }

    /** Persentase perubahan bulan ini vs bulan lalu, mis. "+12,4%". */
    private String persen(BigDecimal kini, BigDecimal lalu) {
        if (lalu == null || lalu.compareTo(BigDecimal.ZERO) == 0) return "—";
        BigDecimal delta = kini.subtract(lalu)
            .multiply(BigDecimal.valueOf(100))
            .divide(lalu, 1, java.math.RoundingMode.HALF_UP);
        return (delta.signum() >= 0 ? "+" : "") + delta.toPlainString().replace('.', ',') + "%";
    }

    /** Kartu KPI satu: ikon aksen di kanan atas, angka besar, label, persentase. */
    private JPanel kpiCard(Ikon.Jenis jenis, String label, String nilai, Color aksen,
                           String pct, boolean naik) {
        JPanel card = new JPanel(new BorderLayout(Theme.S3, Theme.S3)) {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                   RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(Theme.SHADOW);
                g.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, Theme.R_MD, Theme.R_MD);
                g.setColor(PUTIH());
                g.fillRoundRect(0, 0, getWidth(), getHeight(), Theme.R_MD, Theme.R_MD);
                g.setColor(GARIS());
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Theme.R_MD, Theme.R_MD);
                g.dispose();
                super.paintComponent(g0);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(Theme.S3, Theme.S4, Theme.S3, Theme.S4));

        // garis aksen kiri
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 5, 0, 0, aksen),
            BorderFactory.createEmptyBorder(Theme.S3, Theme.S4, Theme.S3, Theme.S4)));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        JLabel ikon = new JLabel(new Ikon(jenis, 16, aksen));
        JLabel pctLbl = new JLabel(pct);
        pctLbl.setFont(Theme.F_SMALL);
        pctLbl.setForeground(naik ? SUKSES_TXT() : BAHAYA_TXT());
        ikon.setAlignmentX(Component.LEFT_ALIGNMENT);
        pctLbl.setAlignmentX(Component.RIGHT_ALIGNMENT);
        atas.add(ikon, BorderLayout.WEST);
        atas.add(pctLbl, BorderLayout.EAST);

        JLabel lab = new JLabel(label);
        lab.setFont(Theme.F_SMALL);
        lab.setForeground(TEKS_MATA());
        JLabel val = new JLabel(nilai);
        val.setFont(new Font("SansSerif", Font.BOLD, 20));
        val.setForeground(TEKS());

        card.add(atas, BorderLayout.NORTH);
        card.add(lab, BorderLayout.WEST);
        card.add(val, BorderLayout.SOUTH);
        return card;
    }

    /** Kartu putih rounded + border halus + bayangan tipis (dipakai semua kartu). */
    private JPanel kartuPutih(java.awt.LayoutManager lm) {
        JPanel card = new JPanel(lm) {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                   RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(Theme.SHADOW);
                g.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, Theme.R_MD, Theme.R_MD);
                g.setColor(PUTIH());
                g.fillRoundRect(0, 0, getWidth(), getHeight(), Theme.R_MD, Theme.R_MD);
                g.setColor(GARIS());
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                                Theme.R_MD, Theme.R_MD);
                g.dispose();
                super.paintComponent(g0);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(Theme.S3, Theme.S4, Theme.S3, Theme.S4));
        return card;
    }

    /** Judul kecil di dalam kartu. */
    private JLabel judulKartu(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font("SansSerif", Font.BOLD, 15));
        l.setForeground(TEKS());
        return l;
    }

    // ---------- Chart card: grafik batang tren ----------
    private JPanel chartCard() {
        JPanel card = kartuPutih(new BorderLayout(Theme.S3, Theme.S3));

        JPanel head = new JPanel(new BorderLayout(Theme.S3, 0));
        head.setOpaque(false);
        head.add(judulKartu(I18n.t("dashboard.grafik")), BorderLayout.WEST);
        head.add(legenda(), BorderLayout.EAST);

        card.add(head, BorderLayout.NORTH);
        card.add(grafikTren(), BorderLayout.CENTER);
        return card;
    }

    /** Legenda chip: titik + label. */
    private JPanel legenda() {
        JPanel p = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, Theme.S3, 0));
        p.setOpaque(false);
        p.add(chip(TEAL(), I18n.t("dashboard.penerimaan")));
        p.add(chip(ORANGE(), I18n.t("dashboard.pengeluaran")));
        return p;
    }

    private JPanel chip(Color warna, String teks) {
        JPanel p = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        JLabel dot = new JLabel(" ");
        dot.setOpaque(true);
        dot.setBackground(warna);
        dot.setPreferredSize(new Dimension(9, 9));
        JLabel l = new JLabel(teks);
        l.setFont(Theme.F_SMALL);
        l.setForeground(TEKS_MATA());
        p.add(dot);
        p.add(l);
        return p;
    }

    // ---------- Panel kanan (EAST): profil + donut + agenda ----------
    private JPanel panelKanan() {
        JPanel p = new JPanel();
        p.setBackground(LATAR());
        p.setPreferredSize(new Dimension(320, 760));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(Theme.S4, 0, Theme.S4, Theme.S4));

        p.add(profilKanan());
        p.add(Box.createVerticalStrut(Theme.S3));
        p.add(donutKanan());
        p.add(Box.createVerticalStrut(Theme.S3));
        p.add(agendaKanan());
        p.add(Box.createVerticalGlue());
        return p;
    }

    /** Kartu profil ringkas: nama/peran + tombol bel (avatar dihapus sesuai umpan balik). */
    private JPanel profilKanan() {
        JPanel card = kartuPutih(new BorderLayout(Theme.S3, 0));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel nm = new JLabel(pengguna.getNama());
        nm.setFont(new Font("SansSerif", Font.BOLD, 14));
        nm.setForeground(TEKS());
        JLabel pr = new JLabel(pengguna.getPeran());
        pr.setFont(Theme.F_SMALL);
        pr.setForeground(TEKS_MATA());
        nm.setAlignmentX(Component.LEFT_ALIGNMENT);
        pr.setAlignmentX(Component.LEFT_ALIGNMENT);
        teks.add(Box.createVerticalGlue());
        teks.add(nm);
        teks.add(Box.createVerticalStrut(2));
        teks.add(pr);
        teks.add(Box.createVerticalGlue());

        // tombol bel di kartu profil dihapus (umpan balik: lingkaran merah)
        card.add(teks, BorderLayout.CENTER);
        return card;
    }

    /** Tombol ikon transparan tanpa border. */
    private JButton tombolIkon(Ikon.Jenis jenis) {
        JButton b = new JButton(new Ikon(jenis, 18, TEKS_MATA())) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(34, 34));
        if (jenis == Ikon.Jenis.BEL) {
            b.setToolTipText(I18n.t("notif.tombol"));
            b.addActionListener(e -> toastNotifikasi());
        }
        return b;
    }

    /**
     * Ringkasan notifikasi: transaksi yang menunggu verifikasi dan yang
     * di luar wewenang pengguna. Ditampilkan sebagai dialog ringkas.
     */
    private void toastNotifikasi() {
        StringBuilder sb = new StringBuilder("<html><body style='width:380px'>");
        try {
            int menunggu = 0;
            int diLuar = 0;
            BigDecimal nilai = BigDecimal.ZERO;
            for (Transaksi t : transaksiDAO.findMenungguVerifikasi()) {
                if (batasGerai() && !batasGeraiOk(t)) continue;
                menunggu++;
                nilai = nilai.add(t.getJumlah() == null ? BigDecimal.ZERO : t.getJumlah());
                if (!kkmkeuangan.service.AturanVerifikasi.bolehSetujui(
                        pengguna, t.getIdPengguna(), t.getJenis(), t.getJumlah())) diLuar++;
            }
            if (menunggu == 0) {
                sb.append("<b>Tidak ada notifikasi baru.</b><br>Semua transaksi sudah ditindaklanjuti.");
            } else {
                sb.append("<b>").append(menunggu)
                  .append(" transaksi menunggu verifikasi</b><br>");
                sb.append("Total nilai: ").append(FormatUtil.rupiah(nilai)).append("<br>");
                if (diLuar > 0) {
                    sb.append("<span style='color:#be2822'>").append(diLuar)
                      .append(" di luar wewenang Anda</span><br>");
                }
                if (bolehVerifikasi()) {
                    sb.append("<br>Buka menu <b>Verifikasi</b> untuk menindaklanjuti.");
                }
            }
        } catch (Exception ex) {
            sb.append("Gagal memuat notifikasi: ").append(ex.getMessage());
        }
        sb.append("</body></html>");
        javax.swing.JOptionPane.showMessageDialog(this, sb.toString(),
            I18n.t("notif.judul"), javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    /** Kartu donut: judul + ring chart + legenda dua baris. */
    private JPanel donutKanan() {
        JPanel card = kartuPutih(new BorderLayout(0, Theme.S2));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        card.add(judulKartu(I18n.t("dashboard.donut")), BorderLayout.NORTH);

        // nilai persentase nyata: penerimaan / (penerimaan + pengeluaran)
        double masuk = 0, keluar = 0;
        try {
            YearMonth ym = YearMonth.now();
            masuk = transaksiDAO.totalTerverifikasi("Penerimaan", ym.atDay(1),
                    ym.atEndOfMonth()).doubleValue();
            keluar = transaksiDAO.totalTerverifikasi("Pengeluaran", ym.atDay(1),
                    ym.atEndOfMonth()).doubleValue();
        } catch (Exception e) { /* pakai 0 */ }
        final double total = masuk + keluar;
        final double persen = total <= 0 ? 0 : masuk / total;
        String teksPersen = String.format("%.1f%%", persen * 100);

        JPanel donut = new JPanel() {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                   RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                int cx = w / 2, cy = h / 2;
                int r = Math.max(10, Math.min(w, h) / 2 - 16);
                g.setColor(GARIS());
                g.setStroke(new BasicStroke(12, BasicStroke.CAP_BUTT, 0));
                g.drawOval(cx - r, cy - r, 2 * r, 2 * r);
                g.setColor(TEAL());
                g.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, 0));
                g.drawArc(cx - r, cy - r, 2 * r, 2 * r, 90,
                          -(int) Math.round(360 * persen));
                // teks tengah
                g.setFont(new Font("SansSerif", Font.BOLD, 20));
                g.setColor(TEKS());
                java.awt.FontMetrics fm = g.getFontMetrics();
                g.drawString(teksPersen, cx - fm.stringWidth(teksPersen) / 2,
                             cy + fm.getAscent() / 2 - 2);
                g.setFont(Theme.F_SMALL);
                g.setColor(TEKS_MATA());
                String sub = "dari total";
                fm = g.getFontMetrics();
                g.drawString(sub, cx - fm.stringWidth(sub) / 2, cy + fm.getAscent() / 2 + 16);
                g.dispose();
            }
        };
        donut.setOpaque(false);
        donut.setPreferredSize(new Dimension(140, 150));

        JPanel leg = new JPanel(new java.awt.GridLayout(2, 1, 0, 4));
        leg.setOpaque(false);
        leg.add(barisLegenda(TEAL(), I18n.t("dashboard.penerimaan"),
                FormatUtil.rupiah(BigDecimal.valueOf(masuk))));
        leg.add(barisLegenda(ORANGE(), I18n.t("dashboard.pengeluaran"),
                FormatUtil.rupiah(BigDecimal.valueOf(keluar))));

        card.add(donut, BorderLayout.CENTER);
        card.add(leg, BorderLayout.SOUTH);
        return card;
    }

    private JPanel barisLegenda(Color warna, String label, String nilai) {
        JPanel p = new JPanel(new BorderLayout(Theme.S2, 0));
        p.setOpaque(false);
        JLabel dot = new JLabel(" ");
        dot.setOpaque(true);
        dot.setBackground(warna);
        dot.setPreferredSize(new Dimension(9, 9));
        JLabel l = new JLabel(label);
        l.setFont(Theme.F_SMALL);
        l.setForeground(TEKS_MATA());
        JLabel v = new JLabel(nilai);
        v.setFont(new Font("SansSerif", Font.BOLD, 12));
        v.setForeground(TEKS());
        JPanel kiri = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 0));
        kiri.setOpaque(false);
        kiri.add(dot);
        kiri.add(l);
        p.add(kiri, BorderLayout.WEST);
        p.add(v, BorderLayout.EAST);
        return p;
    }

    /** Kartu agenda: header tanggal + daftar item bergaya kartu kecil. */
    private JPanel agendaKanan() {
        JPanel card = kartuPutih(new BorderLayout(0, Theme.S2));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));

        JLabel jdl = judulKartu(I18n.t("dashboard.agenda"));
        JLabel hari = new JLabel(FormatUtil.tanggalPanjang(java.time.LocalDate.now()));
        hari.setFont(Theme.F_SMALL);
        hari.setForeground(TEKS_MATA());
        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(jdl, BorderLayout.WEST);
        atas.add(hari, BorderLayout.EAST);

        JPanel daftar = new JPanel();
        daftar.setOpaque(false);
        daftar.setLayout(new BoxLayout(daftar, BoxLayout.Y_AXIS));
        daftar.add(itemAgenda("08:00", "Rapat tim keuangan", TEAL()));
        daftar.add(Box.createVerticalStrut(Theme.S2));
        daftar.add(itemAgenda("10:30", "Verifikasi setoran gerai", BIRU()));
        daftar.add(Box.createVerticalStrut(Theme.S2));
        daftar.add(itemAgenda("14:00", "Penutupan buku harian", ORANGE()));

        card.add(atas, BorderLayout.NORTH);
        card.add(daftar, BorderLayout.CENTER);
        return card;
    }

    /** Satu item agenda: strip warna kiri + jam + judul. */
    private JPanel itemAgenda(String jam, String judul, Color warna) {
        JPanel p = new JPanel(new BorderLayout(Theme.S2, 0)) {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                   RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(LATAR());
                g.fillRoundRect(0, 0, getWidth(), getHeight(), Theme.R_SM, Theme.R_SM);
                g.setColor(warna);
                g.fillRoundRect(0, 0, 4, getHeight(), 2, 2);
                g.dispose();
                super.paintComponent(g0);
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 10));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        JLabel lJam = new JLabel(jam);
        lJam.setFont(new Font("SansSerif", Font.BOLD, 11));
        lJam.setForeground(warna);
        lJam.setPreferredSize(new Dimension(40, 18));
        JLabel lJudul = new JLabel(judul);
        lJudul.setFont(Theme.F_SMALL);
        lJudul.setForeground(TEKS());

        p.add(lJam, BorderLayout.WEST);
        p.add(lJudul, BorderLayout.CENTER);
        return p;
    }

    private JPanel bottomTableCard() {
        JPanel card = kartuPutih(new BorderLayout(0, Theme.S2));

        JLabel jdl = new JLabel(I18n.t("dashboard.tabel"));
        jdl.setFont(new Font("SansSerif", Font.BOLD, 15));
        jdl.setForeground(TEKS());

        DefaultTableModel m = new DefaultTableModel(
            new Object[]{"Tanggal", "No. Bukti", "Gerai", "Jenis", "Jumlah", "Status"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
        try {
            int i = 0;
            for (Transaksi t : transaksiDAO.findAll(null, null)) {
                if (batasGerai() && !batasGeraiOk(t)) continue;
                m.addRow(new Object[]{FormatUtil.tanggalPanjang(t.getTanggal()), t.getNomorBukti(),
                    t.getNamaGerai(), t.getJenis(), FormatUtil.rupiah(t.getJumlah()), t.getStatus()});
                if (++i >= 6) break;
            }
        } catch (Exception e) { /* diam */ }
        JTable tbl = new JTable(m);
        tampilanTabel(tbl);
        Komponen.rendererBadge(tbl, 5);

        card.add(jdl, BorderLayout.NORTH);
        card.add(Komponen.scrollTabel(tbl), BorderLayout.CENTER);
        return card;
    }

    private JPanel panelKartu(String judul) {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel j = new JLabel(judul);
        j.setFont(new Font("SansSerif", Font.BOLD, 14));
        j.setForeground(Theme.TEXT);
        p.add(j, BorderLayout.NORTH);
        return p;
    }

    private void tampilanTabel(JTable t) {
        Komponen.gayaTabel(t);
    }

    private boolean batasGerai() {
        return "Kepala Gerai".equals(pengguna.getPeran()) && pengguna.getIdGerai() != null;
    }

    private boolean batasGeraiOk(Transaksi t) {
        return pengguna.getIdGerai().equals(t.getIdGerai());
    }

    private boolean bolehVerifikasi() {
        return "Staf Keuangan".equals(pengguna.getPeran()) || "Pemilik".equals(pengguna.getPeran());
    }

    private boolean bolehKelola() {
        return "Staf Keuangan".equals(pengguna.getPeran()) || "Pemilik".equals(pengguna.getPeran());
    }

    private boolean bolehLihatLaporan() {
        return "Staf Keuangan".equals(pengguna.getPeran()) || "Pemilik".equals(pengguna.getPeran());
    }

    private void info(String pesan) {
        Komponen.toastSukses(this, pesan);
    }

    private void pesanError(Component parent, Exception e) {
        // Toast non-modal: kegagalan tidak boleh membuka dialog yang memblokir EDT.
        e.printStackTrace();
        Komponen.toastGagal(javax.swing.SwingUtilities.getWindowAncestor(parent),
            "Kesalahan: " + e.getMessage());
    }

}