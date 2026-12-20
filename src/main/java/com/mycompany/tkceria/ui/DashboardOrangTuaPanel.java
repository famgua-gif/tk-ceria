package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.Aktivitas;
import com.mycompany.tkceria.model.Anak;
import com.mycompany.tkceria.model.HasilBelajar;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.service.PembelajaranService;
import com.mycompany.tkceria.util.ServiceException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Halaman ringkasan orang tua.
 *
 * <p>Semua angka di halaman ini hanya milik satu anak, yaitu anak yang
 * terhubung ke akun orang tua. Isinya menjawab pertanyaan orang tua:
 * kapan anak terakhir masuk, pelajaran apa yang terakhir dimainkan,
 * seberapa tepat jawabannya, dan apakah nilainya naik atau turun.</p>
 */
public class DashboardOrangTuaPanel extends AppPanel {

    private final KartuStat statLogin = new KartuStat("Terakhir Masuk", "M",
            Tema.BIRU_MUDA, Tema.BIRU, Color.WHITE);
    private final KartuStat statTopik = new KartuStat("Pelajaran Terakhir", "P",
            Tema.UNGU_MUDA, Tema.UNGU, Color.WHITE);
    private final KartuStat statAkurasi = new KartuStat("Rata-rata Akurasi", "%",
            Tema.HIJAU_MUDA, Tema.HIJAU, Color.WHITE);
    private final KartuStat statSesi = new KartuStat("Sesi Selesai", "S", Tema.KUNING_MUDA,
            Tema.KUNING, Color.WHITE);

    private final GrafikTren grafikTren = new GrafikTren();
    private final PembelajaranService layanan = new PembelajaranService();
    private final GrafikKategori grafikKategori = new GrafikKategori();
    private final JPanel daftarAktivitas = new JPanel();
    private final JLabel lblHeroSub = new JLabel(" ");
    private final JLabel lblKosong = new JLabel("Belum ada aktivitas tercatat.", JLabel.CENTER);
    private final DateTimeFormatter jam = DateTimeFormatter.ofPattern("HH:mm",
            Tema.localeId());
    private final DateTimeFormatter tanggal = DateTimeFormatter.ofPattern("d MMM",
            Tema.localeId());

    public DashboardOrangTuaPanel(MainFrame host) {
        super(host);
        add(buatHero(), BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setOpaque(false);
        JPanel statistik = new JPanel(new GridLayout(1, 4, 12, 0));
        statistik.setOpaque(false);
        Dimension ukuran = new Dimension(200, 92);
        statLogin.setPreferredSize(ukuran);
        statTopik.setPreferredSize(ukuran);
        statAkurasi.setPreferredSize(ukuran);
        statSesi.setPreferredSize(ukuran);
        statistik.add(statLogin);
        statistik.add(statTopik);
        statistik.add(statAkurasi);
        statistik.add(statSesi);
        isi.add(statistik, BorderLayout.NORTH);

        JPanel bawah = new JPanel(new GridBagLayout());
        bawah.setOpaque(false);
        GridBagConstraints kiri = new GridBagConstraints();
        kiri.gridx = 0;
        kiri.gridy = 0;
        kiri.weightx = 0.62;
        kiri.weighty = 1;
        kiri.fill = GridBagConstraints.BOTH;
        kiri.insets = new Insets(0, 0, 0, 12);
        bawah.add(buatKartuTren(), kiri);

        GridBagConstraints kanan = new GridBagConstraints();
        kanan.gridx = 1;
        kanan.gridy = 0;
        kanan.weightx = 0.38;
        kanan.weighty = 1;
        kanan.fill = GridBagConstraints.BOTH;
        bawah.add(buatKartuAktivitas(), kanan);
        isi.add(bawah, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
    }

    private JPanel buatHero() {
        KartuPanel hero = new KartuPanel(Tema.UNGU_MUDA, new BorderLayout(12, 0));
        hero.setBorder(new EmptyBorder(10, 18, 10, 16));
        Anak anak = host.getAnakPantau();
        if (anak != null) {
            hero.add(new Avatar(anak, 52), BorderLayout.WEST);
        }
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel judul = new JLabel(anak == null ? "Pantauan Anak" : "Pantauan " + anak.getNama());
        judul.setFont(Tema.judul(21));
        judul.setForeground(Tema.TINTA);
        lblHeroSub.setFont(Tema.biasa(10));
        lblHeroSub.setForeground(Tema.TINTA_LEMBUT);
        teks.add(judul);
        teks.add(lblHeroSub);
        hero.add(teks, BorderLayout.CENTER);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        TombolBulat aktivitas = new TombolBulat("Aktivitas & Login", Color.WHITE, Tema.UNGU);
        aktivitas.setGayaGaris(true);
        aktivitas.setWarnaGaris(Tema.GARIS);
        aktivitas.setFont(Tema.tebal(11));
        aktivitas.setPreferredSize(new Dimension(158, 36));
        aktivitas.addActionListener(e -> host.navigasi("AKTIVITAS"));
        kanan.add(aktivitas);
        hero.add(kanan, BorderLayout.EAST);
        return hero;
    }

    private JPanel buatKartuTren() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(0, 6));
        kartu.setBorder(new EmptyBorder(12, 16, 8, 16));

        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new BoxLayout(judul, BoxLayout.Y_AXIS));
        JLabel t = new JLabel("Tren Nilai Anak");
        t.setFont(Tema.tebal(14));
        t.setForeground(Tema.TINTA);
        JLabel s = new JLabel("Sepuluh sesi terakhir. Garis turun berarti perlu pendampingan.");
        s.setFont(Tema.biasa(9));
        s.setForeground(Tema.TINTA_LEMBUT);
        judul.add(t);
        judul.add(s);
        kartu.add(judul, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new GridLayout(2, 1, 0, 6));
        tengah.setOpaque(false);
        grafikTren.setPreferredSize(new Dimension(360, 132));
        tengah.add(grafikTren);

