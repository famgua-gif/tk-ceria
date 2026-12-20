package com.mycompany.tkceria.model;

import java.awt.Color;
import java.util.Locale;

/** Hewan yang dipakai pada soal kategori Hewan. */
public enum Hewan {

    KUCING("Kucing", "Kucing suka makan ikan dan berjemur.",
            new Color(0xF4A261), new Color(0xFFE0B2)),
    ANJING("Anjing", "Anjing adalah sahabat manusia yang setia.",
            new Color(0xC98B5B), new Color(0xF2D2B6)),
    KELINCI("Kelinci", "Kelinci suka melompat dan makan wortel.",
            new Color(0xF6E7D8), new Color(0xF7B6C2)),
    IKAN("Ikan", "Ikan bernapas dengan insang di dalam air.",
            new Color(0x5DADE2), new Color(0xEAF6FF)),
    GAJAH("Gajah", "Gajah memakai belalainya untuk mengambil makanan.",
            new Color(0x9AA5B1), new Color(0xE4E9EE)),
    SINGA("Singa", "Singa jantan memiliki rambut tebal di kepalanya.",
            new Color(0xE9B44C), new Color(0xFFE7A8)),
    BURUNG("Burung", "Burung terbang menggunakan sayapnya.",
            new Color(0x64B5F6), new Color(0xD8ECFF)),
    KURA_KURA("Kura-kura", "Kura-kura membawa rumahnya di punggung.",
            new Color(0x6BBF59), new Color(0xDDF3D6));

    private static final String FOLDER_GAMBAR = "assets/hewan";

    private final String nama;
    private final String fakta;
    private final Color warna;
    private final Color warnaAksen;

    Hewan(String nama, String fakta, Color warna, Color warnaAksen) {
        this.nama = nama;
        this.fakta = fakta;
        this.warna = warna;
        this.warnaAksen = warnaAksen;
    }

    public String getNama() {
        return nama;
    }

    public String getFakta() {
        return fakta;
    }

    public Color getWarna() {
        return warna;
    }

    public Color getWarnaAksen() {
        return warnaAksen;
    }

    /** Path relatif foto bawaan hewan, terbundel di dalam JAR. */
    public String getGambarBawaan() {
        String berkas = name().toLowerCase(Locale.ROOT).replace('_', '-') + ".jpg";
        return FOLDER_GAMBAR + "/" + berkas;
    }
}
