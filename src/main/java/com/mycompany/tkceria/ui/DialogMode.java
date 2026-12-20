package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.KategoriBelajar;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Dialog kecil untuk memilih cara bermain pada satu kategori.
 *
 * <p>Ada dua pilihan besar: kuis bergambar dengan jawaban A/B/C/D, atau tebak
 * kata dengan mengisi huruf yang hilang. Dialog dibuat besar dan berwarna agar
 * anak TK mudah memilih.</p>
 */
final class DialogMode {

    enum Mode { KUIS, KATA }

    private DialogMode() {
    }

    /** Mengembalikan mode yang dipilih, atau {@code null} bila dibatalkan. */
    static Mode pilih(Component induk, KategoriBelajar kategori) {
        Window owner = SwingUtilities.getWindowAncestor(induk);
        JDialog dialog = new JDialog(owner, "Pilih Cara Bermain",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        final Mode[] hasil = {null};

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setBackground(Tema.KREM);
        isi.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel judul = new JLabel("Mau main " + kategori.getLabel() + " bagaimana?");
        judul.setFont(Tema.judul(21));
        judul.setForeground(Tema.TINTA);
        JLabel sub = new JLabel("Pilih satu cara bermain di bawah ini.");
        sub.setFont(Tema.biasa(11));
        sub.setForeground(Tema.TINTA_LEMBUT);
        header.add(judul);
        header.add(Box.createVerticalStrut(2));
        header.add(sub);
        isi.add(header, BorderLayout.NORTH);

        KartuKlik kuis = kartu(Tema.BIRU_MUDA, Tema.BIRU,
                "Kuis Bergambar",
                "Lihat gambar, lalu pilih satu jawaban dari empat pilihan.",
                "Pilih jawaban \u2192", () -> {
                    hasil[0] = Mode.KUIS;
                    dialog.dispose();
                });

        KartuKlik kata = kartu(kategori.getWarnaMuda(), kategori.getWarna(),
                "Tebak Kata",
                "Lihat gambar, lalu isi huruf yang hilang. Contoh: K _ _ _ _ _.",
                "Isi huruf \u2192", () -> {
                    hasil[0] = Mode.KATA;
                    dialog.dispose();
                });

        JPanel grid = new JPanel(new GridLayout(1, 2, 14, 0));
        grid.setOpaque(false);
        grid.add(kuis);
        grid.add(kata);
        isi.add(grid, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bawah.setOpaque(false);
        TombolBulat batal = new TombolBulat("Batal", Color.WHITE, Tema.TINTA);
        batal.setGayaGaris(true);
        batal.setWarnaGaris(Tema.GARIS);
        batal.setFont(Tema.tebal(11));
        batal.setPreferredSize(new Dimension(84, 34));
        batal.addActionListener(e -> dialog.dispose());
        bawah.add(batal);
        isi.add(bawah, BorderLayout.SOUTH);

        dialog.setContentPane(isi);
        dialog.pack();
        dialog.setLocationRelativeTo(induk);
        dialog.setVisible(true);
        return hasil[0];
    }

    private static KartuKlik kartu(Color latar, Color aksen, String judul,
            String deskripsi, String aksi, Runnable aksiKlik) {
        KartuKlik kartu = new KartuKlik(latar, aksiKlik);
        kartu.setAksen(aksen);
        kartu.setBorder(new EmptyBorder(16, 18, 16, 18));
        kartu.setPreferredSize(new Dimension(268, 196));
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(Tema.judul(19));
        lblJudul.setForeground(Tema.TINTA);
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDesk = new JLabel("<html><body style='width:200px'>"
                + deskripsi + "</body></html>");
        lblDesk.setFont(Tema.biasa(11));
        lblDesk.setForeground(Tema.TINTA_LEMBUT);
        lblDesk.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblAksi = new JLabel(aksi);
        lblAksi.setFont(Tema.simbol(12));
        lblAksi.setForeground(aksen);
        lblAksi.setAlignmentX(Component.LEFT_ALIGNMENT);

        kartu.add(Box.createVerticalGlue());
        kartu.add(lblJudul);
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(lblDesk);
        kartu.add(Box.createVerticalStrut(10));
        kartu.add(lblAksi);
        kartu.add(Box.createVerticalGlue());
        return kartu;
    }
}
