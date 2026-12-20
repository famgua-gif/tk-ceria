package com.mycompany.tkceria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.tkceria.model.Anak;
import com.mycompany.tkceria.model.BarisLaporan;
import com.mycompany.tkceria.model.HasilBelajar;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.model.Pengguna;
import com.mycompany.tkceria.model.RingkasanLaporan;
import com.mycompany.tkceria.model.SoalKustom;
import com.mycompany.tkceria.service.AuthService;
import com.mycompany.tkceria.service.EksporService;
import com.mycompany.tkceria.service.PembelajaranService;
import com.mycompany.tkceria.service.SoalService;
import com.mycompany.tkceria.util.DataTidakValidException;
import com.mycompany.tkceria.util.ServiceException;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Uji integrasi layanan terhadap database SQLite sementara (bukan tkceria.db).
 * Seluruh uji memakai akun demo bawaan database baru: guru / ceria123.
 */
class LayananIntegrasiTest {

    private static final Path DB_UJI = Path.of("build/qa/junit/tkceria-junit.db");

    static {
        System.setProperty("tkceria.db", DB_UJI.toString().replace('\\', '/'));
    }

    private final AuthService auth = new AuthService();
    private final PembelajaranService layanan = new PembelajaranService();
    private final SoalService soalService = new SoalService();
    private final EksporService ekspor = new EksporService();

    @BeforeAll
    static void siapkanDatabaseBaru() throws Exception {
        Files.createDirectories(DB_UJI.getParent());
        Files.deleteIfExists(DB_UJI);
        Files.deleteIfExists(Path.of(DB_UJI + "-journal"));
        Database.initialize();
    }

    private Pengguna masuk(String username, String password) {
        Pengguna p = auth.login(username, password);
        assertNotNull(p, "login harus berhasil untuk " + username);
        return p;
    }

    @Test
    @DisplayName("Login guru, siswa, orang tua berhasil; password salah dan kosong ditolak")
    void loginBerhasilDanGagal() {
        // Arrange + Act
        Pengguna guru = auth.login("  GURU ", "ceria123");
        Pengguna siswa = auth.login("aisyah", "ceria123");
        Pengguna ortu = auth.login("orangtua", "ceria123");

        // Assert
        assertNotNull(guru);
        assertTrue(guru.isGuru());
        assertNotNull(siswa);
        assertTrue(siswa.isSiswa());
        assertNotNull(ortu);
        assertTrue(ortu.isOrangTua());
        assertNull(auth.login("guru", "salah123"));
        assertNull(auth.login("  ", "ceria123"));
        assertNull(auth.login("guru", ""));
    }

    @Test
    @DisplayName("Simpan anak + akun atomik: password pendek membatalkan semuanya")
    void simpanAnakDenganPasswordPendekRollback() {
        // Arrange
        int sekolahId = masuk("guru", "ceria123").getSekolahId();
        int jumlahAwal = layanan.jumlahAnak(sekolahId);
        Anak anak = new Anak(0, sekolahId, "Rollback Uji", 5, "TK A", "#EF7B8A");

        // Act + Assert
        assertThrows(DataTidakValidException.class,
                () -> layanan.simpanAnakDenganAkun(sekolahId, anak, "uji.rollback", "123"));
        assertEquals(jumlahAwal, layanan.jumlahAnak(sekolahId));
        assertNull(auth.login("uji.rollback", "123"));
        assertTrue(layanan.cariAnak(sekolahId, "Rollback Uji").isEmpty());
    }

    @Test
    @DisplayName("Username kosong dibuat otomatis, duplikat ditolak, akun baru bisa login")
    void usernameOtomatisDanDuplikat() {
        // Arrange
        int sekolahId = masuk("guru", "ceria123").getSekolahId();
        Anak anak = new Anak(0, sekolahId, "Kirana Uji", 5, "TK A", "#9B5DE5");
        Anak tersimpan = null;

        // Act
        try {
            tersimpan = layanan.simpanAnakDenganAkun(sekolahId, anak, "", "rahasia1");
            Pengguna akun = auth.akunSiswa(tersimpan.getId());

            // Assert
            assertNotNull(akun);
            assertEquals("kiranauji", akun.getUsername());
            assertNotNull(auth.login("kiranauji", "rahasia1"));

            int jumlahSebelum = layanan.jumlahAnak(sekolahId);
            Anak duplikat = new Anak(0, sekolahId, "Duplikat Uji", 5, "TK A", "#4D96FF");
            assertThrows(DataTidakValidException.class,
                    () -> layanan.simpanAnakDenganAkun(sekolahId, duplikat,
                            "kiranauji", "rahasia1"));
            assertEquals(jumlahSebelum, layanan.jumlahAnak(sekolahId));
        } finally {
            if (tersimpan != null && tersimpan.getId() > 0) {
                layanan.hapusAnak(sekolahId, tersimpan.getId());
            }
        }
    }

