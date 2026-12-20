package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.Anak;
import com.mycompany.tkceria.util.Suara;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Beranda siswa: satu sapaan ramah dan dua kartu besar.
 *
 * <p>Anak TK cukup memilih "Ayo Main!" untuk mulai belajar atau "Bintangku"
 * untuk melihat bintang yang sudah dikumpulkan. Tombol keluar tetap ada di
 * sidebar supaya tidak mudah tersentuh.</p>
 */
public class HomeSiswaPanel extends AppPanel {

    private final JLabel lblSapaan = new JLabel(" ");
    private final JLabel lblAjak = new JLabel("Mau belajar apa hari ini?");
    private final Anak anak;

    public HomeSiswaPanel(MainFrame host) {
        super(host, new BorderLayout(0, 16));
        this.anak = host.getAnakSiswa();
        add(buatHero(), BorderLayout.NORTH);
        add(buatKartuAksi(), BorderLayout.CENTER);
    }

    private JPanel buatHero() {
        KartuPanel hero = new KartuPanel(Tema.KORAL_MUDA, new BorderLayout(14, 0));
        hero.setBorder(new EmptyBorder(16, 20, 16, 20));
        if (anak != null) {
            hero.add(new Avatar(anak.getNama().substring(0, 1).toUpperCase(),
                    anak.getWarnaAwt(), 64), BorderLayout.WEST);
        }
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new javax.swing.BoxLayout(teks, javax.swing.BoxLayout.Y_AXIS));
        lblSapaan.setFont(Tema.judul(24));
        lblSapaan.setForeground(Tema.TINTA);
        lblAjak.setFont(Tema.biasa(13));
        lblAjak.setForeground(Tema.TINTA_LEMBUT);
        teks.add(lblSapaan);
        teks.add(lblAjak);
        hero.add(teks, BorderLayout.CENTER);
        return hero;
    }

    private JPanel buatKartuAksi() {
        JPanel aksi = new JPanel(new GridLayout(1, 2, 20, 20));
        aksi.setOpaque(false);
        aksi.setBorder(new EmptyBorder(10, 40, 40, 40));

        KartuAksi main = new KartuAksi("Ayo Main!", "Pilih permainan seru", "\u25B6",
                Tema.KORAL_MUDA, Tema.KORAL, () -> {
                    Suara.klik();
                    host.navigasi("MULAI");
                });
        main.setPreferredSize(new Dimension(260, 200));

        KartuAksi bintang = new KartuAksi("Bintangku", "Lihat bintangmu", "\u2605",
                Tema.KUNING_MUDA, Tema.KUNING, () -> {
                    Suara.klik();
                    host.navigasi("PROGRES");
                });
        bintang.setPreferredSize(new Dimension(260, 200));

        aksi.add(main);
        aksi.add(bintang);

        JPanel pembungkus = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        pembungkus.setOpaque(false);
        aksi.setMaximumSize(new Dimension(820, 260));
        aksi.setPreferredSize(new Dimension(760, 240));
        pembungkus.add(aksi);
        return pembungkus;
    }

    @Override
    public void refresh() {
        if (anak != null) {
            lblSapaan.setText(Tema.sapaan() + ", " + anak.getNama() + "!");
        } else {
            lblSapaan.setText(Tema.sapaan() + "!");
        }
    }
}
