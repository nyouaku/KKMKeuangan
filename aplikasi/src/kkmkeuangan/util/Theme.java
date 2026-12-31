package kkmkeuangan.util;

import java.awt.Color;
import java.awt.Font;
import java.util.prefs.Preferences;
import javax.swing.BorderFactory;
import javax.swing.UIManager;

/**
 * Design system aplikasi: warna, radius, spasi, dan tipografi.
 * Mendukung tema terang dan gelap. Semua panel WAJIB memakai token di sini.
 *
 * Catatan: warna adalah field statis (bukan final) agar dapat diganti saat
 * tema berubah. Panel yang telah dibangun perlu dibangun ulang agar membaca
 * warna baru (lihat Dashboard.terapkanTema()).
 */
public final class Theme {

    private static boolean gelap = false;

    private static final Preferences PREFS =
        Preferences.userNodeForPackage(Theme.class);

    // ---- Warna utama (tidak berubah antar tema) ----
    public static Color PRIMARY      = new Color(15, 118, 110);   // teal aksen utama
    public static Color ACCENT       = new Color(14, 116, 144);   // biru-tombol utama #0E7490
    public static Color ACCENT_DK    = new Color(10, 82, 102);
    public static Color ACCENT_LT    = new Color(224, 242, 242);
    public static Color BORDER_FOCUS = new Color(15, 118, 110);

    // ---- Latar & permukaan (berubah antar tema) ----
    public static Color BG;
    public static Color CARD;
    public static Color BORDER;
    public static Color PRIMARY_LT;

    // ---- Teks ----
    public static Color TEXT;
    public static Color TEXT_MUTED;
    public static Color TEXT_LIGHT = Color.WHITE;

    // ---- Status (dipertahankan, dgn varian bg mengikuti tema) ----
    public static Color SUCCESS;
    public static Color SUCCESS_BG;
    public static Color WARNING;
    public static Color WARNING_BG;
    public static Color DANGER;
    public static Color DANGER_BG;
    public static Color INFO;
    public static Color INFO_BG;

    // ---- Sidebar ----
    public static Color SIDEBAR;
    public static Color SIDEBAR_SEL = ACCENT;
    public static Color SIDEBAR_TXT;

    // ---- Radius ----
    public static final int R_SM = 6;
    public static final int R_MD = 10;
    public static final int R_LG = 14;

    // ---- Tinggi kontrol seragam ----
    public static final int CTRL_H  = 40;
    public static final int CTRL_HS = 34;
    /** Tinggi baris tabel untuk tabel berbadge status (lebih lega). */
    public static final int BARIS_TINGGI = 42;

    // ---- Bayangan halus (digambar offset di balik kartu) ----
    public static Color SHADOW = new Color(0, 0, 0, 26);

    // ---- Spasi (grid 4px) ----
    public static final int S1 = 4;
    public static final int S2 = 8;
    public static final int S3 = 12;
    public static final int S4 = 16;
    public static final int S5 = 24;
    public static final int S6 = 32;

    // ---- Tipografi ----
    private static final String FAMILY = "SansSerif";
    public static final Font F_H1    = new Font(FAMILY, Font.BOLD, 28);
    public static final Font F_H2    = new Font(FAMILY, Font.BOLD, 20);
    public static final Font F_H3    = new Font(FAMILY, Font.BOLD, 16);
    public static final Font F_BODY  = new Font(FAMILY, Font.PLAIN, 14);
    public static final Font F_LABEL = new Font(FAMILY, Font.BOLD, 13);
    public static final Font F_SMALL = new Font(FAMILY, Font.PLAIN, 12);
    public static final Font F_BTN   = new Font(FAMILY, Font.BOLD, 14);
    public static final Font F_NUM   = new Font(FAMILY, Font.BOLD, 30);

    static {
        terang();          // tema awal
    }

    private Theme() { }

    /** Apakah tema gelap sedang aktif. */
    public static boolean isGelap() { return gelap; }

    /** Simpan pilihan tema ke preferensi pengguna. */
    public static void simpan() {
        PREFS.put("tema", gelap ? "gelap" : "terang");
    }

    /** Muat tema tersimpan; bawaan terang bila belum pernah disimpan. */
    public static void muat() {
        if ("gelap".equals(PREFS.get("tema", "terang"))) gelap(); else terang();
    }

