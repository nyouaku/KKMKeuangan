package kkmkeuangan.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import kkmkeuangan.dao.PenggunaDAO;
import kkmkeuangan.model.Pengguna;
import kkmkeuangan.util.BatasLogin;
import kkmkeuangan.util.Database;
import kkmkeuangan.util.I18n;
import kkmkeuangan.util.PasswordUtil;
import kkmkeuangan.util.Theme;

/**
 * Layar login — layout split asimetris.
 *
 * Struktur layout manager (mudah di-maintenance di NetBeans):
 *  - JFrame  : BorderLayout. Banner kiri di WEST, area form kanan di CENTER.
 *  - Banner  : BoxLayout Y_AXIS (vertikal) untuk tumpukan konten.
 *  - Form    : GridBagLayout untuk memusatkan kartu di area kanan.
 *  - Kartu   : BoxLayout Y_AXIS untuk susunan field dari atas ke bawah.
 *  - Info    : BorderLayout per kartu kecil (ikon + teks).
 *
 * PALET WARNA — ubah konstanta di bawah untuk mengganti seluruh tampilan login.
 */
public class Main extends JFrame {

    // ---- Palet warna (sesuai referensi; mudah diubah di satu tempat) ----
    private static final Color LATAR     = new Color(0xF4F6F8); // background konten
    private static final Color GELAP     = new Color(0x16202C); // banner kiri
    private static final Color TEAL      = new Color(0x0F766E); // aksen dekoratif
    private static final Color BIRU      = new Color(0x0E7490); // tombol utama
    private static final Color TEKS      = new Color(0x111827); // teks utama
    private static final Color TEKS_MATA = new Color(0x6B7280); // teks sekunder
    private static final Color PUTIH     = Color.WHITE;         // kartu form
    private static final Color GARIS     = new Color(0xE2E8F0); // border halus

    private final JTextField txtUser = Komponen.input(I18n.t("login.username.ph"));
    private final KolomSandi txtPass = new KolomSandi(16);
    private final JLabel lblPesan = new JLabel(" ");
    private final JButton btnMasuk = Komponen.tombolUtama(I18n.t("login.button"));
    private final boolean sesiBerakhir;

    public Main() {
        this(false);
    }

