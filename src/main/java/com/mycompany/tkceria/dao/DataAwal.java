package com.mycompany.tkceria.dao;

import com.mycompany.tkceria.Database;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.util.PasswordUtil;
import com.mycompany.tkceria.util.WaktuDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Data contoh yang dulu menumpang di kelas {@link Database}.
 *
 * <p>Sejak Pertemuan 9 {@code Database} hanya membuka koneksi dan menyiapkan
 * skema. Semua pengisian data demo dipindahkan ke kelas ini supaya tanggung
 * jawabnya jelas: satu kelas mengurus struktur, satu kelas mengurus isi awal.
 * Seluruh langkah berjalan pada koneksi yang sama sehingga ikut transaksi
 * milik {@code Database.initialize()}.</p>
 */
public final class DataAwal {

    /** Password bawaan akun demo pada database baru (bukan untuk produksi). */
    public static final String PASSWORD = "ceria123";

    private static final String GURU = "Guru Kelas";
    private static final String SISWA = "Siswa";
    private static final String ORANG_TUA = "Orang Tua";

    private DataAwal() {
    }

    /** Satu anak yang ikut diisi sebagai data contoh. */
    private record AnakDemo(String nama, int usia, String kelas, String warna) {
    }

    /** Satu sesi bermain pada data contoh. */
    private record HasilDemo(String anak, KategoriBelajar kategori, int benar, int total,
            int bintang, int durasi, int hariLalu, int jam, int menit) {
    }

    /**
     * Mengisi data contoh hanya bila tabelnya masih kosong, lalu menyamakan
     * tabel rekap peringkat dengan isi tabel hasil.
     */
    public static void siapkan(Connection c, int versi) throws SQLException {
        int ceria = Database.sekolahId(c, "TK Ceria", "Jl. Melati No. 10", "TK-CERIA");
        int bunga = Database.sekolahId(c, "TK Bunga Bangsa", "Jl. Kenanga No. 4", "TK-BUNGA");

        pastikanStaf(c, ceria, "guru", "Bu Rina", GURU);
        pastikanStaf(c, bunga, "guru2", "Bu Sari", GURU);
        hapusPeranLama(c);

        if (versi == 0) {
            if (anakKosong(c, ceria)) {
                isiAnak(c, ceria, daftarAnakCeria());
            }
            if (anakKosong(c, bunga)) {
                isiAnak(c, bunga, daftarAnakBunga());
            }
            pastikanAkunSiswa(c);
            pastikanAkunOrangTua(c, ceria);
            if (hasilKosong(c)) {
                isiHasil(c);
            }
            if (aktivitasKosong(c)) {
                isiAktivitas(c);
            }
        } else {
            pastikanAkunSiswa(c);
        }
        PeringkatDAO.hitungUlangSemua(c);
    }

    private static List<AnakDemo> daftarAnakCeria() {
        List<AnakDemo> daftar = new ArrayList<>();
        daftar.add(new AnakDemo("Aisyah Putri", 5, "TK A", "#EF7B8A"));
        daftar.add(new AnakDemo("Bima Pratama", 5, "TK A", "#4D96FF"));
        daftar.add(new AnakDemo("Citra Lestari", 6, "TK B", "#9B5DE5"));
        daftar.add(new AnakDemo("Dimas Saputra", 6, "TK B", "#2A9D8F"));
        daftar.add(new AnakDemo("Elsa Maharani", 5, "TK A", "#F2B705"));
        daftar.add(new AnakDemo("Fajar Ramadhan", 5, "TK A", "#F4845F"));
        return daftar;
    }

    private static List<AnakDemo> daftarAnakBunga() {
        List<AnakDemo> daftar = new ArrayList<>();
        daftar.add(new AnakDemo("Rani Anggraini", 5, "TK A", "#EF7B8A"));
        daftar.add(new AnakDemo("Sinta Maharani", 6, "TK B", "#4D96FF"));
        daftar.add(new AnakDemo("Tono Wijaya", 5, "TK A", "#9B5DE5"));
        return daftar;
    }

    private static void isiAnak(Connection c, int sekolahId, List<AnakDemo> daftar)
            throws SQLException {
        String dibuat = WaktuDB.tanggal(LocalDate.now().minusDays(3));
        for (AnakDemo anak : daftar) {
            insertAnak(c, sekolahId, anak.nama(), anak.usia(), anak.kelas(), anak.warna(), dibuat);
        }
    }

