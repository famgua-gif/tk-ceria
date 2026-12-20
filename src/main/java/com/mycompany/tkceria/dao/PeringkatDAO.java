package com.mycompany.tkceria.dao;

import com.mycompany.tkceria.Database;
import com.mycompany.tkceria.model.Anak;
import com.mycompany.tkceria.model.Peringkat;
import com.mycompany.tkceria.util.WaktuDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Papan peringkat siswa dalam satu TK.
 *
 * <p>Sejak Pertemuan 10 rekap poin tidak lagi dijumlahkan di Java. Tabel
 * {@code peringkat} menyimpan hasil agregasi {@code COUNT(*)},
 * {@code COALESCE(SUM(...), 0)} dan {@code GROUP BY} untuk setiap anak, lalu
 * diperbarui di dalam transaksi yang sama dengan penyimpanan hasil belajar.
 * Dengan begitu membaca peringkat cukup satu query dan angkanya tidak pernah
 * berbeda dengan riwayat.</p>
 */
public class PeringkatDAO {

    public static final String SEMUA_KELAS = "Semua Kelas";

    /**
     * LEFT JOIN dipakai agar anak yang belum pernah bermain tetap muncul di
     * papan peringkat dengan nilai nol.
     */
    private static final String SELECT = """
            SELECT a.id, a.sekolah_id, a.nama, a.usia, a.kelas, a.warna,
                   COALESCE(p.poin, 0) AS poin,
                   COALESCE(p.sesi, 0) AS sesi,
                   COALESCE(p.bintang, 0) AS bintang,
                   COALESCE(p.benar, 0) AS benar,
                   COALESCE(p.total, 0) AS benar_total
            FROM anak a
            LEFT JOIN peringkat p ON p.anak_id = a.id
            WHERE a.sekolah_id = ?
            """;

    /** Peringkat satu TK, opsional dibatasi satu kelas. */
    public List<Peringkat> hitung(int sekolahId, String kelas) throws SQLException {
        String filter = kelas == null ? "" : kelas.trim();
        boolean pakaiFilter = !filter.isEmpty() && !SEMUA_KELAS.equalsIgnoreCase(filter);
        String sql = SELECT
                + (pakaiFilter ? " AND a.kelas = ?" : "")
                + " ORDER BY poin DESC, a.nama COLLATE NOCASE";

        List<Peringkat> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, sekolahId);
            if (pakaiFilter) {
                ps.setString(2, filter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }

        hasil.sort(Comparator.comparingInt(Peringkat::getPoin).reversed()
                .thenComparing(Comparator.comparingDouble(Peringkat::getAkurasi).reversed())
                .thenComparing(Comparator.comparingInt(Peringkat::getSesi).reversed())
                .thenComparing(p -> p.getAnak().getNama(), String.CASE_INSENSITIVE_ORDER));
        for (int i = 0; i < hasil.size(); i++) {
            hasil.get(i).setNomor(i + 1);
        }
        return hasil;
    }

    public Peringkat cari(List<Peringkat> daftar, int anakId) {
        if (daftar == null) {
            return null;
        }
        for (Peringkat p : daftar) {
            if (p.getAnak().getId() == anakId) {
                return p;
            }
        }
        return null;
    }

    public int poin(int anakId) throws SQLException {
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT COALESCE(poin, 0) FROM peringkat WHERE anak_id=?")) {
            ps.setInt(1, anakId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Menambah (atau mengurangi, bila nilainya negatif) rekap peringkat satu
     * anak. Wajib dipanggil dengan koneksi transaksi milik pemanggil.
     */
    public void updatePoin(Connection c, int anakId, int poin, int bintang, int sesi,
            int benar, int total) throws SQLException {
        String sql = """
                INSERT INTO peringkat(anak_id, poin, sesi, bintang, benar, total, diperbarui)
                VALUES(?,?,?,?,?,?,?)
                ON CONFLICT(anak_id) DO UPDATE SET
                    poin    = MAX(0, peringkat.poin + excluded.poin),
                    sesi    = MAX(0, peringkat.sesi + excluded.sesi),
                    bintang = MAX(0, peringkat.bintang + excluded.bintang),
                    benar   = MAX(0, peringkat.benar + excluded.benar),
                    total   = MAX(0, peringkat.total + excluded.total),
                    diperbarui = excluded.diperbarui
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, anakId);
            ps.setInt(2, poin);
            ps.setInt(3, sesi);
            ps.setInt(4, bintang);
            ps.setInt(5, benar);
            ps.setInt(6, total);
            ps.setString(7, WaktuDB.sekarang());
            ps.executeUpdate();
        }
    }

    /** Menghitung ulang rekap satu anak dari tabel hasil (agregasi SQL). */
    public void hitungUlang(Connection c, int anakId) throws SQLException {
        String sql = """
                INSERT INTO peringkat(anak_id, poin, sesi, bintang, benar, total, diperbarui)
                SELECT ?, COALESCE(SUM(h.poin), 0), COUNT(h.id),
                       COALESCE(SUM(h.bintang), 0), COALESCE(SUM(h.benar), 0),
                       COALESCE(SUM(h.total), 0), ?
                FROM hasil h WHERE h.anak_id = ?
                ON CONFLICT(anak_id) DO UPDATE SET
                    poin = excluded.poin,
                    sesi = excluded.sesi,
                    bintang = excluded.bintang,
                    benar = excluded.benar,
                    total = excluded.total,
                    diperbarui = excluded.diperbarui
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, anakId);
            ps.setString(2, WaktuDB.sekarang());
            ps.setInt(3, anakId);
            ps.executeUpdate();
        }
    }

    /** Menghitung ulang rekap seluruh anak dalam satu perintah GROUP BY. */
    public static void hitungUlangSemua(Connection c) throws SQLException {
        String sql = """
                INSERT INTO peringkat(anak_id, poin, sesi, bintang, benar, total, diperbarui)
                SELECT a.id, COALESCE(SUM(h.poin), 0), COUNT(h.id),
                       COALESCE(SUM(h.bintang), 0), COALESCE(SUM(h.benar), 0),
                       COALESCE(SUM(h.total), 0), ?
                FROM anak a
                LEFT JOIN hasil h ON h.anak_id = a.id
                GROUP BY a.id
                ON CONFLICT(anak_id) DO UPDATE SET
                    poin = excluded.poin,
                    sesi = excluded.sesi,
                    bintang = excluded.bintang,
                    benar = excluded.benar,
                    total = excluded.total,
                    diperbarui = excluded.diperbarui
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, WaktuDB.sekarang());
            ps.executeUpdate();
        }
    }

    private Peringkat map(ResultSet rs) throws SQLException {
        Anak anak = new Anak(rs.getInt("id"), rs.getInt("sekolah_id"), rs.getString("nama"),
                rs.getInt("usia"), rs.getString("kelas"), rs.getString("warna"),
                rs.getInt("sesi"), rs.getInt("bintang"));
        int total = rs.getInt("benar_total");
        int benar = rs.getInt("benar");
        double akurasi = total <= 0 ? 0 : benar * 100.0 / total;
        return new Peringkat(anak, rs.getInt("poin"), rs.getInt("sesi"),
                rs.getInt("bintang"), akurasi);
    }
}
