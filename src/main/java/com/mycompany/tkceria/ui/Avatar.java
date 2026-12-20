package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.Anak;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/** Avatar bulat berisi inisial nama anak. */
public class Avatar extends JComponent {

    private String inisial = "?";
    private Color warna = Tema.TEAL;
    private int ukuran = 64;

    public Avatar(Anak anak, int ukuran) {
        this(anak == null ? "?" : anak.getInisial(),
                anak == null ? Tema.TEAL : anak.getWarnaAwt(), ukuran);
    }

    public Avatar(String inisial, Color warna, int ukuran) {
        this.inisial = inisial;
        this.warna = warna;
        this.ukuran = Math.max(24, ukuran);
        setOpaque(false);
        setPreferredSize(new Dimension(this.ukuran, this.ukuran));
        setMinimumSize(new Dimension(this.ukuran, this.ukuran));
    }

    public void setAnak(Anak anak) {
        if (anak != null) {
            inisial = anak.getInisial();
            warna = anak.getWarnaAwt();
        }
        repaint();
    }

    public void setWarna(Color warna) {
        this.warna = warna;
        repaint();
    }

    public void setInisial(String inisial) {
        this.inisial = inisial;
        repaint();
    }

    public void setUkuran(int ukuran) {
        this.ukuran = Math.max(24, ukuran);
        setPreferredSize(new Dimension(this.ukuran, this.ukuran));
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int d = Math.min(w, h) - 6;
        int x = (w - d) / 2;
        int y = (h - d) / 2;
        g2.setColor(new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 55));
        g2.fillOval(x - 2, y - 2, d + 4, d + 4);
        g2.setColor(warna);
        g2.fillOval(x, y, d, d);
        g2.setColor(new Color(255, 255, 255, 100));
        g2.fillOval(x + d / 7, y + d / 7, d / 3, d / 4);
        g2.setColor(Color.WHITE);
        g2.setFont(Tema.judul(Math.max(14, (int) (d * 0.38))));
        FontMetrics fm = g2.getFontMetrics();
        int tx = x + (d - fm.stringWidth(inisial)) / 2;
        int ty = y + (d - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(inisial, tx, ty);
        g2.dispose();
    }
}
