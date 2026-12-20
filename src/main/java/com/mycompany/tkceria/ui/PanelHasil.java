package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.Anak;
import com.mycompany.tkceria.model.HasilBelajar;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.model.Peringkat;
import com.mycompany.tkceria.service.PembelajaranService;
import com.mycompany.tkceria.util.ServiceException;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.util.Random;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/** Halaman hasil setelah lima soal selesai. */
public class PanelHasil extends JPanel {

    private final MainFrame host;
    private final Anak anak;
    private final KategoriBelajar kategori;
    private final HasilBelajar hasil;
    private final PembelajaranService layanan = new PembelajaranService();

    public PanelHasil(MainFrame host, Anak anak, KategoriBelajar kategori,
            HasilBelajar hasil, boolean tersimpan) {
        this.host = host;
        this.anak = anak;
        this.kategori = kategori;
        this.hasil = hasil;
        setOpaque(false);
        setLayout(new GridBagLayout());

        KartuPanel kartu = new KartuPanel(Color.WHITE) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                gambarKonfeti(g);
            }
        };
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBorder(new EmptyBorder(28, 46, 28, 46));
        kartu.setPreferredSize(new Dimension(680, 488));

        JLabel kecil = new JLabel("SESI BERAKHIR");
        kecil.setFont(Tema.tebal(11));
        kecil.setForeground(kategori.getWarna());
        kecil.setAlignmentX(CENTER_ALIGNMENT);
        kartu.add(kecil);
        kartu.add(Box.createVerticalStrut(4));

        String judul = hasil.getBintang() >= 2
                ? "Hebat, " + anak.getNama() + "!"
                : "Semangat, " + anak.getNama() + "!";
        JLabel title = new JLabel(judul);
        title.setFont(Tema.judul(30));
        title.setForeground(Tema.TINTA);
        title.setAlignmentX(CENTER_ALIGNMENT);
        kartu.add(title);
        kartu.add(Box.createVerticalStrut(6));

        BintangPanel bintang = new BintangPanel(hasil.getBintang(), 76);
        bintang.setAlignmentX(CENTER_ALIGNMENT);
        kartu.add(bintang);
        kartu.add(Box.createVerticalStrut(2));

        JLabel skor = new JLabel(hasil.getBenar() + " dari " + hasil.getTotal()
                + " jawaban benar");
        skor.setFont(Tema.tebal(20));
        skor.setForeground(Tema.TINTA);
        skor.setAlignmentX(CENTER_ALIGNMENT);
        kartu.add(skor);
        kartu.add(Box.createVerticalStrut(2));

        JLabel akurasi = new JLabel("Akurasi " + hasil.getAkurasiTampil()
                + "  \u2022  " + hasil.getPredikat());
        akurasi.setFont(Tema.biasa(13));
        akurasi.setForeground(Tema.TINTA_LEMBUT);
        akurasi.setAlignmentX(CENTER_ALIGNMENT);
        kartu.add(akurasi);
        kartu.add(Box.createVerticalStrut(14));

        KartuPanel chip = new KartuPanel(kategori.getWarnaMuda(), new FlowLayout(FlowLayout.CENTER, 8, 4));
        chip.setBorder(new EmptyBorder(2, 14, 2, 14));
        chip.setMaximumSize(new Dimension(420, 38));
        chip.setAlignmentX(CENTER_ALIGNMENT);
        JLabel chipTeks = new JLabel(kategori.getLabel() + "  \u2022  "
                + hasil.getDurasiTampil() + "  \u2022  +" + hasil.getPoin() + " poin");
        chipTeks.setFont(Tema.tebal(12));
        chipTeks.setForeground(Tema.TINTA);
        chip.add(chipTeks);
        kartu.add(chip);
        kartu.add(Box.createVerticalStrut(12));

        JLabel simpan = new JLabel(tersimpan
                ? (host.isModeSiswa() ? "Hasil belajarmu sudah disimpan."
                        : "Hasil belajar sudah disimpan untuk Bu Guru.")
                : "Hasil belum tersimpan. Periksa koneksi database ya.");
        simpan.setFont(Tema.biasa(11));
        simpan.setForeground(tersimpan ? Tema.HIJAU : Tema.MERAH);
        simpan.setAlignmentX(CENTER_ALIGNMENT);
        kartu.add(simpan);
        kartu.add(Box.createVerticalStrut(5));

        JLabel peringkat = new JLabel(" ");
        peringkat.setFont(Tema.biasa(11));
        peringkat.setForeground(Tema.TINTA_LEMBUT);
        peringkat.setAlignmentX(CENTER_ALIGNMENT);
        try {
            var semua = layanan.peringkat(host.getSekolahId(),
                    PembelajaranService.SEMUA_KELAS);
            Peringkat saya = layanan.peringkatAnak(semua, anak.getId());
            if (saya != null) {
                peringkat.setText("Poin totalmu " + saya.getPoin()
                        + "  \u2022  peringkat #" + saya.getNomor() + " dari "
                        + semua.size() + " siswa");
                peringkat.setForeground(Tema.TEAL_TUA);
            }
        } catch (ServiceException ex) {
            // Peringkat hanya pelengkap; hasil utama tetap tampil.
        }
        kartu.add(peringkat);
        kartu.add(Box.createVerticalStrut(12));

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        aksi.setOpaque(false);
        aksi.setAlignmentX(CENTER_ALIGNMENT);
        TombolBulat mainLagi = new TombolBulat("Main Lagi", kategori.getWarna(), Color.WHITE);
        mainLagi.setPreferredSize(new Dimension(138, 42));
        mainLagi.addActionListener(e -> host.showGame(anak, kategori));
        TombolBulat pilih = new TombolBulat("Pilih Permainan", Color.WHITE, Tema.TINTA);
        pilih.setGayaGaris(true);
        pilih.setWarnaGaris(Tema.GARIS);
        pilih.setPreferredSize(new Dimension(160, 42));
        pilih.addActionListener(e -> host.showMenuGame(anak));
        TombolBulat dashboard = new TombolBulat("Dashboard", Color.WHITE, Tema.TINTA);
        dashboard.setGayaGaris(true);
        dashboard.setWarnaGaris(Tema.GARIS);
        dashboard.setPreferredSize(new Dimension(120, 42));
        dashboard.addActionListener(e -> host.showPage("DASHBOARD"));
        aksi.add(mainLagi);
        aksi.add(pilih);
        aksi.add(dashboard);
        kartu.add(aksi);

        add(kartu);
        SwingUtilities.invokeLater(bintang::animasi);
    }

    private void gambarKonfeti(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color[] warna = {Tema.KORAL, Tema.KUNING, Tema.BIRU, Tema.UNGU, Tema.HIJAU, Tema.TEAL};
        Random acak = new Random(17);
        int w = getWidth();
        int h = getHeight();
        for (int i = 0; i < 34; i++) {
            int x = 18 + acak.nextInt(Math.max(1, w - 36));
            int y = 12 + acak.nextInt(Math.max(1, h - 24));
            if (x > 90 && x < w - 90 && y > 90 && y < h - 90) {
                continue;
            }
            g2.setColor(new Color(warna[i % warna.length].getRed(),
                    warna[i % warna.length].getGreen(),
                    warna[i % warna.length].getBlue(), 115));
            if (i % 3 == 0) {
                g2.fillOval(x, y, 7, 7);
            } else if (i % 3 == 1) {
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(x, y, x + 7, y + 7);
            } else {
                g2.fillRoundRect(x, y, 5, 10, 3, 3);
            }
        }
        g2.dispose();
    }
}
