package com.mycompany.tkceria.util;

import com.mycompany.tkceria.model.Hewan;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.QuadCurve2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Ilustrasi hewan kartun yang digambar dengan Java2D.
 * Tidak memerlukan file gambar tambahan, sehingga aplikasi tetap ringan.
 */
public final class HewanArt {

    private static final Color GARIS = new Color(0x5B3A29);
    private static final Color PIPI = new Color(0xF7A6B8);
    private static final Color PUTIH = new Color(0xFFFDF8);

    private HewanArt() {
    }

    public static void gambar(Graphics2D g, Hewan hewan, int x, int y, int lebar, int tinggi) {
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double skala = Math.min(lebar, tinggi) / 200.0 * 0.90;
        double ox = x + (lebar - 200 * skala) / 2;
        double oy = y + (tinggi - 200 * skala) / 2;
        gg.translate(ox, oy);
        gg.scale(skala, skala);
        gg.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (hewan) {
            case KUCING -> kucing(gg, hewan);
            case ANJING -> anjing(gg, hewan);
            case KELINCI -> kelinci(gg, hewan);
            case IKAN -> ikan(gg, hewan);
            case GAJAH -> gajah(gg, hewan);
            case SINGA -> singa(gg, hewan);
            case BURUNG -> burung(gg, hewan);
            case KURA_KURA -> kuraKura(gg, hewan);
        }
        gg.dispose();
    }

    private static void kucing(Graphics2D g, Hewan h) {
        Path2D telingaKiri = new Path2D.Double();
        telingaKiri.moveTo(56, 62);
        telingaKiri.lineTo(68, 22);
        telingaKiri.lineTo(92, 49);
        telingaKiri.closePath();
        Path2D telingaKanan = new Path2D.Double();
        telingaKanan.moveTo(144, 62);
        telingaKanan.lineTo(132, 22);
        telingaKanan.lineTo(108, 49);
        telingaKanan.closePath();
        isi(g, telingaKiri, h.getWarna());
        isi(g, telingaKanan, h.getWarna());
        isi(g, segitiga(63, 56, 69, 37, 82, 52), h.getWarnaAksen());
        isi(g, segitiga(137, 56, 131, 37, 118, 52), h.getWarnaAksen());
        isi(g, new Ellipse2D.Double(48, 48, 104, 104), h.getWarna());
        garis(g, new QuadCurve2D.Double(72, 56, 82, 68, 92, 58));
        garis(g, new QuadCurve2D.Double(128, 56, 118, 68, 108, 58));
        mata(g, 79, 88);
        mata(g, 121, 88);
        pipi(g, 65, 116);
        pipi(g, 135, 116);
        isi(g, new Ellipse2D.Double(77, 106, 46, 31), PUTIH);
        g.setColor(new Color(0xE78A9B));
        g.fill(segitiga(94, 108, 106, 108, 100, 116));
        g.setColor(GARIS);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(100, 116, 100, 122);
        g.draw(new QuadCurve2D.Double(100, 122, 94, 127, 89, 124));
        g.draw(new QuadCurve2D.Double(100, 122, 106, 127, 111, 124));
        kumis(g, 68, 112, -1);
        kumis(g, 132, 112, 1);
    }

    private static void anjing(Graphics2D g, Hewan h) {
        isi(g, new Ellipse2D.Double(38, 54, 34, 76), new Color(0x8D5A3B));
        isi(g, new Ellipse2D.Double(128, 54, 34, 76), new Color(0x8D5A3B));
        isi(g, new Ellipse2D.Double(50, 42, 100, 110), h.getWarna());
        isi(g, new Ellipse2D.Double(72, 101, 56, 43), new Color(0xFFF0E2));
        mata(g, 78, 86);
        mata(g, 122, 86);
        pipi(g, 64, 112);
        pipi(g, 136, 112);
        isi(g, new Ellipse2D.Double(91, 108, 18, 13), GARIS);
        g.setColor(new Color(0xE7708A));
        g.fill(new RoundRectangle2D.Double(94, 124, 12, 21, 8, 8));
        g.setColor(GARIS);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(100, 121, 100, 127);
        g.draw(new QuadCurve2D.Double(100, 127, 93, 132, 88, 128));
        g.draw(new QuadCurve2D.Double(100, 127, 107, 132, 112, 128));
        isi(g, new Ellipse2D.Double(66, 50, 24, 13), h.getWarnaAksen());
    }

