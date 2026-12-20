package com.mycompany.tkceria.service;

import com.mycompany.tkceria.Database;
import com.mycompany.tkceria.dao.AktivitasDAO;
import com.mycompany.tkceria.dao.AnakDAO;
import com.mycompany.tkceria.dao.HasilDAO;
import com.mycompany.tkceria.dao.PenggunaDAO;
import com.mycompany.tkceria.dao.PeringkatDAO;
import com.mycompany.tkceria.model.Aktivitas;
import com.mycompany.tkceria.model.Anak;
import com.mycompany.tkceria.model.BarisLaporan;
import com.mycompany.tkceria.model.HasilBelajar;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.model.Pengguna;
import com.mycompany.tkceria.model.Peringkat;
import com.mycompany.tkceria.model.RekapKategori;
import com.mycompany.tkceria.model.RingkasanHasil;
import com.mycompany.tkceria.model.RingkasanLaporan;
import com.mycompany.tkceria.util.DataTidakValidException;
import com.mycompany.tkceria.util.PasswordUtil;
import com.mycompany.tkceria.util.ServiceException;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Layer layanan untuk data anak, akun siswa, hasil belajar, dan papan
 * peringkat.
 *
 * <p>Kelas ini adalah inti Pertemuan 10–11: penyimpanan profil anak dan akun
 * siswanya, penyimpanan hasil permainan dan poin peringkat, serta pembatalan
 * satu sesi semuanya dijalankan dalam <b>satu transaksi</b>. Bila salah satu
 * langkah gagal, {@code rollback()} mengembalikan semuanya.</p>
 *
 * <p>Validasi aturan (username, panjang kata sandi, data anak) berada di sini
 * supaya tampilan cukup menangkap {@link DataTidakValidException} atau
 * {@link ServiceException} dan menampilkan pesannya.</p>
 */
public class PembelajaranService {

    /** Nilai filter kelas yang berarti "tampilkan semua kelas". */
    public static final String SEMUA_KELAS = PeringkatDAO.SEMUA_KELAS;

    /** Pola username siswa yang diterima. */
    public static final String POLA_USERNAME = "[a-z0-9._]{3,20}";

    private final AnakDAO anakDAO = new AnakDAO();
    private final HasilDAO hasilDAO = new HasilDAO();
    private final PeringkatDAO peringkatDAO = new PeringkatDAO();
    private final AktivitasDAO aktivitasDAO = new AktivitasDAO();
    private final PenggunaDAO penggunaDAO = new PenggunaDAO();

    // ------------------------------------------------------------------
    // Data anak
    // ------------------------------------------------------------------

    public List<Anak> anakSemua(int sekolahId) {
        try {
            return anakDAO.all(sekolahId);
        } catch (Exception ex) {
            throw new ServiceException("Data anak belum bisa dibaca.", ex);
        }
    }

    /** Pencarian nama anak memakai {@code WHERE nama LIKE ?}. */
    public List<Anak> cariAnak(int sekolahId, String keyword) {
        try {
            return anakDAO.cariNama(sekolahId, keyword);
        } catch (Exception ex) {
            throw new ServiceException("Pencarian anak gagal.", ex);
        }
    }

    /** Anak dibatasi sekolah pemanggil agar id TK lain tidak terbaca. */
    public Anak anakById(int sekolahId, int anakId) {
        try {
            return anakDAO.findById(sekolahId, anakId);
        } catch (Exception ex) {
            throw new ServiceException("Data anak belum bisa dibuka.", ex);
        }
    }

    public int jumlahAnak(int sekolahId) {
        try {
            return anakDAO.count(sekolahId);
        } catch (Exception ex) {
            throw new ServiceException("Jumlah anak belum bisa dihitung.", ex);
        }
    }

    /** Menyimpan anak baru; sekolah wajib diketahui. */
    public int simpanAnak(Anak anak) {
        if (anak == null) {
            throw new DataTidakValidException("Data anak tidak boleh kosong.");
        }
        if (anak.getSekolahId() <= 0) {
            throw new DataTidakValidException("Sekolah anak tidak diketahui.");
        }
        try {
            return anakDAO.save(anak);
        } catch (DataTidakValidException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ServiceException(pesan(ex, "Data anak gagal disimpan."), ex);
        }
    }

    public void ubahAnak(Anak anak) {
        if (anak == null) {
            throw new DataTidakValidException("Data anak tidak boleh kosong.");
        }
        try {
            anakDAO.update(anak);
        } catch (DataTidakValidException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ServiceException(pesan(ex, "Data anak gagal diubah."), ex);
        }
    }

