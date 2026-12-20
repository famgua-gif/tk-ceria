package com.mycompany.tkceria.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;

/**
 * Format waktu yang dipakai di seluruh database SQLite.
 *
 * <p>Pertemuan 12 meminta kolom waktu disimpan sebagai
 * {@code YYYY-MM-DD HH:mm:ss} supaya fungsi SQLite {@code DATE(waktu)} dan
 * {@code BETWEEN ? AND ?} bekerja apa adanya. Sebelumnya aplikasi menyimpan
 * format ISO ({@code 2026-12-04T09:15:30}) yang tidak dikenali {@code DATE()}.
 * Pembaca di sini tetap toleran terhadap data lama (termasuk pecahan detik
 * dan akhiran zona waktu) agar migrasi tidak kehilangan riwayat.</p>
 */
public final class WaktuDB {

    /** Format baku penyimpanan: 2026-12-04 09:15:30 */
    public static final DateTimeFormatter FORMAT
            = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** Format alternatif tanpa detik: 2026-12-04 09:15 */
    public static final DateTimeFormatter FORMAT_MENIT
            = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /** Format tanggal saja untuk filter periode: 2026-12-04 */
    public static final DateTimeFormatter TANGGAL
            = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /** Toleran terhadap pecahan detik, misalnya 2026-12-04 09:15:30.123456. */
    private static final DateTimeFormatter FORMAT_PECAHAN
            = new DateTimeFormatterBuilder()
                    .appendPattern("yyyy-MM-dd HH:mm:ss")
                    .optionalStart()
                    .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
                    .optionalEnd()
                    .toFormatter();

    private WaktuDB() {
    }

    /** Ubah waktu menjadi teks siap simpan; null berarti "sekarang". */
    public static String tulis(LocalDateTime waktu) {
        return (waktu == null ? LocalDateTime.now() : waktu).format(FORMAT);
    }

    /** Waktu sekarang dalam format database. */
    public static String sekarang() {
        return LocalDateTime.now().format(FORMAT);
    }

    /** Tanggal siap simpan, misalnya untuk kolom {@code dibuat}. */
    public static String tanggal(LocalDate tanggal) {
        return (tanggal == null ? LocalDate.now() : tanggal).format(TANGGAL);
    }

    /** Baca tanggal filter; teks kosong dianggap null. */
    public static LocalDate bacaTanggal(String teks) {
        if (teks == null || teks.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(teks.trim(), TANGGAL);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    /**
     * Baca kolom waktu dari SQLite. Menerima format baru
     * ({@code yyyy-MM-dd HH:mm:ss}), format tanpa detik, pecahan detik,
     * akhiran zona waktu, dan format ISO lama ({@code yyyy-MM-ddTHH:mm:ss}).
     * Mengembalikan null bila tidak dikenali supaya pemanggil bisa memakai
     * nilai cadangan.
     */
    public static LocalDateTime baca(String teks) {
        if (teks == null || teks.isBlank()) {
            return null;
        }
        String asli = teks.trim();
        String bersih = asli.replace('T', ' ');
        LocalDateTime hasil = coba(bersih, FORMAT);
        if (hasil != null) {
            return hasil;
        }
        hasil = coba(bersih, FORMAT_PECAHAN);
        if (hasil != null) {
            return hasil;
        }
        hasil = coba(bersih, FORMAT_MENIT);
        if (hasil != null) {
            return hasil;
        }
        try {
            return OffsetDateTime.parse(asli).toLocalDateTime();
        } catch (DateTimeParseException abaikan) {
            // lanjut ke format tanggal saja
        }
        if (bersih.length() > 19) {
            hasil = coba(bersih.substring(0, 19), FORMAT);
            if (hasil != null) {
                return hasil;
            }
        }
        LocalDate tanggal = bacaTanggal(bersih);
        return tanggal == null ? null : tanggal.atStartOfDay();
    }

    private static LocalDateTime coba(String teks, DateTimeFormatter format) {
        try {
            return LocalDateTime.parse(teks, format);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
