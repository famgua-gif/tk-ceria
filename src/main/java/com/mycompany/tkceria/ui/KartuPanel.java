package com.mycompany.tkceria.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** Panel putih bersudut membulat dengan bayangan tipis. */
public class KartuPanel extends JPanel {

    private Color warna;
    private int radius = 22;

    public KartuPanel() {
        this(Color.WHITE);
    }

    public KartuPanel(Color warna) {
        this(warna, new BorderLayout());
    }

    public KartuPanel(Color warna, LayoutManager layout) {
        super(layout);
        this.warna = warna;
        setOpaque(false);
        setBackground(warna);
    }

    public void setWarna(Color warna) {
        this.warna = warna;
        setBackground(warna);
        repaint();
    }

    public Color getWarna() {
        return warna;
    }

    public void setRadius(int radius) {
        this.radius = Math.max(4, radius);
        repaint();
    }

    public int getRadius() {
        return radius;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(Tema.transparan(0x5B3A29, 20));
        g2.fillRoundRect(2, 4, Math.max(0, w - 4), Math.max(0, h - 5), radius, radius);
        g2.setColor(warna);
        g2.fillRoundRect(0, 0, Math.max(0, w - 2), Math.max(0, h - 2), radius, radius);
        g2.setColor(new Color(0xFFFFFF));
        g2.setStroke(new java.awt.BasicStroke(1f));
        g2.drawRoundRect(1, 1, Math.max(0, w - 4), Math.max(0, h - 4), radius, radius);
        g2.dispose();
        super.paintComponent(g);
    }
}
