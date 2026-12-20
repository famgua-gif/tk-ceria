package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.Anak;
import com.mycompany.tkceria.service.PembelajaranService;
import com.mycompany.tkceria.util.ServiceException;
import com.mycompany.tkceria.util.Suara;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

/** Halaman memilih anak sebelum bermain. */
public class PilihAnakPanel extends AppPanel {

    private static final Color[] WARNA_KARTU = {
        new Color(0xFFE9EC), new Color(0xE4F6FF), new Color(0xF0E8FF),
        new Color(0xE5F8EF), new Color(0xFFF4D6), new Color(0xFFECE1)
    };

    private final JPanel grid = new JPanel(new GridLayout(0, 3, 16, 16));
    private final JPanel bungkus = new JPanel(new BorderLayout());
    private final JScrollPane scroll;
    private final JLabel lblJumlah = new JLabel(" ");
    private final PembelajaranService layanan = new PembelajaranService();

    public PilihAnakPanel(MainFrame host) {
        super(host);
        grid.setOpaque(false);
        bungkus.setOpaque(false);
        bungkus.add(grid, BorderLayout.NORTH);
        scroll = Tema.scroll(bungkus);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));

        add(buatHeader(), BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel judul = new JLabel("Siapa yang akan bermain hari ini?");
        judul.setFont(Tema.judul(21));
        judul.setForeground(Tema.TINTA);
        JLabel sub = new JLabel("Pilih nama anak, lalu temani mereka memilih permainan.");
        sub.setFont(Tema.biasa(11));
        sub.setForeground(Tema.TINTA_LEMBUT);
        teks.add(judul);
        teks.add(sub);
        header.add(teks, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        KartuPanel jumlah = new KartuPanel(Tema.KREM);
        jumlah.setBorder(new EmptyBorder(8, 12, 8, 12));
        lblJumlah.setFont(Tema.tebal(10));
        lblJumlah.setForeground(Tema.TINTA_LEMBUT);
        jumlah.add(lblJumlah);
        kanan.add(jumlah);
        TombolBulat kelola = new TombolBulat("Kelola Data Anak", Color.WHITE, Tema.TINTA);
        kelola.setGayaGaris(true);
        kelola.setWarnaGaris(Tema.GARIS);
        kelola.setFont(Tema.tebal(11));
        kelola.setPreferredSize(new Dimension(148, 36));
        kelola.addActionListener(e -> host.navigasi("ANAK"));
        kanan.add(kelola);
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    @Override
    public void refresh() {
        List<Anak> daftar;
        try {
            daftar = layanan.anakSemua(host.getSekolahId());
        } catch (ServiceException ex) {
            host.error("Data anak belum bisa dimuat.\n" + ex.getMessage());
            return;
        }
        lblJumlah.setText(daftar.size() + " anak");
        grid.removeAll();
        if (daftar.isEmpty()) {
            grid.setLayout(new GridLayout(1, 1, 0, 0));
            grid.add(buatKosong());
            grid.revalidate();
            grid.repaint();
            return;
        }
        grid.setLayout(new GridLayout(0, 3, 16, 16));
        for (int i = 0; i < daftar.size(); i++) {
            grid.add(buatKartu(daftar.get(i), i));
        }
        grid.revalidate();
        grid.repaint();
        javax.swing.SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
    }

    private JPanel buatKartu(Anak anak, int indeks) {
        Color latar = WARNA_KARTU[indeks % WARNA_KARTU.length];
        KartuKlik kartu = new KartuKlik(latar, () -> {
            Suara.klik();
            host.showMenuGame(anak);
        });
        kartu.setAksen(anak.getWarnaAwt());
        kartu.setBorder(new EmptyBorder(16, 18, 14, 18));
        kartu.setPreferredSize(new Dimension(290, 168));

        JPanel atas = new JPanel(new BorderLayout(12, 0));
        atas.setOpaque(false);
        atas.add(new Avatar(anak, 58), BorderLayout.WEST);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel nama = new JLabel(anak.getNama());
        nama.setFont(Tema.tebal(16));
        nama.setForeground(Tema.TINTA);
        JLabel meta = new JLabel(anak.getUsia() + " tahun  \u2022  " + anak.getKelas());
        meta.setFont(Tema.biasa(10));
        meta.setForeground(Tema.TINTA_LEMBUT);
        teks.add(nama);
        teks.add(meta);
        atas.add(teks, BorderLayout.CENTER);
        kartu.add(atas, BorderLayout.NORTH);

        JLabel ajakan = new JLabel(anak.getTotalSesi() == 0
                ? "Belum pernah bermain. Yuk mulai!"
                : "Terakhir belajar: " + anak.getTotalSesi() + " sesi");
        ajakan.setFont(Tema.biasa(10));
        ajakan.setForeground(Tema.TINTA_LEMBUT);
        kartu.add(ajakan, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        JLabel bintang = new JLabel("\u2605 " + anak.getTotalBintang() + " bintang");
        bintang.setFont(Tema.simbol(11));
        bintang.setForeground(new Color(0xB07A00));
        bawah.add(bintang, BorderLayout.WEST);
        JLabel mulai = new JLabel("Mulai bermain  \u2192");
        mulai.setFont(Tema.simbol(11));
        mulai.setForeground(anak.getWarnaAwt());
        bawah.add(mulai, BorderLayout.EAST);
        kartu.add(bawah, BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel buatKosong() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(0, 10));
        kartu.setBorder(new EmptyBorder(28, 28, 28, 28));
        kartu.setPreferredSize(new Dimension(400, 220));
        JPanel tengah = new JPanel();
        tengah.setOpaque(false);
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        JLabel judul = new JLabel("Belum ada anak terdaftar", JLabel.CENTER);
        judul.setFont(Tema.judul(19));
        judul.setForeground(Tema.TINTA);
        judul.setAlignmentX(CENTER_ALIGNMENT);
        JLabel sub = new JLabel("Tambahkan profil anak terlebih dahulu.", JLabel.CENTER);
        sub.setFont(Tema.biasa(11));
        sub.setForeground(Tema.TINTA_LEMBUT);
        sub.setAlignmentX(CENTER_ALIGNMENT);
        tengah.add(Box.createVerticalGlue());
        tengah.add(judul);
        tengah.add(Box.createVerticalStrut(4));
        tengah.add(sub);
        tengah.add(Box.createVerticalStrut(14));
        TombolBulat tambah = new TombolBulat("Tambah Anak", Tema.TEAL, Color.WHITE);
        tambah.setAlignmentX(CENTER_ALIGNMENT);
        tambah.setPreferredSize(new Dimension(140, 38));
        tambah.addActionListener(e -> host.navigasi("ANAK"));
        tengah.add(tambah);
        tengah.add(Box.createVerticalGlue());
        kartu.add(tengah, BorderLayout.CENTER);
        return kartu;
    }
}
