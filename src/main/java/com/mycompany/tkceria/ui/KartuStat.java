package com.mycompany.tkceria.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Kartu statistik kecil: judul, nilai besar, catatan, dan ikon bulat. */
public class KartuStat extends KartuPanel {

    private final JLabel lblNilai = new JLabel("-");
    private final JLabel lblCatatan = new JLabel(" ");
    private final JLabel lblJudul;

    public KartuStat(String judul, String ikon, Color latar, Color aksen, Color teksIkon) {
        super(latar, new BorderLayout(10, 0));
        setBorder(BorderFactory.createEmptyBorder(13, 16, 12, 14));
        setPreferredSize(new Dimension(200, 100));
        lblJudul = new JLabel(judul);
        lblJudul.setFont(Tema.tebal(11));
        lblJudul.setForeground(Tema.TINTA_LEMBUT);
        lblNilai.setFont(Tema.judul(26));
        lblNilai.setForeground(Tema.TINTA);
        lblCatatan.setFont(Tema.biasa(10));
        lblCatatan.setForeground(Tema.TINTA_LEMBUT);

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        lblJudul.setAlignmentX(LEFT_ALIGNMENT);
        lblNilai.setAlignmentX(LEFT_ALIGNMENT);
        lblCatatan.setAlignmentX(LEFT_ALIGNMENT);
        teks.add(lblJudul);
        teks.add(javax.swing.Box.createVerticalStrut(1));
        teks.add(lblNilai);
        teks.add(lblCatatan);
        add(teks, BorderLayout.CENTER);
        add(new IkonBulat(ikon, aksen, teksIkon, 42), BorderLayout.EAST);
    }

    public void setNilai(String nilai) {
        lblNilai.setText(nilai);
        revalidate();
    }

    public void setCatatan(String catatan) {
        lblCatatan.setText(catatan == null ? " " : catatan);
        revalidate();
    }
}
