import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;

/**
 * Prototype dua gaya UI untuk aplikasi KKM Keuangan, dirender langsung ke PNG.
 * Dijalankan: java -cp . PrototipeGaya
 */
public class PrototipeGaya {

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                int w = 1300, h = 760;
                BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = img.createGraphics();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                   RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                                   RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int half = w / 2;
                renderNeumorphism(g, 0, 0, half, h);
                renderGlassmorphism(g, half, 0, w - half, h, img);

                g.dispose();
                File out = new File("build/render/prototype.png");
                out.getParentFile().mkdirs();
                ImageIO.write(img, "PNG", out);
                System.out.println("OK " + out.getAbsolutePath());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        System.exit(0);
    }

    // ================= NEUMORPHISM (Soft UI) =================

    static void renderNeumorphism(Graphics2D g, int x, int y, int w, int h) {
        final Color dasar = new Color(0xE0, 0xE5, 0xEC);
        final Color bayanganGelap = new Color(0xA3, 0xB1, 0xC6);
        final Color bayanganTerang = new Color(0xFF, 0xFF, 0xFF);

        g.setColor(dasar);
        g.fillRect(x, y, w, h);

        // label gaya
        g.setColor(bayanganGelap);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.drawString("NEUMORPHISM (Soft UI)", x + 30, y + 28);

        int pad = 30;
        int cx = x + pad, cy = y + 50;
        int cw = w - pad * 2, ch = h - cy - pad;

        // panel utama
        gambarNeu(g, cx, cy, cw, ch, 24, dasar, bayanganGelap, bayanganTerang, 3, 3, 7, 7);

        // judul
        g.setColor(new Color(0x2D, 0x32, 0x39));
        g.setFont(new Font("SansSerif", Font.BOLD, 24));
        g.drawString("Ringkasan Keuangan", cx + 35, cy + 50);

        g.setColor(new Color(0x88, 0x92, 0x9E));
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.drawString("November 2026", cx + 35, cy + 70);

        // dua kartu kecil
        int kartuW = (cw - 105) / 2;
        gambarNeuKartu(g, cx + 35, cy + 95, kartuW, 130, "Penerimaan",
            "Rp 8.400.000", new Color(0x24, 0x8A, 0x6E));
        gambarNeuKartu(g, cx + 70 + kartuW, cy + 95, kartuW, 130, "Pengeluaran",
            "Rp 2.100.000", new Color(0xC0, 0x4E, 0x3D));

        // kartu "selisih"
        gambarNeuKartu(g, cx + 35, cy + 245, cw - 70, 90, "Selisih",
            "Rp 6.300.000", new Color(0x2D, 0x32, 0x39));

        // tombol
        gambarNeuTombol(g, cx + 35, cy + 355, cw - 70, 54, "Lihat Laporan Lengkap", dasar,
                        bayanganGelap, bayanganTerang);

        // field input (cekung)
        gambarNeuInput(g, cx + 35, cy + 430, cw - 70, 50, "Cari transaksi...", dasar,
                       bayanganGelap, bayanganTerang);
    }

    static void gambarNeu(Graphics2D g, int x, int y, int w, int h, int radius,
                          Color dasar, Color gelap, Color terang,
                          int offL, int offT, int offR, int offB) {
        // bayangan gelap di kanan-bawah
        g.setColor(gelap);
        g.fillRoundRect(x + offR, y + offB, w, h, radius, radius);
        // bayangan terang di kiri-atas
        g.setColor(terang);
        g.fillRoundRect(x - offL, y - offT, w, h, radius, radius);
        // permukaan (senada latar)
        g.setColor(dasar);
        g.fillRoundRect(x, y, w, h, radius, radius);
    }

    static void gambarNeuKartu(Graphics2D g, int x, int y, int w, int h,
                                String label, String nilai, Color aksen) {
        Color dasar = new Color(0xE0, 0xE5, 0xEC);
        gambarNeu(g, x, y, w, h, 20, dasar,
                  new Color(0xA3, 0xB1, 0xC6), new Color(0xFF, 0xFF, 0xFF), 2, 2, 5, 5);

        // strip aksen kiri
        g.setColor(aksen);
        g.fillRoundRect(x + 8, y + 12, 4, h - 24, 2, 2);

        g.setColor(new Color(0x88, 0x92, 0x9E));
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.drawString(label, x + 22, y + 32);

        g.setColor(new Color(0x2D, 0x32, 0x39));
        g.setFont(new Font("SansSerif", Font.BOLD, 19));
        g.drawString(nilai, x + 22, y + 60);
    }

    static void gambarNeuTombol(Graphics2D g, int x, int y, int w, int h, String teks,
                                 Color dasar, Color gelap, Color terang) {
        gambarNeu(g, x, y, w, h, 14, dasar, gelap, terang, 2, 2, 5, 5);
        g.setColor(new Color(0x2D, 0x32, 0x39));
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        FontMetrics fm = g.getFontMetrics();
        int tx = x + (w - fm.stringWidth(teks)) / 2;
        int ty = y + (h + fm.getAscent() - fm.getDescent()) / 2;
        g.drawString(teks, tx, ty);
    }

    static void gambarNeuInput(Graphics2D g, int x, int y, int w, int h, String placeholder,
                                Color dasar, Color gelap, Color terang) {
        // field cekung: bayangan gelap di kiri-atas, terang di kanan-bawah (kebalikan)
        g.setColor(gelap);
        g.fillRoundRect(x - 2, y - 2, w, h, 14, 14);
        g.setColor(terang);
        g.fillRoundRect(x + 3, y + 3, w, h, 14, 14);
        g.setColor(dasar);
        g.fillRoundRect(x, y, w, h, 14, 14);

        g.setColor(new Color(0x88, 0x92, 0x9E));
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g.drawString(placeholder, x + 18, y + h / 2 + 5);
    }

    // ================= GLASSMORPHISM (Frost UI) =================

    static void renderGlassmorphism(Graphics2D g, int x, int y, int w, int h,
                                     BufferedImage kanvas) {
        // latar bergradasi
        GradientPaint grad = new GradientPaint(x, y, new Color(0x66, 0x7E, 0xEA),
                                                x + w, y + h, new Color(0xF6, 0x9C, 0xC5));
        g.setPaint(grad);
        g.fillRect(x, y, w, h);

        // bulatan dekoratif transparan (di area bawah yang tak tertutup panel)
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
        g.setColor(new Color(0xFF, 0xD6, 0x6B));
        g.fillOval(x + w - 170, y + h - 130, 150, 150);
        g.setColor(new Color(0x89, 0xF0, 0xD0));
        g.fillOval(x + 40, y + h - 110, 120, 120);
        g.setColor(new Color(0xFF, 0xFF, 0xFF));
        g.fillOval(x + w / 2 - 70, y + h - 95, 140, 140);
        g.setComposite(AlphaComposite.SrcOver);

        // label gaya
        g.setColor(new Color(255, 255, 255, 220));
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.drawString("GLASSMORPHISM (Frost UI)", x + 30, y + 28);

        int pad = 30;
        int cx = x + pad, cy = y + 50;
        int cw = w - pad * 2, ch = h - cy - pad;

        // ambil bagian latar di area panel, beri blur, gambar kembali
        BufferedImage areaBlur = blur(salinLatar(kanvas, cx, cy, cw, ch), 10);
        g.drawImage(areaBlur, cx, cy, null);

        // panel kaca: semi-transparan putih + border putih
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
        g.setColor(Color.WHITE);
        g.fillRoundRect(cx, cy, cw, ch, 22, 22);
        g.setComposite(AlphaComposite.SrcOver);
        g.setColor(new Color(255, 255, 255, 130));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(cx, cy, cw, ch, 22, 22);

        // teks di dalam panel kaca (gelap semi-transparan agar kontras)
        g.setColor(new Color(20, 24, 40, 220));
        g.setFont(new Font("SansSerif", Font.BOLD, 24));
        g.drawString("Ringkasan Keuangan", cx + 35, cy + 50);

        g.setColor(new Color(40, 46, 66, 180));
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.drawString("November 2026", cx + 35, cy + 70);

        int kartuW = (cw - 105) / 2;
        gambarGlassKartu(g, cx + 35, cy + 95, kartuW, 130, "Penerimaan",
            "Rp 8.400.000", new Color(0x1E, 0x9A, 0x6C), kanvas);
        gambarGlassKartu(g, cx + 70 + kartuW, cy + 95, kartuW, 130, "Pengeluaran",
            "Rp 2.100.000", new Color(0xD0, 0x4E, 0x3D), kanvas);

        gambarGlassKartu(g, cx + 35, cy + 245, cw - 70, 90, "Selisih",
            "Rp 6.300.000", new Color(0x2D, 0x32, 0x39), kanvas);

        gambarGlassTombol(g, cx + 35, cy + 355, cw - 70, 54, "Lihat Laporan Lengkap", kanvas);
    }

    static void gambarGlassKartu(Graphics2D g, int x, int y, int w, int h,
                                  String label, String nilai, Color aksen,
                                  BufferedImage latar) {
        BufferedImage areaBlur = blur(salinLatar(latar, x, y, w, h), 6);
        g.drawImage(areaBlur, x, y, null);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.30f));
        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, w, h, 18, 18);
        g.setComposite(AlphaComposite.SrcOver);

        g.setColor(new Color(255, 255, 255, 140));
        g.setStroke(new BasicStroke(1f));
        g.drawRoundRect(x, y, w, h, 18, 18);

        g.setColor(aksen);
        g.fillRoundRect(x + 10, y + 14, 4, h - 28, 2, 2);

        g.setColor(new Color(40, 46, 66, 190));
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.drawString(label, x + 24, y + 34);

        g.setColor(new Color(20, 24, 40, 230));
        g.setFont(new Font("SansSerif", Font.BOLD, 19));
        g.drawString(nilai, x + 24, y + 62);
    }

    static void gambarGlassTombol(Graphics2D g, int x, int y, int w, int h,
                                   String teks, BufferedImage latar) {
        BufferedImage areaBlur = blur(salinLatar(latar, x, y, w, h), 8);
        g.drawImage(areaBlur, x, y, null);

        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, w, h, 14, 14);
        g.setComposite(AlphaComposite.SrcOver);

        g.setColor(new Color(255, 255, 255, 160));
        g.setStroke(new BasicStroke(1.2f));
        g.drawRoundRect(x, y, w, h, 14, 14);

        g.setColor(new Color(20, 24, 40, 240));
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        FontMetrics fm = g.getFontMetrics();
        int tx = x + (w - fm.stringWidth(teks)) / 2;
        int ty = y + (h + fm.getAscent() - fm.getDescent()) / 2;
        g.drawString(teks, tx, ty);
    }

    /** Salin area kanvas ke citra baru (getSubimage berbagi raster, tak bisa diblur). */
    static BufferedImage salinLatar(BufferedImage sumber, int x, int y, int w, int h) {
        BufferedImage salinan = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = salinan.createGraphics();
        g.drawImage(sumber.getSubimage(x, y, w, h), 0, 0, null);
        g.dispose();
        return salinan;
    }

    /** Blur kotak: beri bingkai kosong dulu agar kernel tak menyentuh tepi raster. */
    static BufferedImage blur(BufferedImage src, int radius) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage diperluas = new BufferedImage(
            w + radius * 2, h + radius * 2, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = diperluas.createGraphics();
        g.drawImage(src, radius, radius, null);
        g.dispose();

        int size = radius * 2 + 1;
        float[] kernel = new float[size * size];
        float nilai = 1f / (size * size);
        for (int i = 0; i < kernel.length; i++) kernel[i] = nilai;
        ConvolveOp op = new ConvolveOp(new Kernel(size, size, kernel),
                                        ConvolveOp.EDGE_NO_OP, null);

        BufferedImage diberiEfek = new BufferedImage(
            w + radius * 2, h + radius * 2, BufferedImage.TYPE_INT_ARGB);
        op.filter(diperluas, diberiEfek);

        // potong kembali ke ukuran asli
        BufferedImage hasil = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = hasil.createGraphics();
        g2.drawImage(diberiEfek, -radius, -radius, null);
        g2.dispose();
        return hasil;
    }
}
