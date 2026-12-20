package com.mycompany.tkceria.model;

import com.mycompany.tkceria.util.BentukArt;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Soal berhitung jumlah bintang. */
public class SoalAngka extends Pertanyaan {

    private static final Random ACAK = new Random();
    private static final Color[] WARNA = {
        new Color(0xF4B942), new Color(0xEF7B8A), new Color(0x4D96FF),
        new Color(0x9B5DE5), new Color(0x43AA8B)
    };
    private static final String[] FAKTA = {
        "Satu itu seperti satu matahari.",
        "Dua itu seperti dua sepatu.",
        "Tiga itu seperti tiga roda sepeda.",
        "Empat itu seperti empat kaki meja.",
        "Lima itu seperti lima jari di tangan.",
        "Enam itu seperti enam sisi kubus.",
        "Tujuh itu seperti tujuh hari dalam seminggu.",
        "Delapan itu seperti delapan kaki laba-laba.",
        "Sembilan lebih sedikit dari sepuluh."
    };

    private final int angka;

    public SoalAngka() {
        this(ACAK.nextInt(9) + 1);
    }

    private SoalAngka(int angka) {
        super(KategoriBelajar.ANGKA, "Ada berapa bintang?",
                buatPilihan(String.valueOf(angka), daftarAngka(), ACAK),
                String.valueOf(angka), FAKTA[angka - 1]);
        this.angka = angka;
    }

    /** Membuat soal untuk jumlah bintang tertentu; dipakai galeri gambar guru. */
    public static SoalAngka buat(int angka) {
        int nilai = Math.max(1, Math.min(9, angka));
        return new SoalAngka(nilai);
    }

    @Override
    public String getKunciVisual() {
        return "ANGKA:" + angka;
    }

    private static List<String> daftarAngka() {
        List<String> hasil = new ArrayList<>();
        for (int i = 1; i <= 9; i++) {
            hasil.add(String.valueOf(i));
        }
        return hasil;
    }

    public int getAngka() {
        return angka;
    }

    @Override
    public void gambarVisual(Graphics2D g, int lebar, int tinggi) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int kolom = angka <= 3 ? angka : 3;
        int baris = (int) Math.ceil(angka / (double) kolom);
        double radius = Math.min(lebar / (kolom * 2.8), tinggi / (baris * 2.8));
        double jarakX = radius * 2.45;
        double jarakY = radius * 2.45;
        double totalW = (kolom - 1) * jarakX;
        double totalH = (baris - 1) * jarakY;
        double mulaiX = (lebar - totalW) / 2.0;
        double mulaiY = (tinggi - totalH) / 2.0;
        for (int i = 0; i < angka; i++) {
            int r = i / kolom;
            int c = i % kolom;
            double cx = mulaiX + c * jarakX;
            double cy = mulaiY + r * jarakY;
            BentukArt.bintang(g, cx, cy, radius, WARNA[i % WARNA.length]);
        }
    }
}
