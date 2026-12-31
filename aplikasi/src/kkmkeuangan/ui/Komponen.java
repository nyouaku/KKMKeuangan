package kkmkeuangan.ui;

import java.math.BigDecimal;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BoxLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.border.Border;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import kkmkeuangan.util.FormatUtil;
import kkmkeuangan.util.Theme;

/** Komponen UI reusable. Semua panel memakai ini agar konsisten. */
public final class Komponen {

    private Komponen() { }

    // ================= KARTU =================

    /** Kartu dengan sudut membulat + border halus + bayangan halus di bawah. */
    public static JPanel kartu() {
        JPanel p = new JPanel(new BorderLayout(Theme.S2, Theme.S2)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                // bayangan halus di bawah kanan
                g2.setColor(Theme.SHADOW);
                g2.fillRoundRect(4, 4, getWidth() - 4, getHeight() - 4,
                                 Theme.R_MD, Theme.R_MD);
                g2.setColor(Theme.CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                                 Theme.R_MD, Theme.R_MD);
                g2.setColor(Theme.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                                 Theme.R_MD, Theme.R_MD);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(
            Theme.S4, Theme.S5, Theme.S4, Theme.S5));
        return p;
    }

    /** Kartu ringkasan besar: ikon + label + nilai besar + garis aksen kiri. */
    public static JPanel kartuStat(String label, String nilai, Color aksen, String ikon) {
        JPanel p = new JPanel(new BorderLayout(Theme.S3, Theme.S2)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.SHADOW);
                g2.fillRoundRect(4, 4, getWidth() - 4, getHeight() - 4,
                                 Theme.R_MD, Theme.R_MD);
                g2.setColor(Theme.CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                                 Theme.R_MD, Theme.R_MD);
                g2.setColor(Theme.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                                 Theme.R_MD, Theme.R_MD);
                g2.setColor(aksen);
                g2.fillRoundRect(0, Theme.S3, 6, getHeight() - Theme.S3 * 2, 6, 6);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(
            Theme.S5, Theme.S5 + 6, Theme.S5, Theme.S5));

