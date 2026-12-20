package com.mycompany.tkceria.service;

import com.mycompany.tkceria.model.Bentuk;
import com.mycompany.tkceria.model.Hewan;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.model.Pertanyaan;
import com.mycompany.tkceria.model.SoalBentuk;
import com.mycompany.tkceria.model.SoalHewan;
import com.mycompany.tkceria.model.SoalKata;
import com.mycompany.tkceria.util.AsetGambar;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Bank kata untuk permainan tebak kata.
 *
 * <p>Setiap kata membawa gambar pendukung. Kategori hewan memakai foto asli
 * dari folder {@code assets/hewan} (terbundel di JAR); bila foto tidak
 * ditemukan, ilustrasi Java2D bawaan yang dipakai agar permainan tetap jalan.</p>
 */
public final class BankKata {

    public static final int KATA_PER_SESI = 5;

    private BankKata() {
    }

    public static List<SoalKata> buatSesi(KategoriBelajar kategori, int jumlah) {
        List<SoalKata> semua = semua(kategori);
        Collections.shuffle(semua);
        if (jumlah > 0 && semua.size() > jumlah) {
            return new ArrayList<>(semua.subList(0, jumlah));
        }
        return semua;
    }

    /** Seluruh kata untuk satu kategori, tanpa diacak. */
    public static List<SoalKata> semua(KategoriBelajar kategori) {
        List<SoalKata> hasil = new ArrayList<>();
        if (kategori == null) {
            return hasil;
        }
        switch (kategori) {
            case HEWAN -> {
                hasil.add(hewan(Hewan.KUCING, "Suaranya meong, suka makan ikan."));
                hasil.add(hewan(Hewan.ANJING, "Setia menjaga rumah dan suka menggonggong."));
                hasil.add(hewan(Hewan.KELINCI, "Suka melompat dan makan wortel."));
                hasil.add(hewan(Hewan.IKAN, "Hidup di air dan bernapas dengan insang."));
                hasil.add(hewan(Hewan.GAJAH, "Badannya besar dan punya belalai."));
                hasil.add(hewan(Hewan.SINGA, "Rajanya hutan, suka mengaum."));
                hasil.add(hewan(Hewan.BURUNG, "Terbang tinggi menggunakan sayap."));
                hasil.add(hewan(Hewan.KURA_KURA, "Jalan pelan dan membawa rumah di punggung."));
            }
            case BENTUK -> {
                hasil.add(bentuk(Bentuk.LINGKARAN, "Bentuknya bulat, tidak punya sudut."));
                hasil.add(bentuk(Bentuk.PERSEGI, "Punya empat sisi yang sama panjang."));
                hasil.add(bentuk(Bentuk.SEGITIGA, "Punya tiga sisi dan tiga sudut."));
                hasil.add(bentuk(Bentuk.OVAL, "Seperti lingkaran yang lonjong."));
                hasil.add(bentuk(Bentuk.BINTANG, "Bentuknya runcing, sering ada di langit malam."));
            }
            case ANGKA -> {
                hasil.add(new SoalKata(kategori, "SATU", "Angka setelah nol.", null, ""));
                hasil.add(new SoalKata(kategori, "DUA", "Jumlah mata kita ada dua.", null, ""));
                hasil.add(new SoalKata(kategori, "TIGA", "Jumlah roda becak.", null, ""));
                hasil.add(new SoalKata(kategori, "EMPAT", "Jumlah kaki kucing.", null, ""));
                hasil.add(new SoalKata(kategori, "LIMA", "Jumlah jari di satu tangan.", null, ""));
            }
            case HURUF -> {
                hasil.add(new SoalKata(kategori, "APEL", "Buah berwarna merah, huruf awalnya A.", null, ""));
                hasil.add(new SoalKata(kategori, "BOLA", "Mainan bulat untuk ditendang.", null, ""));
                hasil.add(new SoalKata(kategori, "BUKU", "Dibaca setiap hari, huruf awalnya B.", null, ""));
                hasil.add(new SoalKata(kategori, "CINCIN", "Dipakai di jari, huruf awalnya C.", null, ""));
                hasil.add(new SoalKata(kategori, "DADU", "Kotak kecil bermata enam.", null, ""));
            }
        }
        return hasil;
    }

    private static SoalKata hewan(Hewan hewan, String petunjuk) {
        Pertanyaan art = SoalHewan.buat(hewan);
        String path = hewan.getGambarBawaan();
        return new SoalKata(KategoriBelajar.HEWAN, hewan.getNama(), petunjuk, art,
                AsetGambar.ada(path) ? path : "");
    }

    private static SoalKata bentuk(Bentuk bentuk, String petunjuk) {
        Pertanyaan art = SoalBentuk.buat(bentuk);
        String kata = bentuk.getNama().replace(" ", "");
        return new SoalKata(KategoriBelajar.BENTUK, kata, petunjuk, art, "");
    }
}
