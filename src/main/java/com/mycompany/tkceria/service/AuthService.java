package com.mycompany.tkceria.service;

import com.mycompany.tkceria.dao.AktivitasDAO;
import com.mycompany.tkceria.dao.PenggunaDAO;
import com.mycompany.tkceria.model.Aktivitas;
import com.mycompany.tkceria.model.Pengguna;
import com.mycompany.tkceria.util.ServiceException;
import java.util.Map;

/**
 * Layer layanan untuk masuk aplikasi dan pengelolaan akun.
 *
 * <p>Pertemuan 9 memindahkan seluruh pemanggilan DAO ke lapisan ini. Layar
 * masuk tidak lagi tahu ada tabel {@code pengguna}: ia hanya memanggil
 * {@link #login(String, String)} dan menerima objek {@link Pengguna} atau
 * {@code null}. Kegagalan database dibungkus {@link ServiceException} supaya
 * tampilan tidak perlu mengimpor {@code java.sql}.</p>
 */
public class AuthService {

    private final PenggunaDAO penggunaDAO = new PenggunaDAO();
    private final AktivitasDAO aktivitasDAO = new AktivitasDAO();

    /**
     * Memeriksa username dan password.
     *
     * @return akun yang cocok, atau {@code null} bila tidak ada
     */
    public Pengguna login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return null;
        }
        try {
            return penggunaDAO.login(username, password);
        } catch (Exception ex) {
            throw new ServiceException("Akun belum bisa diperiksa. Coba lagi ya.", ex);
        }
    }

    /** Akun siswa milik satu anak, atau {@code null} bila belum dibuat guru. */
    public Pengguna akunSiswa(int anakId) {
        try {
            return penggunaDAO.akunSiswa(anakId);
        } catch (Exception ex) {
            throw new ServiceException("Akun siswa belum bisa dibaca.", ex);
        }
    }

    /** Peta {@code anakId -> username} untuk satu TK. */
    public Map<Integer, String> usernameSiswa(int sekolahId) {
        try {
            return penggunaDAO.usernameSiswa(sekolahId);
        } catch (Exception ex) {
            throw new ServiceException("Daftar username siswa belum bisa dibaca.", ex);
        }
    }

    /**
     * Mencatat kejadian masuk. Kegagalan pencatatan tidak menghentikan login,
     * karena aktivitas hanya pelengkap halaman pantauan orang tua.
     */
    public void catatLogin(Pengguna pengguna) {
        if (pengguna == null || pengguna.getAnakId() <= 0) {
            return;
        }
        String detail = (pengguna.isOrangTua() ? "Orang tua " : "")
                + pengguna.getNama() + " masuk aplikasi";
        try {
            aktivitasDAO.catat(pengguna.getId(), pengguna.getAnakId(),
                    Aktivitas.LOGIN, null, detail);
        } catch (Exception ex) {
            // sengaja diabaikan: login tetap berhasil
        }
    }
}
