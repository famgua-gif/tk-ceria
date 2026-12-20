package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.Aktivitas;
import com.mycompany.tkceria.model.Anak;
import com.mycompany.tkceria.model.HasilBelajar;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.model.Pertanyaan;
import com.mycompany.tkceria.model.Pengguna;
import com.mycompany.tkceria.service.BankSoal;
import com.mycompany.tkceria.service.PembelajaranService;
import com.mycompany.tkceria.util.ServiceException;
import com.mycompany.tkceria.util.Suara;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/** Halaman bermain lima soal untuk satu kategori. */
public class GamePanel extends JPanel {

    private final MainFrame host;
    private final Anak anak;
    private final KategoriBelajar kategori;
    private final JLabel lblSoal = new JLabel("", JLabel.CENTER);
    private final JLabel lblProgres = new JLabel("Soal 1 dari 5");
    private final JLabel lblSkor = new JLabel("\u2605 Benar: 0");
    private final JLabel lblFeedback = new JLabel("Pilih jawaban yang menurutmu benar ya.");
    private final PanelVisualSoal panelVisual = new PanelVisualSoal();
    private final JPanel panelOpsi = new JPanel(new GridLayout(2, 2, 12, 12));
    private final PembelajaranService layanan = new PembelajaranService();

    private List<Pertanyaan> daftar;
    private int indeks;
    private int benar;
    private long mulai;
    private boolean menjawab;
    private boolean selesai;
    private Timer transisi;