        JPanel bawah = new JPanel(new BorderLayout(10, 0));
        bawah.setOpaque(false);
        JPanel teksKategori = new JPanel();
        teksKategori.setOpaque(false);
        teksKategori.setLayout(new BoxLayout(teksKategori, BoxLayout.Y_AXIS));
        JLabel tk = new JLabel("Akurasi per Kategori");
        tk.setFont(Tema.tebal(12));
        tk.setForeground(Tema.TINTA);
        JLabel sk = new JLabel("Mana pelajaran yang sudah kuat?");
        sk.setFont(Tema.biasa(9));
        sk.setForeground(Tema.TINTA_LEMBUT);
        teksKategori.add(tk);
        teksKategori.add(sk);
        bawah.add(teksKategori, BorderLayout.NORTH);
        grafikKategori.setPreferredSize(new Dimension(360, 106));
        bawah.add(grafikKategori, BorderLayout.CENTER);
        tengah.add(bawah);
        kartu.add(tengah, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel buatKartuAktivitas() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(0, 6));
        kartu.setBorder(new EmptyBorder(12, 16, 10, 16));

        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new BoxLayout(judul, BoxLayout.Y_AXIS));
        JLabel t = new JLabel("Kegiatan Terakhir");
        t.setFont(Tema.tebal(14));
        t.setForeground(Tema.TINTA);
        JLabel s = new JLabel("Empat catatan terbaru dari anak.");
        s.setFont(Tema.biasa(9));
        s.setForeground(Tema.TINTA_LEMBUT);
        judul.add(t);
        judul.add(s);
        kartu.add(judul, BorderLayout.NORTH);

        daftarAktivitas.setOpaque(false);
        daftarAktivitas.setLayout(new BoxLayout(daftarAktivitas, BoxLayout.Y_AXIS));
        kartu.add(daftarAktivitas, BorderLayout.CENTER);

        lblKosong.setFont(Tema.biasa(10));
        lblKosong.setForeground(Tema.TINTA_LEMBUT);
        kartu.add(lblKosong, BorderLayout.SOUTH);
        return kartu;
    }

    @Override
    public void refresh() {
        Anak anak = host.getAnakPantau();
        if (anak == null) {
            lblHeroSub.setText("Akun ini belum terhubung ke data anak.");
            return;
        }
        lblHeroSub.setText(anak.getKelas() + "  \u2022  "
                + (host.getSekolahNama().isBlank() ? "TK Ceria" : host.getSekolahNama())
                + "  \u2022  usia " + anak.getUsia() + " tahun");

        try {
            List<HasilBelajar> hasil = layanan.hasilAnak(anak.getId());
            LocalDateTime login = layanan.loginTerakhir(anak.getId());
            Aktivitas terakhir = layanan.aktivitasTerakhir(anak.getId());
            List<Aktivitas> catatan = layanan.aktivitasAnak(anak.getId(), 4);

            statLogin.setNilai(login == null ? "-" : jam.format(login));
            statLogin.setCatatan(login == null ? "belum pernah masuk"
                    : tanggal.format(login) + "  \u2022  "
                    + namaHari(login.getDayOfWeek().getValue()));
            if (terakhir == null || terakhir.getKategori().isBlank()) {
                statTopik.setNilai("-");
                statTopik.setCatatan("belum ada pelajaran");
            } else {
                statTopik.setNilai(KategoriBelajar.dariKode(terakhir.getKategori()).getLabel());
                statTopik.setCatatan(terakhir.getJamTampil() + "  \u2022  "
                        + terakhir.getTanggalTampil());
            }

            double total = 0;
            Map<KategoriBelajar, double[]> rekap = new EnumMap<>(KategoriBelajar.class);
            for (KategoriBelajar k : KategoriBelajar.values()) {
                rekap.put(k, new double[]{0, 0});
            }
            for (HasilBelajar h : hasil) {
                total += h.getAkurasi();
                double[] angka = rekap.get(h.getKategori());
                angka[0]++;
                angka[1] += h.getAkurasi();
            }
            double akurasi = hasil.isEmpty() ? 0 : total / hasil.size();
            statAkurasi.setNilai(Tema.persen(akurasi));
            statAkurasi.setCatatan(hasil.isEmpty() ? "belum ada sesi"
                    : (akurasi >= 80 ? "sudah kuat" : akurasi >= 60 ? "cukup baik"
                            : "perlu pendampingan"));
            statSesi.setNilai(String.valueOf(hasil.size()));
            statSesi.setCatatan(anak.getTotalBintang() + " bintang terkumpul");

            List<GrafikTren.Titik> titik = new ArrayList<>();
            List<HasilBelajar> urut = new ArrayList<>(hasil);
            Collections.reverse(urut);
            int mulai = Math.max(0, urut.size() - 10);
            for (int i = mulai; i < urut.size(); i++) {
                HasilBelajar h = urut.get(i);
                titik.add(new GrafikTren.Titik(tanggal.format(h.getWaktu()),
                        h.getAkurasi()));
            }
            grafikTren.setData(titik);
            grafikTren.setWarna(Tema.UNGU);
            grafikTren.setPesanKosong("Belum ada nilai. Ajak anak bermain dulu, ya.");

            Map<KategoriBelajar, GrafikKategori.Bar> dataKategori
                    = new EnumMap<>(KategoriBelajar.class);
            for (KategoriBelajar k : KategoriBelajar.values()) {
                double[] angka = rekap.get(k);
                dataKategori.put(k, new GrafikKategori.Bar(
                        angka[0] == 0 ? 0 : angka[1] / angka[0], (int) angka[0]));
            }
            grafikKategori.setData(dataKategori);

            isiAktivitas(catatan);
        } catch (ServiceException ex) {
            host.error("Pantauan anak belum bisa dimuat.\n" + ex.getMessage());
        }
    }

    private void isiAktivitas(List<Aktivitas> catatan) {
        daftarAktivitas.removeAll();
        for (Aktivitas a : catatan) {
            daftarAktivitas.add(baris(a));
            daftarAktivitas.add(Box.createVerticalStrut(2));
        }
        lblKosong.setVisible(catatan.isEmpty());
        daftarAktivitas.revalidate();
        daftarAktivitas.repaint();
    }

    private JPanel baris(Aktivitas a) {
        JPanel baris = new JPanel(new BorderLayout(8, 0));
        baris.setOpaque(true);
        baris.setBackground(Tema.KREM);
        baris.setBorder(new EmptyBorder(4, 6, 4, 6));
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        Color warna = a.isLogin() ? Tema.BIRU : a.isSelesai() ? Tema.TEAL : Tema.KUNING;
        String ikon = a.isLogin() ? "\u25B6" : a.isSelesai() ? "\u2605" : "\u25B6";
        baris.add(new IkonBulat(ikon, warna, Color.WHITE, 26), BorderLayout.WEST);

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel judul = new JLabel(a.getJudul());
        judul.setFont(Tema.tebal(10));
        judul.setForeground(Tema.TINTA);
        JLabel detail = new JLabel(a.getTanggalTampil() + "  \u2022  " + a.getJamTampil());
        detail.setFont(Tema.biasa(9));
        detail.setForeground(Tema.TINTA_LEMBUT);
        teks.add(judul);
        teks.add(detail);
        baris.add(teks, BorderLayout.CENTER);
        return baris;
    }

    private String namaHari(int hari) {
        return switch (hari) {
            case 1 -> "Senin";
            case 2 -> "Selasa";
            case 3 -> "Rabu";
            case 4 -> "Kamis";
            case 5 -> "Jumat";
            case 6 -> "Sabtu";
            default -> "Minggu";
        };
    }
}
