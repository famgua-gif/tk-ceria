package com.mycompany.tkceria.model;

/**
 * Satu baris papan peringkat siswa dalam satu TK.
 *
 * <p>Objek ini menggabungkan data anak dengan rekap poin, sesi, bintang, dan
 * akurasi. Nomor peringkat diisi setelah daftar diurutkan oleh DAO.</p>
 */
public class Peringkat {

    private final Anak anak;
    private final int poin;
    private final int sesi;
    private final int bintang;
    private final double akurasi;
    private int nomor;

    public Peringkat(Anak anak, int poin, int sesi, int bintang, double akurasi) {
        if (anak == null) {
            throw new IllegalArgumentException("Anak tidak boleh kosong.");
        }
        this.anak = anak;
        this.poin = Math.max(0, poin);
        this.sesi = Math.max(0, sesi);
        this.bintang = Math.max(0, bintang);
        this.akurasi = Math.max(0, Math.min(100, akurasi));
    }

    public Anak getAnak() {
        return anak;
    }

    public int getPoin() {
        return poin;
    }

    public int getSesi() {
        return sesi;
    }

    public int getBintang() {
        return bintang;
    }

    public double getAkurasi() {
        return akurasi;
    }

    public int getNomor() {
        return nomor;
    }

    public void setNomor(int nomor) {
        this.nomor = Math.max(1, nomor);
    }

    public String getAkurasiTampil() {
        return String.format(java.util.Locale.US, "%.0f%%", akurasi);
    }

    public String getPoinTampil() {
        return String.valueOf(poin);
    }

    @Override
    public String toString() {
        return "#" + nomor + " " + anak.getNama() + " - " + poin + " poin";
    }
}
