package com.mycompany.tkceria.dao;

import com.mycompany.tkceria.Database;
import com.mycompany.tkceria.model.Pengguna;
import com.mycompany.tkceria.util.DataTidakValidException;
import com.mycompany.tkceria.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * DAO akun guru, siswa, dan orang tua.
 *
 * <p>Kata sandi tidak pernah disimpan dalam bentuk teks biasa. Semua hash
 * memakai {@link PasswordUtil} (PBKDF2 + garam acak). Hash SHA-256 lama tanpa
 * garam tetap bisa login lalu otomatis di-upgrade ke format baru.</p>
 */
public class PenggunaDAO {

    private static final String SELECT = """
            SELECT p.id, p.sekolah_id, p.anak_id, p.username,
                   COALESCE(a.nama, p.nama) AS nama_tampil,
                   COALESCE(a.nama, p.nama) AS nama,
                   p.peran, s.nama AS sekolah_nama
            FROM pengguna p
            LEFT JOIN anak a ON a.id = p.anak_id
            LEFT JOIN sekolah s ON s.id = p.sekolah_id
            """;

    private static final String SELECT_LOGIN = """
            SELECT p.id, p.sekolah_id, p.anak_id, p.username, p.password,
                   COALESCE(a.nama, p.nama) AS nama_tampil,
                   p.peran, s.nama AS sekolah_nama
            FROM pengguna p
            LEFT JOIN anak a ON a.id = p.anak_id
            LEFT JOIN sekolah s ON s.id = p.sekolah_id
            """;

    /**
     * Memeriksa username dan kata sandi. Username tidak peka huruf besar/kecil.
     * Hash lama yang berhasil login langsung diganti hash PBKDF2 bergaram.
     */
    public Pengguna login(String username, String password) throws SQLException {
        String user = normal(username);
        if (user.isEmpty() || password == null || password.isEmpty()) {
            return null;
        }
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        SELECT_LOGIN + " WHERE lower(p.username)=?")) {
            ps.setString(1, user);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                String tersimpan = rs.getString("password");
                if (!PasswordUtil.cocok(password, tersimpan)) {
                    return null;
                }
                Pengguna pengguna = map(rs);
                if (PasswordUtil.perluDitingkatkan(tersimpan)) {
                    try (PreparedStatement ubah = c.prepareStatement(
                            "UPDATE pengguna SET password=? WHERE id=?")) {
                        ubah.setString(1, PasswordUtil.hash(password));
                        ubah.setInt(2, pengguna.getId());
                        ubah.executeUpdate();
                    }
                }
                return pengguna;
            }
        }
    }

    /** Akun siswa yang terhubung ke satu anak, atau null jika belum dibuat. */
    public Pengguna akunSiswa(int anakId) throws SQLException {
        try (Connection c = Database.getConnection()) {
            return akunSiswa(c, anakId);
        }
    }

    /** Versi transaksi: memakai koneksi milik pemanggil. */
    public Pengguna akunSiswa(Connection c, int anakId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                SELECT + " WHERE p.anak_id=? AND p.peran LIKE 'Siswa%'")) {
            ps.setInt(1, anakId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public Map<Integer, String> usernameSiswa(int sekolahId) throws SQLException {
        Map<Integer, String> hasil = new HashMap<>();
        String sql = "SELECT anak_id, username FROM pengguna "
                + "WHERE sekolah_id=? AND anak_id IS NOT NULL AND peran LIKE 'Siswa%'";
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, sekolahId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.put(rs.getInt("anak_id"), rs.getString("username"));
                }
            }
        }
        return hasil;
    }

    /**
     * Versi transaksi: dipanggil {@code PembelajaranService} agar penyimpanan
     * profil anak dan akun siswanya berhasil atau dibatalkan bersama-sama.
     */
    public Pengguna simpanAkunSiswa(Connection c, int sekolahId, int anakId,
            String username, String password, String nama) throws SQLException {
        String user = normal(username);
        if (user.isEmpty()) {
            throw new DataTidakValidException("Username siswa wajib diisi.");
        }
        Pengguna lama = akunSiswa(c, anakId);
        String namaAkun = nama == null || nama.isBlank() ? user : nama.trim();
        if (lama == null) {
            if (password == null || password.isBlank()) {
                throw new DataTidakValidException("Kata sandi siswa wajib diisi.");
            }
            String sql = "INSERT INTO pengguna(sekolah_id,anak_id,username,password,nama,peran) "
                    + "VALUES(?,?,?,?,?,'Siswa')";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, sekolahId);
                ps.setInt(2, anakId);
                ps.setString(3, user);
                ps.setString(4, PasswordUtil.hash(password));
                ps.setString(5, namaAkun);
                ps.executeUpdate();
            } catch (SQLException ex) {
                throw ramah(ex);
            }
        } else {
            boolean gantiPassword = password != null && !password.isBlank();
            String sql = "UPDATE pengguna SET username=?, nama=?, sekolah_id=?"
                    + (gantiPassword ? ", password=?" : "")
                    + " WHERE id=? AND sekolah_id=?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                int i = 1;
                ps.setString(i++, user);
                ps.setString(i++, namaAkun);
                ps.setInt(i++, sekolahId);
                if (gantiPassword) {
                    ps.setString(i++, PasswordUtil.hash(password));
                }
                ps.setInt(i++, lama.getId());
                ps.setInt(i, sekolahId);
                ps.executeUpdate();
            } catch (SQLException ex) {
                throw ramah(ex);
            }
        }
        return akunSiswa(c, anakId);
    }

    /** Versi transaksi: cek ketersediaan username pada koneksi yang sama. */
    public boolean usernameDipakai(Connection c, String username, int kecualiPenggunaId)
            throws SQLException {
        String sql = "SELECT 1 FROM pengguna WHERE lower(username)=?"
                + (kecualiPenggunaId > 0 ? " AND id<>?" : "");
        Connection milikSendiri = c == null ? Database.getConnection() : null;
        Connection pakai = c == null ? milikSendiri : c;
        try (PreparedStatement ps = pakai.prepareStatement(sql)) {
            ps.setString(1, normal(username));
            if (kecualiPenggunaId > 0) {
                ps.setInt(2, kecualiPenggunaId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } finally {
            if (milikSendiri != null) {
                milikSendiri.close();
            }
        }
    }

    /** Versi transaksi: memeriksa ketersediaan username pada koneksi yang sama. */
    public String usernameOtomatis(Connection c, String nama) throws SQLException {
        String dasar = nama == null ? "siswa"
                : nama.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
        if (dasar.isEmpty()) {
            dasar = "siswa";
        }
        if (dasar.length() > 14) {
            dasar = dasar.substring(0, 14);
        }
        String calon = dasar;
        int nomor = 2;
        while (usernameDipakai(c, calon, 0)) {
            calon = dasar + nomor++;
        }
        return calon;
    }

    private static String normal(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }

    private DataTidakValidException ramah(SQLException ex) {
        String pesan = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase(Locale.ROOT);
        if (pesan.contains("unique") || pesan.contains("username")) {
            return new DataTidakValidException("Username sudah dipakai akun lain.", ex);
        }
        return new DataTidakValidException("Akun siswa gagal disimpan: " + ex.getMessage(), ex);
    }

    private Pengguna map(ResultSet rs) throws SQLException {
        return new Pengguna(rs.getInt("id"), rs.getInt("sekolah_id"),
                rs.getInt("anak_id"), rs.getString("username"),
                rs.getString("nama_tampil"), rs.getString("peran"),
                rs.getString("sekolah_nama"));
    }
}
