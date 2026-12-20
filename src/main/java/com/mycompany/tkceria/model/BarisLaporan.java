package com.mycompany.tkceria.model;

/**
 * Satu baris laporan hasil belajar siap ekspor.
 *
 * <p>Baris ini lahir dari {@code INNER JOIN hasil + anak} yang juga mengambil
 * nama guru kelas dan nama orang tua lewat subquery. Tampilan dan ekspor
 * memakai objek ini supaya query gabungan tetap tinggal di lapisan DAO.</p>
 */
public class BarisLaporan {

    private final HasilBelajar hasil;
    private final String namaGuru;
    private final String namaOrangTua;

    public BarisLaporan(HasilBelajar hasil, String namaGuru, String namaOrangTua) {
        this.hasil = hasil;
        this.namaGuru = teks(namaGuru);
        this.namaOrangTua = teks(namaOrangTua);
    }

    private static String teks(String nilai) {
        return nilai == null || nilai.isBlank() ? "-" : nilai.trim();
    }

    public HasilBelajar getHasil() {
        return hasil;
    }

    public Anak getAnak() {
        return hasil.getAnak();
    }

    public String getNamaAnak() {
        return hasil.getAnak().getNama();
    }

    public String getKelas() {
        return hasil.getAnak().getKelas();
    }

    public int getUsia() {
        return hasil.getAnak().getUsia();
    }

    public String getNamaGuru() {
        return namaGuru;
    }

    public String getNamaOrangTua() {
        return namaOrangTua;
    }

    public String getGuruAtauOrangTua() {
        return "-".equals(namaOrangTua) ? namaGuru : namaOrangTua;
    }
}
