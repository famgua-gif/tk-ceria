package com.mycompany.tkceria.model;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Soal memasangkan huruf besar dengan huruf kecil. */
public class SoalHuruf extends Pertanyaan {

    private static final Random ACAK = new Random();
    private static final char[] HURUF = {
        'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'K', 'M',
        'N', 'P', 'R', 'S', 'T', 'U', 'V', 'W', 'Y', 'Z'
    };

    private final char huruf;
    private final boolean tanyaKecil;

    public SoalHuruf() {
        this(HURUF[ACAK.nextInt(HURUF.length)], ACAK.nextInt(10) < 6);
    }

    private SoalHuruf(char huruf, boolean tanyaKecil) {
        super(KategoriBelajar.HURUF,
                tanyaKecil
                        ? "Mana huruf kecil dari " + huruf + "?"
                        : "Mana huruf besar dari " + Character.toLowerCase(huruf) + "?",
                buatPilihan(tanyaKecil ? String.valueOf(Character.toLowerCase(huruf))
                        : String.valueOf(huruf),
                        daftarHuruf(tanyaKecil), ACAK),
                tanyaKecil ? String.valueOf(Character.toLowerCase(huruf))
                        : String.valueOf(huruf),
                "Huruf " + huruf + " adalah huruf ke-" + (huruf - 'A' + 1) + " dalam alfabet.");
        this.huruf = huruf;
        this.tanyaKecil = tanyaKecil;
    }

    /** Membuat soal untuk huruf tertentu; dipakai galeri gambar guru. */
    public static SoalHuruf buat(char huruf, boolean tanyaKecil) {
        char besar = Character.toUpperCase(huruf);
        boolean ada = false;
        for (char c : HURUF) {
            if (c == besar) {
                ada = true;
                break;
            }
        }
        return new SoalHuruf(ada ? besar : HURUF[0], tanyaKecil);
    }

    public boolean isTanyaKecil() {
        return tanyaKecil;
    }

    @Override
    public String getKunciVisual() {
        return "HURUF:" + huruf + ":" + (tanyaKecil ? "kecil" : "besar");
    }

    private static List<String> daftarHuruf(boolean kecil) {
        List<String> hasil = new ArrayList<>();
        for (char c : HURUF) {
            hasil.add(String.valueOf(kecil ? Character.toLowerCase(c) : c));
        }
        return hasil;
    }

    public char getHuruf() {
        return huruf;
    }

    @Override
    public void gambarVisual(Graphics2D g, int lebar, int tinggi) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int sisi = Math.min(lebar, tinggi) - 24;
        int x = (lebar - sisi) / 2;
        int y = (tinggi - sisi) / 2;
        g.setColor(new Color(0x9B5DE5));
        g.fillRoundRect(x, y, sisi, sisi, 32, 32);
        g.setColor(new Color(255, 255, 255, 190));
        g.fillRoundRect(x + 10, y + 10, sisi - 20, sisi - 20, 24, 24);

        String tampil = tanyaKecil ? String.valueOf(huruf)
                : String.valueOf(Character.toLowerCase(huruf));
        int ukuran = (int) (sisi * 0.62);
        g.setFont(new Font("Comic Sans MS", Font.BOLD, ukuran));
        FontMetrics fm = g.getFontMetrics();
        int tx = x + (sisi - fm.stringWidth(tampil)) / 2;
        int ty = y + (sisi - fm.getHeight()) / 2 + fm.getAscent();
        g.setColor(new Color(0x5B3A8E));
        g.drawString(tampil, tx, ty);
    }
}
