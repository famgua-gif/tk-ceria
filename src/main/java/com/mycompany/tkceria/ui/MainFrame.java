package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.Session;
import com.mycompany.tkceria.model.Anak;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.model.Pengguna;
import com.mycompany.tkceria.service.PembelajaranService;
import com.mycompany.tkceria.util.ServiceException;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Rectangle;
import java.util.HashMap;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/**
 * Jendela utama setelah masuk. Tampilan menyesuaikan peran akun:
 * guru mendapat menu pengelolaan, siswa mendapat beranda besar yang sederhana,
 * dan orang tua mendapat halaman pantauan satu anak.
 */
public class MainFrame extends JFrame {

    private final Pengguna pengguna;
    private final boolean modeSiswa;
    private final boolean modeOrangTua;
    private final int sekolahId;
    private final String sekolahNama;
    private final Anak anakSiswa;
    private final Anak anakPantau;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel kartu = new JPanel(cardLayout);
    private final Map<String, TombolNav> navigasi = new HashMap<>();
    private final Map<String, AppPanel> halaman = new HashMap<>();
    private final PembelajaranService layanan = new PembelajaranService();
    private final JLabel lblJudul = new JLabel("Dashboard");
    private final JLabel lblSubjudul = new JLabel(" ");
    private Anak anakAktif;
    private JPanel panelSesi;
    private MenuGamePanel menuPanel;

    public MainFrame() {
        this.pengguna = Session.getPengguna();
        this.modeSiswa = pengguna != null && pengguna.isSiswa();
        this.modeOrangTua = pengguna != null && pengguna.isOrangTua();
        this.sekolahId = pengguna == null ? 1 : Math.max(1, pengguna.getSekolahId());
        this.sekolahNama = pengguna == null || pengguna.getSekolahNama() == null
                || pengguna.getSekolahNama().isBlank()
                        ? "TK Ceria" : pengguna.getSekolahNama();

        this.anakSiswa = cariAnak(modeSiswa && pengguna.getAnakId() > 0
                ? pengguna.getAnakId() : 0);
        this.anakPantau = cariAnak(modeOrangTua && pengguna.getAnakId() > 0
                ? pengguna.getAnakId() : 0);

        setTitle("TK Ceria - " + sekolahNama);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Rectangle area = Tema.areaKerja();
        int lebar = Math.min(1240, Math.max(900, area.width - 24));
        int tinggi = Math.min(720, Math.max(600, area.height - 24));
        setSize(lebar, tinggi);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setContentPane(buatAkar());
        navigasi("DASHBOARD");
        if (modeSiswa && anakSiswa == null) {
            SwingUtilities.invokeLater(() -> error(
                    "Akun siswa ini belum terhubung ke data anak. Hubungi guru ya."));
        }
        if (modeOrangTua && anakPantau == null) {
            SwingUtilities.invokeLater(() -> error(
                    "Akun orang tua ini belum terhubung ke data anak. Hubungi guru ya."));
        }
    }

    private Anak cariAnak(int anakId) {
        if (anakId <= 0) {
            return null;
        }
        try {
            return layanan.anakById(sekolahId, anakId);
        } catch (ServiceException ex) {
            return null;
        }
    }