    public void hapusAnak(int sekolahId, int anakId) {
        try {
            if (!anakDAO.hapus(sekolahId, anakId)) {
                throw new DataTidakValidException("Data anak tidak ditemukan di sekolah ini.");
            }
        } catch (DataTidakValidException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ServiceException("Data anak gagal dihapus.", ex);
        }
    }

    /**
     * Menyimpan profil anak beserta akun siswanya dalam <b>satu transaksi</b>.
     *
     * <p>Urutan: validasi username, simpan/ubah anak, validasi kata sandi,
     * buat/ubah akun siswa, lalu {@code commit()}. Kegagalan di langkah mana
     * pun memanggil {@code rollback()} sehingga tidak ada anak tanpa akun yang
     * diminta, atau akun yang menggantung tanpa anak.</p>
     *
     * @param username boleh kosong untuk akun baru (dibuat otomatis dari nama)
     * @param password kata sandi baru; kosong berarti tetap untuk akun lama
     * @return anak dengan id terisi
     */
    public Anak simpanAnakDenganAkun(int sekolahId, Anak anak, String username,
            String password) {
        if (sekolahId <= 0) {
            throw new DataTidakValidException("Sekolah tidak diketahui.");
        }
        if (anak == null) {
            throw new DataTidakValidException("Data anak tidak boleh kosong.");
        }
        Connection c = null;
        try {
            c = Database.getConnection();
            c.setAutoCommit(false);
            anak.setSekolahId(sekolahId);
            if (anak.isBaru()) {
                int id = anakDAO.save(c, anak);
                if (id <= 0) {
                    throw new ServiceException("Data anak gagal disimpan.");
                }
            } else {
                anakDAO.update(c, anak);
            }

            Pengguna akunLama = penggunaDAO.akunSiswa(c, anak.getId());
            boolean akunBaru = akunLama == null;
            String user = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
            if (user.isEmpty()) {
                if (!akunBaru) {
                    throw new DataTidakValidException("Username siswa wajib diisi.");
                }
                user = penggunaDAO.usernameOtomatis(c, anak.getNama());
            }
            if (!user.matches(POLA_USERNAME)) {
                throw new DataTidakValidException(
                        "Username 3-20 karakter, hanya huruf kecil, angka, titik, atau garis bawah.");
            }
            int kecuali = akunBaru ? 0 : akunLama.getId();
            if (penggunaDAO.usernameDipakai(c, user, kecuali)) {
                throw new DataTidakValidException("Username sudah dipakai akun lain.");
            }
            PasswordUtil.validasi(password, akunBaru);
            penggunaDAO.simpanAkunSiswa(c, sekolahId, anak.getId(), user, password,
                    anak.getNama());
            c.commit();
            return anak;
        } catch (DataTidakValidException ex) {
            rollback(c);
            throw ex;
        } catch (ServiceException ex) {
            rollback(c);
            throw ex;
        } catch (Exception ex) {
            rollback(c);
            throw new ServiceException(pesan(ex, "Data anak dan akun gagal disimpan."), ex);
        } finally {
            tutup(c);
        }
    }

    // ------------------------------------------------------------------
    // Hasil belajar (Pertemuan 10: satu transaksi)
    // ------------------------------------------------------------------

    /**
     * Menyimpan satu sesi permainan dan memperbarui poin peringkat dalam satu
     * transaksi database.
     *
     * <pre>
     * setAutoCommit(false)
     *   HasilDAO.insert(conn, hasil)
     *   PeringkatDAO.updatePoin(conn, anakId, poin, bintang, 1, benar, total)
     * commit()
     * </pre>
     *
     * <p>Bila langkah mana pun gagal, {@code rollback()} dipanggil sehingga
     * tidak ada hasil setengah jadi: sesi tanpa poin atau poin tanpa sesi.</p>
     *
     * @return id hasil yang tersimpan
     */
    public int simpanHasilPermainan(HasilBelajar hasil) {
        if (hasil == null) {
            throw new ServiceException("Hasil permainan tidak boleh kosong.");
        }
        int anakId = hasil.getAnak().getId();
        if (anakId <= 0) {
            throw new ServiceException("Hasil permainan tidak terhubung ke anak.");
        }
        Connection c = null;
        try {
            c = Database.getConnection();
            c.setAutoCommit(false);
            int id = hasilDAO.insert(c, hasil);
            peringkatDAO.updatePoin(c, anakId, hasil.getPoin(), hasil.getBintang(),
                    1, hasil.getBenar(), hasil.getTotal());
            c.commit();
            return id;
        } catch (Exception ex) {
            rollback(c);
            throw new ServiceException("Hasil permainan gagal disimpan.", ex);
        } finally {
            tutup(c);
        }
    }

