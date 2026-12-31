package kkmkeuangan.ui;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;

/**
 * Render layar ke PNG untuk pemeriksaan visual manual.
 * Pakai: java -cp .tmpbuild kkmkeuangan.ui.RenderPanel [login|dbmati|sandi|ikon|keluar]
 */
public class RenderPanel {

    public static void main(String[] args) throws Exception {
        String mode = args.length > 0 ? args[0] : "login";
        String nama;
        int w = 900, h = 560;
        switch (mode) {
            case "dbmati": nama = "login-dbmati"; break;
            case "sandi":  nama = "kolomsandi"; w = 420; h = 160; break;
            case "ikon":   nama = "ikon"; w = 300; h = 90; break;
            case "keluar": nama = "konfirmasi"; w = 520; h = 260; break;
            case "transaksi":
            case "verifikasi":
            case "setoran":
            case "master":
            case "dashboard":
            case "penggajian":
            case "laporan":
            case "anggaran":
            case "rekonsiliasi":
            case "audit":
            case "pengguna":
                nama = mode; w = 1200; h = 800; break;
            default:       nama = "login";
        }
        final BufferedImage[] buf = {null};
        final int fw = w, fh = h;
        SwingUtilities.invokeAndWait(() -> {
            try {
                java.awt.Component isi;
                java.awt.Window win = null;
                if ("sandi".equals(mode)) {
                    KolomSandi ks = new KolomSandi(24);
                    ks.setText("rahasia123");
                    ks.field().setEnabled(true);
                    javax.swing.JPanel p = new javax.swing.JPanel(
                        new java.awt.BorderLayout(0, 10));
                    p.setBackground(kkmkeuangan.util.Theme.CARD);
                    p.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));
                    p.add(new javax.swing.JLabel("Password (terlihat)"), java.awt.BorderLayout.NORTH);
                    p.add(ks, java.awt.BorderLayout.CENTER);
                    ks.tampilkanSandi(true);
                    javax.swing.JDialog d = new javax.swing.JDialog();
                    d.setContentPane(p);
                    d.setSize(fw, fh);
                    win = d;
                    isi = d;
                } else if ("ikon".equals(mode)) {
                    javax.swing.JPanel p = new javax.swing.JPanel(
                        new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 16, 16));
                    p.setBackground(kkmkeuangan.util.Theme.CARD);
                    for (Ikon.Jenis j : new Ikon.Jenis[]{Ikon.Jenis.MATA,
                            Ikon.Jenis.MATA_CORET, Ikon.Jenis.KOPI, Ikon.Jenis.ARSIP}) {
                        p.add(new javax.swing.JLabel(new Ikon(j, 32,
                            kkmkeuangan.util.Theme.TEXT)));
                    }
                    javax.swing.JDialog d = new javax.swing.JDialog();
                    d.setContentPane(p);
                    d.setSize(fw, fh);
                    win = d;
                    isi = d;
                } else if ("setoran".equals(mode)) {
                    kkmkeuangan.model.Pengguna p =
                        new kkmkeuangan.dao.PenggunaDAO().cariByUsername("kgjakarta");
                    javax.swing.JFrame induk = new javax.swing.JFrame();
                    induk.setSize(fw, fh);
                    kkmkeuangan.ui.DialogTransaksi dt =
                        new kkmkeuangan.ui.DialogTransaksi(
                            new kkmkeuangan.dao.TransaksiDAO(), p, true, null);
                    javax.swing.JDialog d = dt.bangun(induk);
                    d.setSize(fw, fh);
                    win = d;
                    isi = d;
                } else if ("transaksi".equals(mode) || "verifikasi".equals(mode)
                        || "master".equals(mode) || "dashboard".equals(mode)
                        || "penggajian".equals(mode) || "laporan".equals(mode)
                        || "anggaran".equals(mode) || "rekonsiliasi".equals(mode)
                        || "audit".equals(mode) || "pengguna".equals(mode)) {
                    kkmkeuangan.model.Pengguna p =
                        new kkmkeuangan.dao.PenggunaDAO().cariByUsername("aditya");
                    Dashboard d = new Dashboard(p);
                    d.setSize(fw, fh);
                    win = d;
                    isi = d;
                    d.bukaMenu("transaksi".equals(mode) ? "Transaksi"
                        : "verifikasi".equals(mode) ? "Verifikasi"
                        : "master".equals(mode) ? "Master Data"
                        : "dashboard".equals(mode) ? "Dashboard"
                        : "penggajian".equals(mode) ? "Penggajian"
                        : "laporan".equals(mode) ? "Laporan"
                        : "anggaran".equals(mode) ? "Anggaran"
                        : "rekonsiliasi".equals(mode) ? "Rekonsiliasi"
                        : "pengguna".equals(mode) ? "Master Data" : "Audit");
                    if ("pengguna".equals(mode)) {
                        // tab Master Data berupa tombol biasa; klik yang berlabel Pengguna
                        for (java.awt.Component c : semua(d.getContentPane())) {
                            if (c instanceof javax.swing.AbstractButton
                                    && "Pengguna".equals(((javax.swing.AbstractButton) c).getText())) {
                                ((javax.swing.AbstractButton) c).doClick(0);
                                break;
                            }
                        }
                    }
                } else {
                    Main m = new Main("dbmati".equals(mode));
                    m.setSize(fw, fh);
                    win = m;
                    isi = m;
                    if ("dbmati".equals(mode)) {
                        m.isiLoginUntukUji("aditya", "salah");
                        m.tampilkanPesanUji("Gagal terhubung basis data: "
                            + "Communications link failure");
                    }
                }
                win.setLocationRelativeTo(null);
                win.pack();
                win.setSize(fw, fh);
                if (win instanceof javax.swing.JDialog) {
                    // dialog modal: setVisible akan memblokir EDT, cukup beri peer
                    win.addNotify();
                } else {
                    win.setVisible(true);       // frame aman: langsung tampil & tertata
                }
                win.validate();
                win.doLayout();
                // render manual lewat paint(), bukan printAll pada window tersembunyi
                java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(
                    fw, fh, java.awt.image.BufferedImage.TYPE_INT_RGB);
                java.awt.Graphics2D g2 = img.createGraphics();
                g2.setColor(kkmkeuangan.util.Theme.BG);
                g2.fillRect(0, 0, fw, fh);
                win.paint(g2);
                g2.dispose();
                buf[0] = img;
                win.dispose();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        File out = new File("build/render/" + nama + ".png");
        out.getParentFile().mkdirs();
        ImageIO.write(buf[0], "png", out);
        System.out.println("OK " + out.getAbsolutePath());
        System.exit(0);
    }

    /** Kumpulkan semua komponen turunan (rekursif) untuk keperluan render. */
    static java.util.List<java.awt.Component> semua(java.awt.Container akar) {
        java.util.List<java.awt.Component> hasil = new java.util.ArrayList<>();
        for (java.awt.Component c : akar.getComponents()) {
            hasil.add(c);
            if (c instanceof java.awt.Container) hasil.addAll(semua((java.awt.Container) c));
        }
        return hasil;
    }
}
