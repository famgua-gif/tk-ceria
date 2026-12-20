package com.mycompany.tkceria.model;

import com.mycompany.tkceria.util.AsetGambar;
import com.mycompany.tkceria.util.HewanArt;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Soal mengenali hewan dari gambarnya. */
public class SoalHewan extends Pertanyaan {

    private static final Random ACAK = new Random();

    private final Hewan hewan;

    public SoalHewan() {
        this(Hewan.values()[ACAK.nextInt(Hewan.values().length)]);
    }

    private SoalHewan(Hewan hewan) {
        super(KategoriBelajar.HEWAN, "Hewan apa ini?",
                buatPilihan(hewan.getNama(), namaSemua(), ACAK),
                hewan.getNama(), hewan.getFakta());
        this.hewan = hewan;
    }

    /** Membuat soal untuk hewan tertentu; dipakai galeri gambar guru. */
    public static SoalHewan buat(Hewan hewan) {
        return new SoalHewan(hewan);
    }

    @Override
    public String getKunciVisual() {
        return "HEWAN:" + hewan.name();
    }

    private static List<String> namaSemua() {
        List<String> hasil = new ArrayList<>();
        for (Hewan h : Hewan.values()) {
            hasil.add(h.getNama());
        }
        return hasil;
    }

    public Hewan getHewan() {
        return hewan;
    }

    @Override
    public void gambarVisual(Graphics2D g, int lebar, int tinggi) {
        if (!AsetGambar.gambarPas(g, hewan.getGambarBawaan(), 0, 0, lebar, tinggi)) {
            HewanArt.gambar(g, hewan, 0, 0, lebar, tinggi);
        }
    }
}