    private static void insertAnak(Connection c, int sekolahId, String nama, int usia,
            String kelas, String warna, String dibuat) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT OR IGNORE INTO anak(sekolah_id,nama,usia,kelas,warna,dibuat) "
                + "VALUES(?,?,?,?,?,?)")) {
            ps.setInt(1, sekolahId);
            ps.setString(2, nama);
            ps.setInt(3, usia);
            ps.setString(4, kelas);
            ps.setString(5, warna);
            ps.setString(6, dibuat);
            ps.executeUpdate();
        }
    }

    private static void pastikanStaf(Connection c, int sekolahId, String username, String nama,
            String peran) throws SQLException {
        int id = cariPengguna(c, username);
        if (id > 0) {
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE pengguna SET sekolah_id=?, peran=? WHERE id=?")) {
                ps.setInt(1, sekolahId);
                ps.setString(2, peran);
                ps.setInt(3, id);
                ps.executeUpdate();
            }
            return;
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO pengguna(sekolah_id,anak_id,username,password,nama,peran) "
                + "VALUES(?,NULL,?,?,?,?)")) {
            ps.setInt(1, sekolahId);
            ps.setString(2, username);
            ps.setString(3, PasswordUtil.hash(PASSWORD));
            ps.setString(4, nama);
            ps.setString(5, peran);
            ps.executeUpdate();
        }
    }

    /**
     * Menghapus akun demo lama berperan Admin/Kasir. Akun yang sudah punya
     * jejak aktivitas dibiarkan supaya riwayat tidak ikut hilang.
     */
    private static void hapusPeranLama(Connection c) throws SQLException {
        try (Statement s = c.createStatement()) {
            s.executeUpdate("DELETE FROM pengguna WHERE "
                    + "(lower(peran) LIKE 'admin%' OR lower(peran) LIKE 'kasir%') "
                    + "AND NOT EXISTS (SELECT 1 FROM aktivitas a WHERE a.pengguna_id = pengguna.id)");
        }
    }

    /** Orang tua yang dipakai dosen saat demo: memantau Aisyah Putri. */
    private static void pastikanAkunOrangTua(Connection c, int sekolahId) throws SQLException {
        if (cariPengguna(c, "orangtua") > 0) {
            return;
        }
        int anakId = anakPertama(c, sekolahId);
        if (anakId <= 0) {
            return;
        }
        String namaAnak = namaAnak(c, anakId);
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO pengguna(sekolah_id,anak_id,username,password,nama,peran) "
                + "VALUES(?,?,?,?,?,?)")) {
            ps.setInt(1, sekolahId);
            ps.setInt(2, anakId);
            ps.setString(3, "orangtua");
            ps.setString(4, PasswordUtil.hash(PASSWORD));
            ps.setString(5, "Orang Tua " + namaDepan(namaAnak));
            ps.setString(6, ORANG_TUA);
            ps.executeUpdate();
        }
    }

    /**
     * Setiap anak mendapat satu akun siswa. Akun yang sudah ada tidak diubah,
     * anak yang belum punya akun dibuatkan username unik dari namanya.
     */
    private static void pastikanAkunSiswa(Connection c) throws SQLException {
        String sql = """
                SELECT a.id, a.sekolah_id, a.nama
                FROM anak a
                LEFT JOIN pengguna p ON p.anak_id = a.id AND p.peran LIKE 'Siswa%'
                WHERE p.id IS NULL
                ORDER BY a.id
                """;
        List<int[]> belum = new ArrayList<>();
        List<String> namaAnak = new ArrayList<>();
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                belum.add(new int[]{rs.getInt("id"), rs.getInt("sekolah_id")});
                namaAnak.add(rs.getString("nama"));
            }
        }
        for (int i = 0; i < belum.size(); i++) {
            String username = usernameUnik(c, namaAnak.get(i));
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO pengguna(sekolah_id,anak_id,username,password,nama,peran) "
                    + "VALUES(?,?,?,?,?,?)")) {
                ps.setInt(1, belum.get(i)[1]);
                ps.setInt(2, belum.get(i)[0]);
                ps.setString(3, username);
                ps.setString(4, PasswordUtil.hash(PASSWORD));
                ps.setString(5, namaAnak.get(i));
                ps.setString(6, SISWA);
                ps.executeUpdate();
            }
        }
    }

    private static String usernameUnik(Connection c, String nama) throws SQLException {
        String dasar = namaDepan(nama).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
        if (dasar.isEmpty()) {
            dasar = "siswa";
        }
        String calon = dasar;
        int urutan = 2;
        while (cariPengguna(c, calon) > 0) {
            calon = dasar + urutan++;
        }
        return calon;
    }

    private static String namaDepan(String nama) {
        if (nama == null || nama.isBlank()) {
            return "Siswa";
        }
        return nama.trim().split("\\s+")[0];
    }

    private static void isiHasil(Connection c) throws SQLException {
        for (HasilDemo h : daftarHasil()) {
            int anakId = cariAnak(c, h.anak());
            if (anakId <= 0) {
                continue;
            }
            LocalDateTime waktu = LocalDateTime.now()
                    .minusDays(h.hariLalu())
                    .withHour(h.jam())
                    .withMinute(h.menit())
                    .withSecond(0)
                    .withNano(0);
            int poin = h.benar() * 10 + h.bintang() * 15 + 5;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO hasil(anak_id,kategori,benar,total,bintang,durasi,poin,waktu) "
                    + "VALUES(?,?,?,?,?,?,?,?)")) {
                ps.setInt(1, anakId);
                ps.setString(2, h.kategori().getKode());
                ps.setInt(3, h.benar());
                ps.setInt(4, h.total());
                ps.setInt(5, h.bintang());
                ps.setInt(6, h.durasi());
                ps.setInt(7, poin);
                ps.setString(8, WaktuDB.tulis(waktu));
                ps.executeUpdate();
            }
        }
    }

    private static List<HasilDemo> daftarHasil() {
        List<HasilDemo> daftar = new ArrayList<>();
        daftar.add(new HasilDemo("Aisyah Putri", KategoriBelajar.HEWAN, 5, 5, 3, 120, 1, 9, 15));
        daftar.add(new HasilDemo("Aisyah Putri", KategoriBelajar.HURUF, 4, 5, 3, 105, 1, 9, 35));
        daftar.add(new HasilDemo("Aisyah Putri", KategoriBelajar.ANGKA, 3, 5, 2, 150, 2, 10, 0));
        daftar.add(new HasilDemo("Bima Pratama", KategoriBelajar.ANGKA, 5, 5, 3, 110, 1, 10, 20));
        daftar.add(new HasilDemo("Bima Pratama", KategoriBelajar.BENTUK, 2, 5, 1, 165, 3, 11, 0));
        daftar.add(new HasilDemo("Citra Lestari", KategoriBelajar.HURUF, 5, 5, 3, 95, 2, 9, 0));
        daftar.add(new HasilDemo("Citra Lestari", KategoriBelajar.HEWAN, 4, 5, 3, 130, 2, 9, 25));
        daftar.add(new HasilDemo("Citra Lestari", KategoriBelajar.BENTUK, 4, 5, 3, 115, 4, 13, 0));
        daftar.add(new HasilDemo("Dimas Saputra", KategoriBelajar.BENTUK, 5, 5, 3, 100, 1, 13, 30));
        daftar.add(new HasilDemo("Dimas Saputra", KategoriBelajar.ANGKA, 3, 5, 2, 160, 5, 14, 0));
        daftar.add(new HasilDemo("Elsa Maharani", KategoriBelajar.HEWAN, 3, 5, 2, 145, 3, 9, 40));
        daftar.add(new HasilDemo("Elsa Maharani", KategoriBelajar.HURUF, 5, 5, 3, 90, 1, 10, 45));
        daftar.add(new HasilDemo("Rani Anggraini", KategoriBelajar.HEWAN, 5, 5, 3, 100, 2, 8, 30));
        daftar.add(new HasilDemo("Rani Anggraini", KategoriBelajar.HURUF, 4, 5, 3, 120, 3, 9, 10));
        daftar.add(new HasilDemo("Rani Anggraini", KategoriBelajar.ANGKA, 3, 5, 2, 130, 4, 10, 0));
        daftar.add(new HasilDemo("Sinta Maharani", KategoriBelajar.BENTUK, 5, 5, 3, 95, 2, 11, 0));
        daftar.add(new HasilDemo("Sinta Maharani", KategoriBelajar.ANGKA, 4, 5, 3, 110, 3, 11, 30));
        daftar.add(new HasilDemo("Tono Wijaya", KategoriBelajar.HURUF, 2, 5, 1, 150, 2, 13, 0));
        daftar.add(new HasilDemo("Tono Wijaya", KategoriBelajar.HEWAN, 5, 5, 3, 90, 4, 14, 0));
        return daftar;
    }

    /**
     * Aktivitas contoh diturunkan dari tabel hasil (login, mulai, selesai)
     * supaya halaman orang tua langsung punya cerita.
     */
    private static void isiAktivitas(Connection c) throws SQLException {
        String sql = """
                SELECT h.anak_id, h.kategori, h.benar, h.total, h.waktu,
                       (SELECT p.id FROM pengguna p
                         WHERE p.anak_id = h.anak_id AND p.peran LIKE 'Siswa%'
                         LIMIT 1) AS siswa_id
                FROM hasil h ORDER BY h.waktu
                """;
        List<Object[]> baris = new ArrayList<>();
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                baris.add(new Object[]{
                    rs.getInt("anak_id"), rs.getInt("siswa_id"), rs.getString("kategori"),
                    rs.getInt("benar"), rs.getInt("total"), rs.getString("waktu")});
            }
        }
        for (Object[] b : baris) {
            int anakId = (int) b[0];
            int siswaId = (int) b[1];
            KategoriBelajar kategori = KategoriBelajar.dariKode((String) b[2]);
            int benar = (int) b[3];
            int total = (int) b[4];
            LocalDateTime selesai = WaktuDB.baca((String) b[5]);
            if (selesai == null) {
                continue;
            }
            simpanAktivitas(c, siswaId, anakId, "LOGIN", null, "Masuk aplikasi",
                    selesai.minusMinutes(8));
            simpanAktivitas(c, siswaId, anakId, "MULAI_BERMAIN", kategori.getKode(),
                    "Mulai bermain " + kategori.getLabel(), selesai.minusMinutes(7));
            simpanAktivitas(c, siswaId, anakId, "SELESAI_BERMAIN", kategori.getKode(),
                    benar + "/" + total + " jawaban benar", selesai);
        }
    }

    private static void simpanAktivitas(Connection c, int penggunaId, int anakId, String jenis,
            String kategori, String detail, LocalDateTime waktu) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO aktivitas(pengguna_id,anak_id,jenis,kategori,detail,waktu) "
                + "VALUES(?,?,?,?,?,?)")) {
            if (penggunaId > 0) {
                ps.setInt(1, penggunaId);
            } else {
                ps.setNull(1, java.sql.Types.INTEGER);
            }
            ps.setInt(2, anakId);
            ps.setString(3, jenis);
            if (kategori == null) {
                ps.setNull(4, java.sql.Types.VARCHAR);
            } else {
                ps.setString(4, kategori);
            }
            ps.setString(5, detail);
            ps.setString(6, WaktuDB.tulis(waktu));
            ps.executeUpdate();
        }
    }

    private static int cariPengguna(Connection c, String username) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id FROM pengguna WHERE lower(username)=?")) {
            ps.setString(1, username == null ? "" : username.trim().toLowerCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private static int cariAnak(Connection c, String nama) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id FROM anak WHERE nama=? ORDER BY id LIMIT 1")) {
            ps.setString(1, nama);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private static int anakPertama(Connection c, int sekolahId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id FROM anak WHERE sekolah_id=? ORDER BY id LIMIT 1")) {
            ps.setInt(1, sekolahId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private static String namaAnak(Connection c, int anakId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT nama FROM anak WHERE id=?")) {
            ps.setInt(1, anakId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : "Anak";
            }
        }
    }

    private static boolean anakKosong(Connection c, int sekolahId) throws SQLException {
        return hitung(c, "SELECT COUNT(*) FROM anak WHERE sekolah_id=?", sekolahId) == 0;
    }

    private static boolean hasilKosong(Connection c) throws SQLException {
        return hitung(c, "SELECT COUNT(*) FROM hasil", 0) == 0;
    }

    private static boolean aktivitasKosong(Connection c) throws SQLException {
        return hitung(c, "SELECT COUNT(*) FROM aktivitas", 0) == 0;
    }

    private static int hitung(Connection c, String sql, int parameter) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            if (parameter > 0) {
                ps.setInt(1, parameter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
