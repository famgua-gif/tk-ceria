package com.mycompany.tkceria.util;

import com.mycompany.tkceria.model.Bentuk;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

/** Menggambar bentuk-bentuk geometri dengan gaya kartun. */
public final class BentukArt {

    private static final Color GARIS = new Color(0x5B3A29);

    private BentukArt() {
    }

    public static void gambar(Graphics2D g, Bentuk bentuk, int x, int y, int lebar, int tinggi) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double ukuran = Math.min(lebar, tinggi) * 0.68;
        double cx = x + lebar / 2.0;
        double cy = y + tinggi / 2.0;
        Color warna = warna(bentuk);
        Shape shape = shape(bentuk, cx, cy, ukuran);
        if (shape != null) {
            g.setColor(new Color(0x3D2C2E));
            g.setStroke(new BasicStroke((float) Math.max(3, ukuran * 0.075),
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(shape);
            g.setColor(warna);
            g.fill(shape);
            g.setColor(GARIS);
            g.draw(shape);
            // Kilau kecil supaya bentuk terlihat seperti stiker.
            g.setColor(new Color(255, 255, 255, 90));
            double kilau = ukuran * 0.15;
            g.fill(new Ellipse2D.Double(cx - ukuran * 0.22, cy - ukuran * 0.28,
                    kilau, kilau * 0.65));
        }
    }

    public static void bintang(Graphics2D g, double cx, double cy, double radius, Color warna) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Path2D bintang = bintangPath(cx, cy, radius);
        g.setColor(new Color(0x5B3A29));
        g.setStroke(new BasicStroke((float) Math.max(2, radius * 0.10),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(bintang);
        g.setColor(warna);
        g.fill(bintang);
        g.setColor(new Color(0x5B3A29));
        g.draw(bintang);
        g.setColor(new Color(255, 255, 255, 95));
        g.fill(new Ellipse2D.Double(cx - radius * 0.35, cy - radius * 0.38,
                radius * 0.28, radius * 0.20));
    }

    private static Shape shape(Bentuk bentuk, double cx, double cy, double s) {
        double setengah = s / 2;
        return switch (bentuk) {
            case LINGKARAN -> new Ellipse2D.Double(cx - setengah, cy - setengah, s, s);
            case OVAL -> new Ellipse2D.Double(cx - setengah * 1.25, cy - setengah * 0.72,
                    s * 1.25, s * 0.72);
            case PERSEGI -> new RoundRectangle2D.Double(cx - setengah, cy - setengah,
                    s, s, s * 0.16, s * 0.16);
            case PERSEGI_PANJANG -> new RoundRectangle2D.Double(cx - setengah * 1.22,
                    cy - setengah * 0.76, s * 1.22, s * 0.76, s * 0.12, s * 0.12);
            case SEGITIGA -> {
                Path2D p = new Path2D.Double();
                p.moveTo(cx, cy - setengah);
                p.lineTo(cx + setengah, cy + setengah * 0.85);
                p.lineTo(cx - setengah, cy + setengah * 0.85);
                p.closePath();
                yield p;
            }
            case BINTANG -> bintangPath(cx, cy, setengah * 1.1);
            case HATI -> {
                Path2D p = new Path2D.Double();
                p.moveTo(cx, cy + setengah * 0.85);
                p.curveTo(cx - setengah * 1.25, cy + setengah * 0.05,
                        cx - setengah * 0.75, cy - setengah * 0.85,
                        cx, cy - setengah * 0.28);
                p.curveTo(cx + setengah * 0.75, cy - setengah * 0.85,
                        cx + setengah * 1.25, cy + setengah * 0.05,
                        cx, cy + setengah * 0.85);
                p.closePath();
                yield p;
            }
            case BELAH_KETUPAT -> {
                Path2D p = new Path2D.Double();
                p.moveTo(cx, cy - setengah);
                p.lineTo(cx + setengah * 0.78, cy);
                p.lineTo(cx, cy + setengah);
                p.lineTo(cx - setengah * 0.78, cy);
                p.closePath();
                yield p;
            }
        };
    }

    private static Path2D bintangPath(double cx, double cy, double r) {
        Path2D p = new Path2D.Double();
        double dalam = r * 0.42;
        for (int i = 0; i < 10; i++) {
            double sudut = -Math.PI / 2 + i * Math.PI / 5;
            double radius = i % 2 == 0 ? r : dalam;
            double px = cx + Math.cos(sudut) * radius;
            double py = cy + Math.sin(sudut) * radius;
            if (i == 0) {
                p.moveTo(px, py);
            } else {
                p.lineTo(px, py);
            }
        }
        p.closePath();
        return p;
    }

    private static Color warna(Bentuk bentuk) {
        return switch (bentuk) {
            case LINGKARAN -> new Color(0xFF8FA3);
            case PERSEGI -> new Color(0x6BCB77);
            case PERSEGI_PANJANG -> new Color(0x4D96FF);
            case SEGITIGA -> new Color(0xFFC857);
            case BINTANG -> new Color(0xF4B942);
            case HATI -> new Color(0xF26B9A);
            case OVAL -> new Color(0x9B5DE5);
            case BELAH_KETUPAT -> new Color(0x2EC4B6);
        };
    }
}
