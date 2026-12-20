package com.mycompany.tkceria.model;

import com.mycompany.tkceria.util.DataTidakValidException;

/**
 * Penilaian ramah anak: 3 bintang untuk hasil sangat baik, 2 bintang untuk
 * baik, 1 bintang untuk mulai berkembang, dan 0 bintang bila belum ada
 * jawaban benar. Anak tetap mendapat pujian, tidak pernah dicela.
 */
public class PenilaianBintang implements Penilaian {

    @Override
    public int hitungBintang(int benar, int total) {
        validasi(benar, total);
        double persen = persen(benar, total);
        if (persen >= 80) {
            return 3;
        }
        if (persen >= 60) {
            return 2;
        }
        if (persen > 0) {
            return 1;
        }
        return 0;
    }

    @Override
    public String predikat(int benar, int total) {
        int bintang = hitungBintang(benar, total);
        return switch (bintang) {
            case 3 -> "Luar biasa!";
            case 2 -> "Bagus sekali!";
            case 1 -> "Ayo terus belajar!";
            default -> "Jangan menyerah, coba lagi ya!";
        };
    }

    public double persen(int benar, int total) {
        validasi(benar, total);
        return benar * 100.0 / total;
    }

    private void validasi(int benar, int total) {
        if (total <= 0) {
            throw new DataTidakValidException("Jumlah soal harus lebih dari 0.");
        }
        if (benar < 0 || benar > total) {
            throw new DataTidakValidException("Jumlah jawaban benar tidak valid.");
        }
    }
}
