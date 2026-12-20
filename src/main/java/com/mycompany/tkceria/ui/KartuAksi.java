package com.mycompany.tkceria.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Kartu aksi besar untuk halaman siswa.
 *
 * <p>Satu kartu berisi satu pekerjaan saja: main, lihat progres, lihat
 * peringkat, atau keluar. Ikon besar dan warna berbeda membuat anak TK tidak
 * perlu membaca menu panjang.</p>
 */
public class KartuAksi extends KartuKlik {

    private final JLabel lblJudul = new JLabel();
    private final JLabel lblKeterangan = new JLabel();

    public KartuAksi(String judul, String keterangan, String ikon, Color latar,
            Color aksen, Runnable aksi) {
        super(latar, aksi);
        setAksen(aksen);
        setRadius(24);
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setPreferredSize(new Dimension(160, 132));
        setMinimumSize(new Dimension(130, 118));

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        IkonBulat bulat = new IkonBulat(ikon, aksen, Color.WHITE, 46);
        bulat.setAlignmentX(CENTER_ALIGNMENT);
        isi.add(bulat);
        isi.add(Box.createVerticalStrut(6));

        lblJudul.setText(judul);
        lblJudul.setFont(Tema.judul(16));
        lblJudul.setForeground(Tema.TINTA);
        lblJudul.setAlignmentX(CENTER_ALIGNMENT);
        isi.add(lblJudul);
        isi.add(Box.createVerticalStrut(1));

        lblKeterangan.setText(keterangan);
        lblKeterangan.setFont(Tema.biasa(9));
        lblKeterangan.setForeground(Tema.TINTA_LEMBUT);
        lblKeterangan.setAlignmentX(CENTER_ALIGNMENT);
        isi.add(lblKeterangan);

        JPanel pembungkus = new JPanel(new BorderLayout());
        pembungkus.setOpaque(false);
        pembungkus.add(isi, BorderLayout.CENTER);
        add(pembungkus, BorderLayout.CENTER);
    }

    public void setJudul(String judul) {
        lblJudul.setText(judul);
    }

    public void setKeterangan(String keterangan) {
        lblKeterangan.setText(keterangan);
    }
}
