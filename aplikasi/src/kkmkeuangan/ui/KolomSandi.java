package kkmkeuangan.ui;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import kkmkeuangan.util.Theme;

/**
 * Field kata sandi dengan tombol ikon mata untuk menampilkan/menyembunyikan
 * isi field. Dipakai di layar login dan dialog reset sandi.
 */
public class KolomSandi extends JPanel {

    private static final char TERSEMBUNYI = '•';

    private final JPasswordField field = new JPasswordField();
    private final JButton tombol = new JButton();

    public KolomSandi(int kolom) {
        super(new BorderLayout(0, 0));
        setOpaque(false);

        field.setColumns(kolom);
        field.setFont(Theme.F_BODY);
        field.setForeground(Theme.TEXT);
        field.setBackground(Theme.CARD);
        field.setCaretColor(Theme.TEXT);
        field.setEchoChar(TERSEMBUNYI);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            BorderFactory.createEmptyBorder(9, 12, 9, 36)));
        field.setPreferredSize(new Dimension(320, 38));
        add(field, BorderLayout.CENTER);

        tombol.setContentAreaFilled(false);
        tombol.setBorderPainted(false);
        tombol.setFocusPainted(false);
        tombol.setOpaque(false);
        tombol.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tombol.setPreferredSize(new Dimension(34, 34));
        tombol.setIcon(new Ikon(Ikon.Jenis.MATA, 18, Theme.TEXT_MUTED));
        tombol.setToolTipText("Tampilkan kata sandi");
        tombol.addActionListener(e -> tampilkanSandi(field.getEchoChar() != 0));

        // tombol ditumpuk di atas field agar tidak memakan lebar layout
        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setOpaque(false);
        kanan.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        kanan.add(tombol, BorderLayout.CENTER);
        add(kanan, BorderLayout.EAST);
    }

    /** true = kata sandi terlihat. */
    public void tampilkanSandi(boolean lihat) {
        field.setEchoChar(lihat ? (char) 0 : TERSEMBUNYI);
        tombol.setIcon(new Ikon(lihat ? Ikon.Jenis.MATA_CORET : Ikon.Jenis.MATA,
                                18, Theme.TEXT_MUTED));
        tombol.setToolTipText(lihat ? "Sembunyikan kata sandi" : "Tampilkan kata sandi");
    }

    public JPasswordField field() { return field; }

    public String teks() { return new String(field.getPassword()); }

    public void setText(String teks) { field.setText(teks); }

    public void fokus() { field.requestFocusInWindow(); }

    public void tambahAksiEnter(java.awt.event.ActionListener aksi) {
        field.addActionListener(aksi);
    }
}
