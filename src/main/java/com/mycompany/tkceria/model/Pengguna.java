package com.mycompany.tkceria.model;

/**
 * Akun yang bisa masuk ke aplikasi: guru atau siswa.
 *
 * <p>Akun guru mengelola satu TK. Akun siswa terhubung ke satu data anak
 * melalui {@code anakId}, sehingga siswa hanya bisa bermain sebagai dirinya
 * sendiri dan melihat peringkat di TK-nya.</p>
 */
public class Pengguna {

    private final int id;
    private final int sekolahId;
    private final int anakId;
    private final String username;
    private final String nama;
    private final String peran;
    private final String sekolahNama;

    /** Constructor lama, dipertahankan untuk kompatibilitas. */
    public Pengguna(int id, String username, String nama, String peran) {
        this(id, 0, 0, username, nama, peran, "");
    }

    public Pengguna(int id, int sekolahId, int anakId, String username, String nama,
            String peran, String sekolahNama) {
        this.id = Math.max(0, id);
        this.sekolahId = Math.max(0, sekolahId);
        this.anakId = Math.max(0, anakId);
        this.username = username == null ? "" : username;
        this.nama = nama == null ? "" : nama;
        this.peran = peran == null ? "Guru Kelas" : peran;
        this.sekolahNama = sekolahNama == null ? "" : sekolahNama;
    }

    public int getId() {
        return id;
    }

    public int getSekolahId() {
        return sekolahId;
    }

    public int getAnakId() {
        return anakId;
    }

    public String getUsername() {
        return username;
    }

    public String getNama() {
        return nama;
    }

    public String getPeran() {
        return peran;
    }

    public String getSekolahNama() {
        return sekolahNama;
    }

    public boolean isSiswa() {
        return peran != null && peran.toLowerCase(java.util.Locale.ROOT).startsWith("siswa");
    }

    /** Akun orang tua memantau satu anak lewat {@code anakId}. */
    public boolean isOrangTua() {
        return peran != null && peran.toLowerCase(java.util.Locale.ROOT).startsWith("orang tua");
    }

    /** Guru mengelola kelas, bukan memantau satu anak saja. */
    public boolean isGuru() {
        return peran != null && peran.toLowerCase(java.util.Locale.ROOT).startsWith("guru");
    }

    public String getPeranTampil() {
        if (isSiswa()) {
            return "Siswa";
        }
        if (isOrangTua()) {
            return "Orang Tua";
        }
        return peran == null || peran.isBlank() ? "Guru Kelas" : peran;
    }

    public String getSapaan() {
        return "Halo, " + nama + "!";
    }

    @Override
    public String toString() {
        return nama + " (" + peran + ")";
    }
}