    /**
     * Membatalkan satu sesi (tombol Void / Hapus Riwayat).
     *
     * <p>Penghapusan baris hasil dan penghitungan ulang rekap peringkat anak
     * terjadi dalam satu transaksi. Rekap dihitung ulang dari tabel hasil,
     * jadi angka peringkat selalu sama dengan sisa riwayat. Pencarian baris
     * dibatasi sekolah pemanggil.</p>
     */
    public boolean batalkanHasil(int sekolahId, int idHasil) {
        Connection c = null;
        try {
            c = Database.getConnection();
            c.setAutoCommit(false);
            HasilBelajar lama = hasilDAO.findById(c, sekolahId, idHasil);
            if (lama == null) {
                c.rollback();
                return false;
            }
            boolean terhapus = hasilDAO.delete(c, idHasil);
            peringkatDAO.hitungUlang(c, lama.getAnak().getId());
            c.commit();
            return terhapus;
        } catch (Exception ex) {
            rollback(c);
            throw new ServiceException("Riwayat sesi gagal dibatalkan.", ex);
        } finally {
            tutup(c);
        }
    }

    // ------------------------------------------------------------------
    // Riwayat dan laporan (Pertemuan 11 & 12)
    // ------------------------------------------------------------------

    public List<HasilBelajar> hasilSekolah(int sekolahId) {
        try {
            return hasilDAO.allSekolah(sekolahId);
        } catch (Exception ex) {
            throw new ServiceException("Riwayat hasil belum bisa dibaca.", ex);
        }
    }

    public List<HasilBelajar> hasilAnak(int anakId) {
        try {
            return hasilDAO.all(anakId, null);
        } catch (Exception ex) {
            throw new ServiceException("Riwayat anak belum bisa dibaca.", ex);
        }
    }

    public List<HasilBelajar> hasilTerbaru(int sekolahId, int batas) {
        try {
            return hasilDAO.terbaru(sekolahId, batas);
        } catch (Exception ex) {
            throw new ServiceException("Riwayat terbaru belum bisa dibaca.", ex);
        }
    }

    /** Pencarian riwayat memakai {@code LIKE}, dibatasi sekolah pemanggil. */
    public List<HasilBelajar> cariHasil(int sekolahId, String keyword, Integer anakId) {
        try {
            return hasilDAO.cari(sekolahId, keyword, anakId);
        } catch (Exception ex) {
            throw new ServiceException("Pencarian riwayat gagal.", ex);
        }
    }

    /** Laporan siap cetak: Nama Anak, Kelas/Usia, Nama Guru, Nama Orang Tua. */
    public List<BarisLaporan> laporan(int sekolahId, Integer anakId,
            KategoriBelajar kategori, LocalDate dari, LocalDate sampai) {
        return laporan(sekolahId, anakId, kategori, dari, sampai, null);
    }

    /** Laporan tanpa filter tanggal. */
    public List<BarisLaporan> laporan(int sekolahId) {
        return laporan(sekolahId, null, null, null, null, null);
    }

    /**
     * Laporan lengkap dengan kata kunci pencarian. Filter tanggal memakai
     * {@code DATE(h.waktu) BETWEEN ? AND ?} dan pencarian memakai
     * {@code WHERE nama LIKE ?}, keduanya dijalankan database.
     */
    public List<BarisLaporan> laporan(int sekolahId, Integer anakId,
            KategoriBelajar kategori, LocalDate dari, LocalDate sampai, String keyword) {
        try {
            return hasilDAO.laporan(sekolahId, anakId, kategori, dari, sampai, keyword);
        } catch (Exception ex) {
            throw new ServiceException("Laporan belum bisa disusun.", ex);
        }
    }

    /**
     * Summary bar laporan: sesi, bintang, poin, dan rata-rata akurasi dihitung
     * SQL {@code COUNT(*)}, {@code SUM(...)}, dan {@code AVG(...)} dengan
     * filter yang sama seperti laporan.
     */
    public RingkasanLaporan ringkasanLaporan(int sekolahId, Integer anakId,
            KategoriBelajar kategori, LocalDate dari, LocalDate sampai, String keyword) {
        try {
            return hasilDAO.ringkasanLaporan(sekolahId, anakId, kategori, dari, sampai,
                    keyword);
        } catch (Exception ex) {
            throw new ServiceException("Ringkasan laporan belum bisa dihitung.", ex);
        }
    }

