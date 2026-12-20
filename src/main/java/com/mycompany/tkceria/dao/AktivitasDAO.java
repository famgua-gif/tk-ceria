package com.mycompany.tkceria.dao;

import com.mycompany.tkceria.Database;
import com.mycompany.tkceria.model.Aktivitas;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.util.WaktuDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO untuk catatan aktivitas anak.
 *
 * <p>Orang tua melihat riwayat masuk, mulai bermain, dan selesai bermain dari
 * sini. Semua query dibatasi {@code anak_id} agar satu akun orang tua hanya
 * membaca anaknya sendiri. Seluruh waktu memakai {@link WaktuDB} supaya
 * perbandingan teks {@code waktu >= ?} konsisten dengan format database.</p>
 */
public class AktivitasDAO {

    private static final String SELECT = """
            SELECT id, pengguna_id, anak_id, jenis, kategori, detail, waktu
            FROM aktivitas
            """;

    /** Mencatat satu kejadian. Kegagalan tidak boleh menghentikan permainan. */
    public void catat(int penggunaId, int anakId, String jenis, KategoriBelajar kategori,
            String detail) {
        if (anakId <= 0 || jenis == null || jenis.isBlank()) {
            return;
        }
        String sql = "INSERT INTO aktivitas(pengguna_id,anak_id,jenis,kategori,detail,waktu) "
                + "VALUES(?,?,?,?,?,?)";
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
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
                ps.setString(4, kategori.getKode());
            }
            ps.setString(5, detail == null ? "" : detail);
            ps.setString(6, WaktuDB.sekarang());
            ps.executeUpdate();
        } catch (SQLException ex) {
            // Aktivitas adalah pelengkap; hasil belajar tetap tersimpan.
        }
    }

    public List<Aktivitas> semua(int anakId) throws SQLException {
        return query(anakId, 0);
    }

    public List<Aktivitas> terbaru(int anakId, int batas) throws SQLException {
        return query(anakId, batas);
    }

    private List<Aktivitas> query(int anakId, int batas) throws SQLException {
        String sql = SELECT + " WHERE anak_id=? ORDER BY waktu DESC, id DESC"
                + (batas > 0 ? " LIMIT ?" : "");
        List<Aktivitas> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, anakId);
            if (batas > 0) {
                ps.setInt(2, batas);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    /** Waktu masuk terakhir, atau null bila anak belum pernah masuk. */
    public LocalDateTime loginTerakhir(int anakId) throws SQLException {
        String sql = "SELECT MAX(waktu) FROM aktivitas WHERE anak_id=? AND jenis=?";
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, anakId);
            ps.setString(2, Aktivitas.LOGIN);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return WaktuDB.baca(rs.getString(1));
                }
            }
        }
        return null;
    }

    /** Aktivitas terakhir apa pun jenisnya. */
    public Aktivitas terakhir(int anakId) throws SQLException {
        List<Aktivitas> daftar = terbaru(anakId, 1);
        return daftar.isEmpty() ? null : daftar.get(0);
    }

    public int jumlah(int anakId, String jenis, int hariTerakhir) throws SQLException {
        LocalDate batas = LocalDate.now().minusDays(Math.max(0, hariTerakhir - 1L));
        String sql = "SELECT COUNT(*) FROM aktivitas WHERE anak_id=? AND waktu>=?"
                + (jenis == null || jenis.isBlank() ? "" : " AND jenis=?");
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, anakId);
            ps.setString(2, WaktuDB.tulis(batas.atStartOfDay()));
            if (jenis != null && !jenis.isBlank()) {
                ps.setString(3, jenis);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Jumlah aktivitas per hari untuk grafik orang tua.
     *
     * <p>Hasil selalu berisi {@code hari} entri, termasuk hari tanpa aktivitas,
     * supaya grafik tetap punya sumbu waktu yang rata.</p>
     */
    public Map<LocalDate, Integer> harian(int anakId, int hari) throws SQLException {
        int jumlahHari = Math.max(1, hari);
        LocalDate mulai = LocalDate.now().minusDays(jumlahHari - 1L);
        Map<LocalDate, Integer> hasil = new LinkedHashMap<>();
        for (int i = 0; i < jumlahHari; i++) {
            hasil.put(mulai.plusDays(i), 0);
        }
        String sql = "SELECT waktu FROM aktivitas WHERE anak_id=? AND waktu>=?";
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, anakId);
            ps.setString(2, WaktuDB.tulis(mulai.atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDateTime waktu = WaktuDB.baca(rs.getString(1));
                    if (waktu == null) {
                        continue;
                    }
                    LocalDate tanggal = waktu.toLocalDate();
                    if (hasil.containsKey(tanggal)) {
                        hasil.merge(tanggal, 1, Integer::sum);
                    }
                }
            }
        }
        return hasil;
    }

    /** Jumlah hari berbeda dalam sepekan terakhir ketika anak membuka aplikasi. */
    public int hariAktif(int anakId, int hari) throws SQLException {
        int hitung = 0;
        for (Integer nilai : harian(anakId, hari).values()) {
            if (nilai != null && nilai > 0) {
                hitung++;
            }
        }
        return hitung;
    }

    private Aktivitas map(ResultSet rs) throws SQLException {
        LocalDateTime waktu = WaktuDB.baca(rs.getString("waktu"));
        return new Aktivitas(rs.getInt("id"), rs.getInt("pengguna_id"),
                rs.getInt("anak_id"), rs.getString("jenis"),
                rs.getString("kategori"), rs.getString("detail"),
                waktu == null ? LocalDateTime.now() : waktu);
    }
}
