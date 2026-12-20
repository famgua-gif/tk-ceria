package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.KategoriBelajar;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.JPanel;

/** Grafik batang akurasi untuk empat kategori belajar. */
public class GrafikKategori extends JPanel {

    public record Bar(double akurasi, int sesi) {
    }

    private final Map<KategoriBelajar, Bar> data = new EnumMap<>(KategoriBelajar.class);

    public GrafikKategori() {
        setOpaque(false);
        setPreferredSize(new Dimension(360, 180));
        setMinimumSize(new Dimension(120, 120));
    }

    public void setData(Map<KategoriBelajar, Bar> dataBaru) {
        data.clear();
        if (dataBaru != null) {
            data.putAll(dataBaru);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int pad = 4;
        int baris = 4;
        int tinggiBaris = Math.max(26, (h - pad * 2) / baris);
        int labelX = 34;
        int barX = Math.min(140, Math.max(118, w / 3));
        int teksKanan = 64;
        int barW = Math.max(20, w - barX - teksKanan - 6);

        for (int i = 0; i < KategoriBelajar.values().length; i++) {
            KategoriBelajar kategori = KategoriBelajar.values()[i];
            int y = pad + i * tinggiBaris;
            int cy = y + tinggiBaris / 2;
            BufferedImage ikon = Tema.ikon(kategori.getIkon(), 24, 24);
            if (ikon != null) {
                g2.drawImage(ikon, 2, cy - 12, null);
            } else {
                g2.setColor(kategori.getWarna());
                g2.fillOval(4, cy - 8, 16, 16);
            }
            g2.setFont(Tema.tebal(12));
            g2.setColor(Tema.TINTA);
            g2.drawString(kategori.getLabel(), labelX, cy + 5);

            Bar b = data.getOrDefault(kategori, new Bar(0, 0));
            int trackY = cy - 6;
            g2.setColor(new Color(0xF5EBDD));
            g2.fillRoundRect(barX, trackY, barW, 12, 12, 12);
            int isi = (int) Math.round(barW * Math.max(0, Math.min(100, b.akurasi())) / 100.0);
            if (b.sesi() > 0 && isi > 0) {
                g2.setColor(kategori.getWarna());
                g2.fillRoundRect(barX, trackY, Math.max(12, isi), 12, 12, 12);
            }
            g2.setFont(Tema.tebal(12));
            g2.setColor(b.sesi() == 0 ? Tema.TINTA_LEMBUT : Tema.TINTA);
            String teks = b.sesi() == 0 ? "Belum ada" : Tema.persen(b.akurasi());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(teks, barX + barW + 8, cy + 5);
            g2.setColor(new Color(0xF0E1D0));
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(2, y + tinggiBaris - 2, w - 8, y + tinggiBaris - 2);
        }
        g2.dispose();
    }
}