    /**
     * Setel default Swing dari token tema. Dipanggil saat start dan setiap
     * tema berubah, sehingga seluruh dialog bawaan (JOptionPane, JDialog,
     * JTextField, JTable, ...) ikut bergaya aplikasi tanpa menyentuh
     * pemanggilnya.
     */
    public static void terapkanUIManager() {
        put("Panel.background", BG);
        put("Panel.foreground", TEXT);

        put("OptionPane.background", CARD);
        put("OptionPane.messageForeground", TEXT);
        put("OptionPane.messageFont", F_BODY);
        put("OptionPane.buttonFont", F_BTN);

        put("Label.background", BG);
        put("Label.foreground", TEXT);
        put("Label.font", F_BODY);

        put("Button.background", CARD);
        put("Button.foreground", TEXT);
        put("Button.font", F_BTN);

        put("TextField.background", CARD);
        put("TextField.foreground", TEXT);
        put("TextField.caretForeground", TEXT);
        put("TextField.font", F_BODY);
        put("TextField.border", BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        put("PasswordField.caretForeground", TEXT);
        put("PasswordField.font", F_BODY);

        put("ComboBox.background", CARD);
        put("ComboBox.foreground", TEXT);
        put("ComboBox.font", F_BODY);

        put("Table.background", CARD);
        put("Table.foreground", TEXT);
        put("Table.font", F_BODY);
        put("Table.selectionBackground", PRIMARY_LT);
        put("Table.selectionForeground", TEXT);

        put("TableHeader.background", BG);
        put("TableHeader.foreground", TEXT_MUTED);
        put("TableHeader.font", F_LABEL);

        put("ScrollBar.width", 12);
        put("ScrollBar.thumb", BORDER);
        put("ScrollBar.track", BG);
        put("ScrollPane.background", CARD);
        put("Viewport.background", CARD);

        put("ToolTip.background", PRIMARY);
        put("ToolTip.foreground", TEXT_LIGHT);
        put("ToolTip.font", F_SMALL);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));

        put("CheckBox.background", CARD);
        put("CheckBox.foreground", TEXT);
        put("CheckBox.font", F_BODY);
        put("RadioButton.background", CARD);
        put("RadioButton.foreground", TEXT);
        put("RadioButton.font", F_BODY);
        put("TabbedPane.background", BG);
        put("TabbedPane.foreground", TEXT);
        put("TabbedPane.font", F_BODY);
        put("TabbedPane.selected", CARD);
        put("TabbedPane.contentAreaColor", CARD);
        put("TabbedPane.focus", CARD);
        put("TabbedPane.highlight", BORDER);
        put("TabbedPane.light", CARD);
        put("TabbedPane.shadow", BORDER);
        put("TabbedPane.darkShadow", BORDER);
        put("Separator.foreground", BORDER);
        put("PopupMenu.background", CARD);
        put("PopupMenu.foreground", TEXT);
        put("MenuItem.background", CARD);
        put("MenuItem.foreground", TEXT);
        put("MenuItem.font", F_BODY);
    }

    private static void put(String key, Object nilai) {
        UIManager.put(key, nilai);
    }

    /** Terapkan tema terang. */
    public static void terang() {
        gelap = false;
        BG         = new Color(244, 246, 248);
        CARD       = Color.WHITE;
        BORDER     = new Color(226, 232, 240);
        PRIMARY_LT = new Color(224, 242, 242);
        TEXT       = new Color(17, 24, 39);
        TEXT_MUTED = new Color(107, 114, 128);
        SIDEBAR    = new Color(22, 32, 44);
        SIDEBAR_TXT = new Color(160, 174, 190);
        SUCCESS    = new Color(21, 128, 61);
        SUCCESS_BG = new Color(226, 244, 233);
        WARNING    = new Color(168, 105, 12);
        WARNING_BG = new Color(253, 243, 218);
        DANGER     = new Color(190, 40, 34);
        DANGER_BG  = new Color(252, 230, 227);
        INFO       = new Color(32, 90, 150);
        INFO_BG    = new Color(228, 240, 250);
        SHADOW     = new Color(30, 52, 66, 14);
        terapkanUIManager();
    }

    /** Terapkan tema gelap. */
    public static void gelap() {
        gelap = true;
        BG         = new Color(22, 30, 38);
        CARD       = new Color(32, 42, 52);
        BORDER     = new Color(52, 64, 76);
        PRIMARY_LT = new Color(44, 58, 70);
        TEXT       = new Color(232, 238, 242);
        TEXT_MUTED = new Color(150, 162, 174);
        SIDEBAR    = new Color(12, 18, 24);
        SIDEBAR_TXT = new Color(150, 162, 174);
        SUCCESS    = new Color(64, 178, 120);
        SUCCESS_BG = new Color(30, 58, 46);
        WARNING    = new Color(222, 158, 60);
        WARNING_BG = new Color(62, 48, 24);
        DANGER     = new Color(232, 96, 84);
        DANGER_BG  = new Color(66, 32, 30);
        INFO       = new Color(96, 158, 220);
        INFO_BG    = new Color(26, 42, 58);
        SHADOW     = new Color(0, 0, 0, 56);
        terapkanUIManager();
    }

    /** Ganti tema: bila sedang terang -> gelap, dan sebaliknya. Pilihan disimpan. */
    public static void toggle() {
        if (gelap) terang(); else gelap();
        simpan();
    }
}