    private JPanel buatAkar() {
        LatarPanel akar = new LatarPanel(new BorderLayout());
        akar.add(buatSidebar(), BorderLayout.WEST);

        JPanel utama = new JPanel(new BorderLayout());
        utama.setOpaque(false);
        utama.add(buatTopbar(), BorderLayout.NORTH);

        kartu.setOpaque(false);
        kartu.setBorder(new EmptyBorder(0, 24, 18, 24));
        if (modeSiswa) {
            daftarkan("DASHBOARD", new HomeSiswaPanel(this));
            daftarkan("PROGRES", new DashboardSiswaPanel(this));
            daftarkan("PERINGKAT", new PeringkatPanel(this));
        } else if (modeOrangTua) {
            daftarkan("DASHBOARD", new DashboardOrangTuaPanel(this));
            daftarkan("AKTIVITAS", new AktivitasOrangTuaPanel(this));
        } else {
            daftarkan("DASHBOARD", new DashboardPanel(this));
            daftarkan("MULAI", new PilihAnakPanel(this));
            daftarkan("ANAK", new DataAnakPanel(this));
            daftarkan("SOAL", new KelolaSoalPanel(this));
            daftarkan("PROGRES", new ProgresPanel(this));
            daftarkan("PERINGKAT", new PeringkatPanel(this));
        }
        utama.add(kartu, BorderLayout.CENTER);
        akar.add(utama, BorderLayout.CENTER);
        return akar;
    }

