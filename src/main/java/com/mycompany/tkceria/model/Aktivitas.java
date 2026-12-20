package com.mycompany.tkceria.model;

import com.mycompany.tkceria.util.DataTidakValidException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Satu catatan aktivitas anak di aplikasi.
 *
 * <p>Orang tua memantau anak lewat catatan ini: kapan anak masuk, kapan mulai
 * bermain, dan apa yang diselesaikan. Data disimpan di tabel {@code aktivitas}
 * sehingga riwayatnya tetap ada walaupun aplikasi ditutup.</p>
 */
public class Aktivitas {

    public static final String LOGIN = "LOGIN";
    public static final String MULAI = "MULAI_BERMAIN";
    public static final String SELESAI = "SELESAI_BERMAIN";

    private static final DateTimeFormatter JAM = DateTimeFormatter.ofPattern("HH:mm",
            Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd MMM yyyy",
            Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter LENGKAP = DateTimeFormatter.ofPattern(
            "EEEE, d MMMM yyyy 'pukul' HH:mm", Locale.forLanguageTag("id-ID"));

    private final int id;
    private final int penggunaId;
    private final int anakId;
    private final String jenis;
    private final String kategori;
    private final String detail;
    private final LocalDateTime waktu;

    public Aktivitas(int id, int penggunaId, int anakId, String jenis, String kategori,
            String detail, LocalDateTime waktu) {
        if (jenis == null || jenis.isBlank()) {
            throw new DataTidakValidException("Jenis aktivitas wajib diisi.");
        }
        if (waktu == null) {
            throw new DataTidakValidException("Waktu aktivitas wajib diisi.");
        }
        this.id = Math.max(0, id);
        this.penggunaId = Math.max(0, penggunaId);
        this.anakId = Math.max(0, anakId);
        this.jenis = jenis;
        this.kategori = kategori == null ? "" : kategori;
        this.detail = detail == null ? "" : detail;
        this.waktu = waktu;
    }

    public int getId() {
        return id;
    }

    public int getPenggunaId() {
        return penggunaId;
    }

    public int getAnakId() {
        return anakId;
    }

    public String getJenis() {
        return jenis;
    }

    public String getKategori() {
        return kategori;
    }

    public String getDetail() {
        return detail;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public LocalDate getTanggal() {
        return waktu.toLocalDate();
    }

    public boolean isLogin() {
        return LOGIN.equals(jenis);
    }

    public boolean isSelesai() {
        return SELESAI.equals(jenis);
    }

    /** Label ramah untuk orang tua. */
    public String getJenisTampil() {
        return switch (jenis) {
            case LOGIN -> "Masuk aplikasi";
            case MULAI -> "Mulai bermain";
            case SELESAI -> "Selesai bermain";
            default -> "Aktivitas";
        };
    }

    /** Judul singkat yang langsung menjelaskan isi catatan. */
    public String getJudul() {
        if (kategori == null || kategori.isBlank()) {
            return getJenisTampil();
        }
        return getJenisTampil() + " \u2022 " + KategoriBelajar.dariKode(kategori).getLabel();
    }

    public String getJamTampil() {
        return waktu.format(JAM);
    }

    public String getTanggalTampil() {
        return waktu.format(TANGGAL);
    }

    public String getWaktuLengkap() {
        return waktu.format(LENGKAP);
    }

    /** Sapaan waktu: pagi, siang, sore, malam. */
    public String getBagianHari() {
        int jam = waktu.getHour();
        if (jam < 11) {
            return "pagi";
        }
        if (jam < 15) {
            return "siang";
        }
        if (jam < 18) {
            return "sore";
        }
        return "malam";
    }

    @Override
    public String toString() {
        return getWaktuLengkap() + " - " + getJudul();
    }
}
