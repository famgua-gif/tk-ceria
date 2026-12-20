package com.mycompany.tkceria.util;

/**
 * Exception untuk data yang tidak lolos validasi.
 *
 * <p>Dilempar oleh constructor dan setter pada model, lalu ditangkap oleh
 * lapisan GUI untuk menampilkan pesan yang ramah.</p>
 */
public class DataTidakValidException extends RuntimeException {

    public DataTidakValidException(String pesan) {
        super(pesan);
    }

    public DataTidakValidException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
