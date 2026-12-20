package com.mycompany.tkceria.util;

/**
 * Kesalahan lapisan service yang siap ditampilkan ke pengguna.
 *
 * <p>Service tidak membocorkan {@code java.sql.SQLException} ke lapisan GUI.
 * Semua kegagalan database dibungkus di sini dengan pesan berbahasa Indonesia,
 * sehingga tampilan cukup menangkap satu jenis exception.</p>
 */
public class ServiceException extends RuntimeException {

    public ServiceException(String pesan) {
        super(pesan);
    }

    public ServiceException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
