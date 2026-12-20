package com.mycompany.tkceria.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Utilitas hash kata sandi (Pertemuan 13).
 *
 * <p>Setiap kata sandi di-hash dengan PBKDF2-HMAC-SHA256 dan garam acak
 * per pengguna. Hasilnya satu kolom teks dengan format
 * {@code pbkdf2$iterasi$garam$hash} sehingga tidak perlu kolom tambahan di
 * tabel {@code pengguna}. Hash SHA-256 lama tanpa garam tetap bisa
 * diverifikasi lewat {@link #cocok(String, String)} lalu di-upgrade saat login
 * berhasil ({@link #perluDitingkatkan(String)}).</p>
 */
public final class PasswordUtil {

    /** Panjang minimal kata sandi untuk akun baru. */
    public static final int MIN_PANJANG = 6;

    private static final String PREFIX = "pbkdf2";
    private static final String ALGORITMA = "PBKDF2WithHmacSHA256";
    private static final int ITERASI = 120_000;
    private static final int PANJANG_GARAM = 16;
    private static final int PANJANG_KUNCI_BIT = 256;
    private static final SecureRandom ACAK = new SecureRandom();

    private PasswordUtil() {
    }

    /** Membuat hash baru dengan garam acak. */
    public static String hash(String password) {
        if (password == null) {
            throw new IllegalArgumentException("Kata sandi tidak boleh null.");
        }
        byte[] garam = new byte[PANJANG_GARAM];
        ACAK.nextBytes(garam);
        byte[] kunci = turunkan(password, garam, ITERASI, PANJANG_KUNCI_BIT);
        return PREFIX + "$" + ITERASI + "$"
                + Base64.getEncoder().encodeToString(garam) + "$"
                + Base64.getEncoder().encodeToString(kunci);
    }

    /** Memeriksa kata sandi terhadap hash tersimpan (format baru maupun lama). */
    public static boolean cocok(String password, String tersimpan) {
        if (password == null || tersimpan == null || tersimpan.isBlank()) {
            return false;
        }
        if (adalahHashBaru(tersimpan)) {
            String[] bagian = tersimpan.split("\\$");
            if (bagian.length != 4) {
                return false;
            }
            try {
                int iterasi = Integer.parseInt(bagian[1]);
                if (iterasi <= 0) {
                    return false;
                }
                byte[] garam = Base64.getDecoder().decode(bagian[2]);
                byte[] target = Base64.getDecoder().decode(bagian[3]);
                if (target.length == 0) {
                    return false;
                }
                byte[] kunci = turunkan(password, garam, iterasi, target.length * 8);
                return MessageDigest.isEqual(target, kunci);
            } catch (IllegalArgumentException ex) {
                return false;
            }
        }
        return MessageDigest.isEqual(
                tersimpan.getBytes(StandardCharsets.UTF_8),
                sha256Lama(password).getBytes(StandardCharsets.UTF_8));
    }

    /** True bila teks tersimpan memakai format PBKDF2 bergaram. */
    public static boolean adalahHashBaru(String tersimpan) {
        return tersimpan != null && tersimpan.startsWith(PREFIX + "$");
    }

    /** True bila hash masih format lama dan sebaiknya diganti saat login. */
    public static boolean perluDitingkatkan(String tersimpan) {
        return tersimpan != null && !tersimpan.isBlank() && !adalahHashBaru(tersimpan);
    }

    /**
     * Validasi panjang kata sandi.
     *
     * @param wajib true bila kata sandi harus diisi (akun baru)
     */
    public static void validasi(String password, boolean wajib) {
        if (password == null || password.isBlank()) {
            if (wajib) {
                throw new DataTidakValidException("Kata sandi wajib diisi.");
            }
            return;
        }
        if (password.length() < MIN_PANJANG) {
            throw new DataTidakValidException(
                    "Kata sandi minimal " + MIN_PANJANG + " karakter.");
        }
    }

    private static byte[] turunkan(String password, byte[] garam, int iterasi, int panjangBit) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), garam, iterasi, panjangBit);
        try {
            return SecretKeyFactory.getInstance(ALGORITMA).generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException ex) {
            throw new IllegalStateException("PBKDF2 tidak tersedia", ex);
        } finally {
            spec.clearPassword();
        }
    }

    /** Hash lama tanpa garam, hanya untuk memverifikasi database versi sebelumnya. */
    private static String sha256Lama(String teks) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(teks.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 tidak tersedia", ex);
        }
    }
}
