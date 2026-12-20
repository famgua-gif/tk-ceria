package com.mycompany.tkceria.dao;

import com.mycompany.tkceria.Database;
import com.mycompany.tkceria.model.KategoriBelajar;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO untuk gambar pengganti soal bawaan.
 *
 * <p>Guru dapat menimpa ilustrasi bawaan (misalnya gambar harimau) dengan
 * gambar hasil unduhan sendiri. Kunci gambar memakai {@code KATEGORI:kunci},
 * contoh {@code HEWAN:HARIMAU}.</p>
 */
public class GambarSoalDAO {

    /** Mengambil semua gambar pengganti milik satu TK. */
    public Map<String, String> semua(int sekolahId) throws SQLException {
        Map<String, String> hasil = new HashMap<>();
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT kategori, kunci, gambar FROM gambar_soal WHERE sekolah_id=?")) {
            ps.setInt(1, sekolahId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.put(kunci(rs.getString("kategori"), rs.getString("kunci")),
                            rs.getString("gambar"));
                }
            }
        }
        return hasil;
    }

    public String cari(int sekolahId, KategoriBelajar kategori, String kunciSoal)
            throws SQLException {
        if (kunciSoal == null || kunciSoal.isBlank()) {
            return null;
        }
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT gambar FROM gambar_soal WHERE sekolah_id=? AND kategori=? "
                        + "AND kunci=?")) {
            ps.setInt(1, sekolahId);
            ps.setString(2, kategori.getKode());
            ps.setString(3, kunciSoal);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    /** Menyimpan atau menimpa gambar untuk satu kunci soal. */
    public void simpan(int sekolahId, KategoriBelajar kategori, String kunciSoal,
            String gambar) throws SQLException {
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO gambar_soal(sekolah_id,kategori,kunci,gambar,dibuat) "
                        + "VALUES(?,?,?,?,?) "
                        + "ON CONFLICT(sekolah_id,kategori,kunci) DO UPDATE SET "
                        + "gambar=excluded.gambar, dibuat=excluded.dibuat")) {
            ps.setInt(1, sekolahId);
            ps.setString(2, kategori.getKode());
            ps.setString(3, kunciSoal);
            ps.setString(4, gambar);
            ps.setString(5, LocalDateTime.now().toString());
            ps.executeUpdate();
        }
    }

    public void hapus(int sekolahId, KategoriBelajar kategori, String kunciSoal)
            throws SQLException {
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM gambar_soal WHERE sekolah_id=? AND kategori=? AND kunci=?")) {
            ps.setInt(1, sekolahId);
            ps.setString(2, kategori.getKode());
            ps.setString(3, kunciSoal);
            ps.executeUpdate();
        }
    }

    /** Kunci gabungan supaya satu map cukup untuk semua kategori. */
    public static String kunci(String kategori, String kunciSoal) {
        return (kategori == null ? "" : kategori) + "|" + (kunciSoal == null ? "" : kunciSoal);
    }

    public List<String> kunciTerpakai(int sekolahId, KategoriBelajar kategori)
            throws SQLException {
        List<String> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT kunci FROM gambar_soal WHERE sekolah_id=? AND kategori=?")) {
            ps.setInt(1, sekolahId);
            ps.setString(2, kategori.getKode());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(rs.getString(1));
                }
            }
        }
        return hasil;
    }
}
