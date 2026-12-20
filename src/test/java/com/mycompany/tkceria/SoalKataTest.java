package com.mycompany.tkceria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.model.SoalKata;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Uji unit papan pilihan huruf terbatas pada permainan Tebak Kata. */
class SoalKataTest {

    @Test
    @DisplayName("Posisi huruf terbuka tetap sama setiap kali dipanggil")
    void posisiTerbukaStabil() {
        SoalKata soal = new SoalKata(KategoriBelajar.HEWAN, "KURAKURA", "", null, "");

        assertEquals(soal.posisiTerbuka(), soal.posisiTerbuka());
        assertEquals(soal.getPola(), soal.getPola());
    }

    @Test
    @DisplayName("Huruf hilang 3 menampilkan 5 pilihan yang memuat semua huruf jawaban")
    void tigaHurufHilangLimaPilihan() {
        SoalKata soal = new SoalKata(KategoriBelajar.HEWAN, "GAJAH", "", null, "");
        List<Integer> buka = soal.posisiTerbuka();

        assertEquals(3, soal.getPanjang() - buka.size());
        assertEquals(5, soal.pilihanHuruf().size());
        cekPilihanLengkap(soal, buka);
    }

    @Test
    @DisplayName("Huruf hilang 5 menampilkan 7 pilihan dan aman untuk huruf berulang")
    void limaHurufHilangTujuhPilihan() {
        SoalKata soal = new SoalKata(KategoriBelajar.HEWAN, "KURAKURA", "", null, "");
        List<Integer> buka = soal.posisiTerbuka();

        assertEquals(5, soal.getPanjang() - buka.size());
        assertEquals(7, soal.pilihanHuruf().size());
        cekPilihanLengkap(soal, buka);
    }

    private static void cekPilihanLengkap(SoalKata soal, List<Integer> buka) {
        List<Character> pilihan = soal.pilihanHuruf();
        Set<Character> unik = new HashSet<>(pilihan);
        assertEquals(pilihan.size(), unik.size(), "pilihan tidak boleh duplikat");
        for (int i = 0; i < soal.getPanjang(); i++) {
            if (!buka.contains(i)) {
                assertTrue(unik.contains(soal.getKata().charAt(i)),
                        "huruf jawaban harus ada di pilihan: " + soal.getKata().charAt(i));
            }
        }
        for (char c : pilihan) {
            assertTrue(c >= 'A' && c <= 'Z');
        }
    }
}
