package com.mycompany.tkceria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mycompany.tkceria.model.Anak;
import com.mycompany.tkceria.model.HasilBelajar;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.model.RingkasanLaporan;
import com.mycompany.tkceria.model.SoalKustom;
import com.mycompany.tkceria.util.DataTidakValidException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Uji unit aturan validasi model (batas usia, nama, hasil, soal, ringkasan). */
class ModelValidasiTest {

    private Anak anakValid;

    @BeforeEach
    void siapkanAnakValid() {
        anakValid = new Anak(0, 1, "Aisyah", 5, "TK A", "#EF7B8A");
    }

    @Test
    @DisplayName("Usia anak batas bawah 3 dan batas atas 7 diterima")
    void usiaBatasValidDiterima() {
        // Act
        Anak termuda = new Anak(0, 1, "Batas Bawah", 3, "TK A", "#EF7B8A");
        Anak tertua = new Anak(0, 1, "Batas Atas", 7, "TK A", "#EF7B8A");

        // Assert
        assertEquals(3, termuda.getUsia());
        assertEquals(7, tertua.getUsia());
    }

    @Test
    @DisplayName("Usia 2 dan 8 ditolak dengan DataTidakValidException")
    void usiaDiluarBatasDitolak() {
        assertThrows(DataTidakValidException.class,
                () -> new Anak(0, 1, "Terlalu Muda", 2, "TK A", "#EF7B8A"));
        assertThrows(DataTidakValidException.class,
                () -> new Anak(0, 1, "Terlalu Tua", 8, "TK A", "#EF7B8A"));
    }

    @Test
    @DisplayName("Nama anak kosong, satu huruf, atau lebih dari 30 huruf ditolak")
    void namaAnakTidakValidDitolak() {
        assertThrows(DataTidakValidException.class, () -> anakValid.setNama(" "));
        assertThrows(DataTidakValidException.class, () -> anakValid.setNama("A"));
        assertThrows(DataTidakValidException.class,
                () -> anakValid.setNama("N".repeat(31)));
    }

    @Test
    @DisplayName("Hasil belajar dengan total soal 0 atau benar melebihi total ditolak")
    void hasilBelajarTidakValidDitolak() {
        assertThrows(DataTidakValidException.class,
                () -> new HasilBelajar(anakValid, KategoriBelajar.ANGKA, 0, 0, 10,
                        LocalDateTime.now()));
        assertThrows(DataTidakValidException.class,
                () -> new HasilBelajar(anakValid, KategoriBelajar.ANGKA, 6, 5, 10,
                        LocalDateTime.now()));
    }

    @Test
    @DisplayName("Soal kustom dengan teks kosong ditolak")
    void soalKustomTeksKosongDitolak() {
        assertThrows(DataTidakValidException.class,
                () -> new SoalKustom(1, KategoriBelajar.HEWAN, "  ",
                        List.of("A", "B", "C", "D"), "A", "Fakta", ""));
    }

    @Test
    @DisplayName("RingkasanLaporan menahan nilai negatif menjadi 0")
    void ringkasanMenahanNilaiNegatif() {
        // Act
        RingkasanLaporan ringkasan = new RingkasanLaporan(-3, -1, -9, 0.0);

        // Assert
        assertEquals(0, ringkasan.getSesi());
        assertEquals(0, ringkasan.getBintang());
        assertEquals(0, ringkasan.getPoin());
        assertEquals(0.0, ringkasan.getAkurasi());
    }
}
