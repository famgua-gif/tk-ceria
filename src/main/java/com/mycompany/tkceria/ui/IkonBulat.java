package com.mycompany.tkceria.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/** Lingkaran berisi satu huruf/simbol untuk mempercantik kartu statistik. */
public class IkonBulat extends JComponent {

    private String teks;
    private Color latar;
    private Color teksWarna;
    private int ukuran;

    public IkonBulat(String teks, Color latar, Color teksWarna, int ukuran) {
        this.teks = teks;
        this.latar = latar;
        this.teksWarna = teksWarna;
        this.ukuran = Math.max(20, ukuran);
        setOpaque(false);
        setPreferredSize(new Dimension(this.ukuran, this.ukuran));
        setMinimumSize(new Dimension(this.ukuran, this.ukuran));
        setMaximumSize(new Dimension(this.ukuran, this.ukuran));
    }

    public void setTeks(String teks) {
        this.teks = teks;
        repaint();
    }

    public void setLatar(Color latar) {
        this.latar = latar;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int d = Math.min(getWidth(), getHeight()) - 2;
        int x = (getWidth() - d) / 2;
        int y = (getHeight() - d) / 2;
        g2.setColor(latar);
        g2.fillOval(x, y, d, d);
        g2.setColor(new Color(255, 255, 255, 55));
        g2.fillOval(x + d / 7, y + d / 8, d / 3, d / 4);
        g2.setColor(teksWarna);
        g2.setFont(Tema.perluSimbol(teks) ? Tema.simbol(Math.max(12, (int) (d * 0.42)))
                : Tema.judul(Math.max(12, (int) (d * 0.42))));
        FontMetrics fm = g2.getFontMetrics();
        int tx = x + (d - fm.stringWidth(teks)) / 2;
        int ty = y + (d - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(teks, tx, ty);
        g2.dispose();
    }
}
