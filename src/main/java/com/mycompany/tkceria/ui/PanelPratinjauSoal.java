package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.Pertanyaan;
import com.mycompany.tkceria.util.AsetGambar;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;

/**
 * Pratinjau kecil sebuah soal.
 *
 * <p>Kalau guru sudah memasang gambar sendiri, gambar itu yang tampil. Kalau
 * belum, pratinjau memakai ilustrasi bawaan sehingga guru bisa membandingkan
 * sebelum mengganti.</p>
 */
public class PanelPratinjauSoal extends JPanel {

    private Pertanyaan soal;
    private String gambarPath = "";

    public PanelPratinjauSoal() {
        setOpaque(false);
        setPreferredSize(new Dimension(150, 120));
        setMinimumSize(new Dimension(90, 78));
    }

    public void setSoal(Pertanyaan soal) {
        this.soal = soal;
        this.gambarPath = soal == null ? "" : soal.getGambarPath();
        repaint();
    }

    public void setSoal(Pertanyaan soal, String gambarPath) {
        this.soal = soal;
        this.gambarPath = gambarPath == null ? "" : gambarPath;
        repaint();
    }

    public Pertanyaan getSoal() {
        return soal;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        Shape bentuk = new RoundRectangle2D.Double(0, 0, Math.max(0, w - 2),
                Math.max(0, h - 2), 18, 18);
        Color muda = soal == null ? Tema.KREM : soal.getKategori().getWarnaMuda();
        g2.setColor(muda);
        g2.fill(bentuk);
        g2.setClip(bentuk);
        g2.setColor(Tema.transparan(0xFFFFFF, 70));
        g2.fill(new Ellipse2D.Double(-30, -34, 92, 92));
        g2.setClip(null);
        g2.setColor(Tema.transparan(0xFFFFFF, 120));
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(bentuk);

        if (soal != null) {
            BufferedImage gambar = AsetGambar.muat(gambarPath);
            if (gambar != null) {
                BufferedImage pas = AsetGambar.sesuaikan(gambar,
                        Math.max(20, w - 18), Math.max(20, h - 18));
                if (pas != null) {
                    int x = (w - pas.getWidth()) / 2;
                    int y = (h - pas.getHeight()) / 2;
                    g2.drawImage(pas, x, y, null);
                }
            } else {
                Graphics2D seni = (Graphics2D) g2.create();
                seni.translate(9, 7);
                soal.gambarVisual(seni, Math.max(20, w - 18), Math.max(20, h - 14));
                seni.dispose();
            }
        }
        g2.dispose();
    }
}
