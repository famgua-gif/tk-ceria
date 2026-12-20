package com.mycompany.tkceria.model;

import java.util.List;

/**
 * Aturan poin permainan.
 *
 * <p>Satu sesi menghasilkan poin dari jawaban benar, bintang, dan bonus
 * semangat. Sesi sempurna (5 benar, 3 bintang) bernilai 100 poin. Poin
 * membuat frekuensi belajar tetap dihargai tanpa mengabaikan kualitas.</p>
 */
public final class Poin {

    public static final int POIN_BENAR = 10;
    public static final int POIN_BINTANG = 15;
    public static final int BONUS_SESI = 5;

    private Poin() {
    }

    public static int dari(HasilBelajar hasil) {
        if (hasil == null || hasil.getTotal() <= 0) {
            return 0;
        }
        return hasil.getBenar() * POIN_BENAR
                + hasil.getBintang() * POIN_BINTANG
                + BONUS_SESI;
    }

    public static int total(List<HasilBelajar> daftar) {
        int total = 0;
        if (daftar != null) {
            for (HasilBelajar hasil : daftar) {
                total += dari(hasil);
            }
        }
        return total;
    }

    public static String rumus() {
        return "Benar \u00d7 10  +  Bintang \u00d7 15  +  5 per sesi";
    }
}
