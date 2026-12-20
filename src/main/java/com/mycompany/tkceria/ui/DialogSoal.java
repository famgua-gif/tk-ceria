package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.model.SoalKustom;
import com.mycompany.tkceria.util.AsetGambar;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Form tambah dan ubah soal buatan guru. */
public class DialogSoal extends JDialog {

    private final JComboBox<String> cmbKategori = new JComboBox<>();
    private final JTextField txtTeks = new JTextField();
    private final JTextField[] txtPilihan = new JTextField[SoalKustom.JUMLAH_PILIHAN];
    private final JRadioButton[] radioBenar = new JRadioButton[SoalKustom.JUMLAH_PILIHAN];
    private final JTextField txtFakta = new JTextField();
    private final JLabel lblGambar = new JLabel("Belum ada gambar.");
    private final JLabel lblError = new JLabel(" ");

    private final int sekolahId;
    private final SoalKustom asli;
    private SoalKustom hasil;
    private String gambarPath;

    public DialogSoal(java.awt.Window induk, int sekolahId, SoalKustom soal) {
        super(induk, soal == null || soal.isBaru() ? "Tambah Soal" : "Ubah Soal",
                ModalityType.APPLICATION_MODAL);
        this.sekolahId = Math.max(1, sekolahId);
        this.asli = soal;
        this.gambarPath = soal == null ? "" : soal.getGambar();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setContentPane(buatIsi());
        isiForm();
        pack();
        setMinimumSize(new Dimension(520, 570));
        setLocationRelativeTo(induk);
    }

