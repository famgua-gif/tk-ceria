package com.mycompany.tkceria;

import com.mycompany.tkceria.dao.DataAwal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.format.DateTimeFormatter;

/**
 * Koneksi SQLite, pembuatan tabel, dan migrasi skema.
 *
 * <p>Sejak Pertemuan 9 kelas ini hanya mengurus dua hal: membuka koneksi
 * (selalu dengan {@code PRAGMA foreign_keys = ON}) dan menyiapkan skema.
 * Pengisian data contoh dipindahkan ke {@code dao.DataAwal} supaya seeding
 * tidak lagi menumpang di kelas koneksi.</p>
 */
public final class Database {

    /** Versi skema terakhir. Naikkan bila struktur tabel atau format data berubah. */
    public static final int VERSI = 5;

    /** Format waktu baku: 2026-12-04 09:15:30 */
    static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String FILE = System.getProperty("tkceria.db", "tkceria.db");
    private static final String URL = "jdbc:sqlite:" + FILE;

    private Database() {
    }

    /** Koneksi baru dengan foreign key aktif. Pemanggil wajib menutupnya. */
    public static Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
        }
        return c;
    }

    /**
     * Menyiapkan database: skema, migrasi, lalu data awal.
     *
     * <p>Seluruh langkah berjalan dalam satu transaksi. Bila salah satu gagal,
     * semuanya dibatalkan sehingga file database tidak pernah setengah jadi.</p>
     */
    public static void initialize() throws SQLException {
        try (Connection c = DriverManager.getConnection(URL)) {
            int versi = versiDatabase(c);
            eksekusi(c, "PRAGMA foreign_keys = OFF");
            c.setAutoCommit(false);
            try {
                siapkanSekolah(c);
                migrasi(c);
                DataAwal.siapkan(c, versi);
                c.commit();
                c.setAutoCommit(true);
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
            eksekusi(c, "PRAGMA foreign_keys = ON");
            eksekusi(c, "PRAGMA user_version = " + VERSI);
        }
    }

    private static void eksekusi(Connection c, String sql) throws SQLException {
        try (Statement s = c.createStatement()) {
            s.execute(sql);
        }
    }

    private static void siapkanSekolah(Connection c) throws SQLException {
        try (Statement s = c.createStatement()) {
            s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS sekolah (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        nama TEXT NOT NULL UNIQUE,
                        alamat TEXT,
                        kode TEXT NOT NULL UNIQUE
                    )
                    """);
        }
        sekolahId(c, "TK Ceria", "Jl. Melati No. 10", "TK-CERIA");
    }

    private static void migrasi(Connection c) throws SQLException {
        boolean adaAnak = tabelAda(c, "anak");
        int sekolahLama = sekolahId(c, "TK Ceria", "Jl. Melati No. 10", "TK-CERIA");

        if (adaAnak && !kolomAda(c, "anak", "sekolah_id")) {
            bangunUlangTabelAnak(c, sekolahLama);
        }

        if (tabelAda(c, "pengguna")) {
            if (!kolomAda(c, "pengguna", "sekolah_id")) {
                eksekusi(c, "ALTER TABLE pengguna ADD COLUMN sekolah_id INTEGER");
            }
            if (!kolomAda(c, "pengguna", "anak_id")) {
                eksekusi(c, "ALTER TABLE pengguna ADD COLUMN anak_id INTEGER");
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE pengguna SET sekolah_id=? WHERE sekolah_id IS NULL OR sekolah_id=0")) {
                ps.setInt(1, sekolahLama);
                ps.executeUpdate();
            }
        }

        try (Statement s = c.createStatement()) {
            s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS anak (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        sekolah_id INTEGER NOT NULL DEFAULT 1,
                        nama TEXT NOT NULL,
                        usia INTEGER NOT NULL,
                        kelas TEXT NOT NULL,
                        warna TEXT NOT NULL,
                        dibuat TEXT NOT NULL,
                        UNIQUE(sekolah_id, nama),
                        FOREIGN KEY (sekolah_id) REFERENCES sekolah(id)
                    )
                    """);
            s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS pengguna (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        sekolah_id INTEGER,
                        anak_id INTEGER,
                        username TEXT NOT NULL UNIQUE,
                        password TEXT NOT NULL,
                        nama TEXT NOT NULL,
                        peran TEXT NOT NULL,
                        FOREIGN KEY (sekolah_id) REFERENCES sekolah(id),
                        FOREIGN KEY (anak_id) REFERENCES anak(id) ON DELETE CASCADE
                    )
                    """);
            s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS hasil (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        anak_id INTEGER NOT NULL,
                        kategori TEXT NOT NULL,
                        benar INTEGER NOT NULL,
                        total INTEGER NOT NULL,
                        bintang INTEGER NOT NULL,
                        durasi INTEGER NOT NULL,
                        poin INTEGER NOT NULL DEFAULT 0,
                        waktu TEXT NOT NULL,
                        FOREIGN KEY (anak_id) REFERENCES anak(id) ON DELETE CASCADE
                    )
                    """);
            s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS peringkat (
                        anak_id INTEGER PRIMARY KEY,
                        poin INTEGER NOT NULL DEFAULT 0,
                        sesi INTEGER NOT NULL DEFAULT 0,
                        bintang INTEGER NOT NULL DEFAULT 0,
                        benar INTEGER NOT NULL DEFAULT 0,
                        total INTEGER NOT NULL DEFAULT 0,
                        diperbarui TEXT,
                        FOREIGN KEY (anak_id) REFERENCES anak(id) ON DELETE CASCADE
                    )
                    """);
            s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_hasil_anak ON hasil(anak_id)");
            s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_hasil_waktu ON hasil(waktu)");
            s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_anak_sekolah ON anak(sekolah_id)");
            s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_pengguna_anak ON pengguna(anak_id)");

            s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS aktivitas (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        pengguna_id INTEGER,
                        anak_id INTEGER,
                        jenis TEXT NOT NULL,
                        kategori TEXT,
                        detail TEXT,
                        waktu TEXT NOT NULL
                    )
                    """);
            s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_aktivitas_anak "
                    + "ON aktivitas(anak_id)");
            s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_aktivitas_waktu "
                    + "ON aktivitas(waktu)");

            s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS soal_custom (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        sekolah_id INTEGER NOT NULL,
                        kategori TEXT NOT NULL,
                        teks TEXT NOT NULL,
                        pilihan_a TEXT NOT NULL,
                        pilihan_b TEXT NOT NULL,
                        pilihan_c TEXT NOT NULL,
                        pilihan_d TEXT NOT NULL,
                        jawaban TEXT NOT NULL,
                        fakta TEXT,
                        gambar TEXT,
                        aktif INTEGER NOT NULL DEFAULT 1,
                        dibuat TEXT NOT NULL,
                        FOREIGN KEY (sekolah_id) REFERENCES sekolah(id)
                    )
                    """);
            s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_soal_sekolah "
                    + "ON soal_custom(sekolah_id, kategori)");

            s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS gambar_soal (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        sekolah_id INTEGER NOT NULL,
                        kategori TEXT NOT NULL,
                        kunci TEXT NOT NULL,
                        gambar TEXT NOT NULL,
                        dibuat TEXT NOT NULL,
                        UNIQUE(sekolah_id, kategori, kunci),
                        FOREIGN KEY (sekolah_id) REFERENCES sekolah(id)
                    )
                    """);
        }

        migrasiKolom(c);
        migrasiWaktu(c);
    }

    /** Kolom baru ditambahkan tanpa membuang data lama. */
    private static void migrasiKolom(Connection c) throws SQLException {
        if (tabelAda(c, "hasil") && !kolomAda(c, "hasil", "poin")) {
            eksekusi(c, "ALTER TABLE hasil ADD COLUMN poin INTEGER NOT NULL DEFAULT 0");
        }
    }

    /**
     * Menyeragamkan format waktu menjadi {@code YYYY-MM-DD HH:mm:ss}.
     *
     * <p>Data lama disimpan dalam format ISO ({@code 2026-12-04T09:15:30}).
     * SQLite {@code DATE()} dan perbandingan {@code BETWEEN} membutuhkan
     * pemisah spasi, jadi huruf T diganti sekali di awal.</p>
     */
    private static void migrasiWaktu(Connection c) throws SQLException {
        for (String tabel : new String[]{"hasil", "aktivitas"}) {
            if (!tabelAda(c, tabel)) {
                continue;
            }
            eksekusi(c, "UPDATE " + tabel
                    + " SET waktu = replace(substr(waktu, 1, 19), 'T', ' ')"
                    + " WHERE waktu LIKE '%T%' OR length(waktu) > 19");
        }
        if (tabelAda(c, "hasil")) {
            eksekusi(c, "UPDATE hasil SET poin = CASE WHEN total > 0"
                    + " THEN benar * 10 + bintang * 15 + 5 ELSE 0 END"
                    + " WHERE poin IS NULL OR poin = 0");
        }
    }

    private static void bangunUlangTabelAnak(Connection c, int sekolahId) throws SQLException {
        try (Statement s = c.createStatement()) {
            s.execute("DROP TABLE IF EXISTS anak_baru");
            s.executeUpdate("""
                    CREATE TABLE anak_baru (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        sekolah_id INTEGER NOT NULL,
                        nama TEXT NOT NULL,
                        usia INTEGER NOT NULL,
                        kelas TEXT NOT NULL,
                        warna TEXT NOT NULL,
                        dibuat TEXT NOT NULL,
                        UNIQUE(sekolah_id, nama),
                        FOREIGN KEY (sekolah_id) REFERENCES sekolah(id)
                    )
                    """);
            s.executeUpdate("""
                    INSERT INTO anak_baru(id,sekolah_id,nama,usia,kelas,warna,dibuat)
                    SELECT id, """ + sekolahId + """
                           , nama, usia, kelas, warna, dibuat
                    FROM anak
                    """);
            s.execute("DROP TABLE anak");
            s.execute("ALTER TABLE anak_baru RENAME TO anak");
        }
    }

    private static int versiDatabase(Connection c) throws SQLException {
        try (Statement s = c.createStatement();
                ResultSet rs = s.executeQuery("PRAGMA user_version")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /** Ambil id TK berdasarkan kode; buat bila belum ada. */
    public static int sekolahId(Connection c, String nama, String alamat, String kode)
            throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id FROM sekolah WHERE kode=?")) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO sekolah(nama,alamat,kode) VALUES(?,?,?)")) {
            ps.setString(1, nama);
            ps.setString(2, alamat);
            ps.setString(3, kode);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id FROM sekolah WHERE kode=?")) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Cek keberadaan tabel lewat katalog SQLite. */
    public static boolean tabelAda(Connection c, String nama) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM sqlite_master WHERE type='table' AND name=?")) {
            ps.setString(1, nama);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static boolean kolomAda(Connection c, String tabel, String kolom)
            throws SQLException {
        try (Statement s = c.createStatement();
                ResultSet rs = s.executeQuery("PRAGMA table_info(" + tabel + ")")) {
            while (rs.next()) {
                if (kolom.equalsIgnoreCase(rs.getString("name"))) {
                    return true;
                }
            }
        }
        return false;
    }
}
