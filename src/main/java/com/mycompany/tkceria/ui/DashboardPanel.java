package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.HasilBelajar;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.model.RekapKategori;
import com.mycompany.tkceria.model.RingkasanHasil;
import com.mycompany.tkceria.service.PembelajaranService;
import com.mycompany.tkceria.util.ServiceException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Halaman ringkasan untuk guru. */
public class DashboardPanel extends AppPanel {

    private final KartuStat statAnak = new KartuStat("Anak Terdaftar", "A", Tema.KREM, Tema.TEAL, Color.WHITE);
    private final KartuStat statSesi = new KartuStat("Sesi Bermain", "\u25B6", Tema.BIRU_MUDA, Tema.BIRU, Color.WHITE);
    private final KartuStat statNilai = new KartuStat("Rata-rata Nilai", "%", Tema.HIJAU_MUDA, Tema.HIJAU, Color.WHITE);
    private final KartuStat statBintang = new KartuStat("Bintang Terkumpul", "\u2605", Tema.KUNING_MUDA, Tema.KUNING, Color.WHITE);
    private final GrafikKategori grafik = new GrafikKategori();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Waktu", "Anak", "Kategori", "Skor", "Nilai"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JLabel lblKosong = new JLabel("Belum ada aktivitas belajar.", JLabel.CENTER);
    private final DateTimeFormatter format = DateTimeFormatter.ofPattern(
            "dd MMM, HH:mm", Tema.localeId());
    private final PembelajaranService layanan = new PembelajaranService();

