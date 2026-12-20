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
import javax.swing.JButton;

/** Tombol membulat dengan efek hover, bisa dipakai sebagai tombol utama atau outline. */
public class TombolBulat extends JButton {

    private Color warnaLatar;
    private Color warnaTeks;
    private Color warnaGaris;
    private boolean gayaGaris;
    private int radius = 16;
    private boolean hover;
    private boolean tekan;

    public TombolBulat(String teks) {
        this(teks, Tema.TEAL, Color.WHITE);
    }

    public TombolBulat(String teks, Color latar, Color teksWarna) {
        super(teks);
        this.warnaLatar = latar;
        this.warnaTeks = teksWarna;
        this.warnaGaris = latar;
        setFont(Tema.tebal(14));
        setForeground(teksWarna);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 18, 8, 18));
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

            @Override
            public void mousePressed(MouseEvent e) {
                tekan = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                tekan = false;
                repaint();
            }
        });
    }

    public void setWarnaLatar(Color warna) {
        this.warnaLatar = warna;
        this.warnaGaris = warna;
        repaint();
    }

    public void setWarnaTeks(Color warna) {
        this.warnaTeks = warna;
        setForeground(warna);
        repaint();
    }

    public void setGayaGaris(boolean gayaGaris) {
        this.gayaGaris = gayaGaris;
        repaint();
    }

    public void setWarnaGaris(Color warna) {
        this.warnaGaris = warna;
        repaint();
    }

    public void setRadius(int radius) {
        this.radius = Math.max(2, radius);
        repaint();
    }

    private Color latarSekarang() {
        if (!isEnabled()) {
            return new Color(0xEDE5DC);
        }
        if (gayaGaris) {
            return hover ? campur(Color.WHITE, warnaLatar, 0.13) : Color.WHITE;
        }
        return tekan ? gelap(warnaLatar, 0.10)
                : hover ? gelap(warnaLatar, 0.05) : warnaLatar;
    }

    private Color teksSekarang() {
        if (!isEnabled()) {
            return new Color(0xA79A91);
        }
        return warnaTeks;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        if (isEnabled() && !gayaGaris) {
            g2.setColor(Tema.transparan(0x5B3A29, 26));
            g2.fillRoundRect(1, 3, Math.max(0, w - 2), Math.max(0, h - 3), radius, radius);
        }
        g2.setColor(latarSekarang());
        g2.fillRoundRect(0, 0, Math.max(0, w - 1), Math.max(0, h - 4), radius, radius);
        if (gayaGaris) {
            g2.setColor(warnaGaris);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(1, 1, Math.max(0, w - 3), Math.max(0, h - 6), radius, radius);
        }
        String teks = getText();
        g2.setFont(getFont());
        g2.setColor(teksSekarang());
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(teks)) / 2;
        int ty = (h - 4 - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(teks, tx, ty);
        g2.dispose();
    }

    static Color gelap(Color c, double persen) {
        int r = (int) (c.getRed() * (1 - persen));
        int g = (int) (c.getGreen() * (1 - persen));
        int b = (int) (c.getBlue() * (1 - persen));
        return new Color(Math.max(0, r), Math.max(0, g), Math.max(0, b));
    }

    static Color campur(Color a, Color b, double porsiB) {
        double p = Math.max(0, Math.min(1, porsiB));
        return new Color(
                (int) (a.getRed() * (1 - p) + b.getRed() * p),
                (int) (a.getGreen() * (1 - p) + b.getGreen() * p),
                (int) (a.getBlue() * (1 - p) + b.getBlue() * p));
    }
}
