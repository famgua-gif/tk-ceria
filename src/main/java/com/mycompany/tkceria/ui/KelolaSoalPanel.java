package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.Bentuk;
import com.mycompany.tkceria.model.Hewan;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.model.Pertanyaan;
import com.mycompany.tkceria.model.SoalAngka;
import com.mycompany.tkceria.model.SoalBentuk;
import com.mycompany.tkceria.model.SoalHewan;
import com.mycompany.tkceria.model.SoalHuruf;
import com.mycompany.tkceria.model.SoalKustom;
import com.mycompany.tkceria.service.SoalService;
import com.mycompany.tkceria.util.AsetGambar;
import com.mycompany.tkceria.util.ServiceException;
import com.mycompany.tkceria.util.Suara;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman guru untuk mengelola isi permainan.
 *
 * <p>Ada dua pekerjaan di sini. Pertama, guru menulis soal sendiri lengkap
 * dengan gambar. Kedua, guru mengganti ilustrasi bawaan (misalnya gambar
 * harimau) dengan gambar hasil unduhan. Keduanya langsung berpengaruh pada
 * permainan anak tanpa mengubah kode program.</p>
 */
public class KelolaSoalPanel extends AppPanel {

    private final JComboBox<String> cmbKategori = new JComboBox<>();
    private final CardLayout kartu = new CardLayout();
    private final JPanel isiKartu = new JPanel(kartu);
    private final TombolBulat tabSoal = new TombolBulat("Soal Buatan Guru", Tema.TEAL, Color.WHITE);
    private final TombolBulat tabGambar = new TombolBulat("Gambar Soal Bawaan", Color.WHITE, Tema.TINTA);

    private final KartuStat statSoal = new KartuStat("Soal Buatan Guru", "S", Tema.TEAL_MUDA,
            Tema.TEAL, Color.WHITE);
    private final KartuStat statKategori = new KartuStat("Kategori Terisi", "K", Tema.UNGU_MUDA,
            Tema.UNGU, Color.WHITE);
    private final KartuStat statGambar = new KartuStat("Gambar Diganti", "G", Tema.KUNING_MUDA,
            Tema.KUNING, Color.WHITE);

    private final DefaultTableModel modelSoal = new DefaultTableModel(
            new Object[]{"Kategori", "Pertanyaan", "Jawaban Benar", "Gambar", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabelSoal = new JTable(modelSoal);
    private final List<SoalKustom> daftarSoal = new ArrayList<>();
    private final JLabel lblJumlahSoal = new JLabel(" ");
    private final JLabel lblKosongSoal = new JLabel("Belum ada soal buatan guru.", JLabel.CENTER);

    private final JPanel gridGaleri = new JPanel(new GridLayout(0, 4, 12, 12));
    private final JLabel lblGaleriInfo = new JLabel(" ");
    private final Map<String, String> petaGambar = new HashMap<>();
    private final SoalService soalService = new SoalService();

    private boolean memuat;
    private boolean tampilSoal = true;

    public KelolaSoalPanel(MainFrame host) {
        super(host);
        add(buatFilter(), BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setOpaque(false);
        isi.add(buatStatistik(), BorderLayout.NORTH);
        isiKartu.setOpaque(false);
        isiKartu.add(buatKartuSoal(), "SOAL");
        isiKartu.add(buatKartuGaleri(), "GAMBAR");
        isi.add(isiKartu, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);

        cmbKategori.addItem("Semua Kategori");
        for (KategoriBelajar k : KategoriBelajar.values()) {
            cmbKategori.addItem(k.getLabel());
        }
        cmbKategori.addActionListener(e -> {
            if (!memuat) {
                refresh();
            }
        });
        tabelSoal.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                perbaruiTombolTabel();
            }
        });
        tampilkanTab(true);
    }

