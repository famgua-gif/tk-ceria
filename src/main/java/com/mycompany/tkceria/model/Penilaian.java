package com.mycompany.tkceria.model;

/**
 * Interface penilaian hasil belajar.
 *
 * <p>GUI tidak perlu tahu rumus bintang. GUI hanya meminta object penilaian
 * untuk menghitung bintang dan menentukan pujian. Implementasi bisa diganti
 * tanpa mengubah halaman-halaman game.</p>
 */
public interface Penilaian {

    int hitungBintang(int benar, int total);

    String predikat(int benar, int total);
}
