package com.mycompany.tkceria.model;

import com.mycompany.tkceria.util.BentukArt;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Soal mengenali bentuk geometri. */
public class SoalBentuk extends Pertanyaan {

    private static final Random ACAK = new Random();

    private final Bentuk bentuk;

    public SoalBentuk() {
        this(Bentuk.values()[ACAK.nextInt(Bentuk.values().length)]);
    }

    private SoalBentuk(Bentuk bentuk) {
        super(KategoriBelajar.BENTUK, "Bentuk apa ini?",
                buatPilihan(bentuk.getNama(), namaSemua(), ACAK),
                bentuk.getNama(), bentuk.getFakta());
        this.bentuk = bentuk;
    }

    /** Membuat soal untuk bentuk tertentu; dipakai galeri gambar guru. */
    public static SoalBentuk buat(Bentuk bentuk) {
        return new SoalBentuk(bentuk);
    }

    @Override
    public String getKunciVisual() {
        return "BENTUK:" + bentuk.name();
    }

    private static List<String> namaSemua() {
        List<String> hasil = new ArrayList<>();
        for (Bentuk b : Bentuk.values()) {
            hasil.add(b.getNama());
        }
        return hasil;
    }

    public Bentuk getBentuk() {
        return bentuk;
    }

    @Override
    public void gambarVisual(Graphics2D g, int lebar, int tinggi) {
        BentukArt.gambar(g, bentuk, 0, 0, lebar, tinggi);
    }
}
