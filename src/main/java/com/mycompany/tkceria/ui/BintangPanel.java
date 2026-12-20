package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.util.BentukArt;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;

/** Menampilkan rating 0-3 bintang. */
public class BintangPanel extends JComponent {

    private int bintang;
    private final int ukuran;
    private javax.swing.Timer timer;
    private double progres = 1.0;

    public BintangPanel(int bintang, int ukuran) {
        this.bintang = Math.max(0, Math.min(3, bintang));
        this.ukuran = Math.max(18, ukuran);
        setOpaque(false);
        setPreferredSize(new Dimension(this.ukuran * 3 + 24, this.ukuran + 8));
    }

    public void setBintang(int bintang) {
        this.bintang = Math.max(0, Math.min(3, bintang));
        repaint();
    }

    public void animasi() {
        progres = 0;
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
        timer = new javax.swing.Timer(18, e -> {
            progres += 0.035;
            if (progres >= 1) {
                progres = 1;
                timer.stop();
            }
            repaint();
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double r = ukuran * 0.44;
        double gap = ukuran * 0.18;
        double total = 6 * r + 2 * gap;
        double x = (getWidth() - total) / 2 + r;
        double y = getHeight() / 2.0;
        for (int i = 0; i < 3; i++) {
            double p = Math.max(0, Math.min(1, (progres - i * 0.18) / 0.55));
            if (p <= 0) {
                x += 2 * r + gap;
                continue;
            }
            double skala = 0.65 + 0.35 * (1 - Math.pow(1 - p, 3));
            boolean aktif = i < bintang;
            BentukArt.bintang(g2, x, y, r * skala,
                    aktif ? Tema.KUNING : new java.awt.Color(0xE7DCD0));
            x += 2 * r + gap;
        }
        g2.dispose();
    }
}