    private JPanel buatFilter() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(12, 0));
        kartu.setBorder(new EmptyBorder(9, 14, 9, 14));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.setOpaque(false);
        tabSoal.setFont(Tema.tebal(11));
        tabSoal.setPreferredSize(new Dimension(152, 36));
        tabSoal.setRadius(14);
        tabSoal.addActionListener(e -> tampilkanTab(true));
        tabGambar.setFont(Tema.tebal(11));
        tabGambar.setPreferredSize(new Dimension(160, 36));
        tabGambar.setRadius(14);
        tabGambar.addActionListener(e -> tampilkanTab(false));
        kiri.add(tabSoal);
        kiri.add(tabGambar);
        kartu.add(kiri, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        JLabel label = new JLabel("Kategori");
        label.setFont(Tema.tebal(11));
        label.setForeground(Tema.TINTA);
        kanan.add(label);
        Tema.gayaCombo(cmbKategori);
        cmbKategori.setPreferredSize(new Dimension(165, 36));
        kanan.add(cmbKategori);
        kartu.add(kanan, BorderLayout.EAST);
        return kartu;
    }

    private JPanel buatStatistik() {
        JPanel statistik = new JPanel(new GridLayout(1, 3, 12, 0));
        statistik.setOpaque(false);
        Dimension ukuran = new Dimension(200, 88);
        statSoal.setPreferredSize(ukuran);
        statKategori.setPreferredSize(ukuran);
        statGambar.setPreferredSize(ukuran);
        statistik.add(statSoal);
        statistik.add(statKategori);
        statistik.add(statGambar);
        return statistik;
    }

    private JPanel buatKartuSoal() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(0, 8));
        kartu.setBorder(new EmptyBorder(14, 16, 12, 16));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new javax.swing.BoxLayout(teks, javax.swing.BoxLayout.Y_AXIS));
        JLabel judul = new JLabel("Soal Buatan Guru");
        judul.setFont(Tema.tebal(15));
        judul.setForeground(Tema.TINTA);
        JLabel sub = new JLabel("Soal di sini dipakai lebih dulu saat anak bermain.");
        sub.setFont(Tema.biasa(10));
        sub.setForeground(Tema.TINTA_LEMBUT);
        teks.add(judul);
        teks.add(sub);
        header.add(teks, BorderLayout.WEST);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        aksi.setOpaque(false);
        TombolBulat tambah = new TombolBulat("Tambah Soal", Tema.TEAL, Color.WHITE);
        tambah.setFont(Tema.tebal(11));
        tambah.setPreferredSize(new Dimension(112, 34));
        tambah.addActionListener(e -> tambahSoal());
        aksi.add(tambah);

        TombolBulat ubah = new TombolBulat("Ubah", Color.WHITE, Tema.BIRU);
        ubah.setGayaGaris(true);
        ubah.setWarnaGaris(Tema.GARIS);
        ubah.setFont(Tema.tebal(11));
        ubah.setPreferredSize(new Dimension(74, 34));
        ubah.addActionListener(e -> ubahSoal());
        aksi.add(ubah);

        TombolBulat hapus = new TombolBulat("Hapus", Color.WHITE, Tema.MERAH);
        hapus.setGayaGaris(true);
        hapus.setWarnaGaris(Tema.GARIS);
        hapus.setFont(Tema.tebal(11));
        hapus.setPreferredSize(new Dimension(74, 34));
        hapus.addActionListener(e -> hapusSoal());
        aksi.add(hapus);

        TombolBulat aktif = new TombolBulat("Aktif / Nonaktif", Color.WHITE, Tema.UNGU);
        aktif.setGayaGaris(true);
        aktif.setWarnaGaris(Tema.GARIS);
        aktif.setFont(Tema.tebal(11));
        aktif.setPreferredSize(new Dimension(132, 34));
        aktif.addActionListener(e -> ubahStatus());
        aksi.add(aktif);
        header.add(aksi, BorderLayout.EAST);
        kartu.add(header, BorderLayout.NORTH);

        Tema.gayaTabel(tabelSoal);
        tabelSoal.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelSoal.getColumnModel().getColumn(0).setPreferredWidth(78);
        tabelSoal.getColumnModel().getColumn(1).setPreferredWidth(330);
        tabelSoal.getColumnModel().getColumn(2).setPreferredWidth(130);
        tabelSoal.getColumnModel().getColumn(3).setPreferredWidth(88);
        tabelSoal.getColumnModel().getColumn(4).setPreferredWidth(76);
        JScrollPane scroll = Tema.scroll(tabelSoal);
        kartu.add(scroll, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        lblKosongSoal.setFont(Tema.biasa(10));
        lblKosongSoal.setForeground(Tema.TINTA_LEMBUT);
        bawah.add(lblKosongSoal, BorderLayout.WEST);
        lblJumlahSoal.setFont(Tema.biasa(10));
        lblJumlahSoal.setForeground(Tema.TINTA_LEMBUT);
        bawah.add(lblJumlahSoal, BorderLayout.EAST);
        kartu.add(bawah, BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel buatKartuGaleri() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(0, 8));
        kartu.setBorder(new EmptyBorder(14, 16, 12, 16));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new javax.swing.BoxLayout(teks, javax.swing.BoxLayout.Y_AXIS));
        JLabel judul = new JLabel("Gambar Soal Bawaan");
        judul.setFont(Tema.tebal(15));
        judul.setForeground(Tema.TINTA);
        JLabel sub = new JLabel("Ganti ilustrasi bawaan dengan gambar sendiri. "
                + "Pilih kategori di kanan atas.");
        sub.setFont(Tema.biasa(10));
        sub.setForeground(Tema.TINTA_LEMBUT);
        teks.add(judul);
        teks.add(sub);
        header.add(teks, BorderLayout.WEST);
        lblGaleriInfo.setFont(Tema.biasa(10));
        lblGaleriInfo.setForeground(Tema.TINTA_LEMBUT);
        header.add(lblGaleriInfo, BorderLayout.EAST);
        kartu.add(header, BorderLayout.NORTH);

        gridGaleri.setOpaque(false);
        JPanel pembungkus = new JPanel(new BorderLayout());
        pembungkus.setOpaque(false);
        pembungkus.add(gridGaleri, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(pembungkus);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        kartu.add(scroll, BorderLayout.CENTER);
        return kartu;
    }

    private void tampilkanTab(boolean soal) {
        tampilSoal = soal;
        kartu.show(isiKartu, soal ? "SOAL" : "GAMBAR");
        if (soal) {
            tabSoal.setGayaGaris(false);
            tabSoal.setWarnaLatar(Tema.TEAL);
            tabSoal.setWarnaTeks(Color.WHITE);
            tabGambar.setGayaGaris(true);
            tabGambar.setWarnaLatar(Color.WHITE);
            tabGambar.setWarnaGaris(Tema.GARIS);
            tabGambar.setWarnaTeks(Tema.TINTA);
        } else {
            tabGambar.setGayaGaris(false);
            tabGambar.setWarnaLatar(Tema.UNGU);
            tabGambar.setWarnaTeks(Color.WHITE);
            tabSoal.setGayaGaris(true);
            tabSoal.setWarnaLatar(Color.WHITE);
            tabSoal.setWarnaGaris(Tema.GARIS);
            tabSoal.setWarnaTeks(Tema.TINTA);
        }
    }

    private KategoriBelajar kategoriTerpilih() {
        int idx = cmbKategori.getSelectedIndex();
        return idx > 0 ? KategoriBelajar.values()[idx - 1] : null;
    }

    @Override
    public void refresh() {
        memuat = true;
        try {
            petaGambar.clear();
            petaGambar.putAll(soalService.gambarSemua(host.getSekolahId()));
            List<SoalKustom> semua = soalService.soalSemua(host.getSekolahId());
            daftarSoal.clear();
            KategoriBelajar filter = kategoriTerpilih();
            for (SoalKustom s : semua) {
                if (filter == null || s.getKategori() == filter) {
                    daftarSoal.add(s);
                }
            }
            isiTabel();
            isiStatistik(semua);
            isiGaleri();
        } catch (ServiceException ex) {
            host.error("Data soal belum bisa dimuat.\n" + ex.getMessage());
        } finally {
            memuat = false;
        }
    }

    private void isiTabel() {
        modelSoal.setRowCount(0);
        for (SoalKustom s : daftarSoal) {
            modelSoal.addRow(new Object[]{
                s.getKategori().getLabel(),
                s.getTeks(),
                s.getJawaban(),
                s.getGambarTampil(),
                s.isAktif() ? "Aktif" : "Nonaktif"
            });
        }
        lblKosongSoal.setVisible(daftarSoal.isEmpty());
        lblJumlahSoal.setText(daftarSoal.size() + " soal");
        perbaruiTombolTabel();
    }

    private void perbaruiTombolTabel() {
        boolean ada = tabelSoal.getSelectedRow() >= 0;
        tabelSoal.setToolTipText(ada ? "Soal terpilih siap diubah atau dihapus." : null);
    }

    private void isiStatistik(List<SoalKustom> semua) {
        int aktif = 0;
        int gambar = 0;
        boolean[] terisi = new boolean[KategoriBelajar.values().length];
        for (SoalKustom s : semua) {
            if (s.isAktif()) {
                aktif++;
                terisi[s.getKategori().ordinal()] = true;
            }
            if (!s.getGambar().isBlank()) {
                gambar++;
            }
        }
        int kategori = 0;
        for (boolean b : terisi) {
            if (b) {
                kategori++;
            }
        }
        statSoal.setNilai(String.valueOf(semua.size()));
        statSoal.setCatatan(aktif + " soal aktif dipakai bermain");
        statKategori.setNilai(kategori + " / 4");
        statKategori.setCatatan("kategori punya soal sendiri");
        statGambar.setNilai(String.valueOf(petaGambar.size()));
        statGambar.setCatatan("ilustrasi bawaan sudah diganti");
    }

    private void isiGaleri() {
        gridGaleri.removeAll();
        KategoriBelajar kategori = kategoriTerpilih();
        if (kategori == null) {
            kategori = KategoriBelajar.HEWAN;
        }
        List<Pertanyaan> daftar = soalBawaan(kategori);
        int diganti = 0;
        for (Pertanyaan soal : daftar) {
            String path = petaGambar.get(SoalService.kunciGambar(kategori.getKode(),
                    soal.getKunciVisual()));
            if (path != null && !path.isBlank()) {
                diganti++;
            }
            gridGaleri.add(buatKartuGaleri(soal, kategori, path));
        }
        lblGaleriInfo.setText(daftar.size() + " gambar  \u2022  " + diganti + " diganti");
        gridGaleri.revalidate();
        gridGaleri.repaint();
    }

    private JPanel buatKartuGaleri(Pertanyaan soal, KategoriBelajar kategori, String path) {
        KartuPanel kartu = new KartuPanel(Tema.KREM, new BorderLayout(0, 4));
        kartu.setBorder(new EmptyBorder(8, 8, 8, 8));

        PanelPratinjauSoal pratinjau = new PanelPratinjauSoal();
        pratinjau.setSoal(soal, path);
        pratinjau.setPreferredSize(new Dimension(150, 108));
        pratinjau.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
        pratinjau.setToolTipText(path == null || path.isBlank()
                ? "Klik untuk memilih gambar pengganti."
                : "Klik untuk mengganti gambar.");
        pratinjau.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                pilihGambar(soal, kategori);
            }
        });
        kartu.add(pratinjau, BorderLayout.CENTER);

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new javax.swing.BoxLayout(teks, javax.swing.BoxLayout.Y_AXIS));
        JLabel nama = new JLabel(namaSoal(soal));
        nama.setFont(Tema.tebal(11));
        nama.setForeground(Tema.TINTA);
        JLabel status = new JLabel(path == null || path.isBlank()
                ? "Gambar bawaan" : "Gambar sendiri");
        status.setFont(Tema.biasa(9));
        status.setForeground(path == null || path.isBlank()
                ? Tema.TINTA_LEMBUT : Tema.TEAL_TUA);
        teks.add(nama);
        teks.add(status);
        kartu.add(teks, BorderLayout.NORTH);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        aksi.setOpaque(false);
        TombolBulat ganti = new TombolBulat(path == null || path.isBlank()
                ? "Pilih" : "Ganti", Color.WHITE, Tema.TEAL);
        ganti.setGayaGaris(true);
        ganti.setWarnaGaris(Tema.GARIS);
        ganti.setFont(Tema.tebal(10));
        ganti.setPreferredSize(new Dimension(64, 28));
        ganti.setRadius(12);
        ganti.addActionListener(e -> pilihGambar(soal, kategori));
        aksi.add(ganti);

        if (path != null && !path.isBlank()) {
            TombolBulat reset = new TombolBulat("Reset", Color.WHITE, Tema.MERAH);
            reset.setGayaGaris(true);
            reset.setWarnaGaris(Tema.GARIS);
            reset.setFont(Tema.tebal(10));
            reset.setPreferredSize(new Dimension(60, 28));
            reset.setRadius(12);
            reset.addActionListener(e -> resetGambar(soal, kategori));
            aksi.add(reset);
        }
        kartu.add(aksi, BorderLayout.SOUTH);
        return kartu;
    }

    private String namaSoal(Pertanyaan soal) {
        if (soal instanceof SoalHewan hewan) {
            return hewan.getHewan().getNama();
        }
        if (soal instanceof SoalBentuk bentuk) {
            return bentuk.getBentuk().getNama();
        }
        if (soal instanceof SoalAngka angka) {
            return "Angka " + angka.getAngka();
        }
        if (soal instanceof SoalHuruf huruf) {
            return "Huruf " + huruf.getHuruf();
        }
        return soal.getTeks();
    }

    /** Daftar soal bawaan satu kategori, dipakai galeri gambar. */
    private List<Pertanyaan> soalBawaan(KategoriBelajar kategori) {
        List<Pertanyaan> hasil = new ArrayList<>();
        switch (kategori) {
            case HEWAN -> {
                for (Hewan h : Hewan.values()) {
                    hasil.add(SoalHewan.buat(h));
                }
            }
            case BENTUK -> {
                for (Bentuk b : Bentuk.values()) {
                    hasil.add(SoalBentuk.buat(b));
                }
            }
            case ANGKA -> {
                for (int i = 1; i <= 9; i++) {
                    hasil.add(SoalAngka.buat(i));
                }
            }
            case HURUF -> {
                for (char c : "ABCDEFGHKMNPRSTUVWYZ".toCharArray()) {
                    hasil.add(SoalHuruf.buat(c, false));
                }
            }
        }
        return hasil;
    }

    private void pilihGambar(Pertanyaan soal, KategoriBelajar kategori) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih gambar untuk " + namaSoal(soal));
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Gambar (*.png, *.jpg, *.jpeg, *.gif, *.bmp)",
                "png", "jpg", "jpeg", "gif", "bmp"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            String path = AsetGambar.simpan(chooser.getSelectedFile());
            soalService.simpanGambar(host.getSekolahId(), kategori,
                    soal.getKunciVisual(), path);
            Suara.klik();
            refresh();
        } catch (IOException ex) {
            host.error("Gambar belum bisa disimpan.\n" + ex.getMessage());
        } catch (ServiceException ex) {
            host.error(ex.getMessage());
        }
    }

    private void resetGambar(Pertanyaan soal, KategoriBelajar kategori) {
        if (!host.konfirmasi("Kembalikan gambar bawaan untuk " + namaSoal(soal) + "?")) {
            return;
        }
        try {
            soalService.hapusGambar(host.getSekolahId(), kategori, soal.getKunciVisual());
            Suara.klik();
            refresh();
        } catch (ServiceException ex) {
            host.error(ex.getMessage());
        }
    }

    private void tambahSoal() {
        DialogSoal dialog = new DialogSoal(javax.swing.SwingUtilities.getWindowAncestor(this),
                host.getSekolahId(), null);
        dialog.setVisible(true);
        SoalKustom baru = dialog.getSoal();
        if (baru == null) {
            return;
        }
        try {
            soalService.simpanSoal(baru);
            Suara.klik();
            refresh();
        } catch (ServiceException ex) {
            host.error(ex.getMessage());
        }
    }

    private void ubahSoal() {
        int baris = tabelSoal.getSelectedRow();
        if (baris < 0 || baris >= daftarSoal.size()) {
            host.info("Pilih dulu soal yang ingin diubah.");
            return;
        }
        SoalKustom soal = daftarSoal.get(baris);
        DialogSoal dialog = new DialogSoal(javax.swing.SwingUtilities.getWindowAncestor(this),
                host.getSekolahId(), soal);
        dialog.setVisible(true);
        if (dialog.getSoal() == null) {
            return;
        }
        try {
            soalService.simpanSoal(dialog.getSoal());
            Suara.klik();
            refresh();
        } catch (ServiceException ex) {
            host.error(ex.getMessage());
        }
    }

    private void hapusSoal() {
        int baris = tabelSoal.getSelectedRow();
        if (baris < 0 || baris >= daftarSoal.size()) {
            host.info("Pilih dulu soal yang ingin dihapus.");
            return;
        }
        SoalKustom soal = daftarSoal.get(baris);
        if (!host.konfirmasi("Hapus soal \"" + soal.getTeks() + "\"?")) {
            return;
        }
        try {
            soalService.hapusSoal(host.getSekolahId(), soal.getId());
            Suara.klik();
            refresh();
        } catch (ServiceException ex) {
            host.error(ex.getMessage());
        }
    }

    private void ubahStatus() {
        int baris = tabelSoal.getSelectedRow();
        if (baris < 0 || baris >= daftarSoal.size()) {
            host.info("Pilih dulu soal yang ingin diaktifkan atau dinonaktifkan.");
            return;
        }
        SoalKustom soal = daftarSoal.get(baris);
        soal.setAktif(!soal.isAktif());
        try {
            soalService.simpanSoal(soal);
            Suara.klik();
            refresh();
        } catch (ServiceException ex) {
            host.error(ex.getMessage());
        }
    }
}