    /** @param sesiBerakhir true bila dibuka setelah keluar dari sesi sebelumnya. */
    public Main(boolean sesiBerakhir) {
        this.sesiBerakhir = sesiBerakhir;
        Theme.terang();                       // login selalu terang
        Theme.terapkanUIManager();
        setTitle(I18n.t("app.title"));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 600);                    // ukuran desktop asimetris
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(LATAR);
        setLayout(new BorderLayout());
        add(panelBanner(), BorderLayout.WEST);
        add(panelForm(), BorderLayout.CENTER);
    }

    // ---------- Banner kiri (gelap + aksen teal) ----------
    private JPanel panelBanner() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g0) {
                super.paintComponent(g0);
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                   RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(GELAP);
                g.fillRect(0, 0, getWidth(), getHeight());
                // aksen teal: garis vertikal + lingkaran dekoratif
                g.setColor(TEAL);
                g.fillRect(0, 0, 5, getHeight());
                g.fillOval(getWidth() - 150, getHeight() - 150, 220, 220);
                g.dispose();
            }
        };
        p.setPreferredSize(new Dimension(380, 600));
        p.setBackground(GELAP);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(56, 40, 40, 40));

        // badge kecil
        JLabel badge = new JLabel(I18n.t("login.badge"));
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setForeground(TEAL);
        badge.setOpaque(true);
        badge.setBackground(new Color(0x1E3A3C));
        badge.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(badge);
        p.add(Box.createVerticalStrut(20));

        JLabel logo = new JLabel(new Ikon(Ikon.Jenis.KOPI, 52, PUTIH));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(logo);
        p.add(Box.createVerticalStrut(12));

        JLabel nama = new JLabel("Kala Kopi Menggoda");
        nama.setFont(new Font("SansSerif", Font.BOLD, 24));
        nama.setForeground(PUTIH);
        nama.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(nama);
        p.add(Box.createVerticalStrut(6));

        JLabel sub = new JLabel(I18n.t("app.subtitle"));
        sub.setFont(new Font("SansSerif", Font.PLAIN, 14));
        sub.setForeground(new Color(0xB8C6D0));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(sub);
        p.add(Box.createVerticalStrut(18));

        JLabel tagline = new JLabel("<html><body style='width:270px;color:#9FB0BE'>"
            + I18n.t("app.desc") + "</body></html>");
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(tagline);

        p.add(Box.createVerticalGlue());

        // area info singkat aplikasi (kartu kecil putih)
        JLabel infoJudul = new JLabel(I18n.t("login.infoJudul"));
        infoJudul.setFont(new Font("SansSerif", Font.BOLD, 12));
        infoJudul.setForeground(new Color(0x8FA2B2));
        infoJudul.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(infoJudul);
        p.add(Box.createVerticalStrut(10));

        p.add(infoCard(Ikon.Jenis.DASHBOARD, "login.info1", "login.info1d"));
        p.add(Box.createVerticalStrut(8));
        p.add(infoCard(Ikon.Jenis.TRANSAKSI, "login.info2", "login.info2d"));
        p.add(Box.createVerticalStrut(8));
        p.add(infoCard(Ikon.Jenis.LAPORAN, "login.info3", "login.info3d"));

        p.add(Box.createVerticalStrut(20));
        JLabel footer = new JLabel(I18n.t("login.footer"));
        footer.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footer.setForeground(new Color(0x6E8294));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(footer);
        return p;
    }

    /** Kartu info kecil: ikon di kiri, judul + deskripsi di kanan. */
    private JPanel infoCard(Ikon.Jenis jenis, String judulKey, String descKey) {
        JPanel card = new JPanel(new BorderLayout(12, 0)) {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                   RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(PUTIH);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g.setColor(GARIS);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g.dispose();
                super.paintComponent(g0);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JLabel ikon = new JLabel(new Ikon(jenis, 22, TEAL));
        JLabel judul = new JLabel(I18n.t(judulKey));
        judul.setFont(new Font("SansSerif", Font.BOLD, 13));
        judul.setForeground(TEKS);
        JLabel desc = new JLabel(I18n.t(descKey));
        desc.setFont(new Font("SansSerif", Font.PLAIN, 11));
        desc.setForeground(TEKS_MATA);

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        teks.add(judul);
        teks.add(Box.createVerticalStrut(3));
        teks.add(desc);

        card.add(ikon, BorderLayout.WEST);
        card.add(teks, BorderLayout.CENTER);
        return card;
    }

    // ---------- Area kanan: kartu form login ----------
    private JPanel panelForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(LATAR);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0;
        g.anchor = GridBagConstraints.CENTER;

        JPanel kartu = kartuForm();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setPreferredSize(new Dimension(420, 470));
        kartu.setMaximumSize(new Dimension(420, 470));

        if (sesiBerakhir) {
            JLabel info = new JLabel(I18n.t("login.sessionEnded"));
            info.setFont(Theme.F_SMALL);
            info.setForeground(Theme.SUCCESS);
            info.setOpaque(true);
            info.setBackground(Theme.SUCCESS_BG);
            info.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            info.setAlignmentX(Component.LEFT_ALIGNMENT);
            kartu.add(info);
            kartu.add(Box.createVerticalStrut(16));
        }

        // Header form
        JLabel judul = new JLabel(I18n.t("login.judul"));
        judul.setFont(new Font("SansSerif", Font.BOLD, 28));
        judul.setForeground(TEKS);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(judul);
        kartu.add(Box.createVerticalStrut(6));

        JLabel sub = new JLabel(I18n.t("login.subtitle"));
        sub.setFont(new Font("SansSerif", Font.PLAIN, 14));
        sub.setForeground(TEKS_MATA);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(sub);
        kartu.add(Box.createVerticalStrut(28));

        // Username / Email
        JLabel lUser = labelField(I18n.t("login.username"));
        kartu.add(lUser);
        kartu.add(Box.createVerticalStrut(8));
        txtUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_H));
        kartu.add(txtUser);
        kartu.add(Box.createVerticalStrut(18));

        // Password
        JLabel lPass = labelField(I18n.t("login.password"));
        kartu.add(lPass);
        kartu.add(Box.createVerticalStrut(8));
        txtPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtPass.setPreferredSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_H));
        txtPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_H));
        kartu.add(txtPass);

        // Link lupa password + pengaturan database — rata kanan
        JPanel barisLupa = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        barisLupa.setOpaque(false);
        barisLupa.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisLupa.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        JButton lupa = new JButton(I18n.t("login.lupa")) {
            @Override protected void paintComponent(Graphics g) {
                setForeground(BIRU);
                super.paintComponent(g);
            }
        };
        lupa.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lupa.setForeground(BIRU);
        lupa.setBorderPainted(false);
        lupa.setContentAreaFilled(false);
        lupa.setFocusPainted(false);
        lupa.setOpaque(false);
        lupa.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lupa.addActionListener(e -> lupaPassword());
        JButton aturDb = new JButton("Pengaturan Database") {
            @Override protected void paintComponent(Graphics g) {
                setForeground(BIRU);
                super.paintComponent(g);
            }
        };
        aturDb.setFont(new Font("SansSerif", Font.PLAIN, 12));
        aturDb.setForeground(BIRU);
        aturDb.setBorderPainted(false);
        aturDb.setContentAreaFilled(false);
        aturDb.setFocusPainted(false);
        aturDb.setOpaque(false);
        aturDb.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        aturDb.setToolTipText("Atur koneksi database (lokal/online): " + Database.urlAktif());
        aturDb.addActionListener(e -> {
            if (PengaturanDatabase.tampilkan(this)) {
                aturDb.setToolTipText("Atur koneksi database (lokal/online): " + Database.urlAktif());
                tampilkanPesan("Pengaturan database disimpan. Silakan login kembali.");
            }
        });
        barisLupa.add(aturDb);
        barisLupa.add(lupa);
        kartu.add(barisLupa);
        kartu.add(Box.createVerticalStrut(24));

        // Tombol utama full-width
        btnMasuk.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnMasuk.setBackground(BIRU);
        btnMasuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_H + 4));
        btnMasuk.setPreferredSize(new Dimension(Integer.MAX_VALUE, Theme.CTRL_H + 4));
        kartu.add(btnMasuk);
        kartu.add(Box.createVerticalStrut(10));

        lblPesan.setFont(Theme.F_SMALL);
        lblPesan.setForeground(Theme.DANGER);
        lblPesan.setOpaque(false);
        lblPesan.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblPesan.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        kartu.add(lblPesan);

        p.add(kartu, g);

        btnMasuk.addActionListener(e -> prosesLogin());
        txtPass.tambahAksiEnter(e -> prosesLogin());
        txtUser.addActionListener(e -> prosesLogin());
        getRootPane().setDefaultButton(btnMasuk);
        kosongkanPesanSaatMengetik();
        return p;
    }

    /** Kartu putih rounded dengan bayangan halus di atas background. */
    private JPanel kartuForm() {
        JPanel kartu = new JPanel() {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                   RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(0x1B, 0x2A, 0x33, 20));
                g.fillRoundRect(3, 4, getWidth() - 3, getHeight() - 4, 18, 18);
                g.setColor(PUTIH);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g.setColor(GARIS);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g.dispose();
                super.paintComponent(g0);
            }
        };
        kartu.setOpaque(false);
        kartu.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        return kartu;
    }

    private JLabel labelField(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font("SansSerif", Font.BOLD, 13));
        l.setForeground(TEKS);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void lupaPassword() {
        lblPesan.setText(I18n.t("login.lupa.info"));
        lblPesan.setForeground(TEKS_MATA);
    }

    private void kosongkanPesanSaatMengetik() {
        DocumentListener dl = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { bersihkanPesan(); }
            @Override public void removeUpdate(DocumentEvent e) { bersihkanPesan(); }
            @Override public void changedUpdate(DocumentEvent e) { bersihkanPesan(); }
        };
        txtUser.getDocument().addDocumentListener(dl);
        txtPass.field().getDocument().addDocumentListener(dl);
    }

    private void bersihkanPesan() {
        if (!lblPesan.getText().isBlank()) {
            lblPesan.setText(" ");
            lblPesan.setForeground(Theme.DANGER);
        }
    }

    private void prosesLogin() {
        String user = txtUser.getText().trim();
        String pass = txtPass.teks();
        if (user.isEmpty() || pass.isEmpty()) {
            tampilkanPesan(I18n.t("login.wajib"));
            return;
        }
        long sisaKunci = BatasLogin.sisaKunciDetik(user);
        if (sisaKunci > 0) {
            tampilkanPesan(I18n.tf("login.error.terkunci", sisaKunci));
            return;
        }
        btnMasuk.setEnabled(false);
        btnMasuk.setText(I18n.t("login.memeriksa"));

        new SwingWorker<Pengguna, Void>() {
            @Override protected Pengguna doInBackground() throws Exception {
                kkmkeuangan.util.Backup.otomatis();   // cadangan harian (perbaikan 8)
                return new PenggunaDAO().cariByUsername(user);
            }

            @Override protected void done() {
                btnMasuk.setEnabled(true);
                btnMasuk.setText(I18n.t("login.button"));
                try {
                    Pengguna p = get();
                    if (p != null && "Aktif".equals(p.getStatus())
                            && PasswordUtil.verify(pass, p.getHashSandi())) {
                        BatasLogin.reset(user);
                        if (PasswordUtil.perluUpgrade(p.getHashSandi())) {
                            // hash lama (SHA-256) diganti PBKDF2 setelah login sukses
                            try {
                                new PenggunaDAO().gantiSandi(p.getIdPengguna(), pass);
                            } catch (Exception abaikan) { /* login tetap boleh lanjut */ }
                        }
                        Dashboard d = new Dashboard(p);
                        d.setVisible(true);
                        dispose();
                        return;
                    }
                    if (BatasLogin.catatGagal(user)) {
                        tampilkanPesan(I18n.tf("login.error.terkunci", BatasLogin.JEDA_MENIT * 60));
                    } else {
                        tampilkanPesan(I18n.tf("login.error.salah.sisa",
                            BatasLogin.sisaPercobaan(user)));
                    }
                } catch (Exception ex) {
                    Throwable sebab = ex.getCause() == null ? ex : ex.getCause();
                    tampilkanPesan(I18n.tf("login.error.db", sebab.getMessage()));
                }
            }
        }.execute();
    }

    private void tampilkanPesan(String pesan) {
        lblPesan.setText(pesan);
        lblPesan.setForeground(Theme.DANGER);
        lblPesan.setOpaque(false);
    }

    /** Kembali ke layar login setelah sesi berakhir. */
    public static void kembaliKeLogin() {
        Theme.terang();
        SwingUtilities.invokeLater(() -> new Main(true).setVisible(true));
    }

    // ---------- untuk uji otomatis ----------
    void isiLoginUntukUji(String user, String sandi) {
        txtUser.setText(user);
        txtPass.setText(sandi);
    }

    void prosesLoginUji() { prosesLogin(); }

    String pesanLoginUntukUji() { return lblPesan.getText(); }

    void tampilkanPesanUji(String pesan) { tampilkanPesan(pesan); }

    static String preferensiTemaUji() {
        return java.util.prefs.Preferences.userNodeForPackage(Theme.class)
            .get("tema", "terang");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.muat();
            Theme.terapkanUIManager();
            new Main().setVisible(true);
        });
    }
}