    private JPanel buatIsi() {
        JPanel akar = new JPanel(new BorderLayout());
        akar.setBackground(Color.WHITE);

        JPanel isi = new JPanel(new GridBagLayout());
        isi.setOpaque(false);
        isi.setBorder(new EmptyBorder(18, 22, 8, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 4, 0);

        isi.add(label("Kategori"), g);
        g.gridy++;
        for (KategoriBelajar k : KategoriBelajar.values()) {
            cmbKategori.addItem(k.getLabel());
        }
        Tema.gayaCombo(cmbKategori);
        isi.add(cmbKategori, g);

        g.gridy++;
        g.insets = new Insets(10, 0, 4, 0);
        isi.add(label("Pertanyaan"), g);
        g.gridy++;
        Tema.gayaField(txtTeks);
        isi.add(txtTeks, g);

        g.gridy++;
        g.insets = new Insets(12, 0, 4, 0);
        isi.add(label("Empat pilihan jawaban (tandai yang benar)"), g);
        g.gridy++;
        JPanel pilihan = new JPanel(new GridBagLayout());
        pilihan.setOpaque(false);
        ButtonGroup grup = new ButtonGroup();
        for (int i = 0; i < SoalKustom.JUMLAH_PILIHAN; i++) {
            GridBagConstraints gp = new GridBagConstraints();
            gp.gridx = 0;
            gp.gridy = i;
            gp.insets = new Insets(2, 0, 2, 6);
            radioBenar[i] = new JRadioButton();
            radioBenar[i].setOpaque(false);
            radioBenar[i].setFont(Tema.biasa(11));
            grup.add(radioBenar[i]);
            pilihan.add(radioBenar[i], gp);

            gp.gridx = 1;
            gp.weightx = 1;
            gp.fill = GridBagConstraints.HORIZONTAL;
            gp.insets = new Insets(2, 0, 2, 0);
            txtPilihan[i] = new JTextField();
            Tema.gayaField(txtPilihan[i]);
            txtPilihan[i].setPreferredSize(new Dimension(300, 34));
            pilihan.add(txtPilihan[i], gp);
        }
        isi.add(pilihan, g);

        g.gridy++;
        g.insets = new Insets(10, 0, 4, 0);
        isi.add(label("Fakta seru (muncul setelah anak menjawab)"), g);
        g.gridy++;
        Tema.gayaField(txtFakta);
        isi.add(txtFakta, g);

        g.gridy++;
        g.insets = new Insets(10, 0, 2, 0);
        isi.add(label("Gambar soal (opsional)"), g);
        g.gridy++;
        JPanel barisGambar = new JPanel(new BorderLayout(8, 0));
        barisGambar.setOpaque(false);
        lblGambar.setFont(Tema.biasa(10));
        lblGambar.setForeground(Tema.TINTA_LEMBUT);
        barisGambar.add(lblGambar, BorderLayout.CENTER);
        TombolBulat pilih = new TombolBulat("Pilih Gambar", Color.WHITE, Tema.TEAL);
        pilih.setGayaGaris(true);
        pilih.setWarnaGaris(Tema.GARIS);
        pilih.setFont(Tema.tebal(10));
        pilih.setPreferredSize(new Dimension(116, 32));
        pilih.addActionListener(e -> pilihGambar());
        barisGambar.add(pilih, BorderLayout.EAST);
        isi.add(barisGambar, g);

        g.gridy++;
        g.insets = new Insets(2, 0, 0, 0);
        TombolBulat hapusGambar = new TombolBulat("Hapus Gambar", Color.WHITE, Tema.MERAH);
        hapusGambar.setGayaGaris(true);
        hapusGambar.setWarnaGaris(Tema.GARIS);
        hapusGambar.setFont(Tema.tebal(10));
        hapusGambar.setPreferredSize(new Dimension(116, 30));
        hapusGambar.addActionListener(e -> {
            gambarPath = "";
            perbaruiLabelGambar();
        });
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        kiri.setOpaque(false);
        kiri.add(hapusGambar);
        isi.add(kiri, g);

        JScrollPane scroll = new JScrollPane(isi);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        akar.add(scroll, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout(10, 0));
        bawah.setBackground(Color.WHITE);
        bawah.setBorder(new EmptyBorder(6, 22, 16, 22));
        lblError.setFont(Tema.biasa(10));
        lblError.setForeground(Tema.MERAH);
        bawah.add(lblError, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        TombolBulat batal = new TombolBulat("Batal", Color.WHITE, Tema.TINTA);
        batal.setGayaGaris(true);
        batal.setWarnaGaris(Tema.GARIS);
        batal.setFont(Tema.tebal(11));
        batal.setPreferredSize(new Dimension(84, 34));
        batal.addActionListener(e -> dispose());
        tombol.add(batal);
        TombolBulat simpan = new TombolBulat("Simpan Soal", Tema.TEAL, Color.WHITE);
        simpan.setFont(Tema.tebal(11));
        simpan.setPreferredSize(new Dimension(122, 34));
        simpan.addActionListener(e -> simpan());
        tombol.add(simpan);
        bawah.add(tombol, BorderLayout.EAST);
        akar.add(bawah, BorderLayout.SOUTH);
        return akar;
    }

    private JLabel label(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(Tema.tebal(11));
        label.setForeground(Tema.TINTA);
        return label;
    }

    private void isiForm() {
        cmbKategori.setSelectedIndex(asli == null ? 0 : asli.getKategori().ordinal());
        if (asli == null) {
            perbaruiLabelGambar();
            return;
        }
        txtTeks.setText(asli.getTeks());
        List<String> pilihan = asli.getPilihan();
        for (int i = 0; i < SoalKustom.JUMLAH_PILIHAN; i++) {
            txtPilihan[i].setText(i < pilihan.size() ? pilihan.get(i) : "");
            if (i < pilihan.size() && pilihan.get(i).equals(asli.getJawaban())) {
                radioBenar[i].setSelected(true);
            }
        }
        txtFakta.setText(asli.getFakta());
        perbaruiLabelGambar();
    }

    private void perbaruiLabelGambar() {
        lblGambar.setText(gambarPath.isBlank()
                ? "Belum ada gambar."
                : "Gambar: " + new File(gambarPath).getName());
    }

    private void pilihGambar() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih gambar soal");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Gambar (*.png, *.jpg, *.jpeg, *.gif, *.bmp)",
                "png", "jpg", "jpeg", "gif", "bmp"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            gambarPath = AsetGambar.simpan(chooser.getSelectedFile());
            perbaruiLabelGambar();
            lblError.setText(" ");
        } catch (IOException ex) {
            lblError.setText(ex.getMessage());
        }
    }

    private void simpan() {
        int indeksBenar = -1;
        for (int i = 0; i < radioBenar.length; i++) {
            if (radioBenar[i].isSelected()) {
                indeksBenar = i;
            }
        }
        if (indeksBenar < 0) {
            lblError.setText("Tandai salah satu pilihan sebagai jawaban benar.");
            return;
        }
        List<String> pilihan = new ArrayList<>();
        for (JTextField field : txtPilihan) {
            pilihan.add(field.getText().trim());
        }
        KategoriBelajar kategori = KategoriBelajar.values()[Math.max(0,
                cmbKategori.getSelectedIndex())];
        try {
            if (asli == null) {
                hasil = new SoalKustom(sekolahId, kategori, txtTeks.getText(), pilihan,
                        pilihan.get(indeksBenar), txtFakta.getText(), gambarPath);
            } else {
                hasil = new SoalKustom(asli.getId(), sekolahId, kategori,
                        txtTeks.getText(), pilihan, pilihan.get(indeksBenar),
                        txtFakta.getText(), gambarPath, asli.isAktif(), asli.getDibuat());
                hasil.validasi();
            }
        } catch (RuntimeException ex) {
            lblError.setText(ex.getMessage());
            return;
        }
        dispose();
    }

    /** Soal hasil isian, atau null bila form dibatalkan. */
    public SoalKustom getSoal() {
        return hasil;
    }
}
