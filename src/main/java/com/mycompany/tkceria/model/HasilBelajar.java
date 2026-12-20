package com.mycompany.tkceria.model;

import com.mycompany.tkceria.util.DataTidakValidException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Satu sesi permainan yang sudah selesai.
 *
 * <p>Composition: HasilBelajar memiliki object {@link Anak} dan
 * {@link KategoriBelajar}, serta memakai object {@link Penilaian}. Dengan
 * begitu satu hasil belajar membawa semua informasi yang dibutuhkan guru.</p>
 */
public class HasilBelajar {

    private static final DateTimeFormatter FORMAT
            = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm",
                    Locale.forLanguageTag("id-ID"));

    private final int id;
    private final Anak anak;
    private final KategoriBelajar kategori;
    private final int benar;
    private final int total;
    private final int durasiDetik;
    private final int bintang;
    private final LocalDateTime waktu;
    private final Penilaian penilaian = new PenilaianBintang();

    /** Constructor untuk hasil baru; bintang dihitung otomatis. */
    public HasilBelajar(Anak anak, KategoriBelajar kategori, int benar, int total,
            int durasiDetik, LocalDateTime waktu) {
        this(0, anak, kategori, benar, total, durasiDetik,
                new PenilaianBintang().hitungBintang(benar, total), waktu);
    }

    /** Constructor untuk membaca hasil dari database. */
    public HasilBelajar(int id, Anak anak, KategoriBelajar kategori, int benar,
            int total, int durasiDetik, int bintang, LocalDateTime waktu) {
        if (anak == null) {
            throw new DataTidakValidException("Anak tidak boleh kosong.");
        }
        if (kategori == null) {
            throw new DataTidakValidException("Kategori tidak boleh kosong.");
        }
        if (total <= 0) {
            throw new DataTidakValidException("Jumlah soal harus lebih dari 0.");
        }
        if (benar < 0 || benar > total) {
            throw new DataTidakValidException("Jumlah jawaban benar tidak valid.");
        }
        if (bintang < 0 || bintang > 3) {
            throw new DataTidakValidException("Jumlah bintang harus 0 sampai 3.");
        }
        if (waktu == null) {
            throw new DataTidakValidException("Waktu bermain wajib diisi.");
        }
        this.id = Math.max(0, id);
        this.anak = anak;
        this.kategori = kategori;
        this.benar = benar;
        this.total = total;
        this.durasiDetik = Math.max(0, durasiDetik);
        this.bintang = bintang;
        this.waktu = waktu;
    }

    public int getId() {
        return id;
    }

    public Anak getAnak() {
        return anak;
    }

    public KategoriBelajar getKategori() {
        return kategori;
    }

    public int getBenar() {
        return benar;
    }

    public int getTotal() {
        return total;
    }

    public int getDurasiDetik() {
        return durasiDetik;
    }

    public int getBintang() {
        return bintang;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public double getAkurasi() {
        return benar * 100.0 / total;
    }

    /** Poin yang didapat dari sesi ini. */
    public int getPoin() {
        return Poin.dari(this);
    }

    public String getPredikat() {
        return penilaian.predikat(benar, total);
    }

    public String getSkorTampil() {
        return benar + " / " + total;
    }

    public String getAkurasiTampil() {
        return String.format(Locale.US, "%.0f%%", getAkurasi());
    }

    public String getWaktuTampil() {
        return waktu.format(FORMAT);
    }

    public String getDurasiTampil() {
        int menit = durasiDetik / 60;
        int detik = durasiDetik % 60;
        if (menit == 0) {
            return detik + " detik";
        }
        return menit + " menit " + detik + " detik";
    }
}