    @Test
    @DisplayName("Simpan hasil menambah poin; void mengembalikan poin dan void kedua gagal")
    void simpanHasilDanVoidMengembalikanPoin() {
        // Arrange
        Pengguna guru = masuk("guru", "ceria123");
        int sekolahId = guru.getSekolahId();
        int sekolahLain = masuk("guru2", "ceria123").getSekolahId();
        Anak anak = layanan.simpanAnakDenganAkun(sekolahId,
                new Anak(0, sekolahId, "Void Uji", 5, "TK A", "#F4845F"),
                "uji.void", "rahasia1");
        int idHasil = 0;
        try {
            // Act
            HasilBelajar sesi = new HasilBelajar(anak, KategoriBelajar.ANGKA, 8, 10, 75,
                    LocalDateTime.now());
            idHasil = layanan.simpanHasilPermainan(sesi);

            // Assert
            assertTrue(idHasil > 0);
            assertEquals(sesi.getPoin(), layanan.poinAnak(anak.getId()));
            assertFalse(layanan.batalkanHasil(sekolahLain, idHasil));
            assertTrue(layanan.batalkanHasil(sekolahId, idHasil));
            assertEquals(0, layanan.poinAnak(anak.getId()));
            assertFalse(layanan.batalkanHasil(sekolahId, idHasil));
        } finally {
            layanan.hapusAnak(sekolahId, anak.getId());
        }
    }

    @Test
    @DisplayName("Laporan INNER JOIN memuat nama guru, filter tanggal, pencarian, dan summary bar")
    void laporanJoinFilterDanRingkasan() {
        // Arrange
        int sekolahId = masuk("guru", "ceria123").getSekolahId();
        Anak anak = layanan.simpanAnakDenganAkun(sekolahId,
                new Anak(0, sekolahId, "Laporan Uji", 6, "TK B", "#2A9D8F"),
                "uji.laporan", "rahasia1");
        try {
            LocalDateTime hariIni = LocalDate.now().atTime(10, 0);
            layanan.simpanHasilPermainan(new HasilBelajar(anak, KategoriBelajar.ANGKA,
                    8, 10, 75, hariIni));
            layanan.simpanHasilPermainan(new HasilBelajar(anak, KategoriBelajar.HURUF,
                    7, 10, 50, hariIni.plusHours(1)));
            layanan.simpanHasilPermainan(new HasilBelajar(anak, KategoriBelajar.HEWAN,
                    5, 10, 30, hariIni.minusDays(5)));

            // Act
            List<BarisLaporan> semua = layanan.laporan(sekolahId, anak.getId(), null,
                    null, null, null);
            List<BarisLaporan> hariIniSaja = layanan.laporan(sekolahId, anak.getId(), null,
                    LocalDate.now(), LocalDate.now(), null);
            List<BarisLaporan> cariKata = layanan.laporan(sekolahId, anak.getId(), null,
                    null, null, "laporan");
            RingkasanLaporan ringkas = layanan.ringkasanLaporan(sekolahId, anak.getId(),
                    null, null, null, null);
            RingkasanLaporan kosong = layanan.ringkasanLaporan(sekolahId, anak.getId(),
                    null, LocalDate.now().minusDays(30), LocalDate.now().minusDays(20), null);

            // Assert
            assertEquals(3, semua.size());
            assertTrue(semua.stream().allMatch(b -> "Laporan Uji".equals(b.getNamaAnak())
                    && "TK B".equals(b.getKelas())
                    && "Bu Rina".equals(b.getNamaGuru())
                    && b.getGuruAtauOrangTua() != null && !b.getGuruAtauOrangTua().isBlank()));
            assertEquals(2, hariIniSaja.size());
            assertEquals(3, cariKata.size());
            assertEquals(3, ringkas.getSesi());
            assertEquals(semua.stream().mapToInt(b -> b.getHasil().getBintang()).sum(),
                    ringkas.getBintang());
            assertEquals(semua.stream().mapToInt(b -> b.getHasil().getPoin()).sum(),
                    ringkas.getPoin());
            assertTrue(ringkas.getAkurasi() > 0 && ringkas.getAkurasi() <= 100);
            assertEquals(0, kosong.getSesi());
            assertEquals(0, kosong.getBintang());
            assertEquals(0, kosong.getPoin());
            assertEquals(0.0, kosong.getAkurasi());
        } finally {
            layanan.hapusAnak(sekolahId, anak.getId());
        }
    }

