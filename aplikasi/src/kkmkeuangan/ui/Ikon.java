package kkmkeuangan.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

/**
 * Ikon vektor sederhana yang digambar langsung dengan Graphics2D.
 * Menggantikan emoji pada sidebar agar tampilan lebih konsisten dan profesional.
 * Semua ikon digambar dalam area 18x18 di tengah kanvas ikon.
 */
public final class Ikon implements Icon {

    /** Jenis-jenis ikon yang tersedia. */
    public enum Jenis {
        DASHBOARD, TRANSAKSI, VERIFIKASI, PENGGAJIAN, LAPORAN,
        ANGGARAN, REKONSILIASI, MASTERDATA, AUDIT, KELUAR,
        MATA, MATA_CORET, KOPI, ARSIP, BEL, BAHASA, BULAN, MATAHARI
    }

    private final Jenis jenis;
    private final int ukuran;
    private Color warna;

    public Ikon(Jenis jenis, int ukuran, Color warna) {
        this.jenis = jenis;
        this.ukuran = ukuran;
        this.warna = warna;
    }

    /** Ikon 18px. */
    public Ikon(Jenis jenis, Color warna) {
        this(jenis, 18, warna);
    }

    /** Buat salinan ikon dengan warna berbeda (untuk status aktif/nonaktif). */
    public Ikon denganWarna(Color warnaBaru) {
        return new Ikon(jenis, ukuran, warnaBaru);
    }

    public void setWarna(Color warna) { this.warna = warna; }

    @Override public int getIconWidth() { return ukuran; }
    @Override public int getIconHeight() { return ukuran; }

    @Override
    public void paintIcon(Component c, Graphics g0, int x, int y) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(warna);
        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // ruang gambar 18x18, geser ke (x,y) + offset agar ikon di tengah
        g.translate(x + (ukuran - 18) / 2, y + (ukuran - 18) / 2);

