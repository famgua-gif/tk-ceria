package com.mycompany.tkceria.ui;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** Latar belakang cream dengan lingkaran pastel dan bintik-bintik halus. */
public class LatarPanel extends JPanel {

    public LatarPanel() {
        super();
        setOpaque(true);
        setBackground(Tema.LATAR);
    }

    public LatarPanel(LayoutManager layout) {
        super(layout);
        setOpaque(true);
        setBackground(Tema.LATAR);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, Tema.LATAR, 0, h, new Color(0xFFFDF9)));
        g2.fillRect(0, 0, w, h);

        g2.setColor(Tema.transparan(0xFFE2B8, 95));
        g2.fillOval(-100, -120, 360, 360);
        g2.setColor(Tema.transparan(0xCDEFFF, 85));
        g2.fillOval(w - 300, h - 230, 420, 420);
        g2.setColor(Tema.transparan(0xF7D8E8, 80));
        g2.fillOval(w - 160, -100, 250, 250);
        g2.setColor(Tema.transparan(0xDDF3D6, 75));
        g2.fillOval(-130, h - 190, 310, 310);

        g2.setColor(Tema.transparan(0xE9CFB4, 100));
        int[][] titik = {
            {90, 90}, {170, 44}, {300, 120}, {430, 56}, {560, 130},
            {720, 70}, {860, 140}, {1030, 52}, {1140, 110},
            {150, 330}, {360, 410}, {610, 360}, {820, 470},
            {1000, 330}, {1160, 420}, {220, 610}, {520, 640},
            {900, 620}, {1100, 570}
        };
        for (int[] t : titik) {
            if (t[0] < w && t[1] < h) {
                g2.fillOval(t[0], t[1], 5, 5);
            }
        }
        g2.dispose();
    }
}
