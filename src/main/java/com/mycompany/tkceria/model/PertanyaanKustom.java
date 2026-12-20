package com.mycompany.tkceria.model;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Soal buatan guru yang tampil seperti soal bawaan.
 *
 * <p>Subclass ini membuktikan polymorphism: {@code GamePanel} hanya tahu
 * {@link Pertanyaan}, tetapi gambar dan teksnya berasal dari data guru.</p>
 */
public class PertanyaanKustom extends Pertanyaan {

    private final int soalId;

    public PertanyaanKustom(SoalKustom soal) {
        super(soal.getKategori(), soal.getTeks(), soal.getPilihan(),
                soal.getJawaban(), soal.getFakta());
        this.soalId = soal.getId();
        setGambarPath(soal.getGambar());
    }

    public int getSoalId() {
        return soalId;
    }

    @Override
    public String getKunci() {
        return "CUSTOM:" + (soalId > 0 ? soalId : getTeks() + "|" + getJawabanBenar());
    }

    @Override
    public String getKunciVisual() {
        return "CUSTOM:" + (soalId > 0 ? soalId : getTeks());
    }

    /** Tanpa gambar, soal custom tetap tampil rapi dengan kartu tanda tanya. */
    @Override
    public void gambarVisual(Graphics2D g, int lebar, int tinggi) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int sisi = Math.min(lebar, tinggi) - 18;
        int x = (lebar - sisi) / 2;
        int y = (tinggi - sisi) / 2;
        g.setColor(getKategori().getWarna());
        g.fill(new RoundRectangle2D.Double(x, y, sisi, sisi, 34, 34));
        g.setColor(new Color(255, 255, 255, 205));
        g.fill(new RoundRectangle2D.Double(x + 11, y + 11, sisi - 22, sisi - 22, 26, 26));
        g.setColor(getKategori().getWarna());
        g.fill(new Ellipse2D.Double(x + sisi * 0.30, y + sisi * 0.30,
                sisi * 0.40, sisi * 0.40));
        g.setColor(Color.WHITE);
        g.setFont(new java.awt.Font("Comic Sans MS", java.awt.Font.BOLD,
                (int) (sisi * 0.26)));
        FontMetrics fm = g.getFontMetrics();
        String tanda = "?";
        int tx = x + (int) (sisi * 0.50 - fm.stringWidth(tanda) / 2.0);
        int ty = y + (int) (sisi * 0.50 + fm.getAscent() / 2.0 - 2);
        g.drawString(tanda, tx, ty);
    }
}
