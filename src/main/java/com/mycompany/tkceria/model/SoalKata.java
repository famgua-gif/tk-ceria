package com.mycompany.tkceria.model;

import com.mycompany.tkceria.util.DataTidakValidException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Satu kata untuk permainan tebak kata.
 *
 * <p>Anak melihat gambar, lalu mengisi huruf yang hilang. Pola pembukaan huruf
 * sekarang acak (bukan selalu awal/akhir) sesuai panjang kata:</p>
 * <ul>
 * <li>Kata 3-4 huruf: 1 huruf acak yang dibuka</li>
 * <li>Kata 5-6 huruf: 2 huruf acak yang dibuka</li>
 * <li>Kata 7+ huruf: 3 huruf acak yang dibuka</li>
 * </ul>
 */
public class SoalKata {

    private final KategoriBelajar kategori;
    private final String kata;
    private final String petunjuk;
    private final Pertanyaan gambar;
    private final String gambarPath;
    private List<Integer> posisiTerbuka;

    private static final Random RANDOM = new Random();

    public SoalKata(KategoriBelajar kategori, String kata, String petunjuk,
            Pertanyaan gambar, String gambarPath) {
        if (kategori == null) {
            throw new DataTidakValidException("Kategori kata tidak boleh kosong.");
        }
        if (kata == null || kata.isBlank()) {
            throw new DataTidakValidException("Kata tidak boleh kosong.");
        }
        this.kategori = kategori;
        this.kata = kata.trim().toUpperCase(java.util.Locale.ROOT)
                .replaceAll("[^A-Z]", "");
        this.petunjuk = petunjuk == null ? "" : petunjuk;
        this.gambar = gambar;
        this.gambarPath = gambarPath == null ? "" : gambarPath;
        if (gambar != null && !this.gambarPath.isBlank()) {
            gambar.setGambarPath(this.gambarPath);
        }
    }

    public KategoriBelajar getKategori() {
        return kategori;
    }

    public String getKata() {
        return kata;
    }

    public int getPanjang() {
        return kata.length();
    }

    public String getPetunjuk() {
        return petunjuk;
    }

    /** Soal bergambar untuk ditampilkan di panel visual. Bisa null. */
    public Pertanyaan getGambar() {
        return gambar;
    }

    public String getGambarPath() {
        return gambarPath;
    }

    /** Menghasilkan posisi huruf acak yang terbuka berdasarkan panjang kata. */
    public List<Integer> posisiTerbuka() {
        if (posisiTerbuka == null) {
            posisiTerbuka = hitungPosisiTerbuka();
        }
        return posisiTerbuka;
    }

    private List<Integer> hitungPosisiTerbuka() {
        List<Integer> hasil = new ArrayList<>();
        int n = kata.length();
        if (n == 0) {
            return List.of();
        }

        // Tentukan berapa huruf yang akan dibuka
        int banyakBuka;
        if (n <= 4) {
            banyakBuka = 1; // kata pendek: 1 huruf
        } else if (n <= 6) {
            banyakBuka = 2; // kata sedang: 2 huruf
        } else {
            banyakBuka = 3; // kata panjang: 3 huruf
        }
        // Jangan buka lebih dari jumlah huruf kata
        banyakBuka = Math.min(banyakBuka, n);

        // Buat daftar semua posisi (0 sampai n-1)
        List<Integer> semuaPosisi = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            semuaPosisi.add(i);
        }

        // Acak posisi dan ambil sebanyak banyakBuka
        Collections.shuffle(semuaPosisi, RANDOM);
        for (int i = 0; i < banyakBuka; i++) {
            hasil.add(semuaPosisi.get(i));
        }

        // Urutkan hasil agar tampilan lebih rapi
        Collections.sort(hasil);
        return List.copyOf(hasil);
    }

    /**
     * Pilihan huruf untuk papan tombol anak.
     *
     * <p>Jumlah tombol = jumlah huruf yang hilang + 2 huruf pengecoh, sehingga
     * anak TK tidak melihat seluruh alfabet. Semua huruf yang dibutuhkan selalu
     * tersedia (satu tombol per huruf unik dan bisa dipakai berulang).</p>
     */
    public List<Character> pilihanHuruf() {
        List<Integer> buka = posisiTerbuka();
        int hilang = kata.length() - buka.size();
        List<Character> pilihan = new ArrayList<>();
        for (int i = 0; i < kata.length(); i++) {
            char c = kata.charAt(i);
            if (!buka.contains(i) && !pilihan.contains(c)) {
                pilihan.add(c);
            }
        }

        List<Character> pengecoh = new ArrayList<>();
        for (char c = 'A'; c <= 'Z'; c++) {
            if (!pilihan.contains(c)) {
                pengecoh.add(c);
            }
        }
        Collections.shuffle(pengecoh, RANDOM);

        int target = Math.min(26, Math.max(pilihan.size(), hilang + 2));
        for (int i = 0; pilihan.size() < target && i < pengecoh.size(); i++) {
            pilihan.add(pengecoh.get(i));
        }
        Collections.shuffle(pilihan, RANDOM);
        return List.copyOf(pilihan);
    }

    /** Pola tampilan, misalnya {@code K _ _ _ _ _}. */
    public String getPola() {
        StringBuilder teks = new StringBuilder();
        List<Integer> buka = posisiTerbuka();
        for (int i = 0; i < kata.length(); i++) {
            if (i > 0) {
                teks.append(' ');
            }
            teks.append(buka.contains(i) ? kata.charAt(i) : '_');
        }
        return teks.toString();
    }

    public String getHuruf(int indeks) {
        return indeks >= 0 && indeks < kata.length()
                ? String.valueOf(kata.charAt(indeks)) : "";
    }

    @Override
    public String toString() {
        return kata + " (" + kategori.getLabel() + ")";
    }
}
