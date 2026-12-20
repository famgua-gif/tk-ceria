package com.mycompany.tkceria.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import javax.swing.JButton;

/** Tombol menu samping dengan ikon kecil yang digambar sendiri. */
public class TombolNav extends JButton {

    public enum Ikon {
        DASHBOARD, MAIN, ANAK, PROGRES, PERINGKAT, SOAL, ORTU, AKTIVITAS
    }

    private final Ikon ikon;
    private final Color aksen;
    private boolean aktif;
    private boolean hover;

    public TombolNav(String teks, Ikon ikon, Color aksen) {
        super(teks);
        this.ikon = ikon;
        this.aksen = aksen;
        setFont(Tema.tebal(14));
        setForeground(Tema.TINTA);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setHorizontalAlignment(LEFT);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 8));
        setPreferredSize(new java.awt.Dimension(198, 46));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
        setForeground(aktif ? Tema.TEAL_TUA : Tema.TINTA);
        repaint();
    }

    public boolean isAktif() {
        return aktif;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int bulat = 15;
        if (aktif) {
            g2.setColor(Tema.TEAL_MUDA);
            g2.fillRoundRect(0, 3, w - 2, h - 8, 14, 14);
        } else if (hover) {
            g2.setColor(new Color(0xFFF5E9));
            g2.fillRoundRect(0, 3, w - 2, h - 8, 14, 14);
        }
        if (aktif) {
            g2.setColor(aksen);
            g2.fillRoundRect(0, 12, 4, h - 26, 4, 4);
        }
        int cx = 26;
        int cy = h / 2 - 1;
        g2.setColor(aktif ? aksen : new Color(0xF7F0E6));
        g2.fill(new Ellipse2D.Double(cx - bulat, cy - bulat, bulat * 2, bulat * 2));
        gambarIkon(g2, cx, cy, aktif ? Color.WHITE : Tema.TINTA_LEMBUT);

        g2.setFont(getFont());
        g2.setColor(aktif ? Tema.TEAL_TUA : Tema.TINTA);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(getText(), 52, (h - fm.getHeight()) / 2 + fm.getAscent() - 2);
        g2.dispose();
    }

    private void gambarIkon(Graphics2D g2, int cx, int cy, Color warna) {
        g2.setColor(warna);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (ikon) {
            case DASHBOARD -> {
                Path2D rumah = new Path2D.Double();
                rumah.moveTo(cx - 8, cy - 1);
                rumah.lineTo(cx, cy - 9);
                rumah.lineTo(cx + 8, cy - 1);
                rumah.lineTo(cx + 7, cy + 8);
                rumah.lineTo(cx - 7, cy + 8);
                rumah.closePath();
                g2.draw(rumah);
                g2.drawLine(cx - 2, cy + 8, cx - 2, cy + 2);
                g2.drawLine(cx + 2, cy + 2, cx + 2, cy + 8);
            }
            case MAIN -> {
                Path2D play = new Path2D.Double();
                play.moveTo(cx - 5, cy - 8);
                play.lineTo(cx + 8, cy);
                play.lineTo(cx - 5, cy + 8);
                play.closePath();
                g2.fill(play);
            }
            case ANAK -> {
                g2.fill(new Ellipse2D.Double(cx - 7, cy - 9, 14, 14));
                g2.draw(new java.awt.geom.Arc2D.Double(cx - 9, cy + 1, 18, 16,
                        0, 180, java.awt.geom.Arc2D.OPEN));
            }
            case PROGRES -> {
                g2.fillRoundRect(cx - 8, cy + 1, 4, 8, 3, 3);
                g2.fillRoundRect(cx - 2, cy - 4, 4, 13, 3, 3);
                g2.fillRoundRect(cx + 4, cy - 8, 4, 17, 3, 3);
            }
            case PERINGKAT -> {
                Path2D piala = new Path2D.Double();
                piala.moveTo(cx - 8, cy - 8);
                piala.lineTo(cx + 8, cy - 8);
                piala.lineTo(cx + 5, cy + 1);
                piala.curveTo(cx + 5, cy + 5, cx - 5, cy + 5, cx - 5, cy + 1);
                piala.closePath();
                g2.fill(piala);
                g2.draw(new java.awt.geom.Arc2D.Double(cx - 12, cy - 7, 8, 10,
                        90, 180, java.awt.geom.Arc2D.OPEN));
                g2.draw(new java.awt.geom.Arc2D.Double(cx + 4, cy - 7, 8, 10,
                        270, 180, java.awt.geom.Arc2D.OPEN));
                g2.drawLine(cx, cy + 5, cx, cy + 9);
                g2.drawLine(cx - 5, cy + 9, cx + 5, cy + 9);
            }
            case SOAL -> {
                g2.drawRoundRect(cx - 8, cy - 10, 16, 20, 4, 4);
                g2.drawLine(cx - 4, cy - 4, cx + 4, cy - 4);
                g2.drawLine(cx - 4, cy + 1, cx + 4, cy + 1);
                g2.drawLine(cx - 4, cy + 6, cx + 1, cy + 6);
            }
            case ORTU -> {
                g2.fill(new Ellipse2D.Double(cx - 9, cy - 10, 9, 9));
                g2.fill(new Ellipse2D.Double(cx + 1, cy - 6, 7, 7));
                g2.draw(new java.awt.geom.Arc2D.Double(cx - 13, cy - 1, 17, 15,
                        0, 180, java.awt.geom.Arc2D.OPEN));
                g2.draw(new java.awt.geom.Arc2D.Double(cx + 1, cy + 1, 12, 11,
                        0, 180, java.awt.geom.Arc2D.OPEN));
            }
            case AKTIVITAS -> {
                g2.draw(new Ellipse2D.Double(cx - 9, cy - 9, 18, 18));
                g2.drawLine(cx, cy - 4, cx, cy + 1);
                g2.drawLine(cx, cy + 1, cx + 4, cy + 4);
            }
        }
    }
}
