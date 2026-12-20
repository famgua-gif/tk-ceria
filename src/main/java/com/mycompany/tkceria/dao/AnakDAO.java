package com.mycompany.tkceria.dao;

import com.mycompany.tkceria.Database;
import com.mycompany.tkceria.model.Anak;
import com.mycompany.tkceria.util.DataTidakValidException;
import com.mycompany.tkceria.util.WaktuDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk tabel anak.
 *
 * <p>Query rekap (jumlah sesi dan bintang) ikut diambil dengan subquery agar
 * halaman Data Anak bisa menampilkan ringkasan tanpa banyak query tambahan.
 * Semua query untuk guru dibatasi dengan {@code sekolah_id}, termasuk update,
 * hapus, dan pencarian berdasarkan id.</p>
 */
public class AnakDAO {

    private static final String SELECT = """
            SELECT a.id, a.sekolah_id, a.nama, a.usia, a.kelas, a.warna, a.dibuat,
                   (SELECT COUNT(*) FROM hasil h WHERE h.anak_id = a.id) AS sesi,
                   (SELECT COALESCE(SUM(h.bintang), 0) FROM hasil h WHERE h.anak_id = a.id) AS bintang
            FROM anak a
            """;

    public List<Anak> all() throws SQLException {
        List<Anak> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
                Statement s = c.createStatement();
                ResultSet rs = s.executeQuery(SELECT + " ORDER BY a.nama COLLATE NOCASE")) {
            while (rs.next()) {
                hasil.add(map(rs));
            }
        }
        return hasil;
    }

    public List<Anak> all(int sekolahId) throws SQLException {
        List<Anak> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        SELECT + " WHERE a.sekolah_id=? ORDER BY a.nama COLLATE NOCASE")) {
            ps.setInt(1, sekolahId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    /**
     * Pencarian nama anak dengan pola {@code SELECT ... WHERE nama LIKE ?}.
     * Kata kunci kosong mengembalikan seluruh anak di TK tersebut.
     */
    public List<Anak> cariNama(int sekolahId, String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) {
            return all(sekolahId);
        }
        List<Anak> hasil = new ArrayList<>();
        String sql = SELECT + " WHERE a.sekolah_id=? AND a.nama LIKE ?"
                + " ORDER BY a.nama COLLATE NOCASE";
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, sekolahId);
            ps.setString(2, "%" + keyword.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    public Anak findById(int id) throws SQLException {
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(SELECT + " WHERE a.id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Pencarian berlingkup sekolah, agar id milik TK lain tidak terbaca. */
    public Anak findById(int sekolahId, int id) throws SQLException {
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        SELECT + " WHERE a.id=? AND a.sekolah_id=?")) {
            ps.setInt(1, id);
            ps.setInt(2, sekolahId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int save(Anak anak) throws SQLException {
        try (Connection c = Database.getConnection()) {
            return save(c, anak);
        }
    }

    /** INSERT memakai koneksi transaksi milik pemanggil. */
    public int save(Connection c, Anak anak) throws SQLException {
        String sql = "INSERT INTO anak(sekolah_id,nama,usia,kelas,warna,dibuat) "
                + "VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, anak.getSekolahId() > 0 ? anak.getSekolahId() : 1);
            ps.setString(2, anak.getNama());
            ps.setInt(3, anak.getUsia());
            ps.setString(4, anak.getKelas());
            ps.setString(5, anak.getWarna());
            ps.setString(6, WaktuDB.tanggal(null));
            try {
                ps.executeUpdate();
            } catch (SQLException ex) {
                throw ramah(ex);
            }
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    int id = kunci.getInt(1);
                    anak.setId(id);
                    return id;
                }
            }
            try (Statement s = c.createStatement();
                    ResultSet rs = s.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    anak.setId(id);
                    return id;
                }
            }
        }
        return 0;
    }

    public void update(Anak anak) throws SQLException {
        try (Connection c = Database.getConnection()) {
            update(c, anak);
        }
    }

    /** UPDATE memakai koneksi transaksi milik pemanggil dan dibatasi sekolah. */
    public void update(Connection c, Anak anak) throws SQLException {
        if (anak.getId() <= 0) {
            throw new DataTidakValidException("Pilih anak yang ingin diubah.");
        }
        if (anak.getSekolahId() <= 0) {
            throw new DataTidakValidException("Sekolah anak tidak diketahui.");
        }
        String sql = "UPDATE anak SET nama=?, usia=?, kelas=?, warna=? "
                + "WHERE id=? AND sekolah_id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, anak.getNama());
            ps.setInt(2, anak.getUsia());
            ps.setString(3, anak.getKelas());
            ps.setString(4, anak.getWarna());
            ps.setInt(5, anak.getId());
            ps.setInt(6, anak.getSekolahId());
            try {
                int baris = ps.executeUpdate();
                if (baris == 0) {
                    throw new DataTidakValidException(
                            "Data anak tidak ditemukan di sekolah ini.");
                }
            } catch (SQLException ex) {
                throw ramah(ex);
            }
        }
    }

    /**
     * Menghapus anak beserta seluruh data turunannya dalam satu transaksi,
     * dibatasi sekolah pemilik anak.
     *
     * @return true bila anak ditemukan dan terhapus
     */
    public boolean hapus(int sekolahId, int anakId) throws SQLException {
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                boolean terhapus = hapus(c, sekolahId, anakId);
                c.commit();
                return terhapus;
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    /** Versi transaksi: dipakai bila penghapusan digabung langkah lain. */
    public boolean hapus(Connection c, int sekolahId, int anakId) throws SQLException {
        try (PreparedStatement cek = c.prepareStatement(
                "SELECT 1 FROM anak WHERE id=? AND sekolah_id=?")) {
            cek.setInt(1, anakId);
            cek.setInt(2, sekolahId);
            try (ResultSet rs = cek.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
            }
        }
        hapusBaris(c, "DELETE FROM pengguna WHERE anak_id=?", anakId);
        hapusBaris(c, "DELETE FROM aktivitas WHERE anak_id=?", anakId);
        hapusBaris(c, "DELETE FROM hasil WHERE anak_id=?", anakId);
        hapusBaris(c, "DELETE FROM peringkat WHERE anak_id=?", anakId);
        try (PreparedStatement ps = c.prepareStatement(
                "DELETE FROM anak WHERE id=? AND sekolah_id=?")) {
            ps.setInt(1, anakId);
            ps.setInt(2, sekolahId);
            return ps.executeUpdate() > 0;
        }
    }

    private void hapusBaris(Connection c, String sql, int anakId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, anakId);
            ps.executeUpdate();
        }
    }

    public int count() throws SQLException {
        try (Connection c = Database.getConnection();
                Statement s = c.createStatement();
                ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM anak")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int count(int sekolahId) throws SQLException {
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT COUNT(*) FROM anak WHERE sekolah_id=?")) {
            ps.setInt(1, sekolahId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Anak map(ResultSet rs) throws SQLException {
        return new Anak(rs.getInt("id"), rs.getInt("sekolah_id"), rs.getString("nama"),
                rs.getInt("usia"), rs.getString("kelas"), rs.getString("warna"),
                rs.getInt("sesi"), rs.getInt("bintang"));
    }

    private DataTidakValidException ramah(SQLException ex) {
        String pesan = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();
        if (pesan.contains("unique") && pesan.contains("nama")) {
            return new DataTidakValidException("Nama anak sudah dipakai di TK ini. Gunakan nama lain.");
        }
        return new DataTidakValidException("Data anak gagal disimpan: " + ex.getMessage(), ex);
    }
}
