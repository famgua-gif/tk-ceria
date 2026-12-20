package com.mycompany.tkceria.service;

import com.mycompany.tkceria.dao.GambarSoalDAO;
import com.mycompany.tkceria.dao.SoalKustomDAO;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.model.SoalKustom;
import com.mycompany.tkceria.util.ServiceException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Layanan bank soal dan gambar pengganti milik satu TK.
 *
 * <p>Panel kelola soal dan mesin permainan berbicara ke kelas ini, bukan ke
 * DAO. Semua {@code SQLException} dibungkus {@link ServiceException} supaya
 * lapisan tampilan tidak perlu mengimpor {@code java.sql}.</p>
 */
public class SoalService {

    private final SoalKustomDAO soalDAO = new SoalKustomDAO();
    private final GambarSoalDAO gambarDAO = new GambarSoalDAO();

    /** Semua soal buatan guru, termasuk yang tidak aktif. */
    public List<SoalKustom> soalSemua(int sekolahId) {
        try {
            return soalDAO.semua(sekolahId);
        } catch (Exception ex) {
            throw new ServiceException("Data soal belum bisa dimuat.", ex);
        }
    }

    /** Soal aktif acak untuk satu sesi permainan. */
    public List<SoalKustom> soalAcak(int sekolahId, KategoriBelajar kategori, int batas) {
        try {
            return soalDAO.ambilAcak(sekolahId, kategori, batas);
        } catch (Exception ex) {
            throw new ServiceException("Soal acak belum bisa disiapkan.", ex);
        }
    }

    /** Jumlah soal aktif satu kategori, dipakai ringkasan bank soal. */
    public int jumlahSoalAktif(int sekolahId, KategoriBelajar kategori) {
        try {
            return kategori == null ? soalDAO.jumlahAktif(sekolahId)
                    : soalDAO.aktif(sekolahId, kategori).size();
        } catch (Exception ex) {
            return 0;
        }
    }

    /** Menyimpan soal baru atau memperbarui soal lama; mengembalikan id soal. */
    public int simpanSoal(SoalKustom soal) {
        try {
            return soalDAO.simpan(soal);
        } catch (Exception ex) {
            throw new ServiceException("Soal belum bisa disimpan.", ex);
        }
    }

    public void hapusSoal(int sekolahId, int idSoal) {
        try {
            if (!soalDAO.hapus(sekolahId, idSoal)) {
                throw new ServiceException("Soal tidak ditemukan di sekolah ini.");
            }
        } catch (ServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ServiceException("Soal belum bisa dihapus.", ex);
        }
    }

    /** Peta gambar pengganti; kosong bila belum ada yang diganti. */
    public Map<String, String> gambarSemua(int sekolahId) {
        try {
            return new LinkedHashMap<>(gambarDAO.semua(sekolahId));
        } catch (Exception ex) {
            return new LinkedHashMap<>();
        }
    }

    public void simpanGambar(int sekolahId, KategoriBelajar kategori, String kunciSoal,
            String path) {
        try {
            gambarDAO.simpan(sekolahId, kategori, kunciSoal, path);
        } catch (Exception ex) {
            throw new ServiceException("Gambar belum bisa dicatat ke database.", ex);
        }
    }

    public void hapusGambar(int sekolahId, KategoriBelajar kategori, String kunciSoal) {
        try {
            gambarDAO.hapus(sekolahId, kategori, kunciSoal);
        } catch (Exception ex) {
            throw new ServiceException("Gambar belum bisa dikembalikan.", ex);
        }
    }

    /** Kunci gabungan {@code KATEGORI|kunci} untuk peta gambar. */
    public static String kunciGambar(String kategori, String kunciSoal) {
        return GambarSoalDAO.kunci(kategori, kunciSoal);
    }
}
