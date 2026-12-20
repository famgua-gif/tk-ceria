package com.mycompany.tkceria.model;

import com.mycompany.tkceria.util.DataTidakValidException;
import java.awt.Color;

/**
 * Data seorang anak didik.
 *
 * <p>Encapsulation: semua field private dan hanya bisa diubah lewat setter
 * yang memvalidasi input. Nilai totalSesi dan totalBintang adalah data rekap
 * yang diisi oleh DAO, bukan diedit langsung oleh pengguna.</p>
 */
public class Anak {

    private int id;
    private int sekolahId;
    private String nama;
    private int usia;
    private String kelas;
    private String warna;
    private int totalSesi;
    private int totalBintang;

    public Anak(String nama, int usia, String kelas, String warna) {
        this(0, nama, usia, kelas, warna, 0, 0);
    }

    public Anak(int id, String nama, int usia, String kelas, String warna) {
        this(id, nama, usia, kelas, warna, 0, 0);
    }

    public Anak(int id, String nama, int usia, String kelas, String warna,
            int totalSesi, int totalBintang) {
        this(id, 0, nama, usia, kelas, warna, totalSesi, totalBintang);
    }

    public Anak(int id, int sekolahId, String nama, int usia, String kelas,
            String warna) {
        this(id, sekolahId, nama, usia, kelas, warna, 0, 0);
    }

    public Anak(int id, int sekolahId, String nama, int usia, String kelas,
            String warna, int totalSesi, int totalBintang) {
        this.id = Math.max(0, id);
        this.sekolahId = Math.max(0, sekolahId);
        setNama(nama);
        setUsia(usia);
        setKelas(kelas);
        setWarna(warna);
        this.totalSesi = Math.max(0, totalSesi);
        this.totalBintang = Math.max(0, totalBintang);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = Math.max(0, id);
    }

    public int getSekolahId() {
        return sekolahId;
    }

    public void setSekolahId(int sekolahId) {
        this.sekolahId = Math.max(0, sekolahId);
    }

    public String getNama() {
        return nama;
    }

    public final void setNama(String nama) {
        String bersih = nama == null ? "" : nama.trim();
        if (bersih.length() < 2) {
            throw new DataTidakValidException("Nama anak minimal 2 huruf.");
        }
        if (bersih.length() > 30) {
            throw new DataTidakValidException("Nama anak maksimal 30 huruf.");
        }
        this.nama = bersih;
    }

    public int getUsia() {
        return usia;
    }

    public final void setUsia(int usia) {
        if (usia < 3 || usia > 7) {
            throw new DataTidakValidException("Usia anak harus 3 sampai 7 tahun.");
        }
        this.usia = usia;
    }

    public String getKelas() {
        return kelas;
    }

    public final void setKelas(String kelas) {
        String bersih = kelas == null ? "" : kelas.trim();
        if (bersih.isEmpty()) {
            throw new DataTidakValidException("Kelas anak wajib diisi.");
        }
        if (bersih.length() > 20) {
            throw new DataTidakValidException("Nama kelas terlalu panjang.");
        }
        this.kelas = bersih;
    }

    public String getWarna() {
        return warna;
    }

    public final void setWarna(String warna) {
        String bersih = warna == null ? "" : warna.trim();
        if (!bersih.matches("#[0-9a-fA-F]{6}")) {
            throw new DataTidakValidException("Warna avatar tidak valid.");
        }
        this.warna = bersih.toUpperCase();
    }

    public int getTotalSesi() {
        return totalSesi;
    }

    public void setTotalSesi(int totalSesi) {
        this.totalSesi = Math.max(0, totalSesi);
    }

    public int getTotalBintang() {
        return totalBintang;
    }

    public void setTotalBintang(int totalBintang) {
        this.totalBintang = Math.max(0, totalBintang);
    }

    public boolean isBaru() {
        return id == 0;
    }

    public Color getWarnaAwt() {
        try {
            return Color.decode(warna);
        } catch (NumberFormatException ex) {
            return new Color(0x2A9D8F);
        }
    }

    /** Inisial untuk avatar, misalnya "Aisyah Putri" menjadi "AP". */
    public String getInisial() {
        String[] bagian = nama.split("\\s+");
        if (bagian.length == 0) {
            return "?";
        }
        if (bagian.length == 1) {
            return bagian[0].substring(0, 1).toUpperCase();
        }
        return (bagian[0].substring(0, 1) + bagian[1].substring(0, 1)).toUpperCase();
    }

    @Override
    public String toString() {
        return nama;
    }
}
