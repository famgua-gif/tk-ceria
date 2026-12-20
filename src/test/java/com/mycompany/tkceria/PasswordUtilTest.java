package com.mycompany.tkceria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.tkceria.util.DataTidakValidException;
import com.mycompany.tkceria.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Uji unit util.PasswordUtil: format hash, garam acak, validasi, dan upgrade hash lama. */
class PasswordUtilTest {

    private String hash;

    @BeforeEach
    void siapkanHash() {
        hash = PasswordUtil.hash("rahasia1");
    }

    @Test
    @DisplayName("Hash baru memakai format pbkdf2$iterasi$garam$hash")
    void hashBaruBerformatPbkdf2() {
        // Arrange - hash sudah dibuat di @BeforeEach

        // Act
        String[] bagian = hash.split("\\$");

        // Assert
        assertEquals(4, bagian.length);
        assertEquals("pbkdf2", bagian[0]);
        assertEquals("120000", bagian[1]);
        assertTrue(PasswordUtil.adalahHashBaru(hash));
    }

    @Test
    @DisplayName("Garam acak membuat dua hash password sama berbeda")
    void garamAcakMembuatHashBerbeda() {
        // Act
        String hashLain = PasswordUtil.hash("rahasia1");

        // Assert
        assertNotEquals(hash, hashLain);
        assertTrue(PasswordUtil.cocok("rahasia1", hash));
        assertTrue(PasswordUtil.cocok("rahasia1", hashLain));
    }

    @Test
    @DisplayName("Password salah dan hash rusak ditolak")
    void passwordSalahDitolak() {
        // Act + Assert
        assertFalse(PasswordUtil.cocok("rahasia2", hash));
        assertFalse(PasswordUtil.cocok("rahasia1", "bukan-hash"));
        assertFalse(PasswordUtil.cocok(null, hash));
        assertFalse(PasswordUtil.cocok("rahasia1", null));
    }

    @Test
    @DisplayName("Hash SHA-256 lama masih diterima dan ditandai perlu ditingkatkan")
    void hashLamaMasihDiterima() {
        // Arrange - SHA-256("12345") dari database versi lama
        String lama = "5994471abb01112afcc18159f6cc74b4f511b99806da59b3caf5a9c173cacfc5";

        // Act + Assert
        assertTrue(PasswordUtil.cocok("12345", lama));
        assertFalse(PasswordUtil.cocok("salah", lama));
        assertTrue(PasswordUtil.perluDitingkatkan(lama));
        assertFalse(PasswordUtil.perluDitingkatkan(hash));
    }

    @Test
    @DisplayName("Validasi password menolak kosong wajib dan kurang dari 6 karakter")
    void validasiPasswordMenolakInputTidakValid() {
        // Arrange + Act + Assert
        assertThrows(DataTidakValidException.class,
                () -> PasswordUtil.validasi("", true));
        assertThrows(DataTidakValidException.class,
                () -> PasswordUtil.validasi("12345", true));
        assertThrows(DataTidakValidException.class,
                () -> PasswordUtil.validasi("   ", true));
    }

    @Test
    @DisplayName("Validasi password menerima batas 6 karakter dan kosong bila opsional")
    void validasiPasswordMenerimaBatas() {
        // Act + Assert (tidak melempar exception)
        PasswordUtil.validasi("123456", true);
        PasswordUtil.validasi("", false);
        PasswordUtil.validasi(null, false);
        PasswordUtil.validasi("   ", false);
        assertEquals(6, PasswordUtil.MIN_PANJANG);
    }
}
