package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.Aktivitas;
import com.mycompany.tkceria.model.Anak;
import com.mycompany.tkceria.model.HasilBelajar;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.model.Pengguna;
import com.mycompany.tkceria.model.SoalKata;
import com.mycompany.tkceria.service.BankKata;
import com.mycompany.tkceria.service.PembelajaranService;
import com.mycompany.tkceria.util.ServiceException;
import com.mycompany.tkceria.util.Suara;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 * Permainan tebak kata bergambar.
 *
 * <p>Anak melihat gambar hewan atau bentuk, lalu mengisi huruf yang hilang.
 * Contoh: gambar kucing dengan pola {@code K _ _ _ _ _}. Anak memilih huruf
 * dari papan huruf terbatas (jumlah huruf hilang + 2 pengecoh), bukan memilih
 * jawaban A/B/C/D seperti kuis biasa.</p>
 */
public class GameKataPanel extends JPanel implements SesiPermainan {

    private final MainFrame host;
    private final Anak anak;
    private final KategoriBelajar kategori;
    private final JLabel lblProgres = new JLabel("Kata 1 dari 5");
    private final JLabel lblSkor = new JLabel("\u2605 Benar: 0");
    private final JLabel lblPetunjuk = new JLabel(" ");
    private final JLabel lblFeedback = new JLabel("Pilih huruf untuk mengisi kotak kosong.");
    private final PanelVisualSoal panelVisual = new PanelVisualSoal();
    private final PanelKata panelKata = new PanelKata();
    private final JPanel panelHuruf = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
    private final PembelajaranService layanan = new PembelajaranService();

    private List<SoalKata> daftar;
    private int indeks;
    private int benar;
    private long mulai;
    private boolean selesai;
    private Timer transisi;