        // baris atas: ikon dalam kotak berwarna + label
        JPanel atas = new JPanel(new BorderLayout(Theme.S3, 0));
        atas.setOpaque(false);
        JLabel ikonLbl = new JLabel(ikon, javax.swing.SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(aksen);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), Theme.R_MD, Theme.R_MD);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        ikonLbl.setFont(new Font("SansSerif", Font.PLAIN, 22));
        ikonLbl.setForeground(Theme.TEXT_LIGHT);
        ikonLbl.setPreferredSize(new Dimension(44, 44));
        ikonLbl.setOpaque(false);
        atas.add(ikonLbl, BorderLayout.WEST);
        JLabel l = new JLabel(label.toUpperCase());
        l.setFont(Theme.F_LABEL);
        l.setForeground(Theme.TEXT_MUTED);
        atas.add(l, BorderLayout.CENTER);

        JLabel v = new JLabel(nilai);
        v.setFont(Theme.F_NUM);
        v.setForeground(Theme.TEXT);

        p.add(atas, BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        p.setPreferredSize(new Dimension(280, 130));
        return p;
    }

    /** Kartu ringkasan tanpa ikon (fallback). */
    public static JPanel kartuStat(String label, String nilai, Color aksen) {
        return kartuStat(label, nilai, aksen, "•");
    }

    // ================= TOMBOL =================

    /** Tombol utama (aksen oranye) — micro-interaction hover + tekan. */
    public static JButton tombolUtama(String t) {
        return tombol(t, Theme.ACCENT, Theme.ACCENT_DK, Theme.TEXT_LIGHT, false);
    }

    /** Tombol sekunder (putih bergaris). */
    public static JButton tombolSekunder(String t) {
        return tombol(t, Theme.CARD, Theme.PRIMARY_LT, Theme.TEXT, true);
    }

    /** Tombol bahaya (merah) untuk hapus/tolak. */
    public static JButton tombolBahaya(String t) {
        return tombol(t, Theme.DANGER, Theme.DANGER.darker(), Theme.TEXT_LIGHT, false);
    }

    private static JButton tombol(String teks, Color dasar, Color hover,
                                  Color teksWarna, boolean bergaris) {
        JButton b = new JButton(teks) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                boolean tekan = getModel().isPressed();
                boolean lebih = getModel().isRollover();
                g2.setColor(tekan ? dasar.darker() : (lebih ? hover : dasar));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                                 Theme.R_MD, Theme.R_MD);
                if (bergaris) {
                    g2.setColor(Theme.BORDER);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                                     Theme.R_MD, Theme.R_MD);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(teksWarna);
        b.setFont(Theme.F_BTN);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        // lebar mengikuti teks agar label panjang tidak terpotong
        int teksPx = b.getFontMetrics(b.getFont()).stringWidth(teks);
        int lebar = Math.max(140, teksPx + 32);
        b.setPreferredSize(new Dimension(lebar, Theme.CTRL_H));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setToolTipText(teks);
        return b;
    }

    /** Tombol kecil (mis. kontrol tanggal). */
    public static JButton tombolKecil(String t) {
        JButton b = tombolSekunder(t);
        b.setPreferredSize(new Dimension(44, Theme.CTRL_HS));
        b.setFont(Theme.F_BTN);
        return b;
    }

    // ================= INPUT =================

    /** Input teks dengan border konsisten + placeholder. */
    public static JTextField input(String placeholder) {
        JTextField tf = new JTextField();
        tf.setFont(Theme.F_BODY);
        tf.setForeground(Theme.TEXT);
        tf.setBackground(Theme.CARD);
        Border base = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            BorderFactory.createEmptyBorder(9, 12, 9, 12));
        tf.setBorder(base);
        tf.putClientProperty("borderBase", base);
        tf.putClientProperty("borderFocus", BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER_FOCUS, 2),
            BorderFactory.createEmptyBorder(8, 11, 8, 11)));
        tf.setPreferredSize(new java.awt.Dimension(320, Theme.CTRL_H));
        tf.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) {
                tf.setBorder((Border) tf.getClientProperty("borderFocus"));
            }
            @Override public void focusLost(java.awt.event.FocusEvent e) {
                tf.setBorder((Border) tf.getClientProperty("borderBase"));
            }
        });
        if (placeholder != null && !placeholder.isEmpty()) {
            tf.putClientProperty("placeholder", placeholder);
            tf.setToolTipText(placeholder);
        }
        return tf;
    }

    // ================= NOMINAL RUPIAH =================

    /** Teks tampilan nominal: 1000000 menjadi "Rp. 1.000.000". */
    public static String teksRupiah(BigDecimal nilai) {
        if (nilai == null) return "";
        String angka = nilai.setScale(0, java.math.RoundingMode.HALF_UP).toPlainString();
        if (angka.equals("0")) return "Rp. 0";
        boolean negatif = angka.startsWith("-");
        if (negatif) angka = angka.substring(1);
        return (negatif ? "-Rp. " : "Rp. ") + FormatUtil.angka(Long.parseLong(angka));
    }

    /**
     * Format Rupiah otomatis saat mengetik pada kolom nominal:
     * ketikan "1000000" tampil "Rp. 1.000.000". Nilai murni diambil dengan
     * membuang selain angka, sehingga perhitungan dan penyimpanan tetap angka.
     */
    public static void formatRupiah(final JTextField tf) {
        if (tf == null || !(tf.getDocument() instanceof AbstractDocument)) return;
        ((AbstractDocument) tf.getDocument()).setDocumentFilter(new DocumentFilter() {
            private boolean sedang = false;

            private void rapikan(FilterBypass fb, int off, int len, String str, AttributeSet a)
                    throws BadLocationException {
                if (sedang) { super.replace(fb, off, len, str, a); return; }
                String lama = fb.getDocument().getText(0, fb.getDocument().getLength());
                String sisip = str == null ? "" : str;
                String baru = lama.substring(0, off) + sisip + lama.substring(off + len);
                String angka = baru.replaceAll("[^0-9]", "");
                int digitKiri = baru.substring(0, Math.min(off + sisip.length(), baru.length()))
                    .replaceAll("[^0-9]", "").length();
                String hasil = "";
                if (!angka.isEmpty()) {
                    String bersih = angka.replaceFirst("^0+(?!$)", "");
                    StringBuilder sb = new StringBuilder("Rp. ").append(bersih.charAt(0));
                    for (int i = 1; i < bersih.length(); i++) {
                        if ((bersih.length() - i) % 3 == 0) sb.append('.');
                        sb.append(bersih.charAt(i));
                    }
                    hasil = sb.toString();
                }
                if (!hasil.equals(lama)) {
                    sedang = true;
                    try { super.replace(fb, 0, lama.length(), hasil, null); }
                    finally { sedang = false; }
                }
                int pos = hasil.startsWith("Rp. ") ? 4 : 0;
                if (digitKiri > 0) {
                    int hit = 0;
                    pos = hasil.length();
                    for (int i = 0; i < hasil.length(); i++) {
                        if (Character.isDigit(hasil.charAt(i)) && ++hit == digitKiri) {
                            pos = i + 1;
                            break;
                        }
                    }
                }
                final int akhir = pos;
                javax.swing.SwingUtilities.invokeLater(() -> {
                    if (akhir <= tf.getDocument().getLength()) tf.setCaretPosition(akhir);
                });
            }

            @Override public void insertString(FilterBypass fb, int off, String str, AttributeSet a)
                    throws BadLocationException {
                rapikan(fb, off, 0, str, a);
            }

            @Override public void remove(FilterBypass fb, int off, int len)
                    throws BadLocationException {
                rapikan(fb, off, len, "", null);
            }

            @Override public void replace(FilterBypass fb, int off, int len, String str, AttributeSet a)
                    throws BadLocationException {
                rapikan(fb, off, len, str, a);
            }
        });
    }

    // ================= SIDEBAR =================

    /** Butir menu sidebar dengan ikon; terpilih diberi latar aksen. */
    /** Butir menu sidebar dengan ikon vektor (bukan emoji) + teks.
     *  terpilih diberi latar aksen; ikon mengikuti warna teks. */
    public static JButton sidebarItem(String teks, Ikon.Jenis jenis, boolean terpilih,
                                      boolean ciut) {
        Color warnaAwal = terpilih ? Theme.TEXT_LIGHT : Theme.SIDEBAR_TXT;
        Ikon ikon = new Ikon(jenis, warnaAwal);
        JButton b = new JButton(ciut ? "" : teks) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                boolean lebih = getModel().isRollover();
                boolean tekan = getModel().isPressed();
                if (terpilih) {
                    g2.setColor(Theme.SIDEBAR_SEL);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), Theme.R_MD, Theme.R_MD);
                } else if (tekan) {
                    g2.setColor(Theme.SIDEBAR_SEL.darker());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), Theme.R_MD, Theme.R_MD);
                } else if (lebih) {
                    g2.setColor(new Color(255, 255, 255, 18));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), Theme.R_MD, Theme.R_MD);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setIcon(ikon);
        b.setFont(terpilih ? Theme.F_BTN : Theme.F_BODY);
        b.setForeground(warnaAwal);
        b.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        b.setBorder(ciut
            ? BorderFactory.createEmptyBorder(12, 12, 12, 12)
            : BorderFactory.createEmptyBorder(12, 16, 12, 16));
        b.setToolTipText(teks);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        return b;
    }

    // ================= HEADER =================

    /** Header halaman: judul besar + subjudul. */
    public static JPanel header(String judul, String sub) {
        JPanel p = new JPanel(new BorderLayout(0, Theme.S2));
        p.setOpaque(false);
        JLabel j = new JLabel(judul);
        j.setFont(Theme.F_H1);
        j.setForeground(Theme.TEXT);
        JLabel s = new JLabel(sub);
        s.setFont(Theme.F_BODY);
        s.setForeground(Theme.TEXT_MUTED);
        p.add(j, BorderLayout.NORTH);
        p.add(s, BorderLayout.CENTER);
        return p;
    }

    /** Label kecil abu-abu. */
    public static JLabel kecil(String t) {
        JLabel l = new JLabel(t);
        l.setFont(Theme.F_SMALL);
        l.setForeground(Theme.TEXT_MUTED);
        return l;
    }

    /** Label field form. */
    public static JLabel label(String t) {
        JLabel l = new JLabel(t);
        l.setFont(Theme.F_LABEL);
        l.setForeground(Theme.TEXT_MUTED);
        return l;
    }

    // ================= BADGE STATUS =================

    /** Badge status berwarna sesuai status transaksi. */
    public static JLabel badgeStatus(String status) {
        String s = status == null ? "" : status.toLowerCase();
        Color bg;
        Color fg;
        if (s.contains("terverifikasi") || s.contains("disetujui")
                || s.contains("dibayar") || s.contains("aktif")) {
            bg = Theme.SUCCESS_BG; fg = Theme.SUCCESS;
        } else if (s.contains("ditolak") || s.contains("nonaktif")
                || s.contains("tutup")) {
            bg = Theme.DANGER_BG; fg = Theme.DANGER;
        } else if (s.contains("menunggu") || s.contains("draft")) {
            bg = Theme.WARNING_BG; fg = Theme.WARNING;
        } else {
            bg = Theme.INFO_BG; fg = Theme.INFO;
        }
        JLabel l = new JLabel(status == null ? "-" : status) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                                 Theme.R_SM, Theme.R_SM);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(Theme.F_SMALL);
        l.setForeground(fg);
        l.setOpaque(false);
        l.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        return l;
    }

    // ================= TABEL =================

    /** Renderer kolom status: menggambar badge berwarna di dalam sel tabel. */
    public static final class RendererBadge extends DefaultTableCellRenderer {
        @Override public java.awt.Component getTableCellRendererComponent(
                JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
            String status = v == null ? "" : v.toString();
            String kunci = warnaStatus(status);

            JLabel l = new JLabel(status, javax.swing.SwingConstants.CENTER) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                        RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(warnaLatar(kunci));
                    int tinggi = Math.min(24, getHeight() - 6);
                    int y = (getHeight() - tinggi) / 2;
                    g2.fillRoundRect(0, y, getWidth(), tinggi, Theme.R_SM, Theme.R_SM);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            l.setFont(Theme.F_SMALL);
            l.setForeground(warnaTeks(kunci));
            l.setOpaque(true);
            l.setBackground(sel ? tb.getSelectionBackground() : Theme.CARD);
            l.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
            return l;
        }
    }

    /**
     * Terjemahkan indeks baris tabel (tampilan) ke indeks model.
     * WAJIB dipakai sebelum membaca model.getValueAt(...) karena gayaTabel()
     * mengaktifkan pengurutan: setelah kolom di-sortir, indeks tampilan dan
     * indeks model berbeda.
     *
     * @param t     tabel
     * @param baris indeks baris seperti dikembalikan getSelectedRow()
     * @return indeks baris pada model
     */
    public static int barisModel(JTable t, int baris) {
        if (baris < 0) return -1;
        return t.convertRowIndexToModel(baris);
    }

    /** Pasang renderer badge pada kolom tertentu. */
    public static void rendererBadge(JTable t, int kolom) {
        t.getColumnModel().getColumn(kolom).setCellRenderer(new RendererBadge());
    }

    // ================= FILTER TABEL =================

    /**
     * Pasang kotak pencarian yang menyaring baris tabel pada semua kolom
     * (kecuali kolom yang disembunyikan). Mengembalikan field pencariannya
     * agar pemanggil bisa menaruhnya di toolbar.
     *
     * @param t tabel yang akan disaring
     * @return field pencarian (lebar sudah diatur)
     */
    public static JTextField pencarianTabel(JTable t) {
        final JTextField cari = input("Cari...");
        cari.setPreferredSize(new Dimension(220, Theme.CTRL_HS));
        cari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void terapkan() {
                String kunci = cari.getText().trim();
                if (kunci.isEmpty()) {
                    pasangFilter(t, "filterCari", null);
                    return;
                }
                String regex = "(?i)" + java.util.regex.Pattern.quote(kunci);
                pasangFilter(t, "filterCari", javax.swing.RowFilter.regexFilter(regex));
            }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { terapkan(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { terapkan(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { terapkan(); }
        });
        return cari;
    }

    /**
     * Sorter bersama untuk satu tabel: dibuat sekali, lalu dipakai ulang oleh
     * pencarianTabel() dan paginasi() supaya kedua filter tidak saling menimpa.
     */
    @SuppressWarnings("unchecked")
    private static javax.swing.table.TableRowSorter<javax.swing.table.TableModel>
            sorterUntuk(JTable t) {
        if (t.getRowSorter() instanceof javax.swing.table.TableRowSorter) {
            return (javax.swing.table.TableRowSorter<javax.swing.table.TableModel>)
                t.getRowSorter();
        }
        javax.swing.table.TableRowSorter<javax.swing.table.TableModel> s =
            new javax.swing.table.TableRowSorter<>(t.getModel());
        t.setRowSorter(s);
        return s;
    }

    /**
     * Pasang satu komponen filter (pencarian atau halaman) untuk tabel, lalu
     * gabungkan semua filter aktif dengan AND. Filter lama untuk kunci yang
     * sama ditimpa; nilai null menghapus filter itu.
     */
    @SuppressWarnings("unchecked")
    private static void pasangFilter(JTable t, String kunci,
                                     javax.swing.RowFilter<?, ?> filter) {
        t.putClientProperty(kunci, filter);
        // RowFilter<Object,Object> aman untuk semua TableRowSorter (M=TableModel, I=Integer)
        java.util.List<javax.swing.RowFilter<Object, Object>> semua =
            new java.util.ArrayList<>();
        for (String k : new String[]{"filterCari", "filterHalaman"}) {
            Object f = t.getClientProperty(k);
            if (f != null) semua.add((javax.swing.RowFilter<Object, Object>) f);
        }
        if (semua.isEmpty()) {
            sorterUntuk(t).setRowFilter(null);
        } else {
            sorterUntuk(t).setRowFilter(javax.swing.RowFilter.andFilter(semua));
        }
    }

    // ================= PAGINASI =================

    /**
     * Bar paginasi untuk tabel: tombol ‹ Sebelumnya, nomor halaman (aktif
     * beraksen), tombol Berikutnya ›, dan indikator "x / y".
     * Paginasi bekerja dengan memasang RowFilter pada sorter tabel.
     *
     * @param t tabel yang akan dipaginasi
     * @param perHalaman jumlah baris per halaman
     * @return panel paginasi (pasang di SOUTH kartu tabel)
     */
    public static JPanel paginasi(final JTable t, final int perHalaman) {
        final int[] halaman = {0};
        final javax.swing.JLabel lblNomor = new javax.swing.JLabel();
        final JButton prev = tombolPaginasi("<");
        final JButton next = tombolPaginasi(">");
        final javax.swing.JLabel lblTotal = kecil("");

        final boolean[] tertunda = {false};
        final Runnable terapkan = () -> {
            int total = t.getModel().getRowCount();
            int jmlHalaman = Math.max(1, (total + perHalaman - 1) / perHalaman);
            if (halaman[0] >= jmlHalaman) halaman[0] = jmlHalaman - 1;
            final int mulai = halaman[0] * perHalaman;
            pasangFilter(t, "filterHalaman",
                new javax.swing.RowFilter<Object, Object>() {
                    @Override public boolean include(
                            javax.swing.RowFilter.Entry<? extends Object, ? extends Object> e) {
                        // identifier = indeks baris pada model
                        Object id = e.getIdentifier();
                        int idx = id instanceof Integer ? (Integer) id : total;
                        return idx >= mulai && idx < mulai + perHalaman;
                    }
                });
            lblNomor.setText(String.valueOf(halaman[0] + 1));
            lblTotal.setText("dari " + jmlHalaman + "  ·  " + total + " data");
            prev.setEnabled(halaman[0] > 0);
            next.setEnabled(halaman[0] < jmlHalaman - 1);
        };

        // Perubahan model terjadi saat reload bisa berupa BANYAK event (satu per
        // addRow). Menyetel filter di tengah rantai event membuat JTable melukis
        // baris yang sudah tidak ada (ArrayIndexOutOfBounds di getValueAt).
        // Jadi: dengarkan sorter (1 event per batch) dan tunda ke akhir EDT.
        final Runnable tunda = () -> {
            if (tertunda[0]) return;
            tertunda[0] = true;
            javax.swing.SwingUtilities.invokeLater(() -> {
                tertunda[0] = false;
                terapkan.run();
            });
        };

        prev.addActionListener(e -> { if (halaman[0] > 0) { halaman[0]--; terapkan.run(); } });
        next.addActionListener(e -> { halaman[0]++; terapkan.run(); });
        t.getModel().addTableModelListener(e -> tunda.run());
        terapkan.run();

        JPanel p = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, Theme.S2, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(Theme.S2, 0, 0, 0));

        lblNomor.setFont(Theme.F_BTN);
        lblNomor.setForeground(Theme.ACCENT);
        lblNomor.setPreferredSize(new Dimension(28, 30));
        lblNomor.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        p.add(prev);
        p.add(lblNomor);
        p.add(next);
        p.add(lblTotal);
        return p;
    }

    /** Tombol kecil kotak untuk paginasi. */
    private static JButton tombolPaginasi(String teks) {
        JButton b = new JButton(teks);
        b.setFont(Theme.F_BTN);
        b.setForeground(Theme.TEXT);
        b.setBackground(Theme.CARD);
        b.setPreferredSize(new Dimension(30, 30));
        b.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ================= DIALOG SATU BARIS =================

    /**
     * Dialog input teks satu baris bergaya aplikasi — pengganti
     * JOptionPane.showInputDialog. Escape, klik X, dan Batal berarti null.
     *
     * @param induk   jendela pemilik (boleh null)
     * @param judul   judul dialog
     * @param pertanyaan teks pertanyaan di atas kolom isian
     * @param nilaiAwal teks yang sudah terisi (boleh null)
     * @return isi kolom, atau null bila dibatalkan
     */
    public static String inputDialog(java.awt.Window induk, String judul,
                                     String pertanyaan, String nilaiAwal) {
        final JTextField isian = input("");
        if (nilaiAwal != null) isian.setText(nilaiAwal);
        return tampilkanInput(induk, judul, pertanyaan, isian, "Simpan", "Batal",
            () -> isian.getText(), isian, isian);
    }

    /**
     * Dialog pilih satu nilai dari daftar (dropdown) — pengganti
     * JOptionPane.showInputDialog dengan opsi.
     *
     * @param pilihan daftar pilihan; item pertama terpilih awal
     * @return nilai terpilih, atau null bila dibatalkan
     */
    public static String pilihDialog(java.awt.Window induk, String judul,
                                     String pertanyaan, String[] pilihan) {
        final JComboBox<String> combo = new JComboBox<>(pilihan);
        combo.setFont(Theme.F_BODY);
        combo.setPreferredSize(new Dimension(320, 38));
        return tampilkanInput(induk, judul, pertanyaan, combo, "Buka", "Batal",
            () -> (String) combo.getSelectedItem(), combo, combo);
    }

    /**
     * Dialog kata sandi bergaya aplikasi (field tersensori).
     *
     * @return kata sandi, atau null bila dibatalkan
     */
    public static String inputSandiDialog(java.awt.Window induk, String judul,
                                          String pertanyaan) {
        final JPasswordField isian = new JPasswordField();
        isian.setFont(Theme.F_BODY);
        isian.setForeground(Theme.TEXT);
        isian.setBackground(Theme.CARD);
        isian.setCaretColor(Theme.TEXT);
        isian.setEchoChar('•');
        isian.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        isian.setPreferredSize(new Dimension(320, 38));
        return tampilkanInput(induk, judul, pertanyaan, isian, "Simpan", "Batal",
            () -> new String(isian.getPassword()), isian, isian);
    }

    /** Inti ketiga dialog di atas: susun bingkai, footer, Escape, dan fokus. */
    private static String tampilkanInput(java.awt.Window induk, String judul,
                                         String pertanyaan, JComponent isian,
                                         String teksOk, String teksBatal,
                                         java.util.function.Supplier<String> pembaca,
                                         JComponent fokus, JComponent pilihSemua) {
        final JDialog dialog = new JDialog(
            induk instanceof java.awt.Frame ? (java.awt.Frame) induk
                : induk instanceof java.awt.Dialog ? (java.awt.Dialog) induk : null,
            judul, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Theme.CARD);

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(Theme.F_H2);
        lblJudul.setForeground(Theme.TEXT);
        lblJudul.setBorder(BorderFactory.createEmptyBorder(
            Theme.S5, Theme.S5, Theme.S2, Theme.S5));
        dialog.add(lblJudul, BorderLayout.NORTH);

        JLabel lblTanya = new JLabel("<html><body style='width:380px'>"
            + (pertanyaan == null ? "" : pertanyaan.replace("\n", "<br>"))
            + "</body></html>");
        lblTanya.setFont(Theme.F_BODY);
        lblTanya.setForeground(Theme.TEXT_MUTED);
        lblTanya.setBorder(BorderFactory.createEmptyBorder(0, Theme.S5, Theme.S3, Theme.S5));

        JPanel tengah = new JPanel(new BorderLayout(0, Theme.S2));
        tengah.setOpaque(false);
        tengah.setBorder(BorderFactory.createEmptyBorder(0, Theme.S5, Theme.S4, Theme.S5));
        tengah.add(lblTanya, BorderLayout.NORTH);
        tengah.add(isian, BorderLayout.CENTER);
        dialog.add(tengah, BorderLayout.CENTER);

        final String[] hasil = {null};
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.S2, 0));
        foot.setOpaque(false);
        foot.setBorder(BorderFactory.createEmptyBorder(0, Theme.S5, Theme.S4, Theme.S5));
        JButton batal = tombolSekunder(teksBatal);
        JButton ok = tombolUtama(teksOk);
        batal.setPreferredSize(new Dimension(110, 40));
        ok.setPreferredSize(new Dimension(110, 40));
        batal.addActionListener(e -> dialog.dispose());
        ok.addActionListener(e -> { hasil[0] = pembaca.get(); dialog.dispose(); });
        foot.add(batal);
        foot.add(ok);
        dialog.add(foot, BorderLayout.SOUTH);

        dialog.getRootPane().setDefaultButton(ok);
        dialog.getRootPane().registerKeyboardAction(
            e -> dialog.dispose(),
            javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.pack();
        dialog.setMinimumSize(new Dimension(460, dialog.getHeight()));
        dialog.setLocationRelativeTo(induk);
        fokus.requestFocusInWindow();
        if (pilihSemua instanceof JTextField) ((JTextField) pilihSemua).selectAll();
        dialog.setVisible(true);
        return hasil[0];
    }

    /** Panel kartu pembungkus: sudut membulat + border halus. */
    public static final class RoundedPanel extends JPanel {
        private final Color latar;

        /** Bungkus satu komponen (mis. baris filter) dalam kartu membulat. */
        public RoundedPanel(java.awt.Component isi, Color latar) {
            super(new BorderLayout());
            this.latar = latar;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(
                Theme.S2, Theme.S3, Theme.S2, Theme.S3));
            add(isi, BorderLayout.CENTER);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(latar);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), Theme.R_MD, Theme.R_MD);
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                             Theme.R_MD, Theme.R_MD);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ================= METODE BAYAR SETORAN =================

    /**
     * Menentukan metode bayar dari rincian tunai + non-tunai.
     * Wajib "Campuran" bila kedua jalur terisi — nilai ini harus ikut
     * ditambahkan ke pilihan dropdown agar tidak diabaikan JComboBox.
     */
    public static String metodeBayarSetoran(BigDecimal tunai, BigDecimal nonTunai) {
        java.math.BigDecimal t = tunai == null ? java.math.BigDecimal.ZERO : tunai;
        java.math.BigDecimal n = nonTunai == null ? java.math.BigDecimal.ZERO : nonTunai;
        if (t.signum() == 0 && n.signum() == 0) return "Tunai";
        if (n.signum() == 0) return "Tunai";
        if (t.signum() == 0) return "QRIS";
        return "Campuran";
    }

    /**
     * Biarkan kolom mengisi lebar kartu (tidak ada ruang kosong di kanan
     * setelah kolom terakhir). Panggil setelah lebarKolom().
     */
    public static void kolomPenuh(JTable t) {
        t.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        t.setFillsViewportHeight(true);
    }

    /**
     * Sesuaikan lebar tiap kolom dengan isi terpanjang (sel/header) agar teks
     * tidak terpotong. Kolom tersembunyi (lebar 0) dilewati. Dipanggil ulang
     * setiap model tabel berubah.
     */
    public static void autoLebarKolom(JTable t) {
        javax.swing.table.TableColumnModel cm = t.getColumnModel();
        javax.swing.table.TableModel m = t.getModel();
        int[] awal = (int[]) t.getClientProperty("lebarAwalKolom");
        if (awal == null || awal.length != cm.getColumnCount()) {
            awal = new int[cm.getColumnCount()];
            for (int c = 0; c < cm.getColumnCount(); c++) awal[c] = cm.getColumn(c).getPreferredWidth();
            t.putClientProperty("lebarAwalKolom", awal);
        }
        for (int c = 0; c < cm.getColumnCount() && c < m.getColumnCount(); c++) {
            javax.swing.table.TableColumn kol = cm.getColumn(c);
            if (kol.getMaxWidth() == 0) continue;          // kolom disembunyikan
            int lebar = 40;
            Object head = kol.getHeaderValue();
            if (head != null) lebar = Math.max(lebar, t.getFontMetrics(Theme.F_LABEL)
                .stringWidth(head.toString()) + 30);
            for (int r = 0; r < m.getRowCount(); r++) {
                Object v = m.getValueAt(r, c);
                if (v == null) continue;
                lebar = Math.max(lebar, t.getFontMetrics(Theme.F_BODY)
                    .stringWidth(v.toString()) + 30);
            }
            kol.setPreferredWidth(Math.max(awal[c], Math.min(360, Math.max(60, lebar))));
        }
    }

    /** Tombol pintas pada panel/dialog: Enter = simpan, Escape = batal. */
    public static void pasangEnterEscape(javax.swing.JComponent akar,
                                         Runnable simpan, Runnable batal) {
        if (akar == null) return;
        if (simpan != null) {
            akar.getInputMap(javax.swing.JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ENTER, 0), "simpan");
            akar.getActionMap().put("simpan", new javax.swing.AbstractAction() {
                @Override public void actionPerformed(java.awt.event.ActionEvent e) { simpan.run(); }
            });
        }
        if (batal != null) {
            akar.getInputMap(javax.swing.JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0), "batal");
            akar.getActionMap().put("batal", new javax.swing.AbstractAction() {
                @Override public void actionPerformed(java.awt.event.ActionEvent e) { batal.run(); }
            });
        }
    }

    /** Tampilkan kursor tunggu selama pekerjaan DB berjalan lalu kembalikan. */
    public static void jalankanSibuk(java.awt.Component komponen, Runnable kerja) {
        if (komponen == null) { kerja.run(); return; }
        Cursor lama = komponen.getCursor();
        komponen.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        java.awt.Toolkit.getDefaultToolkit().sync();
        try { kerja.run(); } finally { komponen.setCursor(lama); }
    }

    /** Petunjuk format nominal Rupiah untuk tooltip kolom uang. */
    public static void pasangTooltipRupiah(JTextField tf) {
        if (tf != null) tf.setToolTipText("Ketik angka saja, mis. 1500000");
    }

    /**
     * Tetapkan lebar kolom secara eksplisit lalu matikan auto-resize, supaya
     * isi sel tidak terpotong. Tabel bisa di-scroll horizontal bila kurang.
     *
     * @param t       tabel
     * @param lebar   lebar tiap kolom, urut sesuai model
     */
    public static void lebarKolom(JTable t, int... lebar) {
        t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for (int i = 0; i < lebar.length && i < t.getColumnModel().getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
    }

    /** Kunci warna status: success / danger / warning / info. */
    private static String warnaStatus(String status) {
        String s = status == null ? "" : status.toLowerCase();
        if (s.contains("terverifikasi") || s.contains("disetujui")
                || s.contains("dibayar") || s.contains("aktif")) return "success";
        if (s.contains("ditolak") || s.contains("nonaktif")
                || s.contains("tutup")) return "danger";
        if (s.contains("menunggu") || s.contains("draft")) return "warning";
        return "info";
    }

    private static Color warnaLatar(String kunci) {
        switch (kunci) {
            case "success": return Theme.SUCCESS_BG;
            case "danger":  return Theme.DANGER_BG;
            case "warning": return Theme.WARNING_BG;
            default:        return Theme.INFO_BG;
        }
    }

    private static Color warnaTeks(String kunci) {
        switch (kunci) {
            case "success": return Theme.SUCCESS;
            case "danger":  return Theme.DANGER;
            case "warning": return Theme.WARNING;
            default:        return Theme.INFO;
        }
    }

    /** Menerapkan gaya konsisten pada tabel (header, baris, seleksi).
     *  Sekaligus mengaktifkan sortir dengan mengklik header kolom. */
    public static void gayaTabel(JTable t) {
        t.setRowHeight(Theme.CTRL_H);
        t.setFont(Theme.F_BODY);
        t.setBackground(Theme.CARD);
        t.setForeground(Theme.TEXT);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(Theme.BORDER);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(Theme.PRIMARY_LT);
        t.setSelectionForeground(Theme.TEXT);
        t.setFillsViewportHeight(true);
        t.setAutoCreateRowSorter(true);   // klik header utk sortir

        t.getTableHeader().setFont(Theme.F_LABEL);
        t.getTableHeader().setBackground(Theme.BG);
        t.getTableHeader().setForeground(Theme.TEXT_MUTED);
        t.getTableHeader().setBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, Theme.ACCENT));
        t.getTableHeader().setPreferredSize(new Dimension(0, Theme.CTRL_H + 4));
        t.getTableHeader().setReorderingAllowed(false);
        // indikator sortir: panah ▲/▼ pada kolom yang sedang aktif
        t.getTableHeader().setDefaultRenderer(new HeaderSortir(t.getTableHeader().getDefaultRenderer()));

        DefaultTableCellRenderer render = new DefaultTableCellRenderer() {
            @Override public java.awt.Component getTableCellRendererComponent(
                    JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                java.awt.Component cc = super.getTableCellRendererComponent(
                    tb, v, sel, foc, r, c);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                // baris genap sedikit lebih terang (zebra)
                if (!sel) cc.setBackground(r % 2 == 0 ? Theme.CARD
                    : new Color(Theme.CARD.getRed(), Theme.CARD.getGreen(),
                                Theme.CARD.getBlue(), 255));
                return cc;
            }
        };
        t.setDefaultRenderer(Object.class, render);
    }

    /** Renderer header yang menambahkan panah sortir pada kolom aktif. */
    private static final class HeaderSortir implements javax.swing.table.TableCellRenderer {
        private final javax.swing.table.TableCellRenderer dasar;
        HeaderSortir(javax.swing.table.TableCellRenderer dasar) { this.dasar = dasar; }

        @Override public java.awt.Component getTableCellRendererComponent(
                JTable tb, Object nilai, boolean sel, boolean fokus, int baris, int kolom) {
            java.awt.Component c = dasar.getTableCellRendererComponent(
                tb, nilai, sel, fokus, baris, kolom);
            String teks = nilai == null ? "" : nilai.toString();
            java.util.List<? extends javax.swing.RowSorter.SortKey> kunci =
                tb.getRowSorter() == null ? null : tb.getRowSorter().getSortKeys();
            if (kunci != null && !kunci.isEmpty()) {
                javax.swing.RowSorter.SortKey k = kunci.get(0);
                if (k.getColumn() == tb.convertColumnIndexToModel(kolom)) {
                    teks += k.getSortOrder() == javax.swing.SortOrder.ASCENDING ? "  ▲" : "  ▼";
                }
            }
            if (c instanceof JLabel) ((JLabel) c).setText(teks);
            return c;
        }
    }

    /** Bungkus tabel dalam scroll dengan border tipis.
     *  Bila tabel kosong, tampilkan empty state (ilustrasi + teks ajakan)
     *  di atas viewport; tabel tampil kembali saat ada baris. */
    public static JScrollPane scrollTabel(JTable t) {
        return scrollTabel(t, "Belum ada data",
            "Data yang ditambahkan akan tampil di sini.");
    }

    /**
     * Sama seperti {@link #scrollTabel(JTable)} dengan teks keadaan kosong
     * yang bisa disesuaikan per halaman agar mengarahkan pengguna.
     *
     * @param t     tabel
     * @param judul judul keadaan kosong
     * @param ket   keterangan / ajakan bertindak
     */
    public static JScrollPane scrollTabel(JTable t, String judul, String ket) {
        return scrollTabel(t, judul, ket, null, null);
    }

    /**
     * Seperti {@link #scrollTabel(JTable, String, String)}, ditambah tombol
     * tindakan di tengah keadaan kosong agar pengguna bisa langsung bertindak.
     *
     * @param labelAksi label tombol (null = tanpa tombol)
     * @param aksi      aksi tombol
     */
    public static JScrollPane scrollTabel(JTable t, String judul, String ket,
                                          String labelAksi, Runnable aksi) {
        gayaTabel(t);
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        sp.getViewport().setBackground(Theme.CARD);
        sp.getVerticalScrollBar().setUnitIncrement(16);

        // panel kosong: ikon vektor di atas dua baris teks
        JPanel kosong = new JPanel();
        kosong.setLayout(new javax.swing.BoxLayout(kosong, javax.swing.BoxLayout.Y_AXIS));
        kosong.setBackground(Theme.CARD);
        kosong.setOpaque(true);
        JLabel ikonKosong = new JLabel(new Ikon(Ikon.Jenis.ARSIP, 44, Theme.TEXT_MUTED));
        ikonKosong.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        ikonKosong.setBorder(BorderFactory.createEmptyBorder(Theme.S6, 0, Theme.S3, 0));
        JLabel judulKosong = new JLabel(judul);
        judulKosong.setFont(Theme.F_H3);
        judulKosong.setForeground(Theme.TEXT);
        judulKosong.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        JLabel ketKosong = new JLabel(ket);
        ketKosong.setFont(Theme.F_SMALL);
        ketKosong.setForeground(Theme.TEXT_MUTED);
        ketKosong.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        kosong.add(ikonKosong);
        kosong.add(judulKosong);
        kosong.add(ketKosong);
        if (labelAksi != null && aksi != null) {
            JButton bAksi = tombolUtama(labelAksi);
            bAksi.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
            bAksi.setMaximumSize(new Dimension(240, Theme.CTRL_H));
            bAksi.addActionListener(e -> aksi.run());
            JPanel bungkus = new JPanel();
            bungkus.setOpaque(false);
            bungkus.setLayout(new javax.swing.BoxLayout(bungkus, javax.swing.BoxLayout.X_AXIS));
            bungkus.setBorder(BorderFactory.createEmptyBorder(Theme.S4, 0, Theme.S6, 0));
            bungkus.add(javax.swing.Box.createHorizontalGlue());
            bungkus.add(bAksi);
            bungkus.add(javax.swing.Box.createHorizontalGlue());
            kosong.add(bungkus);
        }
        kosong.setVisible(false);
        // JViewport.add() menimpa view tabel — tukar view secara eksplisit
        // Ditunda ke akhir EDT: menukar viewport view di tengah rangkaian event
        // addRow membuat JTable melukis baris yang sudah hilang (AIOOBE).
        final boolean[] tertunda = {false};
        Runnable perbarui = () -> {
            if (tertunda[0]) return;
            tertunda[0] = true;
            javax.swing.SwingUtilities.invokeLater(() -> {
                tertunda[0] = false;
                boolean hampa = t.getRowCount() == 0;
                if (hampa && sp.getViewport().getView() != kosong) sp.setViewportView(kosong);
                else if (!hampa && sp.getViewport().getView() != t) sp.setViewportView(t);
                kosong.setVisible(hampa);
            });
        };
        t.getModel().addTableModelListener(e -> { autoLebarKolom(t); perbarui.run(); });
        autoLebarKolom(t);
        perbarui.run();
        return sp;
    }

    // ================= DEBOUNCE PENCARIAN =================

    /**
     * Tunda aksi sampai pengguna berhenti mengetik selama {@code jedaMs}.
     * Dipasang pada DocumentListener agar tidak menembak DB setiap ketikan.
     *
     * @param jedaMs milidetik tanpa ketikan sebelum aksi dijalankan
     * @param aksi   pekerjaan yang dijalankan
     * @return Runnable yang dipanggil dari setiap event dokumen
     */
    public static Runnable debounce(int jedaMs, Runnable aksi) {
        final javax.swing.Timer[] timer = new javax.swing.Timer[1];
        return () -> {
            if (timer[0] != null) timer[0].stop();
            timer[0] = new javax.swing.Timer(Math.max(50, jedaMs), e -> aksi.run());
            timer[0].setRepeats(false);
            timer[0].start();
        };
    }

    /** Pasang pencarian ber-debounce 300 ms pada sebuah field teks. */
    public static void cariLive(JTextField field, Runnable aksi) {
        final Runnable tunda = debounce(300, aksi);
        field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { tunda.run(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { tunda.run(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { tunda.run(); }
        });
    }

    // ================= INDIKATOR MEMUAT =================

    /**
     * Bar tipis di atas komponen yang berjalan selama pekerjaan berlangsung.
     * Dipakai bersama muatAsync(): sembunyikan saat selesai atau gagal.
     */
    public static final class BarMuat extends JPanel {
        private final javax.swing.Timer timer;
        private int posisi;
        private boolean aktif;

        public BarMuat() {
            setOpaque(true);
            setBackground(Theme.BORDER);
            setPreferredSize(new Dimension(0, 3));
            setVisible(false);
            timer = new javax.swing.Timer(16, e -> {
                posisi = (posisi + 12) % Math.max(1, getWidth() + 120);
                repaint();
            });
        }

        @Override protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            if (!aktif) return;
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                               RenderingHints.VALUE_ANTIALIAS_ON);
            int lebar = Math.max(60, getWidth() / 3);
            g.setColor(Theme.PRIMARY);
            g.fillRoundRect(posisi - 120, 0, lebar, getHeight(), getHeight(), getHeight());
            g.dispose();
        }

        /** Mulai animasi (dipanggil di EDT). */
        public void mulai() {
            aktif = true;
            posisi = 0;
            setVisible(true);
            timer.start();
        }

        /** Hentikan animasi dan sembunyikan bar. */
        public void selesai() {
            aktif = false;
            timer.stop();
            setVisible(false);
            repaint();
        }
    }

    // ================= TOMBOL AKSI PADA EMPTY STATE =================

    /**
     * Empty state dengan tombol aksi — pengguna bisa langsung bertindak dari
     * keadaan kosong tanpa mencari tombol di toolbar.
     *
     * @param judul      judul keadaan kosong
     * @param keterangan penjelasan singkat
     * @param labelAksi  label tombol (null = tanpa tombol)
     * @param aksi       aksi saat tombol ditekan
     */
    public static JPanel emptyStateAksi(String judul, String keterangan,
                                        String labelAksi, Runnable aksi) {
        JPanel p = emptyState(judul, keterangan);
        if (labelAksi == null || aksi == null) return p;

        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        // emptyState() membangun dengan GridBagLayout; bangun ulang isi agar
        // tombol berada tepat di bawah teks.
        p.removeAll();
        JLabel ikon = new JLabel(new Ikon(Ikon.Jenis.ARSIP, 56, Theme.TEXT_MUTED),
            javax.swing.SwingConstants.CENTER);
        ikon.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        ikon.setBorder(BorderFactory.createEmptyBorder(Theme.S6, 0, Theme.S3, 0));
        JLabel j = new JLabel(judul, javax.swing.SwingConstants.CENTER);
        j.setFont(Theme.F_H3);
        j.setForeground(Theme.TEXT);
        j.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        JLabel k = new JLabel(keterangan, javax.swing.SwingConstants.CENTER);
        k.setFont(Theme.F_SMALL);
        k.setForeground(Theme.TEXT_MUTED);
        k.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);

        JButton tombol = tombolUtama(labelAksi);
        tombol.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        tombol.setMaximumSize(new Dimension(240, Theme.CTRL_H));
        tombol.addActionListener(e -> aksi.run());
        JPanel bungkusTombol = new JPanel();
        bungkusTombol.setOpaque(false);
        bungkusTombol.setLayout(new BoxLayout(bungkusTombol, BoxLayout.X_AXIS));
        bungkusTombol.setBorder(BorderFactory.createEmptyBorder(Theme.S4, 0, Theme.S6, 0));
        bungkusTombol.add(javax.swing.Box.createHorizontalGlue());
        bungkusTombol.add(tombol);
        bungkusTombol.add(javax.swing.Box.createHorizontalGlue());

        p.add(ikon);
        p.add(j);
        p.add(k);
        p.add(bungkusTombol);
        return p;
    }

    /** Baris tombol aksi (kiri). */
    public static JPanel barisAksi(JComponent... komponen) {
        // WrapLayout: komponen pindah ke baris baru bila tidak muat, supaya
        // toolbar dengan banyak tombol + kotak cari tidak terpotong
        JPanel p = new JPanel(new WrapLayout(FlowLayout.LEFT, Theme.S2, Theme.S1));
        p.setOpaque(false);
        for (JComponent k : komponen) p.add(k);
        return p;
    }

    /**
     * FlowLayout yang membungkus ke baris berikutnya saat ruang habis.
     * Diadaptasi dari pola WrapLayout standar Swing.
     */
    public static final class WrapLayout extends FlowLayout {
        public WrapLayout(int align, int hgap, int vgap) { super(align, hgap, vgap); }

        @Override public java.awt.Dimension preferredLayoutSize(java.awt.Container target) {
            return tata(target, target.getWidth());
        }

        @Override public java.awt.Dimension minimumLayoutSize(java.awt.Container target) {
            java.awt.Dimension d = tata(target, target.getWidth());
            d.width = Math.min(d.width, target.getWidth());
            return d;
        }

        private java.awt.Dimension tata(java.awt.Container target, int lebar) {
            synchronized (target.getTreeLock()) {
                if (target.getParent() != null && target.getParent().getWidth() > 0) {
                    lebar = target.getParent().getWidth();
                } else if (lebar <= 0) lebar = target.getWidth();
                int lebarAcuan = lebar <= 0 ? Integer.MAX_VALUE : lebar;
                java.awt.Insets in = target.getInsets();
                int batas = lebarAcuan - (in.left + in.right + getHgap() * 2);
                java.awt.Dimension hasil = new java.awt.Dimension(0, 0);
                int barisLebar = 0, barisTinggi = 0;
                for (java.awt.Component c : target.getComponents()) {
                    if (!c.isVisible()) continue;
                    java.awt.Dimension d = c.getPreferredSize();
                    if (barisLebar + d.width > batas && barisLebar > 0) {
                        hasil.width = Math.max(hasil.width, barisLebar);
                        hasil.height += barisTinggi + getVgap();
                        barisLebar = 0;
                        barisTinggi = 0;
                    }
                    barisLebar += d.width + getHgap();
                    barisTinggi = Math.max(barisTinggi, d.height);
                }
                hasil.width = Math.max(hasil.width, barisLebar);
                hasil.height += barisTinggi;
                hasil.width += in.left + in.right + getHgap() * 2;
                hasil.height += in.top + in.bottom;
                return hasil;
            }
        }
    }

    /** Panel konten halaman dengan padding seragam. */
    public static JPanel halaman(String judul, String sub) {
        JPanel p = new JPanel(new BorderLayout(0, Theme.S4));
        p.setBackground(Theme.BG);
        p.setBorder(BorderFactory.createEmptyBorder(
            Theme.S5, Theme.S5, Theme.S5, Theme.S5));
        p.add(header(judul, sub), BorderLayout.NORTH);
        return p;
    }

    // ================= KARTU MODERN (dipakai semua halaman) =================

    /** Kartu putih rounded + border halus + bayangan tipis. */
    public static JPanel kartuModern(java.awt.LayoutManager lm) {
        JPanel card = new JPanel(lm) {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                   RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(Theme.SHADOW);
                g.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2,
                                Theme.R_MD, Theme.R_MD);
                g.setColor(Theme.CARD);
                g.fillRoundRect(0, 0, getWidth(), getHeight(),
                                Theme.R_MD, Theme.R_MD);
                g.setColor(Theme.BORDER);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                                Theme.R_MD, Theme.R_MD);
                g.dispose();
                super.paintComponent(g0);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(
            Theme.S3, Theme.S4, Theme.S3, Theme.S4));
        return card;
    }

    /** Judul kecil di dalam kartu. */
    public static JLabel judulKartu(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font("SansSerif", Font.BOLD, 15));
        l.setForeground(Theme.TEXT);
        return l;
    }

    // ================= PEMUATAN ASINKRON =================

    /**
     * Jalankan pekerjaan berat (query DB) di luar EDT agar jendela tidak beku,
     * lalu serahkan hasilnya kembali ke EDT.
     *
     * @param kerja    pekerjaan yang mengembalikan data (boleh melempar)
     * @param selesai dipanggil di EDT dengan hasil, atau null bila gagal
     * @param gagal    dipanggil di EDT dengan kesalahan (boleh null)
     */
    public static <T> void muatAsync(
            java.util.concurrent.Callable<T> kerja,
            java.util.function.Consumer<T> selesai,
            java.util.function.Consumer<Exception> gagal) {
        new javax.swing.SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return kerja.call(); }
            @Override protected void done() {
                try {
                    T hasil = get();
                    if (selesai != null) selesai.accept(hasil);
                } catch (Exception ex) {
                    Throwable sebab = ex.getCause() == null ? ex : ex.getCause();
                    if (gagal != null) {
                        gagal.accept(sebab instanceof Exception
                            ? (Exception) sebab : new Exception(sebab));
                    }
                }
            }
        }.execute();
    }

    // ================= PEMILIH TANGGAL =================

    /**
     * Pemilih tanggal dari tiga dropdown (hari / bulan / tahun) — tidak bisa
     * salah format seperti JTextField bebas.
     */
    public static final class PemilihTanggal extends JPanel {
        private final JComboBox<String> hari = new JComboBox<>();
        private final JComboBox<String> bulan = new JComboBox<>(
            new String[]{"Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
                         "Jul", "Agu", "Sep", "Okt", "Nov", "Des"});
        private final JComboBox<String> tahun = new JComboBox<>();

        public PemilihTanggal(java.time.LocalDate awal) {
            setLayout(new GridLayout(1, 3, Theme.S1, 0));
            setOpaque(false);
            int thn = java.time.LocalDate.now().getYear();
            for (int i = thn - 5; i <= thn + 2; i++) tahun.addItem(String.valueOf(i));
            for (JComboBox<String> c : new JComboBox[]{hari, bulan, tahun}) {
                c.setFont(Theme.F_BODY);
                c.setPreferredSize(new Dimension(72, Theme.CTRL_HS));
                c.setMinimumSize(new Dimension(50, Theme.CTRL_HS));
            }
            setPreferredSize(new Dimension(3 * 72 + 2 * Theme.S1, Theme.CTRL_HS));
            setMinimumSize(new Dimension(3 * 50 + 2 * Theme.S1, Theme.CTRL_HS));
            add(hari);
            add(bulan);
            add(tahun);
            bulan.addActionListener(e -> isiHari());
            tahun.addActionListener(e -> isiHari());
            setTanggal(awal == null ? java.time.LocalDate.now() : awal);
        }

        private void isiHari() {
            int lama = hari.getSelectedIndex();
            int hariMaks = java.time.YearMonth.of(getTahun(), getBulan()).lengthOfMonth();
            hari.removeAllItems();
            for (int i = 1; i <= hariMaks; i++) hari.addItem(String.valueOf(i));
            hari.setSelectedIndex(Math.min(Math.max(0, lama), hariMaks - 1));
        }

        public int getBulan() { return bulan.getSelectedIndex() + 1; }

        public int getTahun() {
            return Integer.parseInt(String.valueOf(tahun.getSelectedItem()));
        }

        public java.time.LocalDate getTanggal() {
            return java.time.LocalDate.of(getTahun(), getBulan(),
                Math.max(1, hari.getSelectedIndex() + 1));
        }

        public void setTanggal(java.time.LocalDate t) {
            if (t == null) return;
            tahun.setSelectedItem(String.valueOf(t.getYear()));
            bulan.setSelectedIndex(t.getMonthValue() - 1);
            hari.setSelectedIndex(t.getDayOfMonth() - 1);
        }

        /** Teks ISO untuk kompatibilitas kode lama: yyyy-MM-dd. */
        public String getTeks() { return getTanggal().toString(); }
    }

    // ================= PANEL SAMPING (FORM) =================

    /**
     * Kerangka panel samping kanan untuk form tambah/ubah — gaya yang sama
     * dengan panel input Transaksi.
     *
     * @param judul   judul panel
     * @param onTutup aksi tombol X (boleh null)
     * @return panel luar; isi form ditambahkan ke {@code isi} yang dikembalikan
     *         lewat {@link #isiPanelSamping(JPanel)}
     */
    public static JPanel panelSamping(String judul, Runnable onTutup) {
        JPanel luar = new JPanel(new BorderLayout());
        luar.setBackground(Theme.BG);
        luar.setPreferredSize(new Dimension(350, 0));
        luar.setBorder(BorderFactory.createEmptyBorder(
            Theme.S4, 0, Theme.S4, Theme.S4));

        JPanel kartu = kartuModern(new BorderLayout(0, Theme.S3));
        luar.add(kartu, BorderLayout.CENTER);

        JPanel head = new JPanel(new BorderLayout(Theme.S2, 0));
        head.setOpaque(false);
        head.add(judulKartu(judul), BorderLayout.WEST);
        if (onTutup != null) {
            JButton tutup = new JButton("X");
            tutup.setFont(Theme.F_BTN);
            tutup.setForeground(Theme.TEXT_MUTED);
            tutup.setContentAreaFilled(false);
            tutup.setBorderPainted(false);
            tutup.setFocusPainted(false);
            tutup.setCursor(new Cursor(Cursor.HAND_CURSOR));
            tutup.setToolTipText("Tutup panel");
            tutup.addActionListener(e -> onTutup.run());
            head.add(tutup, BorderLayout.EAST);
        }
        kartu.add(head, BorderLayout.NORTH);

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new javax.swing.BoxLayout(isi, javax.swing.BoxLayout.Y_AXIS));
        isi.putClientProperty("panelSamping", luar);
        kartu.add(isi, BorderLayout.CENTER);
        return luar;
    }

    /** Ambil kontainer isi dari panel hasil {@link #panelSamping}. */
    public static JPanel isiPanelSamping(JPanel luar) {
        JPanel kartu = (JPanel) luar.getComponent(0);
        for (java.awt.Component c : kartu.getComponents()) {
            if (c instanceof JPanel
                    && ((JPanel) c).getLayout() instanceof javax.swing.BoxLayout) {
                return (JPanel) c;
            }
        }
        return null;
    }

    /**
     * Pasang (atau tutup bila {@code baru == null}) panel samping pada jendela
     * utama Dashboard. Bila dipanggil di luar Dashboard, panel dibuka sebagai
     * dialog terpisah agar tetap berfungsi saat diuji.
     */
    public static void tampilkanPanelSamping(java.awt.Component konteks, JPanel baru) {
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(konteks);
        if (w instanceof kkmkeuangan.ui.Dashboard) {
            ((kkmkeuangan.ui.Dashboard) w).pasangPanelKanan(baru);
        } else if (baru != null && w != null) {
            javax.swing.JDialog dlg = new javax.swing.JDialog(w);
            dlg.setUndecorated(true);
            dlg.add(baru);
            dlg.pack();
            dlg.setLocationRelativeTo(w);
            dlg.setVisible(true);
        }
    }

    /** Satu baris field: label kecil di atas, input di bawah. */
    public static JPanel barisField(String label, JComponent input) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new javax.swing.BoxLayout(p, javax.swing.BoxLayout.Y_AXIS));
        p.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        JLabel l = kecil(label);
        l.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        input.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        p.add(l);
        p.add(javax.swing.Box.createVerticalStrut(Theme.S1));
        p.add(input);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        return p;
    }

    /** Kartu KPI: label kecil + angka besar + garis aksen kiri + persentase. */
    public static JPanel kartuKpi(String label, String nilai, Color aksen,
                                  String sub) {
        JPanel card = new JPanel(new BorderLayout(0, Theme.S2)) {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                   RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(Theme.SHADOW);
                g.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2,
                                Theme.R_MD, Theme.R_MD);
                g.setColor(Theme.CARD);
                g.fillRoundRect(0, 0, getWidth(), getHeight(),
                                Theme.R_MD, Theme.R_MD);
                g.setColor(aksen);
                g.fillRoundRect(0, 0, 4, getHeight(), 2, 2);
                g.dispose();
                super.paintComponent(g0);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(
            Theme.S3, Theme.S4, Theme.S3, Theme.S3));

        JLabel l = new JLabel(label);
        l.setFont(Theme.F_SMALL);
        l.setForeground(Theme.TEXT_MUTED);
        JLabel v = new JLabel(nilai);
        v.setFont(new Font("SansSerif", Font.BOLD, 19));
        v.setForeground(Theme.TEXT);
        JLabel s = kecil(sub == null ? "" : sub);

        JPanel bawah = new JPanel();
        bawah.setOpaque(false);
        bawah.setLayout(new javax.swing.BoxLayout(bawah, javax.swing.BoxLayout.Y_AXIS));
        v.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        s.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        bawah.add(v);
        bawah.add(s);

        card.add(l, BorderLayout.NORTH);
        card.add(bawah, BorderLayout.CENTER);
        return card;
    }

    /**
     * Pill filter horizontal. Mengembalikan panel; tombol aktif ditandai
     * dengan latar aksen teal dan teks putih.
     *
     * @param pilihan label tiap pill
     * @param awal    indeks pill aktif
     * @param aksi    dipanggil dengan indeks pill yang diklik
     */
    public static JPanel pillFilter(String[] pilihan, int awal,
                                    java.util.function.IntConsumer aksi) {
        JPanel p = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT,
                                                     Theme.S2, 0));
        p.setOpaque(false);
        final JButton[] tombol = new JButton[pilihan.length];
        for (int i = 0; i < pilihan.length; i++) {
            final int idx = i;
            JButton b = new JButton(pilihan[i]) {
                @Override protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0.create();
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                       RenderingHints.VALUE_ANTIALIAS_ON);
                    boolean aktif = Boolean.TRUE.equals(
                        getClientProperty("aktif"));
                    g.setColor(aktif ? Theme.PRIMARY : Theme.PRIMARY_LT);
                    g.fillRoundRect(0, 0, getWidth(), getHeight(),
                                    getHeight(), getHeight());
                    g.dispose();
                    super.paintComponent(g0);
                }
            };
            b.setFont(Theme.F_SMALL);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setContentAreaFilled(false);
            b.setOpaque(false);
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
            b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
            tombol[i] = b;
            b.addActionListener(e -> {
                for (JButton t : tombol) {
                    t.putClientProperty("aktif", t == b);
                    t.setForeground(t == b ? Color.WHITE : Theme.TEXT);
                    t.repaint();
                }
                aksi.accept(idx);
            });
            p.add(b);
        }
        tombol[Math.max(0, Math.min(awal, pilihan.length - 1))]
            .doClick(0);
        return p;
    }

    /** Terapkan perataan kanan untuk kolom tertentu (dipakai kolom nominal). */
    public static void rataKanan(JTable t, int kolom) {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        t.getColumnModel().getColumn(kolom).setCellRenderer(r);
    }

    /** GridBagConstraints default untuk form. */
    public static GridBagConstraints gbc() {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(Theme.S1, 0, Theme.S1, 0);
        return g;
    }

    /** Panel form dengan GridBagLayout dan padding. */
    public static JPanel panelForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.CARD);
        p.setBorder(BorderFactory.createEmptyBorder(
            Theme.S4, Theme.S5, Theme.S4, Theme.S5));
        return p;
    }

    // ================= ANIMASI TRANSISI =================

    /**
     * Animasi fade-in halus untuk panel: panel digambar dengan opasitas yang
     * naik dari 0 ke 1 dalam durasi singkat. Dipanggil setelah panel dipasang
     * agar perpindahan halaman terasa lebih halus.
     *
     * Karena JComponent tidak punya setAlpha (hanya Window yang punya), panel
     * dibungkus dalam PanelFade yang mengatur nilai alpha saat menggambar diri.
     *
     * @param panel    panel yang akan dianimasikan
     * @param durasiMs durasi total dalam milidetik (mis. 200)
     * @return panel pembungkus yang dipasang ke container
     */
    public static JPanel fadeIn(JComponent panel, int durasiMs) {
        final PanelFade pembungkus = new PanelFade(panel);
        final float langkah = 0.1f;
        final int jeda = Math.max(10, durasiMs / (int) (1f / langkah));
        final javax.swing.Timer timer = new javax.swing.Timer(jeda, null);
        timer.addActionListener(e -> {
            float a = pembungkus.alpha + langkah;
            if (a >= 1f) {
                pembungkus.alpha = 1f;
                timer.stop();
            } else {
                pembungkus.alpha = a;
            }
            pembungkus.repaint();
        });
        pembungkus.alpha = 0f;
        timer.start();
        return pembungkus;
    }

    // ================= ANIMASI PANEL SAMPING =================

    /**
     * Bungkus panel samping dengan animasi gulir-masuk: lebar tumbuh dari 0 ke
     * lebar tujuan sambil isinya memudar masuk. Pasang hasilnya — bukan panel
     * aslinya — ke BorderLayout.EAST.
     *
     * @param panel    panel samping (mis. hasil panelSamping())
     * @param durasiMs lama animasi (mis. 180)
     * @return pembungkus beranimasi
     */
    public static JComponent animasiMasukSamping(final JComponent panel, final int durasiMs) {
        final int lebarTujuan = panel.getPreferredSize().width > 0
            ? panel.getPreferredSize().width : 350;
        final int langkahMs = 16;                        // ~60 fps
        final int total = Math.max(1, durasiMs / langkahMs);
        final int[] frame = {0};

        final float[] alpha = {0f};
        final JPanel bungkus = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha[0]));
                super.paintComponent(g);
                g.dispose();
            }
        };
        bungkus.setOpaque(false);
        bungkus.add(panel, BorderLayout.CENTER);
        bungkus.setPreferredSize(new Dimension(0, 0));

        final javax.swing.Timer timer = new javax.swing.Timer(langkahMs, null);
        timer.addActionListener(e -> {
            frame[0]++;
            float t = Math.min(1f, frame[0] / (float) total);
            float eased = 1f - (1f - t) * (1f - t);      // ease-out kuadratik
            bungkus.setPreferredSize(new Dimension(Math.round(lebarTujuan * eased), 0));
            alpha[0] = Math.min(1f, eased * 1.4f);       // teks muncul sedikit lebih cepat
            java.awt.Container induk = bungkus.getParent();
            if (induk != null) { induk.revalidate(); induk.repaint(); }
            if (frame[0] >= total) {
                timer.stop();
                bungkus.setPreferredSize(new Dimension(lebarTujuan, 0));
                alpha[0] = 1f;
                if (induk != null) { induk.revalidate(); induk.repaint(); }
            }
        });
        timer.start();
        return bungkus;
    }

    /** Panel pembungkus yang menggambar isinya dengan nilai alpha tertentu. */
    private static final class PanelFade extends JPanel {
        float alpha = 1f;
        private final JComponent isi;

        PanelFade(JComponent isi) {
            super(new BorderLayout());
            this.isi = isi;
            setOpaque(false);
            add(isi, BorderLayout.CENTER);
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            super.paintComponent(g);
            g.dispose();
        }
    }

    // ================= TOAST (notifikasi kecil di pojok) =================

    /**
     * Notifikasi toast: kotak kecil di pojok kanan-bawah jendela induk yang
     * muncul lalu menghilang sendiri. Pengganti ringan JOptionPane untuk
     * pesan sukses/informasi.
     *
     * @param induk jendela pemilik (agar toast muncul di atasnya)
     * @param pesan teks yang ditampilkan
     * @param warna warna aksen kiri toast (mis. Theme.SUCCESS / Theme.DANGER)
     */
    public static void toast(java.awt.Window induk, String pesan, Color warna) {
        if (induk == null) return;
        final javax.swing.JWindow w = new javax.swing.JWindow(induk);
        w.setLayout(new BorderLayout());
        JPanel isi = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), Theme.R_MD, Theme.R_MD);
                g2.setColor(Theme.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                                 Theme.R_MD, Theme.R_MD);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        isi.setOpaque(false);
        isi.setBorder(BorderFactory.createEmptyBorder(Theme.S3, Theme.S4, Theme.S3, Theme.S5));
        JLabel bar = new JLabel(" ");
        bar.setOpaque(true);
        bar.setPreferredSize(new Dimension(5, 10));
        bar.setBackground(warna);
        isi.add(bar, BorderLayout.WEST);
        JLabel teks = new JLabel(pesan);
        teks.setFont(Theme.F_BODY);
        teks.setForeground(Theme.TEXT);
        teks.setBorder(BorderFactory.createEmptyBorder(0, Theme.S3, 0, 0));
        isi.add(teks, BorderLayout.CENTER);
        w.add(isi);
        w.setBackground(new Color(0, 0, 0, 0));

        w.pack();
        int margin = Theme.S5;
        int x = induk.getX() + induk.getWidth() - w.getWidth() - margin;
        int y = induk.getY() + induk.getHeight() - w.getHeight() - margin;
        final int xAkhir = Math.max(induk.getX() + margin, x);
        final int yAkhir = Math.max(induk.getY() + margin, y);

        // muncul dengan fade + geser naik 10 px
        w.setOpacity(0f);
        w.setLocation(xAkhir, yAkhir + 10);
        w.setVisible(true);
        final int[] frame = {0};
        final int total = 8;                      // 8 x 16 ms ≈ 130 ms
        final javax.swing.Timer masuk = new javax.swing.Timer(16, null);
        masuk.addActionListener(e -> {
            frame[0]++;
            float t = Math.min(1f, frame[0] / (float) total);
            float eased = 1f - (1f - t) * (1f - t);
            try { w.setOpacity(Math.max(0.05f, eased)); } catch (Exception ignored) { /* OS lama */ }
            w.setLocation(xAkhir, yAkhir + Math.round(10 * (1f - eased)));
            if (frame[0] >= total) {
                masuk.stop();
                try { w.setOpacity(1f); } catch (Exception ignored) { /* abaikan */ }
                w.setLocation(xAkhir, yAkhir);
            }
        });
        masuk.start();

        // memudar sebelum hilang, lalu dispose
        new javax.swing.Timer(2200, e -> {
            final int[] f2 = {0};
            final javax.swing.Timer keluar = new javax.swing.Timer(16, null);
            keluar.addActionListener(e2 -> {
                f2[0]++;
                float t = Math.min(1f, f2[0] / 8f);
                try { w.setOpacity(Math.max(0f, 1f - t)); } catch (Exception ignored) { }
                if (f2[0] >= 8) { keluar.stop(); w.dispose(); }
            });
            keluar.start();
        }).start();
    }

    /** Toast sukses (warna hijau). */
    public static void toastSukses(java.awt.Window induk, String pesan) {
        toast(induk, pesan, Theme.SUCCESS);
    }

    /** Toast merah non-modal untuk kegagalan (pengganti dialog blokir). */
    public static void toastGagal(java.awt.Window induk, String pesan) {
        toast(induk, pesan, Theme.DANGER);
    }

    // ================= EMPTY STATE =================

    /**
     * Panel "kosong" — ilustrasi ikon besar + teks ajakan, dipakai sebagai
     * pengganti tabel saat data belum ada.
     */
    public static JPanel emptyState(String judul, String keterangan) {
        JPanel p = new JPanel();
        p.setLayout(new java.awt.GridBagLayout());
        p.setBackground(Theme.CARD);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.fill = GridBagConstraints.HORIZONTAL;

        JLabel ikon = new JLabel(new Ikon(Ikon.Jenis.ARSIP, 56, Theme.TEXT_MUTED),
            javax.swing.SwingConstants.CENTER);
        gc.insets = new Insets(Theme.S6, 0, Theme.S3, 0);
        p.add(ikon, gc);

        JLabel j = new JLabel(judul, javax.swing.SwingConstants.CENTER);
        j.setFont(Theme.F_H3);
        j.setForeground(Theme.TEXT);
        gc.insets = new Insets(0, Theme.S6, Theme.S1, Theme.S6);
        p.add(j, gc);

        JLabel k = new JLabel(keterangan, javax.swing.SwingConstants.CENTER);
        k.setFont(Theme.F_SMALL);
        k.setForeground(Theme.TEXT_MUTED);
        gc.insets = new Insets(0, Theme.S6, Theme.S6, Theme.S6);
        p.add(k, gc);
        return p;
    }

    // ================= BREADCRUMB =================

    /** Breadcrumb: jejak lokasi halaman, mis. "Beranda  ›  Transaksi  ›  Koreksi". */
    public static JLabel breadcrumb(String... tahap) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tahap.length; i++) {
            sb.append(tahap[i]);
            if (i < tahap.length - 1) sb.append("   ›   ");
        }
        JLabel l = new JLabel(sb.toString());
        l.setFont(Theme.F_SMALL);
        l.setForeground(Theme.TEXT_MUTED);
        return l;
    }

    // ================= PROGRESS BAR =================

    /** Progress bar dengan gaya aplikasi (warna aksen, sudut membulat). */
    public static javax.swing.JProgressBar progressBar(int minimum, int maksimum, Color warna) {
        javax.swing.JProgressBar pb = new javax.swing.JProgressBar(minimum, maksimum);
        pb.setStringPainted(true);
        pb.setFont(Theme.F_SMALL);
        pb.setForeground(Color.WHITE);
        pb.setBackground(Theme.BG);
        pb.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        pb.setPreferredSize(new Dimension(220, 20));
        pb.setUI(new javax.swing.plaf.basic.BasicProgressBarUI() {
            @Override protected void paintDeterminate(Graphics g, javax.swing.JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                int w = c.getWidth(), h = c.getHeight();
                g2.setColor(Theme.BG);
                g2.fillRoundRect(0, 0, w, h, Theme.R_SM, Theme.R_SM);
                double persen = (double) (pb.getValue() - pb.getMinimum())
                              / (pb.getMaximum() - pb.getMinimum());
                int lebarIsi = (int) (w * Math.max(0, Math.min(1, persen)));
                if (lebarIsi > 0) {
                    g2.setColor(warna);
                    g2.fillRoundRect(0, 0, lebarIsi, h, Theme.R_SM, Theme.R_SM);
                }
                g2.dispose();
                // teks persen
                String teks = pb.getString();
                g.setColor(pb.getForeground());
                g.setFont(pb.getFont());
                java.awt.FontMetrics fm = g.getFontMetrics();
                int tx = (w - fm.stringWidth(teks)) / 2;
                int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
                g.drawString(teks, tx, ty);
            }
        });
        return pb;
    }

    // ================= FORM DIALOG =================

    /**
     * Dialog form modern — pengganti JOptionPane.showConfirmDialog.
     * Menampilkan field berlabel dengan spacing rapi + pesan validasi inline.
     *
     * Pemakaian:
     * <pre>
     * FormDialog fd = new FormDialog(induk, "Tambah Gerai");
     * JTextField nama = fd.field("Nama gerai");
     * JComboBox&lt;String&gt; tipe = fd.pilih("Tipe", new String[]{"Aset","Beban"});
     * fd.pesan("Kode wajib diisi");            // tampilkan error inline
     * if (fd.tampilkan()) { ... baca field ... }
     * </pre>
     */
    public static final class FormDialog {

        private final JDialog dialog;
        private final JPanel body;
        private final GridBagConstraints g;
        private final JLabel lblPesan;
        private Runnable onSimpan;
        private boolean ok = false;

        public FormDialog(java.awt.Window induk, String judul) {
            this(induk, judul, 560);
        }

        public FormDialog(java.awt.Window induk, String judul, int lebar) {
            dialog = new JDialog(induk, judul, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
            dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            dialog.setMinimumSize(new java.awt.Dimension(480, 320));
            dialog.setSize(lebar, 200);
            dialog.setLocationRelativeTo(induk);
            dialog.setLayout(new BorderLayout());
            dialog.getContentPane().setBackground(Theme.BG);

            // header
            JPanel head = new JPanel(new BorderLayout());
            head.setBackground(Theme.CARD);
            head.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
            JLabel judulLbl = new JLabel(judul);
            judulLbl.setFont(Theme.F_H2);
            judulLbl.setForeground(Theme.TEXT);
            head.setBorder(BorderFactory.createCompoundBorder(
                head.getBorder(),
                BorderFactory.createEmptyBorder(Theme.S4, Theme.S5, Theme.S4, Theme.S5)));
            head.add(judulLbl, BorderLayout.CENTER);
            dialog.add(head, BorderLayout.NORTH);

            // body form
            body = new JPanel(new GridBagLayout());
            body.setBackground(Theme.CARD);
            body.setBorder(BorderFactory.createEmptyBorder(Theme.S5, Theme.S5, Theme.S5, Theme.S5));
            g = new GridBagConstraints();
            g.gridx = 0; g.weightx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            g.insets = new Insets(Theme.S2, 0, Theme.S2, 0);

            // pesan validasi (inline, sembunyi awalnya)
            lblPesan = new JLabel(" ");
            lblPesan.setFont(Theme.F_SMALL);
            lblPesan.setForeground(Theme.DANGER);
            lblPesan.setOpaque(true);
            lblPesan.setBackground(Theme.DANGER_BG);
            lblPesan.setBorder(BorderFactory.createEmptyBorder(Theme.S2, Theme.S3, Theme.S2, Theme.S3));
            lblPesan.setVisible(false);

            dialog.add(new JScrollPane(body) {
                { setBorder(null); getViewport().setBackground(Theme.CARD); }
            }, BorderLayout.CENTER);

            // footer tombol
            JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.S2, 0));
            foot.setBackground(Theme.CARD);
            foot.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(Theme.S3, Theme.S5, Theme.S4, Theme.S5)));
            JButton batal = tombolSekunder("Batal");
            JButton simpan = tombolUtama("Simpan");
            batal.addActionListener(e -> { ok = false; dialog.dispose(); });
            simpan.addActionListener(e -> {
                if (onSimpan != null) {
                    try {
                        onSimpan.run();          // lempar ValidasiGagal utk mencegah tutup
                    } catch (ValidasiGagal ex) {
                        return;                  // tetap buka, biarkan pengguna memperbaiki
                    }
                }
                ok = true;
                dialog.dispose();
            });
            foot.add(batal);
            foot.add(simpan);
            dialog.add(foot, BorderLayout.SOUTH);
            dialog.getRootPane().setDefaultButton(simpan);
            dialog.getRootPane().registerKeyboardAction(e -> { ok = false; dialog.dispose(); },
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        }

        /** Tambah baris label + komponen ke form. */
        public JComponent baris(String label, JComponent komponen) {
            JPanel w = new JPanel(new BorderLayout(0, Theme.S1));
            w.setOpaque(false);
            w.add(label(label), BorderLayout.NORTH);
            w.add(komponen, BorderLayout.CENTER);
            g.gridy++;
            body.add(w, g);
            return komponen;
        }

        /** Field teks berlabel. */
        public JTextField field(String label) {
            return (JTextField) baris(label, input(""));
        }

        /** Field teks berlabel dengan nilai awal. */
        public JTextField field(String label, String nilaiAwal) {
            JTextField tf = input("");
            tf.setText(nilaiAwal == null ? "" : nilaiAwal);
            return (JTextField) baris(label, tf);
        }

        /** Dropdown berlabel. */
        public <T> JComboBox<T> pilih(String label, T[] pilihan) {
            JComboBox<T> cb = new JComboBox<>(pilihan);
            cb.setFont(Theme.F_BODY);
            cb.setPreferredSize(new java.awt.Dimension(320, 38));
            baris(label, cb);
            return cb;
        }

        /** Tampilkan pesan error inline di bawah field terakhir. */
        public void pesan(String teks) {
            lblPesan.setText(teks);
            if (!lblPesan.isVisible()) {
                JPanel w = new JPanel(new BorderLayout());
                w.setOpaque(false);
                w.add(lblPesan, BorderLayout.CENTER);
                g.gridy++;
                g.insets = new Insets(Theme.S3, 0, 0, 0);
                body.add(w, g);
                g.insets = new Insets(Theme.S2, 0, Theme.S2, 0);
                lblPesan.setVisible(true);
                dialog.revalidate();
                dialog.setSize(dialog.getWidth(), dialog.getHeight() + 40);
            }
        }

        /** Sembunyikan pesan error. */
        public void bersihkanPesan() { lblPesan.setVisible(false); }

        /** Daftarkan aksi saat tombol Simpan ditekan.
         *  Lempar ValidasiGagal untuk mencegah dialog tertutup. */
        public void saatSimpan(Runnable aksi) { onSimpan = aksi; }

        /** Tampilkan dialog. Tinggi menyesuaikan jumlah field, lebar tetap.
         *  Return true bila pengguna berhasil menyimpan. */
        public boolean tampilkan() {
            int lebar = dialog.getWidth();                    // kunci lebar
            dialog.pack();                                    // ukur tinggi sesuai isi
            int tinggiIsi = dialog.getPreferredSize().height;
            int tinggi = Math.max(320, Math.min(720, tinggiIsi));
            dialog.setSize(lebar, tinggi);
            dialog.setLocationRelativeTo(dialog.getOwner()); // re-center setelah resize
            dialog.setVisible(true);
            return ok;
        }

        /** Jendela dialog (untuk pesan error modal lain). */
        public JDialog jendela() { return dialog; }
    }

    /** Sinyal: validasi gagal, jangan tutup dialog. */
    public static final class ValidasiGagal extends RuntimeException {
        public ValidasiGagal(String pesan) { super(pesan); }
        public ValidasiGagal(String pesan, Throwable sebab) { super(pesan, sebab); }
    }

    // ================= KONFIRMASI =================

    /**
     * Dialog konfirmasi bergaya aplikasi — pengganti JOptionPane.showConfirmDialog.
     * Escape, klik X, dan tombol Batal semuanya berarti "tidak".
     *
     * @param induk   jendela pemilik (boleh null)
     * @param judul   judul dialog
     * @param pesan   isi pesan (teks biasa, dibungkus otomatis)
     * @param teksYa  label tombol persetujuan
     * @param teksBatal label tombol pembatalan
     * @param bahaya  true = tombol Ya berwarna merah (aksi destruktif)
     * @return true hanya bila tombol Ya ditekan
     */
    public static boolean konfirmasi(java.awt.Window induk, String judul, String pesan,
                                     String teksYa, String teksBatal, boolean bahaya) {
        final JDialog dialog = new JDialog(
            induk instanceof java.awt.Frame ? (java.awt.Frame) induk
                : induk instanceof java.awt.Dialog ? (java.awt.Dialog) induk : null,
            judul, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Theme.CARD);

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(Theme.F_H2);
        lblJudul.setForeground(Theme.TEXT);
        lblJudul.setBorder(BorderFactory.createEmptyBorder(
            Theme.S5, Theme.S5, Theme.S2, Theme.S5));
        dialog.add(lblJudul, BorderLayout.NORTH);

        JLabel lblPesan = new JLabel("<html><body style='width:380px'>"
            + pesan.replace("\n", "<br>") + "</body></html>");
        lblPesan.setFont(Theme.F_BODY);
        lblPesan.setForeground(Theme.TEXT_MUTED);
        lblPesan.setBorder(BorderFactory.createEmptyBorder(
            0, Theme.S5, Theme.S4, Theme.S5));
        dialog.add(lblPesan, BorderLayout.CENTER);

        final boolean[] hasil = {false};
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.S2, 0));
        foot.setOpaque(false);
        foot.setBorder(BorderFactory.createEmptyBorder(0, Theme.S5, Theme.S4, Theme.S5));
        JButton batal = tombolSekunder(teksBatal);
        JButton ya = bahaya ? tombolBahaya(teksYa) : tombolUtama(teksYa);
        batal.setPreferredSize(new Dimension(110, 40));
        ya.setPreferredSize(new Dimension(110, 40));
        batal.addActionListener(e -> dialog.dispose());
        ya.addActionListener(e -> { hasil[0] = true; dialog.dispose(); });
        foot.add(batal);
        foot.add(ya);
        dialog.add(foot, BorderLayout.SOUTH);

        dialog.getRootPane().setDefaultButton(ya);
        dialog.getRootPane().registerKeyboardAction(
            e -> dialog.dispose(),
            javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.pack();
        dialog.setMinimumSize(new Dimension(Math.max(440, dialog.getWidth()),
                                            dialog.getHeight()));
        dialog.setLocationRelativeTo(induk);
        // fokus awal di Batal: Enter tidak sengaja tidak menghapus data
        batal.requestFocusInWindow();
        dialog.setVisible(true);
        return hasil[0];
    }
}