    @Test
    @DisplayName("Hapus anak membersihkan akun, hasil, dan menolak sekolah lain")
    void hapusAnakCascadeDanLintasSekolah() {
        // Arrange
        int sekolahId = masuk("guru", "ceria123").getSekolahId();
        int sekolahLain = masuk("guru2", "ceria123").getSekolahId();
        Anak anak = layanan.simpanAnakDenganAkun(sekolahId,
                new Anak(0, sekolahId, "Hapus Uji", 5, "TK A", "#EF7B8A"),
                "uji.hapus", "rahasia1");
        layanan.simpanHasilPermainan(new HasilBelajar(anak, KategoriBelajar.BENTUK,
                10, 10, 30, LocalDateTime.now()));

        // Act + Assert
        assertThrows(DataTidakValidException.class,
                () -> layanan.hapusAnak(sekolahLain, anak.getId()));
        assertNotNull(layanan.anakById(sekolahId, anak.getId()));

        layanan.hapusAnak(sekolahId, anak.getId());
        assertNull(layanan.anakById(sekolahId, anak.getId()));
        assertNull(auth.akunSiswa(anak.getId()));
        assertTrue(layanan.hasilAnak(anak.getId()).isEmpty());
    }

    @Test
    @DisplayName("Soal kustom sekolah lain tidak bisa dihapus")
    void hapusSoalLintasSekolahDitolak() {
        // Arrange
        int sekolahId = masuk("guru", "ceria123").getSekolahId();
        int sekolahLain = masuk("guru2", "ceria123").getSekolahId();
        SoalKustom soal = new SoalKustom(sekolahId, KategoriBelajar.HEWAN,
                "Apa suara sapi?", List.of("Moo", "Meong", "Kwek", "Guk"),
                "Moo", "Sapi mengeluarkan suara moo.", "");
        int idSoal = soalService.simpanSoal(soal);
        assertTrue(idSoal > 0);

        // Act + Assert
        try {
            assertThrows(ServiceException.class,
                    () -> soalService.hapusSoal(sekolahLain, idSoal));
            assertTrue(soalService.soalSemua(sekolahId).stream()
                    .anyMatch(s -> s.getId() == idSoal));
        } finally {
            soalService.hapusSoal(sekolahId, idSoal);
        }
        assertFalse(soalService.soalSemua(sekolahId).stream()
                .anyMatch(s -> s.getId() == idSoal));
    }

    @Test
    @DisplayName("Ekspor CSV menetralkan sel berawalan rumus dan PDF berheader %PDF")
    void eksporCsvDanPdf(@TempDir Path tempDir) throws Exception {
        // Arrange
        int sekolahId = masuk("guru", "ceria123").getSekolahId();
        Anak anak = layanan.simpanAnakDenganAkun(sekolahId,
                new Anak(0, sekolahId, "=SUM(A1)", 5, "TK A", "#EF7B8A"),
                "uji.rumus", "rahasia1");
        try {
            layanan.simpanHasilPermainan(new HasilBelajar(anak, KategoriBelajar.BENTUK,
                    10, 10, 30, LocalDateTime.now()));
            List<BarisLaporan> baris = layanan.laporan(sekolahId, anak.getId(),
                    null, null, null, null);

            // Act
            File csv = tempDir.resolve("laporan.csv").toFile();
            File pdf = tempDir.resolve("laporan.pdf").toFile();
            ekspor.eksporCsv(baris, csv, "TK Ceria", "Uji");
            ekspor.eksporPdf(baris, pdf, "TK Ceria", "Uji");
            String csvTeks = Files.readString(csv.toPath(), StandardCharsets.UTF_8);
            byte[] pdfAwal = Files.readAllBytes(pdf.toPath());

            // Assert
            assertTrue(csvTeks.startsWith("\uFEFFLaporan Hasil Belajar"));
            assertTrue(csvTeks.contains("Nama Guru"));
            assertTrue(csvTeks.contains("Nama Orang Tua"));
            assertTrue(csvTeks.contains("'=SUM(A1)"));
            assertFalse(csvTeks.contains(";=SUM(A1);"));
            assertTrue(pdf.length() > 1000);
            assertEquals("%PDF", new String(pdfAwal, 0, 4, StandardCharsets.US_ASCII));
        } finally {
            layanan.hapusAnak(sekolahId, anak.getId());
        }
    }
}
