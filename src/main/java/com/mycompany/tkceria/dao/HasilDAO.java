package com.mycompany.tkceria.dao;

import com.mycompany.tkceria.Database;
import com.mycompany.tkceria.model.Anak;
import com.mycompany.tkceria.model.BarisLaporan;
import com.mycompany.tkceria.model.HasilBelajar;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.model.RekapKategori;
import com.mycompany.tkceria.model.RingkasanHasil;
import com.mycompany.tkceria.model.RingkasanLaporan;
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

/**
 * DAO untuk menyimpan dan membaca riwayat hasil belajar.
 *
 * <p>Sejak Pertemuan 11 semua query riwayat memakai {@code INNER JOIN} ke tabel
 * anak, ditambah subquery untuk nama guru kelas dan nama orang tua. Dengan
 * begitu satu baris laporan langsung memuat Nama Anak, Kelas/Usia, Nama Guru
 * dan Nama Orang Tua tanpa query tambahan dari tampilan.</p>
 *
 * <p>Pertemuan 10 menambahkan {@link #insert(Connection, HasilBelajar)} yang
 * memakai koneksi milik pemanggil, supaya penyimpanan hasil dan pembaruan poin
 * peringkat bisa berada dalam satu transaksi. Semua query baca dibatasi
 * {@code sekolah_id} agar data antar TK tidak bercampur.</p>
 */
public class HasilDAO {

    /** Nama guru kelas pemilik TK, diambil dari akun peran Guru. */
    private static final String GURU = """
            COALESCE((SELECT p.nama FROM pengguna p
                       WHERE p.sekolah_id = a.sekolah_id AND p.peran LIKE 'Guru%'
                       ORDER BY p.id LIMIT 1), '-') AS nama_guru
            """;

    /** Nama orang tua yang terhubung ke anak, bila sudah dibuat guru. */
    private static final String ORANG_TUA = """
            COALESCE((SELECT p.nama FROM pengguna p
                       WHERE p.anak_id = a.id AND p.peran LIKE 'Orang Tua%'
                       LIMIT 1), '-') AS nama_orang_tua
            """;

    private static final String SELECT = """
            SELECT h.id, h.anak_id, a.sekolah_id, a.nama, a.usia, a.kelas, a.warna,
                   h.kategori, h.benar, h.total, h.bintang, h.durasi, h.poin, h.waktu,
            """
            + GURU + ", " + ORANG_TUA + """

            FROM hasil h
            INNER JOIN anak a ON a.id = h.anak_id
            """;

    /** Simpan hasil belajar dengan koneksi sendiri. */
    public int save(HasilBelajar hasil) throws SQLException {
        try (Connection c = Database.getConnection()) {
            return insert(c, hasil);
        }
    }