    private void daftarkan(String kunci, AppPanel panel) {
        halaman.put(kunci, panel);
        kartu.add(panel, kunci);
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 0, 1, Tema.GARIS),
                new EmptyBorder(20, 16, 16, 16)));

        JPanel brand = new JPanel(new BorderLayout(10, 0));
        brand.setOpaque(false);
        KartuPanel logo = new KartuPanel(Tema.TEAL);
        logo.setPreferredSize(new Dimension(48, 48));
        logo.setLayout(new BorderLayout());
        JLabel inisialLogo = new JLabel("TK", JLabel.CENTER);
        inisialLogo.setFont(Tema.judul(17));
        inisialLogo.setForeground(Color.WHITE);
        logo.add(inisialLogo, BorderLayout.CENTER);
        brand.add(logo, BorderLayout.WEST);

        JPanel nama = new JPanel();
        nama.setOpaque(false);
        nama.setLayout(new BoxLayout(nama, BoxLayout.Y_AXIS));
        String namaSekolah = sekolahNama.toUpperCase();
        JLabel judul = new JLabel(namaSekolah);
        judul.setFont(Tema.judul(namaSekolah.length() > 14 ? 12
                : (namaSekolah.length() > 11 ? 14 : 16)));
        judul.setToolTipText(sekolahNama);
        judul.setForeground(Tema.TINTA);
        JLabel sub = new JLabel("Belajar & bermain");
        sub.setFont(Tema.biasa(10));
        sub.setForeground(Tema.TINTA_LEMBUT);
        nama.add(judul);
        nama.add(sub);
        brand.add(nama, BorderLayout.CENTER);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(new EmptyBorder(28, 0, 0, 0));
        JLabel labelMenu = new JLabel(labelMenu());
        labelMenu.setFont(Tema.tebal(10));
        labelMenu.setForeground(Tema.TINTA_LEMBUT);
        labelMenu.setAlignmentX(LEFT_ALIGNMENT);
        labelMenu.setBorder(new EmptyBorder(0, 10, 8, 0));
        menu.add(labelMenu);

        if (modeSiswa) {
            tambahNav(menu, "DASHBOARD", "Beranda", TombolNav.Ikon.DASHBOARD, Tema.TEAL);
            tambahNav(menu, "MULAI", "Mulai Bermain", TombolNav.Ikon.MAIN, Tema.KORAL);
            tambahNav(menu, "PROGRES", "Bintangku", TombolNav.Ikon.PROGRES, Tema.BIRU);
            tambahNav(menu, "PERINGKAT", "Peringkat", TombolNav.Ikon.PERINGKAT, Tema.KUNING);
        } else if (modeOrangTua) {
            tambahNav(menu, "DASHBOARD", "Ringkasan Anak", TombolNav.Ikon.ORTU, Tema.UNGU);
            tambahNav(menu, "AKTIVITAS", "Aktivitas & Login", TombolNav.Ikon.AKTIVITAS, Tema.BIRU);
        } else {
            tambahNav(menu, "DASHBOARD", "Dashboard", TombolNav.Ikon.DASHBOARD, Tema.TEAL);
            tambahNav(menu, "MULAI", "Mulai Bermain", TombolNav.Ikon.MAIN, Tema.KORAL);
            tambahNav(menu, "ANAK", "Data Anak", TombolNav.Ikon.ANAK, Tema.UNGU);
            tambahNav(menu, "SOAL", "Kelola Soal", TombolNav.Ikon.SOAL, Tema.KUNING);
            tambahNav(menu, "PROGRES", "Progres Belajar", TombolNav.Ikon.PROGRES, Tema.BIRU);
            tambahNav(menu, "PERINGKAT", "Peringkat", TombolNav.Ikon.PERINGKAT, Tema.HIJAU);
        }
        sidebar.add(menu, BorderLayout.CENTER);

        sidebar.add(buatFooter(), BorderLayout.SOUTH);
        return sidebar;
    }

    private String labelMenu() {
        if (modeSiswa) {
            return "MENU SISWA";
        }
        if (modeOrangTua) {
            return "MENU ORANG TUA";
        }
        return "MENU GURU";
    }

    private void tambahNav(JPanel menu, String kunci, String teks,
            TombolNav.Ikon ikon, Color aksen) {
        TombolNav tombol = new TombolNav(teks, ikon, aksen);
        tombol.setAlignmentX(LEFT_ALIGNMENT);
        tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        tombol.addActionListener(e -> navigasi(kunci));
        navigasi.put(kunci, tombol);
        menu.add(tombol);
        menu.add(Box.createVerticalStrut(4));
    }

    private JPanel buatFooter() {
        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(14, 0, 0, 0));

        KartuPanel kartuAkun = new KartuPanel(Tema.KREM);
        kartuAkun.setLayout(new BorderLayout(8, 0));
        kartuAkun.setBorder(new EmptyBorder(10, 10, 10, 10));
        String namaAkun = namaTampil();
        String peran = peranTampil();
        Color warnaAvatar = modeSiswa && anakSiswa != null ? anakSiswa.getWarnaAwt()
                : modeOrangTua ? Tema.UNGU : Tema.TEAL;
        Avatar avatar = new Avatar(inisial(namaAkun), warnaAvatar, 34);
        kartuAkun.add(avatar, BorderLayout.WEST);
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel lblNama = new JLabel(namaAkun);
        lblNama.setFont(Tema.tebal(12));
        lblNama.setForeground(Tema.TINTA);
        JLabel lblPeran = new JLabel(peran);
        lblPeran.setFont(Tema.biasa(10));
        lblPeran.setForeground(Tema.TINTA_LEMBUT);
        info.add(lblNama);
        info.add(lblPeran);
        kartuAkun.add(info, BorderLayout.CENTER);
        footer.add(kartuAkun, BorderLayout.NORTH);

        TombolBulat keluar = new TombolBulat("Keluar", Color.WHITE, Tema.MERAH);
        keluar.setGayaGaris(true);
        keluar.setWarnaGaris(Tema.GARIS);
        keluar.setFont(Tema.tebal(11));
        keluar.setPreferredSize(new Dimension(180, 32));
        keluar.addActionListener(e -> keluarAkun());
        footer.add(keluar, BorderLayout.CENTER);

        JLabel versi = new JLabel("v1.2  \u2022  Proyek PBO", JLabel.CENTER);
        versi.setFont(Tema.biasa(9));
        versi.setForeground(Tema.TINTA_LEMBUT);
        footer.add(versi, BorderLayout.SOUTH);
        return footer;
    }

    private String peranTampil() {
        if (modeSiswa && anakSiswa != null) {
            return "Siswa  \u2022  " + anakSiswa.getKelas();
        }
        if (modeOrangTua) {
            return "Orang Tua  \u2022  " + (anakPantau == null ? "belum terhubung"
                    : anakPantau.getNama());
        }
        return pengguna == null ? "Guru" : pengguna.getPeranTampil();
    }

    private JPanel buatTopbar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(18, 24, 10, 24));

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        lblJudul.setFont(Tema.judul(24));
        lblJudul.setForeground(Tema.TINTA);
        lblSubjudul.setFont(Tema.biasa(11));
        lblSubjudul.setForeground(Tema.TINTA_LEMBUT);
        teks.add(lblJudul);
        teks.add(lblSubjudul);
        top.add(teks, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        KartuPanel tanggal = new KartuPanel(Tema.KREM);
        tanggal.setBorder(new EmptyBorder(9, 12, 9, 12));
        JLabel lblTanggal = new JLabel(Tema.tanggalIndo());
        lblTanggal.setFont(Tema.biasa(10));
        lblTanggal.setForeground(Tema.TINTA_LEMBUT);
        tanggal.add(lblTanggal);
        kanan.add(tanggal);

        KartuPanel akun = new KartuPanel(Tema.KREM, new BorderLayout(7, 0));
        akun.setBorder(new EmptyBorder(6, 8, 6, 12));
        String nama = namaTampil();
        Color warna = modeSiswa && anakSiswa != null ? anakSiswa.getWarnaAwt()
                : modeOrangTua ? Tema.UNGU : Tema.KORAL;
        akun.add(new Avatar(inisial(nama), warna, 30), BorderLayout.WEST);
        JLabel sapaan = new JLabel("Halo, " + nama);
        sapaan.setFont(Tema.tebal(11));
        sapaan.setForeground(Tema.TINTA);
        akun.add(sapaan, BorderLayout.CENTER);
        kanan.add(akun);
        top.add(kanan, BorderLayout.EAST);
        return top;
    }

    /**
     * Pembatasan hak akses per peran (RBAC). Halaman yang tidak diizinkan
     * untuk peran aktif tidak bisa dibuka lewat navigasi maupun showPage.
     */
    public boolean bolehKe(String kunci) {
        if (kunci == null) {
            return false;
        }
        if (modeSiswa) {
            return "DASHBOARD".equals(kunci) || "MULAI".equals(kunci)
                    || "PROGRES".equals(kunci) || "PERINGKAT".equals(kunci);
        }
        if (modeOrangTua) {
            return "DASHBOARD".equals(kunci) || "AKTIVITAS".equals(kunci);
        }
        return "DASHBOARD".equals(kunci) || "MULAI".equals(kunci)
                || "ANAK".equals(kunci) || "SOAL".equals(kunci)
                || "PROGRES".equals(kunci) || "PERINGKAT".equals(kunci);
    }

    public void navigasi(String kunci) {
        if (kunci == null) {
            return;
        }
        if (!bolehKe(kunci) && !"GAME".equals(kunci) && !"KATA".equals(kunci)) {
            kunci = "DASHBOARD";
        }
        if (panelSesi != null && !"GAME".equals(kunci) && !"KATA".equals(kunci)) {
            if (panelSesi instanceof SesiPermainan sesi && !sesi.konfirmasiKeluarTanpaPindah()) {
                return;
            }
            lepaskanGame();
        }
        if (modeSiswa && "MULAI".equals(kunci)) {
            showMenuGame(anakSiswa);
            return;
        }
        if (!halaman.containsKey(kunci)) {
            kunci = "DASHBOARD";
        }
        if (!"GAME".equals(kunci) && !"MENU".equals(kunci)) {
            cardLayout.show(kartu, kunci);
        }
        lblJudul.setText(judulHalaman(kunci));
        lblSubjudul.setText(subjudulHalaman(kunci));
        for (Map.Entry<String, TombolNav> e : navigasi.entrySet()) {
            e.getValue().setAktif(e.getKey().equals(
                    "GAME".equals(kunci) || "MENU".equals(kunci) ? "MULAI" : kunci));
        }
        if ("MULAI".equals(kunci) && !modeSiswa) {
            anakAktif = null;
        }
        AppPanel h = halaman.get(kunci);
        if (h != null) {
            h.refresh();
        }
    }

    private String judulHalaman(String kunci) {
        if (modeSiswa) {
            return switch (kunci) {
                case "DASHBOARD" -> "Halo, " + (anakSiswa == null ? "Siswa" : anakSiswa.getNama());
                case "MULAI" -> "Mulai Bermain";
                case "PROGRES" -> "Bintangku";
                case "PERINGKAT" -> "Papan Peringkat";
                default -> "Beranda";
            };
        }
        if (modeOrangTua) {
            return switch (kunci) {
                case "DASHBOARD" -> "Pantauan Anak";
                case "AKTIVITAS" -> "Aktivitas & Login";
                default -> "Pantauan Anak";
            };
        }
        return switch (kunci) {
            case "DASHBOARD" -> "Dashboard";
            case "MULAI" -> "Mulai Bermain";
            case "ANAK" -> "Data Anak";
            case "SOAL" -> "Kelola Soal";
            case "PROGRES" -> "Progres Belajar";
            case "PERINGKAT" -> "Papan Peringkat";
            default -> "TK Ceria";
        };
    }

    private String subjudulHalaman(String kunci) {
        if (modeSiswa) {
            return switch (kunci) {
                case "DASHBOARD" -> "Pilih satu kartu besar, lalu pilih pelajaranmu.";
                case "MULAI" -> "Pilih permainan yang ingin dimainkan hari ini.";
                case "PROGRES" -> "Lihat berapa bintang yang sudah kamu kumpulkan.";
                case "PERINGKAT" -> "Belajar sering, kumpulkan bintang, dan raih peringkat teratas!";
                default -> " ";
            };
        }
        if (modeOrangTua) {
            return switch (kunci) {
                case "DASHBOARD" -> "Kapan anak masuk, pelajaran terakhir, dan tren nilainya.";
                case "AKTIVITAS" -> "Riwayat masuk dan kegiatan belajar anak dari hari ke hari.";
                default -> " ";
            };
        }
        return switch (kunci) {
            case "DASHBOARD" -> "Ringkasan perkembangan belajar anak didik.";
            case "MULAI" -> "Pilih anak, lalu pilih permainan yang ingin dimainkan.";
            case "ANAK" -> "Kelola profil dan akun belajar siswa.";
            case "SOAL" -> "Tulis soal sendiri atau ganti gambar soal bawaan.";
            case "PROGRES" -> "Pantau hasil belajar setiap anak dari waktu ke waktu.";
            case "PERINGKAT" -> "Peringkat siswa di TK ini, lengkap dengan filter kelas.";
            default -> " ";
        };
    }

    public void showPage(String kunci) {
        navigasi(kunci);
    }

    public void showMenuGame(Anak anak) {
        if (modeOrangTua) {
            return;
        }
        if (modeSiswa) {
            anak = anakSiswa;
        }
        if (anak == null) {
            return;
        }
        anakAktif = anak;
        lepaskanGame();
        if (menuPanel != null) {
            kartu.remove(menuPanel);
        }
        menuPanel = new MenuGamePanel(this, anak);
        kartu.add(menuPanel, "MENU");
        kartu.revalidate();
        cardLayout.show(kartu, "MENU");
        lblJudul.setText("Pilih Permainan");
        lblSubjudul.setText("Apa yang ingin dipelajari hari ini, " + anak.getNama() + "?");
        for (Map.Entry<String, TombolNav> e : navigasi.entrySet()) {
            e.getValue().setAktif(e.getKey().equals("MULAI"));
        }
    }

    public void showGame(Anak anak, KategoriBelajar kategori) {
        if (modeOrangTua) {
            return;
        }
        if (modeSiswa) {
            anak = anakSiswa;
        }
        if (anak == null || kategori == null) {
            return;
        }
        anakAktif = anak;
        lepaskanGame();
        GamePanel game = new GamePanel(this, anak, kategori);
        panelSesi = game;
        kartu.add(game, "GAME");
        kartu.revalidate();
        cardLayout.show(kartu, "GAME");
        lblJudul.setText("Bermain");
        lblSubjudul.setText(kategori.getLabel() + "  \u2022  " + anak.getNama()
                + "  \u2022  " + kategori.getDeskripsi());
        for (Map.Entry<String, TombolNav> e : navigasi.entrySet()) {
            e.getValue().setAktif(e.getKey().equals("MULAI"));
        }
    }

    /** Membuka permainan tebak kata bergambar untuk satu kategori. */
    public void showKata(Anak anak, KategoriBelajar kategori) {
        if (modeOrangTua) {
            return;
        }
        if (modeSiswa) {
            anak = anakSiswa;
        }
        if (anak == null || kategori == null) {
            return;
        }
        anakAktif = anak;
        lepaskanGame();
        GameKataPanel kata = new GameKataPanel(this, anak, kategori);
        panelSesi = kata;
        kartu.add(kata, "KATA");
        kartu.revalidate();
        cardLayout.show(kartu, "KATA");
        lblJudul.setText("Tebak Kata");
        lblSubjudul.setText(kategori.getLabel() + "  \u2022  " + anak.getNama()
                + "  \u2022  lihat gambar, isi hurufnya");
        for (Map.Entry<String, TombolNav> e : navigasi.entrySet()) {
            e.getValue().setAktif(e.getKey().equals("MULAI"));
        }
    }

    private void lepaskanGame() {
        if (panelSesi != null) {
            kartu.remove(panelSesi);
            panelSesi = null;
        }
    }

    public void kembaliKeMenu() {
        if (modeOrangTua) {
            navigasi("DASHBOARD");
            return;
        }
        if (anakAktif != null) {
            showMenuGame(anakAktif);
        } else {
            navigasi("MULAI");
        }
    }

    public void kembaliKePilihAnak() {
        if (modeSiswa || modeOrangTua) {
            navigasi("DASHBOARD");
            return;
        }
        anakAktif = null;
        navigasi("MULAI");
    }

    public Pengguna getPengguna() {
        return pengguna;
    }

    public int getSekolahId() {
        return sekolahId;
    }

    public String getSekolahNama() {
        return sekolahNama;
    }

    public boolean isModeSiswa() {
        return modeSiswa;
    }

    public boolean isModeOrangTua() {
        return modeOrangTua;
    }

    public Anak getAnakSiswa() {
        return anakSiswa;
    }

    /** Anak yang dipantau akun orang tua. Bisa null bila belum terhubung. */
    public Anak getAnakPantau() {
        return anakPantau;
    }

    public Anak getAnakAktif() {
        return anakAktif;
    }

    private String namaTampil() {
        if (modeSiswa && anakSiswa != null) {
            return anakSiswa.getNama();
        }
        return pengguna == null ? "Pengguna" : pengguna.getNama();
    }

    private String inisial(String nama) {
        if (nama == null || nama.isBlank()) {
            return "?";
        }
        String[] bagian = nama.trim().split("\\s+");
        String hasil = bagian[0].substring(0, 1).toUpperCase();
        if (bagian.length > 1) {
            hasil += bagian[1].substring(0, 1).toUpperCase();
        }
        return hasil;
    }

    public void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "TK Ceria",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public void error(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Terjadi kendala",
                JOptionPane.ERROR_MESSAGE);
    }

    public boolean konfirmasi(String pesan) {
        return JOptionPane.showConfirmDialog(this, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE)
                == JOptionPane.YES_OPTION;
    }

    /** Keluar dari akun dan kembali ke layar masuk. */
    public void keluarAkun() {
        if (!konfirmasi("Keluar dari akun " + namaTampil() + "?")) {
            return;
        }
        Session.logout();
        dispose();
        new LoginFrame().setVisible(true);
    }
}