        switch (jenis) {
            case DASHBOARD:    gambarDashboard(g); break;
            case TRANSAKSI:    gambarTransaksi(g); break;
            case VERIFIKASI:   gambarVerifikasi(g); break;
            case PENGGAJIAN:   gambarPenggajian(g); break;
            case LAPORAN:      gambarLaporan(g); break;
            case ANGGARAN:     gambarAnggaran(g); break;
            case REKONSILIASI: gambarRekonsiliasi(g); break;
            case MASTERDATA:   gambarMasterData(g); break;
            case AUDIT:        gambarAudit(g); break;
            case KELUAR:       gambarKeluar(g); break;
            case MATA:         gambarMata(g); break;
            case MATA_CORET:   gambarMata(g); g.drawLine(2, 16, 16, 2); break;
            case KOPI:         gambarKopi(g); break;
            case ARSIP:        gambarArsip(g); break;
            case BEL:          gambarBel(g); break;
            case BAHASA:       gambarBahasa(g); break;
            case BULAN:        gambarBulan(g); break;
            case MATAHARI:     gambarMatahari(g); break;
        }
        g.dispose();
    }

    private void gambarBel(Graphics2D g) {
        // ikon bel: badan lonceng + pemukul di bawah
        g.drawArc(4, 3, 10, 11, 0, 180);
        g.drawLine(3, 9, 3, 11);
        g.drawLine(15, 9, 15, 11);
        g.drawLine(3, 11, 15, 11);
        g.drawLine(9, 11, 9, 13);
        g.drawOval(7, 13, 4, 3);
    }

    /** Ikon bulan sabit (aksi: pindah ke mode gelap) — digambar penuh agar tebal. */
    private void gambarBulan(Graphics2D g) {
        java.awt.geom.Path2D.Float sabit = new java.awt.geom.Path2D.Float();
        sabit.moveTo(13, 1.5);
        sabit.quadTo(4, 5, 4, 9);
        sabit.quadTo(4, 13, 13, 16.5);
        sabit.quadTo(7.5, 13, 7.5, 9);
        sabit.quadTo(7.5, 5, 13, 1.5);
        sabit.closePath();
        g.fill(sabit);
        g.draw(sabit);
    }

    /** Ikon matahari (aksi: pindah ke mode terang) — inti diisi agar jelas terlihat. */
    private void gambarMatahari(Graphics2D g) {
        g.fillOval(6, 6, 6, 6);
        g.drawOval(6, 6, 6, 6);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(9, 0, 9, 3);
        g.drawLine(9, 15, 9, 18);
        g.drawLine(0, 9, 3, 9);
        g.drawLine(15, 9, 18, 9);
        g.drawLine(2, 2, 4, 4);
        g.drawLine(14, 14, 16, 16);
        g.drawLine(2, 16, 4, 14);
        g.drawLine(14, 4, 16, 2);
    }

    /** Ikon bahasa: bola dunia + garis lintang/bujur. */
    private void gambarBahasa(Graphics2D g) {
        g.drawOval(1, 1, 16, 16);
        g.drawOval(6, 1, 6, 16);
        g.drawLine(1, 9, 17, 9);
        g.drawArc(2, 3, 14, 6, 0, 180);
        g.drawArc(2, 9, 14, 6, 180, 180);
    }

    // ---- Gambar tiap ikon dalam koordinat 18x18 ----

    private void gambarDashboard(Graphics2D g) {
        // 4 kotak kecil
        g.drawRect(1, 1, 6, 6);
        g.drawRect(11, 1, 6, 6);
        g.drawRect(1, 11, 6, 6);
        g.drawRect(11, 11, 6, 6);
    }

    private void gambarTransaksi(Graphics2D g) {
        // lembar dengan garis-garis
        g.drawRect(2, 1, 14, 16);
        g.drawLine(5, 6, 13, 6);
        g.drawLine(5, 9, 13, 9);
        g.drawLine(5, 12, 11, 12);
    }

    private void gambarVerifikasi(Graphics2D g) {
        // lingkaran + centang
        g.drawOval(1, 1, 16, 16);
        g.drawLine(5, 9, 8, 12);
        g.drawLine(8, 12, 13, 6);
    }

    private void gambarPenggajian(Graphics2D g) {
        // dua figur orang sederhana: kepala + badan
        g.drawOval(2, 2, 5, 5);
        g.drawArc(1, 8, 7, 8, 0, 180);
        g.drawOval(11, 2, 5, 5);
        g.drawArc(10, 8, 7, 8, 0, 180);
    }

    private void gambarLaporan(Graphics2D g) {
        // diagram batang
        g.drawLine(1, 16, 17, 16);   // sumbu dasar
        g.drawRect(3, 9, 3, 7);
        g.drawRect(8, 5, 3, 11);
        g.drawRect(13, 11, 3, 5);
    }

    private void gambarAnggaran(Graphics2D g) {
        // target: 2 lingkaran konsentris
        g.drawOval(1, 1, 16, 16);
        g.drawOval(6, 6, 6, 6);
        g.fillOval(8, 8, 2, 2);
    }

    private void gambarRekonsiliasi(Graphics2D g) {
        // timbangan sederhana
        g.drawLine(9, 2, 9, 14);
        g.drawLine(3, 5, 15, 5);
        g.drawArc(1, 5, 6, 7, 0, -180);
        g.drawArc(11, 5, 6, 7, 0, -180);
        g.drawLine(6, 14, 12, 14);
    }

    private void gambarMasterData(Graphics2D g) {
        // tiga laci (lemari arsip)
        g.drawRect(2, 1, 14, 16);
        g.drawLine(2, 7, 16, 7);
        g.drawLine(2, 12, 16, 12);
        g.fillRect(8, 3, 2, 2);
        g.fillRect(8, 8, 2, 2);
        g.fillRect(8, 13, 2, 2);
    }

    private void gambarAudit(Graphics2D g) {
        // kaca pembesar
        g.drawOval(2, 2, 11, 11);
        g.drawLine(12, 12, 17, 17);
    }

    private void gambarKeluar(Graphics2D g) {
        // pintu + panah keluar
        g.drawArc(2, 2, 12, 14, 90, 180);
        g.drawLine(8, 9, 17, 9);
        g.drawLine(14, 6, 17, 9);
        g.drawLine(17, 9, 14, 12);
    }

    private void gambarMata(Graphics2D g) {
        // lensa mata: dua busur berlawanan + pupil
        g.drawArc(2, 4, 14, 10, 0, 180);
        g.drawArc(2, 4, 14, 10, 180, 180);
        g.fillOval(7, 7, 4, 4);
    }

    private void gambarKopi(Graphics2D g) {
        // cangkir + pegangan + dua uap
        g.drawRoundRect(2, 8, 10, 8, 3, 3);
        g.drawArc(10, 9, 6, 6, -90, 180);
        g.drawArc(4, 1, 4, 6, 55, 140);
        g.drawArc(9, 1, 4, 6, 55, 140);
    }

    private void gambarArsip(Graphics2D g) {
        // kotak arsip: tutup di atas + label di tengah
        g.drawRect(2, 6, 14, 10);
        g.drawLine(1, 6, 17, 6);
        g.fillRect(7, 10, 4, 2);
    }
}
