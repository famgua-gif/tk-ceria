package com.mycompany.tkceria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.mycompany.tkceria.util.WaktuDB;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Uji unit util.WaktuDB: format simpan baku dan pembacaan data lama. */
class WaktuDBTest {

    private LocalDateTime waktu;

    @BeforeEach
    void siapkanWaktu() {
        waktu = LocalDateTime.of(2026, 12, 20, 9, 8, 7);
    }

    @Test
    @DisplayName("Tulis lalu baca waktu menghasilkan nilai yang sama")
    void tulisBacaRoundtrip() {
        // Act
        String teks = WaktuDB.tulis(waktu);
        LocalDateTime hasil = WaktuDB.baca(teks);

        // Assert
        assertEquals("2026-12-20 09:08:07", teks);
        assertEquals(waktu, hasil);
    }

    @Test
    @DisplayName("Pembaca toleran terhadap format ISO dengan T dan pecahan detik")
    void bacaFormatIsoDanPecahanDetik() {
        // Act
        LocalDateTime iso = WaktuDB.baca("2026-12-20T09:08:07");
        LocalDateTime pecahan = WaktuDB.baca("2026-12-20T09:08:07.123456");

        // Assert
        assertEquals(waktu, iso);
        assertEquals(waktu.plusNanos(123_456_000), pecahan);
    }

    @Test
    @DisplayName("Pembaca toleran terhadap akhiran zona waktu")
    void bacaDenganZonaWaktu() {
        // Act
        LocalDateTime hasil = WaktuDB.baca("2026-12-20T09:08:07+07:00");

        // Assert
        assertEquals(waktu, hasil);
    }

    @Test
    @DisplayName("Teks kosong atau tidak valid dibaca sebagai null tanpa exception")
    void inputTidakValidMengembalikanNull() {
        assertNull(WaktuDB.baca(null));
        assertNull(WaktuDB.baca("   "));
        assertNull(WaktuDB.baca("bukan tanggal"));
        assertNull(WaktuDB.bacaTanggal("20-12-2026"));
        assertNull(WaktuDB.bacaTanggal("  "));
    }

    @Test
    @DisplayName("Tanggal yyyy-MM-dd dibaca benar dan ditulis kembali sama")
    void bacaDanTulisTanggal() {
        // Act
        LocalDate tanggal = WaktuDB.bacaTanggal("2026-12-01");

        // Assert
        assertEquals(LocalDate.of(2026, 12, 1), tanggal);
        assertEquals("2026-12-01", WaktuDB.tanggal(tanggal));
    }
}
