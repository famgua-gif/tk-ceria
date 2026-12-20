package com.mycompany.tkceria.model;

/** Bentuk geometri yang dipakai pada soal kategori Bentuk. */
public enum Bentuk {

    LINGKARAN("Lingkaran", "Lingkaran tidak memiliki sudut."),
    PERSEGI("Persegi", "Persegi punya empat sisi yang sama panjang."),
    PERSEGI_PANJANG("Persegi Panjang", "Persegi panjang punya dua sisi panjang dan dua sisi pendek."),
    SEGITIGA("Segitiga", "Segitiga memiliki tiga sisi dan tiga sudut."),
    BINTANG("Bintang", "Bintang sering muncul di langit malam."),
    HATI("Hati", "Bentuk hati sering dipakai untuk lambang kasih sayang."),
    OVAL("Oval", "Oval seperti lingkaran yang lonjong."),
    BELAH_KETUPAT("Belah Ketupat", "Belah ketupat memiliki empat sisi yang sama panjang.");

    private final String nama;
    private final String fakta;

    Bentuk(String nama, String fakta) {
        this.nama = nama;
        this.fakta = fakta;
    }

    public String getNama() {
        return nama;
    }

    public String getFakta() {
        return fakta;
    }
}
