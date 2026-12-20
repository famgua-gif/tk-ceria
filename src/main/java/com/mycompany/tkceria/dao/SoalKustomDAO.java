package com.mycompany.tkceria.dao;

import com.mycompany.tkceria.Database;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.model.SoalKustom;
import com.mycompany.tkceria.util.DataTidakValidException;
import com.mycompany.tkceria.util.WaktuDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * DAO untuk soal buatan guru.
 *
 * <p>Setiap soal terikat ke satu TK. Guru hanya melihat, mengubah, dan
 * menghapus soal milik TK-nya karena semua query dibatasi {@code sekolah_id}.
 * Kolom {@code dibuat} ditulis dan dibaca memakai {@link WaktuDB} agar
 * konsisten dengan kolom waktu lain.</p>
 */
public class SoalKustomDAO {

    private static final String SELECT = """
            SELECT id, sekolah_id, kategori, teks, pilihan_a, pilihan_b, pilihan_c,
                   pilihan_d, jawaban, fakta, gambar, aktif, dibuat
            FROM soal_custom
            """;

    public List<SoalKustom> semua(int sekolahId) throws SQLException {
        return query(sekolahId, null, false);
    }

    public List<SoalKustom> perKategori(int sekolahId, KategoriBelajar kategori)
            throws SQLException {
        return query(sekolahId, kategori, false);
    }

    public List<SoalKustom> aktif(int sekolahId, KategoriBelajar kategori) throws SQLException {
        return query(sekolahId, kategori, true);
    }

    private List<SoalKustom> query(int sekolahId, KategoriBelajar kategori, boolean hanyaAktif)
            throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE sekolah_id=?");
        if (kategori != null) {
            sql.append(" AND kategori=?");
        }
        if (hanyaAktif) {
            sql.append(" AND aktif=1");
        }
        sql.append(" ORDER BY kategori, id DESC");
        List<SoalKustom> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql.toString())) {
            ps.setInt(1, sekolahId);
            if (kategori != null) {
                ps.setString(2, kategori.getKode());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    public int jumlahAktif(int sekolahId) throws SQLException {
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT COUNT(*) FROM soal_custom WHERE sekolah_id=? AND aktif=1")) {
            ps.setInt(1, sekolahId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int simpan(SoalKustom soal) throws SQLException {
        if (soal == null) {
            throw new DataTidakValidException("Soal tidak boleh kosong.");
        }
        soal.validasi();
        List<String> p = soal.getPilihan();
        if (soal.getId() > 0) {
            String sql = "UPDATE soal_custom SET kategori=?, teks=?, "
                    + "pilihan_a=?, pilihan_b=?, pilihan_c=?, pilihan_d=?, jawaban=?, "
                    + "fakta=?, gambar=?, aktif=? WHERE id=? AND sekolah_id=?";
            try (Connection c = Database.getConnection();
                    PreparedStatement ps = c.prepareStatement(sql)) {
                isi(ps, soal, p);
                ps.setInt(11, soal.getId());
                ps.setInt(12, soal.getSekolahId());
                if (ps.executeUpdate() == 0) {
                    throw new DataTidakValidException(
                            "Soal tidak ditemukan di sekolah ini.");
                }
            }
            return soal.getId();
        }
        String sql = "INSERT INTO soal_custom(sekolah_id,kategori,teks,pilihan_a,pilihan_b,"
                + "pilihan_c,pilihan_d,jawaban,fakta,gambar,aktif,dibuat) "
                + "VALUES(?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, soal.getSekolahId());
            ps.setString(2, soal.getKategori().getKode());
            ps.setString(3, soal.getTeks());
            ps.setString(4, p.get(0));
            ps.setString(5, p.get(1));
            ps.setString(6, p.get(2));
            ps.setString(7, p.get(3));
            ps.setString(8, soal.getJawaban());
            ps.setString(9, soal.getFakta());
            ps.setString(10, soal.getGambar());
            ps.setInt(11, soal.isAktif() ? 1 : 0);
            ps.setString(12, WaktuDB.tulis(null));
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    return kunci.getInt(1);
                }
            }
        }
        return 0;
    }

    private void isi(PreparedStatement ps, SoalKustom soal, List<String> p) throws SQLException {
        ps.setString(1, soal.getKategori().getKode());
        ps.setString(2, soal.getTeks());
        ps.setString(3, p.get(0));
        ps.setString(4, p.get(1));
        ps.setString(5, p.get(2));
        ps.setString(6, p.get(3));
        ps.setString(7, soal.getJawaban());
        ps.setString(8, soal.getFakta());
        ps.setString(9, soal.getGambar());
        ps.setInt(10, soal.isAktif() ? 1 : 0);
    }

    /** Menghapus soal hanya bila soal itu milik sekolah pemanggil. */
    public boolean hapus(int sekolahId, int id) throws SQLException {
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM soal_custom WHERE id=? AND sekolah_id=?")) {
            ps.setInt(1, id);
            ps.setInt(2, sekolahId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Mengambil soal aktif secara acak untuk dipakai di sesi permainan. */
    public List<SoalKustom> ambilAcak(int sekolahId, KategoriBelajar kategori, int batas)
            throws SQLException {
        List<SoalKustom> semua = aktif(sekolahId, kategori);
        Collections.shuffle(semua);
        if (batas > 0 && semua.size() > batas) {
            return new ArrayList<>(semua.subList(0, batas));
        }
        return semua;
    }

    private SoalKustom map(ResultSet rs) throws SQLException {
        List<String> pilihan = new ArrayList<>(Arrays.asList(
                rs.getString("pilihan_a"), rs.getString("pilihan_b"),
                rs.getString("pilihan_c"), rs.getString("pilihan_d")));
        LocalDateTime dibuat = WaktuDB.baca(rs.getString("dibuat"));
        return new SoalKustom(rs.getInt("id"), rs.getInt("sekolah_id"),
                KategoriBelajar.dariKode(rs.getString("kategori")),
                rs.getString("teks"), pilihan, rs.getString("jawaban"),
                rs.getString("fakta"), rs.getString("gambar"),
                rs.getInt("aktif") == 1,
                dibuat == null ? LocalDateTime.now() : dibuat);
    }
}