    public GamePanel(MainFrame host, Anak anak, KategoriBelajar kategori) {
        this.host = host;
        this.anak = anak;
        this.kategori = kategori;
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));
        add(buatHeader(), BorderLayout.NORTH);
        add(buatKartuSoal(), BorderLayout.CENTER);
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
        kembali.addActionListener(e -> konfirmasiKeluar());
        kiri.add(kembali);
        kiri.add(new Avatar(anak, 38));

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel judul = new JLabel("Bermain: " + kategori.getLabel());
        judul.setFont(Tema.tebal(16));
        judul.setForeground(Tema.TINTA);
        JLabel sub = new JLabel(anak.getNama() + "  \u2022  "
                + BankSoal.SOAL_PER_SESI + " soal seru");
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

    private JPanel buatKartuSoal() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(0, 8));
        kartu.setBorder(new EmptyBorder(16, 20, 14, 20));

        lblSoal.setFont(Tema.judul(23));
        lblSoal.setForeground(Tema.TINTA);
        lblSoal.setPreferredSize(new Dimension(100, 42));
        kartu.add(lblSoal, BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(18, 0));
        isi.setOpaque(false);
        isi.add(panelVisual, BorderLayout.CENTER);
        panelOpsi.setOpaque(false);
        panelOpsi.setPreferredSize(new Dimension(410, 290));
        isi.add(panelOpsi, BorderLayout.EAST);
        kartu.add(isi, BorderLayout.CENTER);

        lblFeedback.setFont(Tema.tebal(12));
        lblFeedback.setForeground(Tema.TINTA_LEMBUT);
        lblFeedback.setBorder(BorderFactory.createEmptyBorder(2, 4, 0, 4));
        kartu.add(lblFeedback, BorderLayout.SOUTH);
        return kartu;
    }

    private void mulaiSesi() {
        daftar = BankSoal.buatSesi(host.getSekolahId(), kategori, BankSoal.SOAL_PER_SESI);
        indeks = 0;
        benar = 0;
        mulai = System.currentTimeMillis();
        lblSkor.setText("\u2605 Benar: 0");
        if (daftar.isEmpty()) {
            javax.swing.SwingUtilities.invokeLater(() -> {
                host.info("Soal untuk kategori ini belum tersedia. Coba kategori lain ya.");
                host.kembaliKeMenu();
            });
            return;
        }
        catatAktivitas(Aktivitas.MULAI, daftar.size() + " soal " + kategori.getLabel());
        tampilkanSoal();
    }

    /** Catatan aktivitas dipakai halaman pantauan orang tua. */
    private void catatAktivitas(String jenis, String detail) {
        Pengguna pengguna = host.getPengguna();
        int penggunaId = pengguna == null ? 0 : pengguna.getId();
        layanan.catatAktivitas(penggunaId, anak.getId(), jenis, kategori, detail);
    }

    private void tampilkanSoal() {
        if (selesai) {
            return;
        }
        if (indeks >= daftar.size()) {
            selesai();
            return;
        }
        Pertanyaan soal = daftar.get(indeks);
        lblSoal.setText(soal.getTeks());
        panelVisual.setSoal(soal);
        panelOpsi.removeAll();
        for (int i = 0; i < soal.getPilihan().size(); i++) {
            String pilihan = soal.getPilihan().get(i);
            TombolJawaban tombol = new TombolJawaban(pilihan, kategori.getWarna());
            tombol.setPreferredSize(new Dimension(190, 100));
            final int nomor = i;
            tombol.addActionListener(e -> jawab(nomor));
            panelOpsi.add(tombol);
        }
        panelOpsi.revalidate();
        panelOpsi.repaint();
        lblProgres.setText("Soal " + (indeks + 1) + " dari " + daftar.size());
        lblFeedback.setText("Pilih jawaban yang menurutmu benar ya.");
        lblFeedback.setForeground(Tema.TINTA_LEMBUT);
        menjawab = false;
    }

    private void jawab(int pilih) {
        if (menjawab || selesai) {
            return;
        }
        menjawab = true;
        Pertanyaan soal = daftar.get(indeks);
        boolean tepat = pilih == soal.getIndeksBenar();
        for (int i = 0; i < panelOpsi.getComponentCount(); i++) {
            TombolJawaban tombol = (TombolJawaban) panelOpsi.getComponent(i);
            tombol.setEnabled(false);
            if (i == soal.getIndeksBenar()) {
                tombol.setStatus(TombolJawaban.Status.BENAR);
            } else if (i == pilih) {
                tombol.setStatus(TombolJawaban.Status.SALAH);
            } else {
                tombol.setStatus(TombolJawaban.Status.PUDAR);
            }
        }
        if (tepat) {
            benar++;
            Suara.benar();
            lblFeedback.setText("Hebat! " + soal.getFakta());
            lblFeedback.setForeground(Tema.TEAL_TUA);
        } else {
            Suara.salah();
            lblFeedback.setText("Belum tepat. Jawabannya " + soal.getJawabanBenar()
                    + ". " + soal.getFakta());
            lblFeedback.setForeground(Tema.MERAH);
        }
        lblSkor.setText("\u2605 Benar: " + benar);
        int jeda = tepat ? 1550 : 2300;
        transisi = new Timer(jeda, e -> {
            transisi.stop();
            indeks++;
            tampilkanSoal();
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
        catatAktivitas(Aktivitas.SELESAI, benar + " benar dari " + daftar.size()
                + " soal (" + hasil.getAkurasi() + "%)");
        removeAll();
        setLayout(new BorderLayout());
        add(new PanelHasil(host, anak, kategori, hasil, tersimpan), BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    public boolean isSelesai() {
        return selesai;
    }

    /** Untuk navigasi sidebar: minta izin sebelum meninggalkan sesi yang belum selesai. */
    public boolean konfirmasiKeluarTanpaPindah() {
        if (selesai) {
            return true;
        }
        int pilih = JOptionPane.showConfirmDialog(this,
                "Permainan belum selesai. Keluar tanpa menyimpan hasil?",
                "Keluar dari permainan", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (pilih == JOptionPane.YES_OPTION) {
            hentikan();
            return true;
        }
        return false;
    }

    private void konfirmasiKeluar() {
        if (konfirmasiKeluarTanpaPindah()) {
            host.kembaliKeMenu();
        }
    }

    private void hentikan() {
        if (transisi != null) {
            transisi.stop();
        }
    }

    @Override
    public void removeNotify() {
        hentikan();
        super.removeNotify();
    }
}
