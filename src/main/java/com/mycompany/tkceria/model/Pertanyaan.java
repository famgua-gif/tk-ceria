package com.mycompany.tkceria.model;

import com.mycompany.tkceria.util.DataTidakValidException;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;

/**
 * Abstract class untuk semua soal.
 *
 * <p>Setiap kategori membuat subclass yang berbeda, tetapi GUI hanya bekerja
 * dengan tipe {@code Pertanyaan}. Saat panel visual memanggil
 * {@link #gambarVisual(Graphics2D, int, int)}, Java memilih gambar sesuai
 * object aslinya. Inilah polymorphism.</p>
 */
public abstract class Pertanyaan {

    private final KategoriBelajar kategori;
    private final String teks;
    private final List<String> pilihan;
    private final int indeksBenar;
    private final String fakta;
    private String gambarPath = "";

    protected Pertanyaan(KategoriBelajar kategori, String teks, List<String> pilihan,
            String jawabanBenar, String fakta) {
        if (kategori == null) {
            throw new DataTidakValidException("Kategori soal tidak boleh kosong.");
        }
        if (teks == null || teks.isBlank()) {
            throw new DataTidakValidException("Pertanyaan tidak boleh kosong.");
        }
        if (pilihan == null || pilihan.size() != 4) {
            throw new DataTidakValidException("Setiap soal harus memiliki 4 pilihan.");
        }
        if (new LinkedHashSet<>(pilihan).size() != pilihan.size()) {
            throw new DataTidakValidException("Pilihan jawaban tidak boleh sama.");
        }
        int indeks = pilihan.indexOf(jawabanBenar);
        if (indeks < 0) {
            throw new DataTidakValidException("Jawaban benar harus ada di pilihan.");
        }
        this.kategori = kategori;
        this.teks = teks;
        this.pilihan = List.copyOf(pilihan);
        this.indeksBenar = indeks;
        this.fakta = fakta == null ? "" : fakta;
    }

    public KategoriBelajar getKategori() {
        return kategori;
    }

    public String getTeks() {
        return teks;
    }

    public List<String> getPilihan() {
        return pilihan;
    }

    public int getIndeksBenar() {
        return indeksBenar;
    }

    public String getJawabanBenar() {
        return pilihan.get(indeksBenar);
    }

    public String getFakta() {
        return fakta;
    }

    /** Kunci unik untuk mencegah soal yang sama muncul dua kali dalam satu sesi. */
    public String getKunci() {
        return teks + "|" + getJawabanBenar();
    }

    /**
     * Kunci gambar soal. Dipakai guru untuk mengganti ilustrasi bawaan dengan
     * gambar sendiri. Contoh: {@code HEWAN:HARIMAU}.
     */
    public String getKunciVisual() {
        return getKategori().getKode() + ":" + getTeks();
    }

    /** Gambar pengganti milik guru. Kosong berarti memakai gambar bawaan. */
    public String getGambarPath() {
        return gambarPath;
    }

    public void setGambarPath(String gambarPath) {
        this.gambarPath = gambarPath == null ? "" : gambarPath.trim();
    }

    public boolean punyaGambarSendiri() {
        return !gambarPath.isBlank();
    }

    /** Menggambar ilustrasi soal. Setiap subclass punya gaya gambar sendiri. */
    public abstract void gambarVisual(Graphics2D g, int lebar, int tinggi);

    protected static List<String> buatPilihan(String benar, List<String> kandidat, Random acak) {
        List<String> lain = new ArrayList<>(kandidat);
        lain.remove(benar);
        Collections.shuffle(lain, acak);
        List<String> hasil = new ArrayList<>();
        hasil.add(benar);
        for (String s : lain) {
            if (hasil.size() >= 4) {
                break;
            }
            if (!hasil.contains(s)) {
                hasil.add(s);
            }
        }
        if (hasil.size() < 4) {
            throw new DataTidakValidException("Kandidat jawaban kurang dari 4.");
        }
        Collections.shuffle(hasil, acak);
        return hasil;
    }
}
