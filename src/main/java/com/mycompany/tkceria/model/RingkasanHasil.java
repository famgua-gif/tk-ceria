package com.mycompany.tkceria.model;

/**
 * Ringkasan satu TK yang dihitung dengan fungsi agregasi SQLite.
 *
 * <p>Query-nya memakai {@code COUNT(*)}, {@code COALESCE(SUM(...), 0)},
 * {@code AVG(...)} dan {@code COUNT(DISTINCT ...)} sehingga kartu statistik
 * dashboard tidak perlu menarik seluruh riwayat ke memori.</p>
 */
public class RingkasanHasil {

    private final int sesi;
    private final int anakAktif;
    private final int bintang;
    private final int poin;
    private final double akurasi;

    public RingkasanHasil(int sesi, int anakAktif, int bintang, int poin, double akurasi) {
        this.sesi = Math.max(0, sesi);
        this.anakAktif = Math.max(0, anakAktif);
        this.bintang = Math.max(0, bintang);
        this.poin = Math.max(0, poin);
        this.akurasi = akurasi;
    }

    public int getSesi() {
        return sesi;
    }

    public int getAnakAktif() {
        return anakAktif;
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
