package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.KategoriBelajar;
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
 * Area gambar soal. Subclass Pertanyaan menggambar isinya lewat polymorphism.
 *
 * <p>Bila guru sudah memasang gambar pengganti, gambar itu yang tampil.
 * Kalau belum, ilustrasi bawaan hasil gambar Java2D yang dipakai.</p>
 */
public class PanelVisualSoal extends JPanel {

    private Pertanyaan soal;
    private KategoriBelajar kategori = KategoriBelajar.HEWAN;

    public PanelVisualSoal() {
        setOpaque(false);
        setPreferredSize(new Dimension(450, 300));
    }

    public void setSoal(Pertanyaan soal) {
        this.soal = soal;
        if (soal != null) {
            this.kategori = soal.getKategori();
        }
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
                Math.max(0, h - 2), 28, 28);
        g2.setColor(kategori.getWarnaMuda());
        g2.fill(bentuk);
        g2.setClip(bentuk);
        g2.setColor(Tema.transparan(0xFFFFFF, 75));
        g2.fill(new Ellipse2D.Double(-50, -60, 170, 170));
        g2.fill(new Ellipse2D.Double(w - 120, h - 100, 170, 170));
        g2.setClip(null);
        g2.setColor(Tema.transparan(0xFFFFFF, 110));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(bentuk);

        if (soal != null) {
            BufferedImage gambar = AsetGambar.muat(soal.getGambarPath());
            if (gambar != null) {
                BufferedImage pas = AsetGambar.sesuaikan(gambar,
                        Math.max(20, w - 56), Math.max(20, h - 48));
                if (pas != null) {
                    int x = (w - pas.getWidth()) / 2;
                    int y = (h - pas.getHeight()) / 2;
                    g2.drawImage(pas, x, y, null);
                }
            } else {
                Graphics2D seni = (Graphics2D) g2.create();
                seni.translate(22, 18);
                soal.gambarVisual(seni, Math.max(20, w - 44), Math.max(20, h - 36));
                seni.dispose();
            }
        }
        g2.dispose();
    }
}
