package com.mycompany.tkceria.model;

/**
 * Hasil agregasi SQL {@code GROUP BY} untuk satu kategori belajar.
 *
 * <p>Dipakai grafik akurasi per kategori: jumlah sesi dan rata-rata akurasi
 * dihitung di database, bukan di Java.</p>
 */
public class RekapKategori {

    private final KategoriBelajar kategori;
    private final int sesi;
    private final double akurasi;

    public RekapKategori(KategoriBelajar kategori, int sesi, double akurasi) {
        this.kategori = kategori;
        this.sesi = Math.max(0, sesi);
        this.akurasi = akurasi;
    }

    public KategoriBelajar getKategori() {
        return kategori;
    }

    public int getSesi() {
        return sesi;
    }

    public double getAkurasi() {
        return akurasi;
    }
}
