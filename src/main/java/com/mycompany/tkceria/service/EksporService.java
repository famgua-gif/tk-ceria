package com.mycompany.tkceria.service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.mycompany.tkceria.model.BarisLaporan;
import com.mycompany.tkceria.util.ServiceException;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Ekspor laporan hasil belajar ke CSV dan PDF.
 *
 * <p>Pertemuan 12: seluruh penulisan berkas dilakukan di lapisan service,
 * bukan di tombol. Tampilan hanya memilih berkas lewat {@code JFileChooser},
 * meminta {@code List<BarisLaporan>} dari {@link PembelajaranService}, lalu
 * menyerahkannya ke sini. Service ini tidak mengimpor {@code javax.swing}
 * maupun {@code java.sql}.</p>
 *
 * <p>Sel teks CSV melewati {@link #aman(String)}: pemisah dan baris baru
 * dibuang, dan teks yang diawali karakter rumus spreadsheet dinetralkan agar
 * isi data tidak dijalankan sebagai rumus saat berkas dibuka.</p>
 */
public class EksporService {

    /** Pemisah titik koma supaya nyaman dibuka Excel berbahasa Indonesia. */
    private static final char PEMISAH = ';';

    /** BOM UTF-8 agar huruf beraksen tetap terbaca di Excel. */
    private static final String BOM = "\uFEFF";

    private static final DateTimeFormatter JUDUL_TANGGAL
            = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("id-ID"));

    /**
     * Menulis laporan CSV.
     *
     * @param baris data siap cetak (boleh kosong)
     * @param tujuan berkas tujuan
     * @param sekolah nama TK untuk baris judul, boleh {@code null}
     * @param periode teks periode untuk baris judul, boleh {@code null}
     */
    public void eksporCsv(List<BarisLaporan> baris, File tujuan, String sekolah,
            String periode) {
        if (tujuan == null) {
            throw new ServiceException("Berkas tujuan belum dipilih.");
        }
        try (OutputStream keluar = new FileOutputStream(tujuan);
                Writer w = new BufferedWriter(
                        new OutputStreamWriter(keluar, StandardCharsets.UTF_8))) {
            w.write(BOM);
            w.write("Laporan Hasil Belajar " + judulSekolah(sekolah));
            w.write(System.lineSeparator());
            w.write("Periode" + PEMISAH + aman(periode == null ? "Semua data" : periode));
            w.write(System.lineSeparator());
            w.write("Dicetak" + PEMISAH + LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            w.write(System.lineSeparator());
            w.write(System.lineSeparator());

            w.write(String.join(String.valueOf(PEMISAH),
                    "No", "Nama Anak", "Kelas", "Usia", "Kategori", "Benar", "Total",
                    "Akurasi", "Bintang", "Poin", "Durasi (detik)", "Waktu",
                    "Nama Guru", "Nama Orang Tua"));
            w.write(System.lineSeparator());

            int nomor = 0;
            for (BarisLaporan b : baris) {
                nomor++;
                w.write(String.join(String.valueOf(PEMISAH),
                        String.valueOf(nomor),
                        aman(b.getNamaAnak()),
                        aman(b.getKelas()),
                        String.valueOf(b.getUsia()),
                        aman(b.getHasil().getKategori().getLabel()),
                        String.valueOf(b.getHasil().getBenar()),
                        String.valueOf(b.getHasil().getTotal()),
                        String.format(Locale.US, "%.0f%%", b.getHasil().getAkurasi()),
                        String.valueOf(b.getHasil().getBintang()),
                        String.valueOf(b.getHasil().getPoin()),
                        String.valueOf(b.getHasil().getDurasiDetik()),
                        aman(b.getHasil().getWaktuTampil()),
                        aman(b.getNamaGuru()),
                        aman(b.getNamaOrangTua())));
                w.write(System.lineSeparator());
            }
            w.flush();
        } catch (Exception ex) {
            throw new ServiceException("Laporan CSV gagal disimpan.", ex);
        }
    }

    /**
     * Menulis laporan PDF memakai OpenPDF.
     *
     * @param baris data siap cetak (boleh kosong)
     * @param tujuan berkas tujuan
     * @param sekolah nama TK untuk judul, boleh {@code null}
     * @param periode teks periode filter, boleh {@code null}
     */
    public void eksporPdf(List<BarisLaporan> baris, File tujuan, String sekolah,
            String periode) {
        if (tujuan == null) {
            throw new ServiceException("Berkas tujuan belum dipilih.");
        }
        Document dokumen = new Document(PageSize.A4.rotate(), 28, 28, 32, 32);
        OutputStream keluar = null;
        try {
            keluar = new FileOutputStream(tujuan);
            PdfWriter.getInstance(dokumen, keluar);
            dokumen.open();

            Font judul = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font sub = FontFactory.getFont(FontFactory.HELVETICA, 10);
            Font kepala = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
            Font isi = FontFactory.getFont(FontFactory.HELVETICA, 9);

            Paragraph pJudul = new Paragraph(
                    "Laporan Hasil Belajar " + judulSekolah(sekolah), judul);
            pJudul.setAlignment(Element.ALIGN_CENTER);
            dokumen.add(pJudul);

            Paragraph pPeriode = new Paragraph(
                    "Periode: " + (periode == null || periode.isBlank() ? "Semua data" : periode),
                    sub);
            pPeriode.setAlignment(Element.ALIGN_CENTER);
            dokumen.add(pPeriode);

            Paragraph pCetak = new Paragraph("Dicetak: "
                    + LocalDate.now().format(JUDUL_TANGGAL) + "  |  "
                    + baris.size() + " sesi", sub);
            pCetak.setAlignment(Element.ALIGN_CENTER);
            pCetak.setSpacingAfter(14);
            dokumen.add(pCetak);

            PdfPTable tabel = new PdfPTable(new float[]{4f, 7f, 5f, 7f, 4f, 4f, 4f, 4f, 9f, 9f});
            tabel.setWidthPercentage(100);
            tabel.setHeaderRows(1);
            for (String kolom : new String[]{"No", "Nama Anak", "Kelas", "Kategori",
                "Benar", "Total", "Bintang", "Poin", "Waktu", "Guru / Orang Tua"}) {
                PdfPCell sel = new PdfPCell(new Phrase(kolom, kepala));
                sel.setHorizontalAlignment(Element.ALIGN_CENTER);
                sel.setPadding(5);
                tabel.addCell(sel);
            }

            int nomor = 0;
            for (BarisLaporan b : baris) {
                nomor++;
                sel(tabel, String.valueOf(nomor), isi, Element.ALIGN_CENTER);
                sel(tabel, b.getNamaAnak(), isi, Element.ALIGN_LEFT);
                sel(tabel, b.getKelas() + " / " + b.getUsia() + " th", isi, Element.ALIGN_LEFT);
                sel(tabel, b.getHasil().getKategori().getLabel(), isi, Element.ALIGN_LEFT);
                sel(tabel, String.valueOf(b.getHasil().getBenar()), isi, Element.ALIGN_CENTER);
                sel(tabel, String.valueOf(b.getHasil().getTotal()), isi, Element.ALIGN_CENTER);
                sel(tabel, String.valueOf(b.getHasil().getBintang()), isi, Element.ALIGN_CENTER);
                sel(tabel, String.valueOf(b.getHasil().getPoin()), isi, Element.ALIGN_CENTER);
                sel(tabel, b.getHasil().getWaktuTampil(), isi, Element.ALIGN_LEFT);
                sel(tabel, b.getGuruAtauOrangTua(), isi, Element.ALIGN_LEFT);
            }
            dokumen.add(tabel);

            Paragraph catatan = new Paragraph(
                    "Laporan ini dibuat otomatis oleh aplikasi TK Ceria dari data riwayat sesi.",
                    sub);
            catatan.setSpacingBefore(12);
            dokumen.add(catatan);
        } catch (Exception ex) {
            throw new ServiceException("Laporan PDF gagal disimpan.", ex);
        } finally {
            if (dokumen.isOpen()) {
                try {
                    dokumen.close();
                } catch (Exception abaikan) {
                    // berkas tetap ditutup di bawah
                }
            }
            if (keluar != null) {
                try {
                    keluar.close();
                } catch (Exception abaikan) {
                    // tidak ada yang bisa dilakukan lagi
                }
            }
        }
    }

    private void sel(PdfPTable tabel, String teks, Font font, int rata) {
        PdfPCell sel = new PdfPCell(new Phrase(teks == null ? "-" : teks, font));
        sel.setHorizontalAlignment(rata);
        sel.setPadding(4);
        tabel.addCell(sel);
    }

    private String judulSekolah(String sekolah) {
        String bersih = sekolah == null ? "" : sekolah.replace('\n', ' ')
                .replace('\r', ' ').trim();
        return bersih.isEmpty() ? "TK Ceria" : bersih;
    }

    /**
     * Buang pemisah dan baris baru agar struktur CSV tidak rusak, lalu
     * netralkan sel yang diawali karakter rumus spreadsheet.
     */
    private String aman(String teks) {
        if (teks == null) {
            return "-";
        }
        String bersih = teks.replace(String.valueOf(PEMISAH), ",")
                .replace('\n', ' ')
                .replace('\r', ' ')
                .trim();
        if (bersih.isEmpty()) {
            return "";
        }
        char awal = bersih.charAt(0);
        if (awal == '=' || awal == '+' || awal == '-' || awal == '@' || awal == '\t') {
            return "'" + bersih;
        }
        return bersih;
    }
}
