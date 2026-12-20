package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.Anak;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.util.Suara;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.border.EmptyBorder;

/** Pilih permainan untuk anak usia 3-6 tahun.
 *
 * <p>Hanya menampilkan 4 kategori dengan gambar besar.
 * Anak klik gambar untuk memulai. Tidak ada teks panjang atau
 * statistik yang membingungkan. */
public class MenuGamePanel extends JPanel {

    private final MainFrame host;
    private final Anak anak;

    public MenuGamePanel(MainFrame host, Anak anak) {
        this.host = host;
        this.anak = anak;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        add(buatHeader(), BorderLayout.NORTH);
        add(buatGrid(), BorderLayout.CENTER);
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        JLabel judul = new JLabel("Pilih Permainan");
        judul.setFont(Tema.judul(20));
        judul.setForeground(Tema.TINTA);
        JLabel ajak = new JLabel("Klik gambar yang kamu suka, ya!");
        ajak.setFont(Tema.biasa(11));
        ajak.setForeground(Tema.TINTA_LEMBUT);
        kiri.add(judul);
        kiri.add(ajak);
        header.add(kiri, BorderLayout.CENTER);

        TombolBulat kembali = new TombolBulat("Kembali", Tema.TEAL, Color.WHITE);
        kembali.setPreferredSize(new Dimension(104, 36));
        kembali.addActionListener(e -> {
            if (host.isModeSiswa()) {
                host.navigasi("DASHBOARD");
            } else {
                host.kembaliKePilihAnak();
            }
        });
        header.add(kembali, BorderLayout.EAST);
        return header;
    }

    private JPanel buatGrid() {
        JPanel grid = new JPanel(new GridLayout(2, 2, 16, 16));
        grid.setOpaque(false);

        // 4 kategori dengan gambar saja, teks minimal
        for (KategoriBelajar kategori : KategoriBelajar.values()) {
            KartuKlik kartu = new KartuKlik(kategori.getWarnaMuda(),
                    () -> {
                Suara.klik();
                DialogMode.Mode mode = DialogMode.pilih(this, kategori);
                if (mode == DialogMode.Mode.KATA) {
                    host.showKata(anak, kategori);
                } else if (mode == DialogMode.Mode.KUIS) {
                    host.showGame(anak, kategori);
                }
            });
            kartu.setBorder(new EmptyBorder(16, 14, 16, 14));
            kartu.setPreferredSize(new Dimension(300, 180));

            // Hanya gambar di kiri, teks di kanan kecil
            JLabel ikon = new JLabel();
            var gambar = Tema.ikon(kategori.getIkon(), 80, 80);
            if (gambar != null) {
                ikon.setIcon(new javax.swing.ImageIcon(gambar));
            }
            ikon.setPreferredSize(new Dimension(80, 80));
            ikon.setHorizontalAlignment(JLabel.CENTER);
            kartu.add(ikon, BorderLayout.WEST);

            JPanel teks = new JPanel();
            teks.setOpaque(false);
            teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
            teks.setBorder(new EmptyBorder(6, 4, 2, 4));

            JLabel nama = new JLabel(kategori.getLabel());
            nama.setFont(Tema.judul(18));
            nama.setForeground(Tema.TINTA);
            teks.add(nama);

            JLabel ket = new JLabel("Ayo main!");
            ket.setFont(Tema.biasa(10));
            ket.setForeground(Tema.TINTA_LEMBUT);
            teks.add(ket);

            kartu.add(teks, BorderLayout.CENTER);
            grid.add(kartu);
        }
        return grid;
    }
}