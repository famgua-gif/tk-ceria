package com.mycompany.tkceria.service;

import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.model.Pertanyaan;
import com.mycompany.tkceria.model.PertanyaanFactory;
import com.mycompany.tkceria.model.PertanyaanKustom;
import com.mycompany.tkceria.model.SoalKustom;
import com.mycompany.tkceria.util.AsetGambar;
import com.mycompany.tkceria.util.ServiceException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Menyusun satu sesi permainan.
 *
 * <p>Urutan prioritas: soal buatan guru dulu, lalu soal bawaan sebagai
 * pelengkap. Setelah itu setiap soal diberi gambar pengganti bila guru sudah
 * menimpanya. Dengan begitu guru bisa mengubah isi permainan tanpa menyentuh
 * kode.</p>
 */
public final class BankSoal {

    public static final int SOAL_PER_SESI = 5;

    private BankSoal() {
    }

    public static List<Pertanyaan> buatSesi(int sekolahId, KategoriBelajar kategori,
            int jumlah) {
        if (kategori == null || jumlah <= 0) {
            return List.of();
        }
        List<Pertanyaan> hasil = new ArrayList<>();
        Map<String, String> gambarGanti = new LinkedHashMap<>();
        SoalService soalService = new SoalService();

        gambarGanti.putAll(soalService.gambarSemua(sekolahId));

        List<SoalKustom> custom;
        try {
            custom = soalService.soalAcak(sekolahId, kategori, jumlah);
        } catch (ServiceException ex) {
            // Soal custom opsional; sesi tetap berjalan dengan soal bawaan.
            custom = List.of();
        }
        for (SoalKustom soal : custom) {
            hasil.add(new PertanyaanKustom(soal));
        }

        int sisa = jumlah - hasil.size();
        if (sisa > 0) {
            hasil.addAll(PertanyaanFactory.buatSesi(kategori, sisa));
        }

        for (Pertanyaan p : hasil) {
            if (p.punyaGambarSendiri()) {
                continue;
            }
            String gambar = gambarGanti.get(SoalService.kunciGambar(kategori.getKode(),
                    p.getKunciVisual()));
            if (gambar != null && !gambar.isBlank() && AsetGambar.ada(gambar)) {
                p.setGambarPath(gambar);
            }
        }
        Collections.shuffle(hasil);
        return hasil;
    }

    /** Ringkasan isi bank soal, dipakai halaman kelola soal. */
    public static int jumlahSiapPakai(int sekolahId, KategoriBelajar kategori) {
        return new SoalService().jumlahSoalAktif(sekolahId, kategori);
    }
}