    public GameKataPanel(MainFrame host, Anak anak, KategoriBelajar kategori) {
        this.host = host;
        this.anak = anak;
        this.kategori = kategori;
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));
        add(buatHeader(), BorderLayout.NORTH);
        add(buatIsi(), BorderLayout.CENTER);
        mulaiSesi();
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setOpaque(false);
        TombolBulat kembali = new TombolBulat("Kembali", Color.WHITE, Tema.TINTA);
        kembali.setGayaGaris(true);
        kembali.setWarnaGaris(Tema.GARIS);
        kembali.setFont(Tema.tebal(12));
        kembali.setPreferredSize(new Dimension(92, 36));
        kembali.addActionListener(e -> {
            if (konfirmasiKeluarTanpaPindah()) {
                host.kembaliKeMenu();
            }
        });
        kiri.add(kembali);
        kiri.add(new Avatar(anak, 38));

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel judul = new JLabel("Tebak Kata: " + kategori.getLabel());
        judul.setFont(Tema.tebal(16));
        judul.setForeground(Tema.TINTA);
        JLabel sub = new JLabel(anak.getNama() + "  \u2022  lihat gambar, isi hurufnya");
        sub.setFont(Tema.biasa(11));
        sub.setForeground(Tema.TINTA_LEMBUT);
        teks.add(judul);
        teks.add(sub);
        kiri.add(teks);
        header.add(kiri, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        KartuPanel kartuProgres = new KartuPanel(Tema.KREM);
        kartuProgres.setBorder(new EmptyBorder(8, 14, 8, 14));
        lblProgres.setFont(Tema.tebal(12));
        lblProgres.setForeground(Tema.TINTA);
        kartuProgres.add(lblProgres);
        KartuPanel kartuSkor = new KartuPanel(Tema.KUNING_MUDA);
        kartuSkor.setBorder(new EmptyBorder(8, 14, 8, 14));
        lblSkor.setFont(Tema.simbol(12));
        lblSkor.setForeground(Tema.TINTA);
        kartuSkor.add(lblSkor);
        kanan.add(kartuProgres);
        kanan.add(kartuSkor);
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    private JPanel buatIsi() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(18, 0));
        kartu.setBorder(new EmptyBorder(16, 18, 14, 18));

        KartuPanel bingkaiGambar = new KartuPanel(Tema.KREM, new BorderLayout());
        bingkaiGambar.setBorder(new EmptyBorder(8, 8, 8, 8));
        bingkaiGambar.setPreferredSize(new Dimension(330, 0));
        panelVisual.setPreferredSize(new Dimension(300, 250));
        bingkaiGambar.add(panelVisual, BorderLayout.CENTER);
        kartu.add(bingkaiGambar, BorderLayout.WEST);

        JPanel kanan = new JPanel(new BorderLayout(0, 8));
        kanan.setOpaque(false);

        lblPetunjuk.setFont(Tema.biasa(12));
        lblPetunjuk.setForeground(Tema.TINTA_LEMBUT);
        lblPetunjuk.setBorder(new EmptyBorder(0, 4, 0, 4));
        kanan.add(lblPetunjuk, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 10));
        tengah.setOpaque(false);
        panelKata.setPreferredSize(new Dimension(100, 84));
        tengah.add(panelKata, BorderLayout.NORTH);
        panelHuruf.setOpaque(false);
        tengah.add(panelHuruf, BorderLayout.CENTER);
        kanan.add(tengah, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        lblFeedback.setFont(Tema.tebal(12));
        lblFeedback.setForeground(Tema.TINTA_LEMBUT);
        lblFeedback.setBorder(BorderFactory.createEmptyBorder(4, 4, 0, 4));
        bawah.add(lblFeedback, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        aksi.setOpaque(false);
        TombolBulat hapus = new TombolBulat("Hapus", Color.WHITE, Tema.TINTA);
        hapus.setGayaGaris(true);
        hapus.setWarnaGaris(Tema.GARIS);
        hapus.setFont(Tema.tebal(11));
        hapus.setPreferredSize(new Dimension(78, 34));
        hapus.addActionListener(e -> panelKata.hapusHuruf());
        aksi.add(hapus);

        TombolBulat lewati = new TombolBulat("Lewati", Color.WHITE, Tema.MERAH);
        lewati.setGayaGaris(true);
        lewati.setWarnaGaris(Tema.GARIS);
        lewati.setFont(Tema.tebal(11));
        lewati.setPreferredSize(new Dimension(78, 34));
        lewati.addActionListener(e -> lewatiKata());
        aksi.add(lewati);
        bawah.add(aksi, BorderLayout.EAST);
        kanan.add(bawah, BorderLayout.SOUTH);

        kartu.add(kanan, BorderLayout.CENTER);
        return kartu;
    }

    private void mulaiSesi() {
        daftar = BankKata.buatSesi(kategori, BankKata.KATA_PER_SESI);
        indeks = 0;
        benar = 0;
        mulai = System.currentTimeMillis();
        lblSkor.setText("\u2605 Benar: 0");
        if (daftar.isEmpty()) {
            javax.swing.SwingUtilities.invokeLater(() -> {
                host.info("Kata untuk kategori ini belum tersedia. Coba kategori lain ya.");
                host.kembaliKeMenu();
            });
            return;
        }
        catatAktivitas(Aktivitas.MULAI, "Tebak kata " + kategori.getLabel()
                + " (" + daftar.size() + " kata)");
        tampilkanKata();
    }

    private void tampilkanKata() {
        if (selesai) {
            return;
        }
        if (indeks >= daftar.size()) {
            selesai();
            return;
        }
        SoalKata soal = daftar.get(indeks);
        lblPetunjuk.setText(soal.getPetunjuk().isBlank()
                ? "Isi huruf yang hilang, ya." : soal.getPetunjuk());
        panelVisual.setSoal(soal.getGambar());
        panelKata.setKata(soal);
        lblProgres.setText("Kata " + (indeks + 1) + " dari " + daftar.size());
        lblFeedback.setText("Pilih huruf untuk mengisi kotak kosong.");
        lblFeedback.setForeground(Tema.TINTA_LEMBUT);
        isiPapanHuruf();
    }

    private void isiPapanHuruf() {
        panelHuruf.removeAll();
        SoalKata soal = daftar.get(indeks);
        for (char c : soal.pilihanHuruf()) {
            final char huruf = c;
            TombolBulat tombol = new TombolBulat(String.valueOf(c), Tema.KREM, Tema.TINTA);
            tombol.setFont(Tema.tebal(18));
            tombol.setRadius(14);
            tombol.setPreferredSize(new Dimension(58, 50));
            tombol.addActionListener(e -> pilihHuruf(huruf));
            panelHuruf.add(tombol);
        }
        panelHuruf.revalidate();
        panelHuruf.repaint();
    }

    private void pilihHuruf(char huruf) {
        if (selesai || panelKata.isPenuh()) {
            return;
        }
        panelKata.isiHuruf(huruf);
        if (panelKata.isPenuh()) {
            periksaJawaban();
        }
    }

    private void periksaJawaban() {
        SoalKata soal = daftar.get(indeks);
        if (panelKata.getJawaban().equalsIgnoreCase(soal.getKata())) {
            benar++;
            lblSkor.setText("\u2605 Benar: " + benar);
            panelKata.setStatus(PanelKata.Status.BENAR);
            Suara.benar();
            lblFeedback.setText("Tepat sekali! Kata itu " + soal.getKata() + ".");
            lblFeedback.setForeground(Tema.TEAL_TUA);
            jeda(1300, () -> {
                indeks++;
                tampilkanKata();
            });
        } else {
            panelKata.setStatus(PanelKata.Status.SALAH);
            Suara.salah();
            lblFeedback.setText("Belum tepat. Coba huruf lain ya.");
            lblFeedback.setForeground(Tema.MERAH);
            jeda(1000, () -> {
                panelKata.kosongkanIsian();
                lblFeedback.setText("Pilih huruf untuk mengisi kotak kosong.");
                lblFeedback.setForeground(Tema.TINTA_LEMBUT);
            });
        }
    }

    private void lewatiKata() {
        if (selesai) {
            return;
        }
        SoalKata soal = daftar.get(indeks);
        lblFeedback.setText("Kata yang benar adalah " + soal.getKata() + ".");
        lblFeedback.setForeground(Tema.TINTA_LEMBUT);
        indeks++;
        jeda(1100, this::tampilkanKata);
    }

    private void jeda(int milidetik, Runnable aksi) {
        if (transisi != null) {
            transisi.stop();
        }
        transisi = new Timer(milidetik, e -> {
            transisi.stop();
            aksi.run();
        });
        transisi.setRepeats(false);
        transisi.start();
    }

    private void selesai() {
        if (selesai) {
            return;
        }
        selesai = true;
        if (transisi != null) {
            transisi.stop();
        }
        int durasi = Math.max(1, (int) ((System.currentTimeMillis() - mulai) / 1000));
        HasilBelajar hasil = new HasilBelajar(anak, kategori, benar, daftar.size(),
                durasi, LocalDateTime.now());
        boolean tersimpan = true;
        try {
            layanan.simpanHasilPermainan(hasil);
        } catch (ServiceException ex) {
            tersimpan = false;
            host.error("Hasil belum bisa disimpan ke database.\n" + ex.getMessage());
        }
        Suara.selesai();
        catatAktivitas(Aktivitas.SELESAI, "Tebak kata: " + benar + " benar dari "
                + daftar.size() + " (" + hasil.getAkurasi() + "%)");
        removeAll();
        setLayout(new BorderLayout());
        add(new PanelHasil(host, anak, kategori, hasil, tersimpan), BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void catatAktivitas(String jenis, String detail) {
        Pengguna pengguna = host.getPengguna();
        int penggunaId = pengguna == null ? 0 : pengguna.getId();
        layanan.catatAktivitas(penggunaId, anak.getId(), jenis, kategori, detail);
    }

    @Override
    public boolean konfirmasiKeluarTanpaPindah() {
        if (selesai) {
            return true;
        }
        int pilih = JOptionPane.showConfirmDialog(this,
                "Permainan belum selesai. Keluar tanpa menyimpan hasil?",
                "Keluar dari permainan", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (pilih == JOptionPane.YES_OPTION) {
            if (transisi != null) {
                transisi.stop();
            }
            return true;
        }
        return false;
    }

    @Override
    public void removeNotify() {
        if (transisi != null) {
            transisi.stop();
        }
        super.removeNotify();
    }

    /**
     * Kotak huruf yang bisa diklik.
     *
     * <p>Huruf yang sudah dibuka berwarna krem dan tidak bisa diubah. Kotak
     * kosong bergaris putus-putus dan menjadi tempat huruf yang dipilih anak.</p>
     */
    static class PanelKata extends JPanel {

        enum Status { NETRAL, BENAR, SALAH }

        private String kata = "";
        private boolean[] terbuka = new boolean[0];
        private char[] isi = new char[0];
        private int pilih;
        private Status status = Status.NETRAL;

        PanelKata() {
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    pilihDariKlik(e.getX());
                }
            });
        }

        void setKata(SoalKata soal) {
            kata = soal.getKata();
            terbuka = new boolean[kata.length()];
            isi = new char[kata.length()];
            for (int i : soal.posisiTerbuka()) {
                if (i >= 0 && i < terbuka.length) {
                    terbuka[i] = true;
                    isi[i] = kata.charAt(i);
                }
            }
            status = Status.NETRAL;
            pilih = kotakKosongPertama();
            repaint();
        }

        boolean isPenuh() {
            for (int i = 0; i < isi.length; i++) {
                if (isi[i] == 0) {
                    return false;
                }
            }
            return isi.length > 0;
        }

        String getJawaban() {
            return new String(isi);
        }

        void isiHuruf(char huruf) {
            if (pilih < 0 || pilih >= isi.length) {
                return;
            }
            isi[pilih] = huruf;
            pilih = kotakKosongPertama();
            repaint();
        }

        void hapusHuruf() {
            for (int i = isi.length - 1; i >= 0; i--) {
                if (!terbuka[i] && isi[i] != 0) {
                    isi[i] = 0;
                    pilih = i;
                    status = Status.NETRAL;
                    repaint();
                    return;
                }
            }
        }

        void kosongkanIsian() {
            for (int i = 0; i < isi.length; i++) {
                if (!terbuka[i]) {
                    isi[i] = 0;
                }
            }
            status = Status.NETRAL;
            pilih = kotakKosongPertama();
            repaint();
        }

        void setStatus(Status status) {
            this.status = status;
            repaint();
        }

        private int kotakKosongPertama() {
            for (int i = 0; i < isi.length; i++) {
                if (isi[i] == 0) {
                    return i;
                }
            }
            return -1;
        }

        private void pilihDariKlik(int x) {
            if (isi.length == 0) {
                return;
            }
            int kotak = ukuranKotak();
            int jarak = 6;
            int total = isi.length * kotak + (isi.length - 1) * jarak;
            int awal = Math.max(0, (getWidth() - total) / 2);
            for (int i = 0; i < isi.length; i++) {
                int kiri = awal + i * (kotak + jarak);
                if (x >= kiri && x <= kiri + kotak && !terbuka[i]) {
                    pilih = i;
                    repaint();
                    return;
                }
            }
        }

        private int ukuranKotak() {
            int n = Math.max(1, isi.length);
            int lebar = Math.max(28, Math.min(56, (getWidth() - (n - 1) * 6) / n));
            return lebar;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (isi.length == 0) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int kotak = ukuranKotak();
            int jarak = 6;
            int tinggi = Math.min(kotak, Math.max(30, getHeight() - 8));
            int total = isi.length * kotak + (isi.length - 1) * jarak;
            int awal = Math.max(0, (getWidth() - total) / 2);
            int atas = Math.max(0, (getHeight() - tinggi) / 2);

            for (int i = 0; i < isi.length; i++) {
                int kiri = awal + i * (kotak + jarak);
                boolean terisi = isi[i] != 0;
                Color latar;
                Color garis;
                if (status == Status.BENAR) {
                    latar = Tema.HIJAU_MUDA;
                    garis = Tema.HIJAU;
                } else if (status == Status.SALAH && terisi) {
                    latar = Tema.KORAL_MUDA;
                    garis = Tema.KORAL;
                } else if (terbuka[i]) {
                    latar = Tema.KREM_TUA;
                    garis = Tema.GARIS;
                } else if (i == pilih) {
                    latar = Tema.BIRU_MUDA;
                    garis = Tema.BIRU;
                } else {
                    latar = Color.WHITE;
                    garis = Tema.GARIS;
                }
                g2.setColor(latar);
                g2.fillRoundRect(kiri, atas, kotak, tinggi, 14, 14);
                g2.setColor(garis);
                g2.setStroke(new BasicStroke(i == pilih ? 2.6f : 1.6f));
                g2.drawRoundRect(kiri, atas, kotak, tinggi, 14, 14);

                String teks = terisi ? String.valueOf(isi[i]) : "";
                if (teks.isEmpty()) {
                    g2.setColor(Tema.TINTA_LEMBUT);
                    g2.setStroke(new BasicStroke(2f));
                    int garisBawah = atas + tinggi - 14;
                    g2.drawLine(kiri + kotak / 3, garisBawah,
                            kiri + kotak - kotak / 3, garisBawah);
                    continue;
                }
                g2.setFont(Tema.judul(Math.min(30, tinggi - 12)));
                FontMetrics fm = g2.getFontMetrics();
                int tx = kiri + (kotak - fm.stringWidth(teks)) / 2;
                int ty = atas + (tinggi - fm.getHeight()) / 2 + fm.getAscent();
                g2.setColor(status == Status.SALAH ? Tema.MERAH : Tema.TINTA);
                g2.drawString(teks, tx, ty);
            }
            g2.dispose();
        }
    }
}