    /** Ringkasan agregasi SQL untuk kartu statistik dashboard. */
    public RingkasanHasil ringkasan(int sekolahId) {
        try {
            return hasilDAO.ringkasan(sekolahId);
        } catch (Exception ex) {
            throw new ServiceException("Ringkasan belajar belum bisa dihitung.", ex);
        }
    }

    /** Rekap {@code GROUP BY kategori} untuk grafik akurasi. */
    public List<RekapKategori> rekapKategori(int sekolahId) {
        try {
            return hasilDAO.rekapKategori(sekolahId);
        } catch (Exception ex) {
            throw new ServiceException("Rekap kategori belum bisa dihitung.", ex);
        }
    }

    // ------------------------------------------------------------------
    // Papan peringkat
    // ------------------------------------------------------------------

    public List<Peringkat> peringkat(int sekolahId, String kelas) {
        try {
            return peringkatDAO.hitung(sekolahId, kelas);
        } catch (Exception ex) {
            throw new ServiceException("Papan peringkat belum bisa dibaca.", ex);
        }
    }

    public Peringkat peringkatAnak(List<Peringkat> daftar, int anakId) {
        return peringkatDAO.cari(daftar, anakId);
    }

    public int poinAnak(int anakId) {
        try {
            return peringkatDAO.poin(anakId);
        } catch (Exception ex) {
            throw new ServiceException("Poin anak belum bisa dibaca.", ex);
        }
    }

    // ------------------------------------------------------------------
    // Aktivitas anak (dipakai halaman pantauan orang tua)
    // ------------------------------------------------------------------

    /** Mencatat kejadian; kegagalan diabaikan agar permainan tidak terhenti. */
    public void catatAktivitas(int penggunaId, int anakId, String jenis,
            KategoriBelajar kategori, String detail) {
        try {
            aktivitasDAO.catat(penggunaId, anakId, jenis, kategori, detail);
        } catch (Exception ex) {
            // pencatatan aktivitas bersifat pelengkap
        }
    }

    public List<Aktivitas> aktivitasAnak(int anakId, int batas) {
        try {
            return batas > 0 ? aktivitasDAO.terbaru(anakId, batas)
                    : aktivitasDAO.semua(anakId);
        } catch (Exception ex) {
            throw new ServiceException("Riwayat aktivitas belum bisa dibaca.", ex);
        }
    }

    public LocalDateTime loginTerakhir(int anakId) {
        try {
            return aktivitasDAO.loginTerakhir(anakId);
        } catch (Exception ex) {
            return null;
        }
    }

    /** Aktivitas terakhir anak, atau {@code null} bila belum ada. */
    public Aktivitas aktivitasTerakhir(int anakId) {
        try {
            return aktivitasDAO.terakhir(anakId);
        } catch (Exception ex) {
            return null;
        }
    }

    public int jumlahAktivitas(int anakId, String jenis, int hariTerakhir) {
        try {
            return aktivitasDAO.jumlah(anakId, jenis, hariTerakhir);
        } catch (Exception ex) {
            return 0;
        }
    }

    public int hariAktif(int anakId, int hari) {
        try {
            return aktivitasDAO.hariAktif(anakId, hari);
        } catch (Exception ex) {
            return 0;
        }
    }

    public Map<LocalDate, Integer> aktivitasHarian(int anakId, int hari) {
        try {
            return aktivitasDAO.harian(anakId, hari);
        } catch (Exception ex) {
            return Map.of();
        }
    }

    // ------------------------------------------------------------------

    private void rollback(Connection c) {
        if (c != null) {
            try {
                c.rollback();
            } catch (Exception abaikan) {
                // kegagalan asli tetap dilaporkan
            }
        }
    }

    private void tutup(Connection c) {
        if (c != null) {
            try {
                c.setAutoCommit(true);
                c.close();
            } catch (Exception abaikan) {
                // koneksi sudah selesai dipakai
            }
        }
    }

    private String pesan(Exception ex, String bawaan) {
        String asli = ex.getMessage();
        if (asli == null || asli.isBlank()) {
            return bawaan;
        }
        return ex.getClass().getSimpleName().contains("DataTidakValid")
                ? asli : bawaan + " " + asli;
    }

    /** Daftar kategori untuk mengisi pilihan filter di tampilan. */
    public List<KategoriBelajar> kategoriTersedia() {
        return new ArrayList<>(List.of(KategoriBelajar.values()));
    }
}