    public DashboardPanel(MainFrame host) {
        super(host);
        add(buatHero(), BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setOpaque(false);

        JPanel statistik = new JPanel(new GridLayout(1, 4, 14, 0));
        statistik.setOpaque(false);
        statistik.add(statAnak);
        statistik.add(statSesi);
        statistik.add(statNilai);
        statistik.add(statBintang);
        isi.add(statistik, BorderLayout.NORTH);

        JPanel bawah = new JPanel(new GridBagLayout());
        bawah.setOpaque(false);
        GridBagConstraints kiri = new GridBagConstraints();
        kiri.gridx = 0;
        kiri.gridy = 0;
        kiri.weightx = 0.42;
        kiri.weighty = 1;
        kiri.fill = GridBagConstraints.BOTH;
        kiri.insets = new Insets(0, 0, 0, 14);
        bawah.add(buatKartuGrafik(), kiri);

        GridBagConstraints kanan = new GridBagConstraints();
        kanan.gridx = 1;
        kanan.gridy = 0;
        kanan.weightx = 0.58;
        kanan.weighty = 1;
        kanan.fill = GridBagConstraints.BOTH;
        bawah.add(buatKartuAktivitas(), kanan);

        isi.add(bawah, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
    }

    private JPanel buatHero() {
        KartuPanel hero = new KartuPanel(Tema.TEAL_MUDA, new BorderLayout(14, 0));
        hero.setBorder(new EmptyBorder(14, 20, 14, 18));
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new javax.swing.BoxLayout(teks, javax.swing.BoxLayout.Y_AXIS));
        String nama = host.getPengguna() == null ? "Bu Guru" : host.getPengguna().getNama();
        JLabel sapaan = new JLabel(Tema.sapaan() + ", " + nama + "!");
        sapaan.setFont(Tema.judul(21));
        sapaan.setForeground(Tema.TINTA);
        JLabel sub = new JLabel(Tema.tanggalIndo()
                + "  \u2022  Siap menemani anak belajar hari ini?");
        sub.setFont(Tema.biasa(11));
        sub.setForeground(Tema.TINTA_LEMBUT);
        teks.add(sapaan);
        teks.add(sub);
        hero.add(teks, BorderLayout.CENTER);

        TombolBulat mulai = new TombolBulat("Mulai Bermain", Tema.TEAL, Color.WHITE);
        mulai.setPreferredSize(new Dimension(142, 38));
        mulai.addActionListener(e -> host.navigasi("MULAI"));
        hero.add(mulai, BorderLayout.EAST);
        return hero;
    }

    private JPanel buatKartuGrafik() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(0, 8));
        kartu.setBorder(new EmptyBorder(16, 18, 14, 18));
        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new javax.swing.BoxLayout(judul, javax.swing.BoxLayout.Y_AXIS));
        JLabel t = new JLabel("Kemampuan per Kategori");
        t.setFont(Tema.tebal(15));
        t.setForeground(Tema.TINTA);
        JLabel s = new JLabel("Rata-rata jawaban benar dari seluruh sesi.");
        s.setFont(Tema.biasa(10));
        s.setForeground(Tema.TINTA_LEMBUT);
        judul.add(t);
        judul.add(s);
        kartu.add(judul, BorderLayout.NORTH);
        grafik.setPreferredSize(new Dimension(320, 240));
        kartu.add(grafik, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel buatKartuAktivitas() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(0, 6));
        kartu.setBorder(new EmptyBorder(16, 18, 12, 18));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new javax.swing.BoxLayout(teks, javax.swing.BoxLayout.Y_AXIS));
        JLabel t = new JLabel("Aktivitas Terbaru");
        t.setFont(Tema.tebal(15));
        t.setForeground(Tema.TINTA);
        JLabel s = new JLabel("Sesi belajar yang baru saja diselesaikan.");
        s.setFont(Tema.biasa(10));
        s.setForeground(Tema.TINTA_LEMBUT);
        teks.add(t);
        teks.add(s);
        header.add(teks, BorderLayout.WEST);
        TombolBulat semua = new TombolBulat("Lihat semua", Color.WHITE, Tema.TEAL);
        semua.setGayaGaris(true);
        semua.setWarnaGaris(Tema.GARIS);
        semua.setFont(Tema.tebal(10));
        semua.setPreferredSize(new Dimension(100, 30));
        semua.addActionListener(e -> host.navigasi("PROGRES"));
        header.add(semua, BorderLayout.EAST);
        kartu.add(header, BorderLayout.NORTH);

        Tema.gayaTabel(tabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(120);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(120);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(90);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(60);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(60);
        DefaultTableCellRenderer nilai = new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value,
                        isSelected, false, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    try {
                        double angka = Double.parseDouble(value.toString().replace("%", ""));
                        setForeground(Tema.warnaAkurasi(angka));
                    } catch (NumberFormatException ex) {
                        setForeground(Tema.TINTA);
                    }
                }
                setFont(Tema.tebal(12));
                return c;
            }
        };
        tabel.getColumnModel().getColumn(4).setCellRenderer(nilai);
        kartu.add(Tema.scroll(tabel), BorderLayout.CENTER);

        lblKosong.setFont(Tema.biasa(11));
        lblKosong.setForeground(Tema.TINTA_LEMBUT);
        lblKosong.setBorder(new EmptyBorder(4, 0, 2, 0));
        kartu.add(lblKosong, BorderLayout.SOUTH);
        return kartu;
    }

    @Override
    public void refresh() {
        try {
            RingkasanHasil ringkasan = layanan.ringkasan(host.getSekolahId());
            List<RekapKategori> rekap = layanan.rekapKategori(host.getSekolahId());
            List<HasilBelajar> terbaru = layanan.hasilTerbaru(host.getSekolahId(), 8);
            statAnak.setNilai(String.valueOf(layanan.jumlahAnak(host.getSekolahId())));
            statAnak.setCatatan(ringkasan.getAnakAktif() + " sudah pernah bermain");
            statSesi.setNilai(String.valueOf(ringkasan.getSesi()));
            statSesi.setCatatan("dari empat kategori");
            statNilai.setNilai(Tema.persen(ringkasan.getAkurasi()));
            statNilai.setCatatan("akurasi seluruh sesi");
            statBintang.setNilai(String.valueOf(ringkasan.getBintang()));
            statBintang.setCatatan("terus kumpulkan bintang");

            Map<KategoriBelajar, GrafikKategori.Bar> data = new EnumMap<>(KategoriBelajar.class);
            for (KategoriBelajar k : KategoriBelajar.values()) {
                data.put(k, new GrafikKategori.Bar(0, 0));
            }
            for (RekapKategori r : rekap) {
                data.put(r.getKategori(), new GrafikKategori.Bar(r.getAkurasi(), r.getSesi()));
            }
            grafik.setData(data);

            model.setRowCount(0);
            int batas = Math.min(6, terbaru.size());
            for (int i = 0; i < batas; i++) {
                HasilBelajar h = terbaru.get(i);
                model.addRow(new Object[]{
                    h.getWaktu().format(format),
                    h.getAnak().getNama(),
                    h.getKategori().getLabel(),
                    h.getSkorTampil(),
                    h.getAkurasiTampil()
                });
            }
            lblKosong.setVisible(ringkasan.getSesi() == 0);
        } catch (ServiceException ex) {
            host.error("Data dashboard belum bisa dimuat.\n" + ex.getMessage());
        }
    }
}
