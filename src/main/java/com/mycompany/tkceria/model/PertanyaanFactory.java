package com.mycompany.tkceria.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Factory untuk membuat soal sesuai kategori.
 *
 * <p>GUI tidak perlu membuat object SoalHewan/SoalHuruf/... secara langsung.
 * Cukup meminta factory, sehingga penambahan kategori baru hanya mengubah
 * satu tempat.</p>
 */
public final class PertanyaanFactory {

    private PertanyaanFactory() {
    }

    public static Pertanyaan buat(KategoriBelajar kategori) {
        return switch (kategori) {
            case HEWAN -> new SoalHewan();
            case HURUF -> new SoalHuruf();
            case ANGKA -> new SoalAngka();
            case BENTUK -> new SoalBentuk();
        };
    }

    public static List<Pertanyaan> buatSesi(KategoriBelajar kategori, int jumlah) {
        if (jumlah <= 0) {
            return List.of();
        }
        Map<String, Pertanyaan> unik = new LinkedHashMap<>();
        int percobaan = 0;
        while (unik.size() < jumlah && percobaan < 300) {
            Pertanyaan p = buat(kategori);
            unik.putIfAbsent(p.getKunci(), p);
            percobaan++;
        }
        List<Pertanyaan> hasil = new ArrayList<>(unik.values());
        while (hasil.size() < jumlah) {
            hasil.add(buat(kategori));
        }
        return hasil;
    }
}