    /**
     * INSERT memakai koneksi milik pemanggil.
     *
     * <p>Kolom {@code poin} ikut ditulis supaya rekap peringkat bisa dijumlah
     * langsung dengan SQL. Pemanggil bertanggung jawab atas commit/rollback.</p>
     */
    public int insert(Connection c, HasilBelajar hasil) throws SQLException {
        String sql = "INSERT INTO hasil(anak_id,kategori,benar,total,bintang,durasi,poin,waktu) "
                + "VALUES(?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, hasil.getAnak().getId());
            ps.setString(2, hasil.getKategori().getKode());
            ps.setInt(3, hasil.getBenar());
            ps.setInt(4, hasil.getTotal());
            ps.setInt(5, hasil.getBintang());
            ps.setInt(6, hasil.getDurasiDetik());
            ps.setInt(7, hasil.getPoin());
            ps.setString(8, WaktuDB.tulis(hasil.getWaktu()));
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    return kunci.getInt(1);
                }
            }
        }
        return 0;
    }

    /** Hapus satu hasil memakai koneksi transaksi milik pemanggil. */
    public boolean delete(Connection c, int idHasil) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM hasil WHERE id=?")) {
            ps.setInt(1, idHasil);
            return ps.executeUpdate() > 0;
        }
    }

    /** Ambil satu hasil berlingkup sekolah di dalam koneksi transaksi. */
    public HasilBelajar findById(Connection c, int sekolahId, int idHasil) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                SELECT + " WHERE h.id=? AND a.sekolah_id=?")) {
            ps.setInt(1, idHasil);
            ps.setInt(2, sekolahId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public HasilBelajar findById(int sekolahId, int idHasil) throws SQLException {
        try (Connection c = Database.getConnection()) {
            return findById(c, sekolahId, idHasil);
        }
    }

    public List<HasilBelajar> all() throws SQLException {
        return query(null, null, null, null, null);
    }

    public List<HasilBelajar> all(Integer anakId, KategoriBelajar kategori) throws SQLException {
        return query(null, anakId, kategori, null, null);
    }

    public List<HasilBelajar> allSekolah(int sekolahId) throws SQLException {
        return query(sekolahId, null, null, null, null);
    }

    public List<HasilBelajar> allSekolah(int sekolahId, Integer anakId,
            KategoriBelajar kategori) throws SQLException {
        return query(sekolahId, anakId, kategori, null, null);
    }

    /** Riwayat satu TK dibatasi rentang tanggal (Pertemuan 12). */
    public List<HasilBelajar> allSekolah(int sekolahId, Integer anakId,
            KategoriBelajar kategori, LocalDate dari, LocalDate sampai) throws SQLException {
        return query(sekolahId, anakId, kategori, dari, sampai);
    }

    /** Riwayat terbaru satu TK; pembatasan baris dilakukan SQL {@code LIMIT}. */
    public List<HasilBelajar> terbaru(int sekolahId, int batas) throws SQLException {
        return terbaruQuery(sekolahId, batas);
    }

    public List<HasilBelajar> terbaru(int batas) throws SQLException {
        return terbaruQuery(null, batas);
    }

    private List<HasilBelajar> terbaruQuery(Integer sekolahId, int batas) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> parameter = new ArrayList<>();
        if (sekolahId != null) {
            sql.append(" AND a.sekolah_id=?");
            parameter.add(sekolahId);
        }
        sql.append(" ORDER BY h.waktu DESC, h.id DESC LIMIT ?");
        parameter.add(Math.max(0, batas));
        return ambil(sql.toString(), parameter);
    }

    /**
     * Pencarian riwayat memakai {@code LIKE} pada nama anak, kategori, dan
     * tanggal, dibatasi sekolah pemanggil.
     */
    public List<HasilBelajar> cari(int sekolahId, String keyword, Integer anakId)
            throws SQLException {
        if (keyword == null || keyword.isBlank()) {
            return query(sekolahId, anakId, null, null, null);
        }
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE a.sekolah_id=?");
        List<Object> parameter = new ArrayList<>();
        parameter.add(sekolahId);
        if (anakId != null && anakId > 0) {
            sql.append(" AND h.anak_id=?");
            parameter.add(anakId);
        }
        sql.append(" AND (a.nama LIKE ? OR h.kategori LIKE ? OR DATE(h.waktu) LIKE ?)");
        String like = "%" + keyword.trim() + "%";
        parameter.add(like);
        parameter.add(like);
        parameter.add(like);
        sql.append(" ORDER BY h.waktu DESC, h.id DESC");
        return ambil(sql.toString(), parameter);
    }

    /**
     * Laporan lengkap untuk tabel dan ekspor.
     *
     * <p>{@code INNER JOIN} ke anak + subquery guru/orang tua menghasilkan satu
     * baris siap cetak. Filter tanggal memakai {@code DATE(h.waktu) BETWEEN ?
     * AND ?} sehingga kolom waktu berformat {@code YYYY-MM-DD HH:mm:ss} tetap
     * bisa dibandingkan per hari.</p>
     */
    public List<BarisLaporan> laporan(int sekolahId, Integer anakId,
            KategoriBelajar kategori, LocalDate dari, LocalDate sampai) throws SQLException {
        return laporan(sekolahId, anakId, kategori, dari, sampai, null);
    }

    /**
     * Laporan dengan kata kunci. Pencarian memakai
     * {@code WHERE nama LIKE ?} sehingga filter teks tetap berjalan di
     * database, bukan di tampilan.
     */
    public List<BarisLaporan> laporan(int sekolahId, Integer anakId,
            KategoriBelajar kategori, LocalDate dari, LocalDate sampai,
            String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT);
        List<Object> parameter = new ArrayList<>();
        saringLaporan(sql, parameter, sekolahId, anakId, kategori, dari, sampai, keyword);
        sql.append(" ORDER BY h.waktu DESC, h.id DESC");

        List<BarisLaporan> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql.toString())) {
            isiParameter(ps, parameter);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new BarisLaporan(map(rs), rs.getString("nama_guru"),
                            rs.getString("nama_orang_tua")));
                }
            }
        }
        return hasil;
    }

    /**
     * Summary bar laporan: {@code COUNT(*)}, {@code SUM(bintang)},
     * {@code SUM(poin)}, dan {@code AVG(akurasi)} dihitung SQL dengan filter
     * yang sama seperti {@link #laporan(int, Integer, KategoriBelajar, LocalDate,
     * LocalDate, String)}.
     */
    public RingkasanLaporan ringkasanLaporan(int sekolahId, Integer anakId,
            KategoriBelajar kategori, LocalDate dari, LocalDate sampai,
            String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*) AS sesi,
                       COALESCE(SUM(h.bintang), 0) AS total_bintang,
                       COALESCE(SUM(h.poin), 0) AS total_poin,
                       COALESCE(AVG(CASE WHEN h.total > 0
                                         THEN h.benar * 100.0 / h.total ELSE 0 END), 0) AS akurasi
                FROM hasil h
                INNER JOIN anak a ON a.id = h.anak_id
                """);
        List<Object> parameter = new ArrayList<>();
        saringLaporan(sql, parameter, sekolahId, anakId, kategori, dari, sampai, keyword);
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql.toString())) {
            isiParameter(ps, parameter);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new RingkasanLaporan(rs.getInt("sesi"),
                            rs.getInt("total_bintang"), rs.getInt("total_poin"),
                            rs.getDouble("akurasi"));
                }
            }
        }
        return new RingkasanLaporan(0, 0, 0, 0);
    }

    /** Menambahkan klausa WHERE yang sama untuk laporan dan ringkasannya. */
    private void saringLaporan(StringBuilder sql, List<Object> parameter,
            int sekolahId, Integer anakId, KategoriBelajar kategori,
            LocalDate dari, LocalDate sampai, String keyword) {
        sql.append(" WHERE a.sekolah_id=?");
        parameter.add(sekolahId);
        if (anakId != null && anakId > 0) {
            sql.append(" AND h.anak_id=?");
            parameter.add(anakId);
        }
        if (kategori != null) {
            sql.append(" AND h.kategori=?");
            parameter.add(kategori.getKode());
        }
        if (dari != null && sampai != null) {
            sql.append(" AND DATE(h.waktu) BETWEEN ? AND ?");
            parameter.add(WaktuDB.tanggal(dari));
            parameter.add(WaktuDB.tanggal(sampai));
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (a.nama LIKE ? OR h.kategori LIKE ? OR DATE(h.waktu) LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            parameter.add(like);
            parameter.add(like);
            parameter.add(like);
        }
    }

    /**
     * Satu query agregasi untuk kartu statistik dashboard.
     *
     * <p>{@code COUNT(*)}, {@code COALESCE(SUM(...), 0)}, {@code AVG(...)} dan
     * {@code COUNT(DISTINCT ...)} dihitung database, bukan Java, sehingga
     * dashboard tidak menarik seluruh riwayat ke memori.</p>
     */
    public RingkasanHasil ringkasan(int sekolahId) throws SQLException {
        String sql = """
                SELECT COUNT(*) AS sesi,
                       COUNT(DISTINCT h.anak_id) AS anak_aktif,
                       COALESCE(SUM(h.bintang), 0) AS bintang,
                       COALESCE(SUM(h.poin), 0) AS poin,
                       COALESCE(AVG(h.benar * 100.0 / h.total), 0) AS akurasi
                FROM hasil h
                INNER JOIN anak a ON a.id = h.anak_id
                WHERE a.sekolah_id = ?
                """;
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, sekolahId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new RingkasanHasil(rs.getInt("sesi"), rs.getInt("anak_aktif"),
                            rs.getInt("bintang"), rs.getInt("poin"), rs.getDouble("akurasi"));
                }
            }
        }
        return new RingkasanHasil(0, 0, 0, 0, 0);
    }

    /** Hasil {@code GROUP BY kategori} untuk grafik akurasi per kategori. */
    public List<RekapKategori> rekapKategori(int sekolahId) throws SQLException {
        String sql = """
                SELECT h.kategori, COUNT(*) AS sesi,
                       COALESCE(AVG(h.benar * 100.0 / h.total), 0) AS akurasi
                FROM hasil h
                INNER JOIN anak a ON a.id = h.anak_id
                WHERE a.sekolah_id = ?
                GROUP BY h.kategori
                ORDER BY h.kategori
                """;
        List<RekapKategori> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, sekolahId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new RekapKategori(
                            KategoriBelajar.dariKode(rs.getString("kategori")),
                            rs.getInt("sesi"), rs.getDouble("akurasi")));
                }
            }
        }
        return hasil;
    }

    private List<HasilBelajar> query(Integer sekolahId, Integer anakId,
            KategoriBelajar kategori, LocalDate dari, LocalDate sampai) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> parameter = new ArrayList<>();
        if (sekolahId != null) {
            sql.append(" AND a.sekolah_id=?");
            parameter.add(sekolahId);
        }
        if (anakId != null && anakId > 0) {
            sql.append(" AND h.anak_id=?");
            parameter.add(anakId);
        }
        if (kategori != null) {
            sql.append(" AND h.kategori=?");
            parameter.add(kategori.getKode());
        }
        if (dari != null && sampai != null) {
            sql.append(" AND DATE(h.waktu) BETWEEN ? AND ?");
            parameter.add(WaktuDB.tanggal(dari));
            parameter.add(WaktuDB.tanggal(sampai));
        }
        sql.append(" ORDER BY h.waktu DESC, h.id DESC");
        return ambil(sql.toString(), parameter);
    }

    private List<HasilBelajar> ambil(String sql, List<Object> parameter) throws SQLException {
        List<HasilBelajar> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, parameter);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    private void isiParameter(PreparedStatement ps, List<Object> parameter)
            throws SQLException {
        for (int i = 0; i < parameter.size(); i++) {
            ps.setObject(i + 1, parameter.get(i));
        }
    }

    private HasilBelajar map(ResultSet rs) throws SQLException {
        Anak anak = new Anak(rs.getInt("anak_id"), rs.getInt("sekolah_id"),
                rs.getString("nama"), rs.getInt("usia"), rs.getString("kelas"),
                rs.getString("warna"));
        KategoriBelajar kategori = KategoriBelajar.dariKode(rs.getString("kategori"));
        LocalDateTime waktu = WaktuDB.baca(rs.getString("waktu"));
        return new HasilBelajar(rs.getInt("id"), anak, kategori, rs.getInt("benar"),
                rs.getInt("total"), rs.getInt("durasi"), rs.getInt("bintang"),
                waktu == null ? LocalDateTime.now() : waktu);
    }
}
