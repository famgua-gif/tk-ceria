package com.mycompany.tkceria.model;

import java.awt.Color;

/**
 * Empat kategori belajar yang tersedia.
 *
 * <p>Enum dipakai agar kategori tidak bisa salah ketik dan warna/ikon
 * kategori otomatis konsisten di seluruh aplikasi.</p>
 */
public enum KategoriBelajar {

    HEWAN("HEWAN", "Hewan", "Kenali hewan dan namanya",
            "/assets/animals.png", new Color(0xEF7B8A), new Color(0xFFE4E8)),
    HURUF("HURUF", "Huruf", "Kenali huruf besar dan kecil",
            "/assets/letters.png", new Color(0x9B5DE5), new Color(0xEEE4FF)),
    ANGKA("ANGKA", "Angka", "Berhitung sambil bermain",
            "/assets/numbers.png", new Color(0x3E8EF7), new Color(0xE1F0FF)),
    BENTUK("BENTUK", "Bentuk", "Temukan bentuk di sekitarmu",
            "/assets/shapes.png", new Color(0xF2B705), new Color(0xFFF2C4));

    private final String kode;
    private final String label;
    private final String deskripsi;
    private final String ikon;
    private final Color warna;
    private final Color warnaMuda;

    KategoriBelajar(String kode, String label, String deskripsi,
            String ikon, Color warna, Color warnaMuda) {
        this.kode = kode;
        this.label = label;
        this.deskripsi = deskripsi;
        this.ikon = ikon;
        this.warna = warna;
        this.warnaMuda = warnaMuda;
    }

    public String getKode() {
        return kode;
    }

    public String getLabel() {
        return label;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public String getIkon() {
        return ikon;
    }

    public Color getWarna() {
        return warna;
    }

    public Color getWarnaMuda() {
        return warnaMuda;
    }

    public static KategoriBelajar dariKode(String kode) {
        if (kode != null) {
            for (KategoriBelajar k : values()) {
                if (k.getKode().equalsIgnoreCase(kode)) {
                    return k;
                }
            }
        }
        return HEWAN;
    }
}