    private static void kelinci(Graphics2D g, Hewan h) {
        g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        isi(g, new Ellipse2D.Double(65, 5, 23, 72), h.getWarna());
        isi(g, new Ellipse2D.Double(112, 5, 23, 72), h.getWarna());
        isi(g, new Ellipse2D.Double(71, 16, 11, 50), h.getWarnaAksen());
        isi(g, new Ellipse2D.Double(118, 16, 11, 50), h.getWarnaAksen());
        isi(g, new Ellipse2D.Double(53, 53, 94, 94), h.getWarna());
        mata(g, 80, 88);
        mata(g, 120, 88);
        pipi(g, 68, 116);
        pipi(g, 132, 116);
        g.setColor(new Color(0xE78A9B));
        g.fill(segitiga(94, 103, 106, 103, 100, 111));
        g.setColor(PUTIH);
        g.fill(new RoundRectangle2D.Double(91, 113, 18, 21, 5, 5));
        g.setColor(GARIS);
        g.setStroke(new BasicStroke(2.5f));
        g.drawLine(100, 113, 100, 134);
        g.drawLine(91, 123, 109, 123);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new QuadCurve2D.Double(100, 111, 94, 116, 89, 113));
        g.draw(new QuadCurve2D.Double(100, 111, 106, 116, 111, 113));
    }

    private static void ikan(Graphics2D g, Hewan h) {
        Path2D ekor = new Path2D.Double();
        ekor.moveTo(138, 99);
        ekor.lineTo(180, 68);
        ekor.lineTo(176, 100);
        ekor.lineTo(180, 132);
        ekor.closePath();
        isi(g, ekor, h.getWarnaAksen());
        Path2D sirip = new Path2D.Double();
        sirip.moveTo(80, 60);
        sirip.lineTo(106, 36);
        sirip.lineTo(110, 67);
        sirip.closePath();
        isi(g, sirip, h.getWarnaAksen());
        isi(g, new Ellipse2D.Double(27, 58, 118, 87), h.getWarna());
        isi(g, new Ellipse2D.Double(58, 92, 44, 32), new Color(0xEAF6FF));
        g.setColor(new Color(0x2E6F9E));
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 3; i++) {
            g.draw(new QuadCurve2D.Double(70 + i * 18, 66, 82 + i * 18, 82, 70 + i * 18, 100));
        }
        isi(g, new Ellipse2D.Double(50, 76, 24, 24), PUTIH);
        isi(g, new Ellipse2D.Double(57, 83, 10, 10), GARIS);
        g.setColor(new Color(255, 255, 255, 180));
        g.fill(new Ellipse2D.Double(59, 84, 4, 4));
        g.setColor(GARIS);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new QuadCurve2D.Double(33, 103, 41, 107, 48, 104));
        g.setColor(new Color(0x4D96FF));
        g.setStroke(new BasicStroke(2f));
        g.draw(new Ellipse2D.Double(148, 40, 15, 15));
        g.draw(new Ellipse2D.Double(161, 23, 9, 9));
    }

    private static void gajah(Graphics2D g, Hewan h) {
        isi(g, new Ellipse2D.Double(21, 45, 55, 83), h.getWarna());
        isi(g, new Ellipse2D.Double(124, 45, 55, 83), h.getWarna());
        isi(g, new Ellipse2D.Double(36, 54, 37, 61), h.getWarnaAksen());
        isi(g, new Ellipse2D.Double(127, 54, 37, 61), h.getWarnaAksen());
        isi(g, new Ellipse2D.Double(53, 47, 94, 92), h.getWarna());
        mata(g, 78, 86);
        mata(g, 122, 86);
        pipi(g, 65, 111);
        pipi(g, 135, 111);
        g.setStroke(new BasicStroke(30f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(GARIS);
        Path2D belalai = new Path2D.Double();
        belalai.moveTo(99, 118);
        belalai.curveTo(93, 145, 87, 166, 108, 171);
        g.draw(belalai);
        g.setStroke(new BasicStroke(21f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(h.getWarna());
        g.draw(belalai);
        g.setColor(new Color(0xFFFDF8));
        g.fill(segitiga(72, 124, 84, 124, 76, 143));
        g.fill(segitiga(128, 124, 116, 124, 124, 143));
        g.setColor(GARIS);
        g.setStroke(new BasicStroke(3f));
        g.drawLine(99, 118, 99, 126);
    }

    private static void singa(Graphics2D g, Hewan h) {
        Path2D surai = new Path2D.Double();
        int titik = 18;
        for (int i = 0; i < titik; i++) {
            double sudut = Math.PI * 2 * i / titik;
            double r = i % 2 == 0 ? 82 : 67;
            double px = 100 + Math.cos(sudut) * r;
            double py = 104 + Math.sin(sudut) * r;
            if (i == 0) {
                surai.moveTo(px, py);
            } else {
                surai.lineTo(px, py);
            }
        }
        surai.closePath();
        isi(g, surai, new Color(0xC47A35));
        isi(g, new Ellipse2D.Double(49, 50, 102, 102), h.getWarna());
        isi(g, new Ellipse2D.Double(45, 43, 24, 24), h.getWarna());
        isi(g, new Ellipse2D.Double(131, 43, 24, 24), h.getWarna());
        isi(g, new Ellipse2D.Double(67, 101, 66, 45), new Color(0xFFF4D6));
        mata(g, 78, 85);
        mata(g, 122, 85);
        pipi(g, 66, 107);
        pipi(g, 134, 107);
        isi(g, new Ellipse2D.Double(88, 104, 24, 16), new Color(0x6B3E2E));
        g.setColor(GARIS);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(100, 118, 100, 124);
        g.draw(new QuadCurve2D.Double(100, 124, 92, 130, 86, 126));
        g.draw(new QuadCurve2D.Double(100, 124, 108, 130, 114, 126));
        kumis(g, 70, 108, -1);
        kumis(g, 130, 108, 1);
    }

    private static void burung(Graphics2D g, Hewan h) {
        Path2D ekor = new Path2D.Double();
        ekor.moveTo(52, 92);
        ekor.lineTo(16, 70);
        ekor.lineTo(26, 104);
        ekor.lineTo(12, 128);
        ekor.closePath();
        isi(g, ekor, h.getWarnaAksen());
        isi(g, new Ellipse2D.Double(42, 55, 106, 103), h.getWarna());
        isi(g, new Ellipse2D.Double(77, 94, 56, 52), new Color(0xEAF6FF));
        isi(g, new Ellipse2D.Double(52, 85, 48, 55), h.getWarnaAksen());
        Path2D paruh = new Path2D.Double();
        paruh.moveTo(141, 93);
        paruh.lineTo(175, 103);
        paruh.lineTo(141, 113);
        paruh.closePath();
        isi(g, paruh, new Color(0xF4A261));
        isi(g, new Ellipse2D.Double(111, 76, 22, 22), PUTIH);
        isi(g, new Ellipse2D.Double(118, 83, 9, 9), GARIS);
        g.setColor(new Color(255, 255, 255, 180));
        g.fill(new Ellipse2D.Double(120, 84, 3, 3));
        pipi(g, 92, 105);
        g.setColor(new Color(0xF4A261));
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(82, 154, 82, 174);
        g.drawLine(108, 154, 108, 174);
        g.drawLine(72, 178, 90, 174);
        g.drawLine(100, 174, 118, 178);
        g.setColor(GARIS);
        g.setStroke(new BasicStroke(3f));
        g.draw(new QuadCurve2D.Double(153, 110, 158, 114, 165, 111));
    }

    private static void kuraKura(Graphics2D g, Hewan h) {
        g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        isi(g, new Ellipse2D.Double(31, 118, 30, 40), h.getWarna());
        isi(g, new Ellipse2D.Double(124, 118, 30, 40), h.getWarna());
        isi(g, new Ellipse2D.Double(44, 144, 31, 28), h.getWarna());
        isi(g, new Ellipse2D.Double(112, 144, 31, 28), h.getWarna());
        Path2D ekor = new Path2D.Double();
        ekor.moveTo(40, 110);
        ekor.lineTo(16, 120);
        ekor.lineTo(40, 130);
        ekor.closePath();
        isi(g, ekor, h.getWarna());
        isi(g, new Ellipse2D.Double(35, 55, 116, 90), h.getWarna());
        g.setColor(new Color(0x2F7D45));
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Ellipse2D.Double(54, 68, 78, 62));
        g.draw(new Ellipse2D.Double(72, 78, 20, 18));
        g.draw(new Ellipse2D.Double(98, 78, 20, 18));
        g.draw(new Ellipse2D.Double(84, 98, 20, 18));
        g.drawLine(93, 68, 80, 82);
        g.drawLine(93, 68, 108, 82);
        isi(g, new Ellipse2D.Double(137, 88, 45, 45), h.getWarna());
        isi(g, new Ellipse2D.Double(148, 96, 20, 20), PUTIH);
        isi(g, new Ellipse2D.Double(154, 102, 9, 9), GARIS);
        g.setColor(new Color(255, 255, 255, 180));
        g.fill(new Ellipse2D.Double(156, 103, 3, 3));
        pipi(g, 172, 119);
        g.setColor(GARIS);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new QuadCurve2D.Double(162, 121, 169, 127, 176, 121));
    }

    private static void isi(Graphics2D g, Shape s, Color warna) {
        g.setColor(warna);
        g.fill(s);
        g.setColor(GARIS);
        g.draw(s);
    }

    private static void mata(Graphics2D g, double x, double y) {
        g.setColor(GARIS);
        g.fill(new Ellipse2D.Double(x - 6, y - 7, 12, 14));
        g.setColor(new Color(255, 255, 255, 210));
        g.fill(new Ellipse2D.Double(x - 2, y - 4, 4, 4));
    }

    private static void pipi(Graphics2D g, double x, double y) {
        g.setColor(PIPI);
        g.fill(new Ellipse2D.Double(x - 9, y - 5, 18, 10));
    }

    private static void garis(Graphics2D g, Shape s) {
        g.setColor(GARIS);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(s);
    }

    private static void kumis(Graphics2D g, double x, double y, int arah) {
        g.setColor(GARIS);
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine((int) x, (int) y, (int) (x + arah * 26), (int) (y - 7));
        g.drawLine((int) x, (int) y + 6, (int) (x + arah * 28), (int) y + 6);
        g.drawLine((int) x, (int) y + 12, (int) (x + arah * 24), (int) y + 19);
    }

    private static Path2D segitiga(double x1, double y1, double x2, double y2,
            double x3, double y3) {
        Path2D p = new Path2D.Double();
        p.moveTo(x1, y1);
        p.lineTo(x2, y2);
        p.lineTo(x3, y3);
        p.closePath();
        return p;
    }
}
