package com.mycompany.tkceria.model;

import com.mycompany.tkceria.util.DataTidakValidException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Soal buatan guru.
 *
 * <p>Guru bisa menambah soal sendiri untuk setiap kategori, lengkap dengan
 * gambar pendukung. Soal custom selalu dipakai lebih dulu saat anak bermain,
 * lalu soal bawaan aplikasi mengisi sisa sesi.</p>
 */
public class SoalKustom {

    public static final int JUMLAH_PILIHAN = 4;

    private final int id;
    private int sekolahId;
    private KategoriBelajar kategori;
    private String teks;
    private final List<String> pilihan;
    private String jawaban;
    private String fakta;
    private String gambar;
    private boolean aktif;
    private LocalDateTime dibuat;

    public SoalKustom(int sekolahId, KategoriBelajar kategori, String teks,
            List<String> pilihan, String jawaban, String fakta, String gambar) {
        this(0, sekolahId, kategori, teks, pilihan, jawaban, fakta, gambar, true, null);
    }

    public SoalKustom(int id, int sekolahId, KategoriBelajar kategori, String teks,
            List<String> pilihan, String jawaban, String fakta, String gambar,
            boolean aktif, LocalDateTime dibuat) {
        this.id = Math.max(0, id);
        this.sekolahId = Math.max(1, sekolahId);
        this.kategori = kategori == null ? KategoriBelajar.HEWAN : kategori;
        this.teks = teks == null ? "" : teks.trim();
        this.pilihan = pilihan == null ? new ArrayList<>() : new ArrayList<>(pilihan);
        this.jawaban = jawaban == null ? "" : jawaban.trim();
        this.fakta = fakta == null ? "" : fakta.trim();
        this.gambar = gambar == null ? "" : gambar.trim();
        this.aktif = aktif;
        this.dibuat = dibuat == null ? LocalDateTime.now() : dibuat;
        rapikan();
        validasi();
    }

    private void rapikan() {
        for (int i = 0; i < pilihan.size(); i++) {
            pilihan.set(i, pilihan.get(i) == null ? "" : pilihan.get(i).trim());
        }
        if (pilihan.isEmpty() && !jawaban.isBlank()) {
            pilihan.add(jawaban);
        }
    }

    /** Memeriksa isi soal sebelum disimpan ke database. */
    public void validasi() {
        if (teks.isBlank()) {
            throw new DataTidakValidException("Pertanyaan tidak boleh kosong.");
        }
        if (pilihan.size() != JUMLAH_PILIHAN) {
            throw new DataTidakValidException("Isi tepat 4 pilihan jawaban.");
        }
        for (String p : pilihan) {
            if (p.isBlank()) {
                throw new DataTidakValidException("Semua pilihan jawaban harus diisi.");
            }
        }
        if (new LinkedHashSet<>(pilihan).size() != pilihan.size()) {
            throw new DataTidakValidException("Pilihan jawaban tidak boleh ada yang sama.");
        }
        if (jawaban.isBlank() || !pilihan.contains(jawaban)) {
            throw new DataTidakValidException("Tandai salah satu pilihan sebagai jawaban benar.");
        }
    }

    public int getId() {
        return id;
    }

    public int getSekolahId() {
        return sekolahId;
    }

    public void setSekolahId(int sekolahId) {
        this.sekolahId = Math.max(1, sekolahId);
    }

    public KategoriBelajar getKategori() {
        return kategori;
    }

    public void setKategori(KategoriBelajar kategori) {
        this.kategori = kategori == null ? KategoriBelajar.HEWAN : kategori;
    }

    public String getTeks() {
        return teks;
    }

    public void setTeks(String teks) {
        this.teks = teks == null ? "" : teks.trim();
    }

    public List<String> getPilihan() {
        return List.copyOf(pilihan);
    }

    /** Mengubah isi pilihan; dipakai form guru sebelum menyimpan. */
    public void setPilihan(List<String> pilihanBaru) {
        pilihan.clear();
        if (pilihanBaru != null) {
            for (String p : pilihanBaru) {
                pilihan.add(p == null ? "" : p.trim());
            }
        }
    }

    public String getJawaban() {
        return jawaban;
    }

    public void setJawaban(String jawaban) {
        this.jawaban = jawaban == null ? "" : jawaban.trim();
    }

    public String getFakta() {
        return fakta;
    }

    public void setFakta(String fakta) {
        this.fakta = fakta == null ? "" : fakta.trim();
    }

    public String getGambar() {
        return gambar;
    }

    public void setGambar(String gambar) {
        this.gambar = gambar == null ? "" : gambar.trim();
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public LocalDateTime getDibuat() {
        return dibuat;
    }

    public boolean isBaru() {
        return id <= 0;
    }

    public String getGambarTampil() {
        return gambar.isBlank() ? "Tanpa gambar" : "Ada gambar";
    }

    @Override
    public String toString() {
        return teks;
    }
}
