package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.Anak;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Halaman bintang siswa yang sangat sederhana untuk anak TK usia 3-6 tahun.
 *
 * <p>Hanya menampilkan jumlah bintang dan sesi bermain dalam dua kartu besar,
 * tanpa grafik atau peringkat yang rumit.</p>
 */
public class DashboardSiswaPanel extends AppPanel {

    private final KartuStat statBintang = new KartuStat("Bintangku", "\u2605", Tema.KUNING_MUDA,
            Tema.KUNING, Color.WHITE);
    private final KartuStat statSesi = new KartuStat("Sudah Bermain", "\u25B6", Tema.BIRU_MUDA,
            Tema.BIRU, Color.WHITE);
    private final JLabel lblSapaan = new JLabel(" ");

    public DashboardSiswaPanel(MainFrame host) {
        super(host);
        setLayout(new BorderLayout(0, 12));

        add(buatHero(), BorderLayout.NORTH);

        JPanel tengah = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 16));
        tengah.setOpaque(false);
        statBintang.setPreferredSize(new Dimension(200, 96));
        statSesi.setPreferredSize(new Dimension(200, 96));
        tengah.add(statBintang);
        tengah.add(statSesi);

        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.setOpaque(false);
        isi.add(tengah, BorderLayout.CENTER);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 6));
        bawah.setOpaque(false);
        TombolBulat main = new TombolBulat("Ayo Main Lagi!", Tema.KORAL, Color.WHITE);
        main.setPreferredSize(new Dimension(200, 46));
        main.setFont(Tema.judul(14));
        main.addActionListener(e -> host.navigasi("MULAI"));
        bawah.add(main);
        isi.add(bawah, BorderLayout.SOUTH);
        add(isi, BorderLayout.CENTER);
    }

    private JPanel buatHero() {
        JPanel hero = new JPanel(new BorderLayout());
        hero.setOpaque(false);
        hero.setPreferredSize(new Dimension(Integer.MAX_VALUE, 50));

        lblSapaan.setFont(Tema.judul(16));
        lblSapaan.setForeground(Tema.TINTA);
        hero.add(lblSapaan, BorderLayout.CENTER);

        return hero;
    }

    @Override
    public void refresh() {
        Anak anak = host.getAnakSiswa();
        if (anak == null) {
            lblSapaan.setText(Tema.sapaan() + "!");
            statBintang.setNilai("0");
            statSesi.setNilai("0");
            return;
        }

        lblSapaan.setText(Tema.sapaan() + ", " + anak.getNama() + "!");
        statBintang.setNilai(String.valueOf(anak.getTotalBintang()));
        statSesi.setNilai(String.valueOf(anak.getTotalSesi()));
    }
}
