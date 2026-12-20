package com.mycompany.tkceria.model;

/**
 * Ringkasan laporan hasil belajar yang dihitung database dengan
 * {@code COUNT(*)}, {@code SUM(...)}, dan {@code AVG(...)}.
 *
 * <p>Dipakai summary bar di bawah tabel riwayat (Pertemuan 11 & 12) supaya
 * angka ringkasan selalu sama dengan data yang sedang ditampilkan.</p>
 */
public class RingkasanLaporan {

    private final int sesi;
    private final int bintang;
    private final int poin;
    private final double akurasi;

    public RingkasanLaporan(int sesi, int bintang, int poin, double akurasi) {
        this.sesi = Math.max(0, sesi);
        this.bintang = Math.max(0, bintang);
        this.poin = Math.max(0, poin);
        this.akurasi = akurasi;
    }

    public int getSesi() {
        return sesi;
    }

    public int getBintang() {
        return bintang;
    }

    public int getPoin() {
        return poin;
    }

    public double getAkurasi() {
        return akurasi;
    }
}
