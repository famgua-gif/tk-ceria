package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.Aktivitas;
import com.mycompany.tkceria.model.Anak;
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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman aktivitas dan login anak untuk orang tua.
 *
 * <p>Berisi grafik batang jumlah aktivitas per hari dan tabel riwayat lengkap.
 * Dari sini orang tua bisa melihat pola: hari aktif, jam masuk, dan pelajaran
 * yang dibuka.</p>
 */
public class AktivitasOrangTuaPanel extends AppPanel {

    private final JComboBox<String> cmbRentang = new JComboBox<>(new String[]{
        "7 hari terakhir", "14 hari terakhir", "30 hari terakhir"});
    private final KartuStat statHari = new KartuStat("Hari Aktif", "H", Tema.TEAL_MUDA,
            Tema.TEAL, Color.WHITE);
    private final KartuStat statTotal = new KartuStat("Total Aktivitas", "A", Tema.BIRU_MUDA,
            Tema.BIRU, Color.WHITE);
    private final KartuStat statLogin = new KartuStat("Jumlah Login", "L", Tema.UNGU_MUDA,
            Tema.UNGU, Color.WHITE);

    private final GrafikBatang grafik = new GrafikBatang();
    private final PembelajaranService layanan = new PembelajaranService();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Tanggal", "Jam", "Kegiatan", "Pelajaran", "Keterangan"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JLabel lblJumlah = new JLabel(" ");
    private final JLabel lblKosong = new JLabel("Belum ada aktivitas pada rentang ini.",
            JLabel.CENTER);
    private final DateTimeFormatter tanggal = DateTimeFormatter.ofPattern("dd MMM",
            Tema.localeId());
    private final DateTimeFormatter hariPendek = DateTimeFormatter.ofPattern("EEE",
            Tema.localeId());

    public AktivitasOrangTuaPanel(MainFrame host) {
        super(host);
        add(buatFilter(), BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setOpaque(false);
        JPanel statistik = new JPanel(new GridLayout(1, 3, 12, 0));
        statistik.setOpaque(false);
        Dimension ukuran = new Dimension(200, 92);
        statHari.setPreferredSize(ukuran);
        statTotal.setPreferredSize(ukuran);
        statLogin.setPreferredSize(ukuran);
        statistik.add(statHari);
        statistik.add(statTotal);
        statistik.add(statLogin);
        isi.add(statistik, BorderLayout.NORTH);

        JPanel bawah = new JPanel(new GridBagLayout());
        bawah.setOpaque(false);
        GridBagConstraints kiri = new GridBagConstraints();
        kiri.gridx = 0;
        kiri.gridy = 0;
        kiri.weightx = 0.38;
        kiri.weighty = 1;
        kiri.fill = GridBagConstraints.BOTH;
        kiri.insets = new Insets(0, 0, 0, 12);
        bawah.add(buatKartuGrafik(), kiri);

        GridBagConstraints kanan = new GridBagConstraints();
        kanan.gridx = 1;
        kanan.gridy = 0;
        kanan.weightx = 0.62;
        kanan.weighty = 1;
        kanan.fill = GridBagConstraints.BOTH;
        bawah.add(buatKartuTabel(), kanan);
        isi.add(bawah, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);

        cmbRentang.addActionListener(e -> refresh());
    }

    private JPanel buatFilter() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(12, 0));
        kartu.setBorder(new EmptyBorder(9, 16, 9, 16));
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.setOpaque(false);
        JLabel label = new JLabel("Rentang");
        label.setFont(Tema.tebal(11));
        label.setForeground(Tema.TINTA);
        kiri.add(label);
        Tema.gayaCombo(cmbRentang);
        cmbRentang.setPreferredSize(new Dimension(170, 36));
        kiri.add(cmbRentang);
        Anak anak = host.getAnakPantau();
        JLabel nama = new JLabel(anak == null ? "" : "Data " + anak.getNama());
        nama.setFont(Tema.biasa(10));
        nama.setForeground(Tema.TINTA_LEMBUT);
        kiri.add(nama);
        kartu.add(kiri, BorderLayout.WEST);

        TombolBulat kembali = new TombolBulat("Ringkasan", Color.WHITE, Tema.TEAL);
        kembali.setGayaGaris(true);
        kembali.setWarnaGaris(Tema.GARIS);
        kembali.setFont(Tema.tebal(10));
        kembali.setPreferredSize(new Dimension(104, 34));
        kembali.addActionListener(e -> host.navigasi("DASHBOARD"));
        kartu.add(kembali, BorderLayout.EAST);
        return kartu;
    }

    private JPanel buatKartuGrafik() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(0, 8));
        kartu.setBorder(new EmptyBorder(12, 16, 10, 16));
        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new javax.swing.BoxLayout(judul, javax.swing.BoxLayout.Y_AXIS));
        JLabel t = new JLabel("Aktivitas Harian");
        t.setFont(Tema.tebal(14));
        t.setForeground(Tema.TINTA);
        JLabel s = new JLabel("Berapa kali anak membuka aplikasi tiap hari.");
        s.setFont(Tema.biasa(9));
        s.setForeground(Tema.TINTA_LEMBUT);
        judul.add(t);
        judul.add(s);
        kartu.add(judul, BorderLayout.NORTH);
        kartu.add(grafik, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel buatKartuTabel() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(0, 6));
        kartu.setBorder(new EmptyBorder(12, 16, 10, 16));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel judul = new JLabel("Riwayat Aktivitas");
        judul.setFont(Tema.tebal(14));
        judul.setForeground(Tema.TINTA);
        header.add(judul, BorderLayout.WEST);
        lblJumlah.setFont(Tema.biasa(9));
        lblJumlah.setForeground(Tema.TINTA_LEMBUT);
        header.add(lblJumlah, BorderLayout.EAST);
        kartu.add(header, BorderLayout.NORTH);

        Tema.gayaTabel(tabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(64);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(50);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(104);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(70);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(190);
        DefaultTableCellRenderer jam = new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value,
                        isSelected, false, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    setForeground(Tema.TINTA_LEMBUT);
                }
                setFont(Tema.tebal(11));
                return c;
            }
        };
        tabel.getColumnModel().getColumn(1).setCellRenderer(jam);
        kartu.add(Tema.scroll(tabel), BorderLayout.CENTER);

        lblKosong.setFont(Tema.biasa(10));
        lblKosong.setForeground(Tema.TINTA_LEMBUT);
        kartu.add(lblKosong, BorderLayout.SOUTH);
        return kartu;
    }

    private int rentangHari() {
        return switch (cmbRentang.getSelectedIndex()) {
            case 1 -> 14;
            case 2 -> 30;
            default -> 7;
        };
    }

    @Override
    public void refresh() {
        Anak anak = host.getAnakPantau();
        model.setRowCount(0);
        if (anak == null) {
            return;
        }
        int hari = rentangHari();
        try {
            Map<LocalDate, Integer> harian = layanan.aktivitasHarian(anak.getId(), hari);
            List<GrafikBatang.Batang> batang = new ArrayList<>();
            for (Map.Entry<LocalDate, Integer> e : harian.entrySet()) {
                batang.add(new GrafikBatang.Batang(
                        hariPendek.format(e.getKey()), e.getValue()));
            }
            grafik.setData(batang);
            grafik.setWarna(Tema.TEAL);
            grafik.setPesanKosong("Belum ada aktivitas pada rentang ini.");

            List<Aktivitas> semua = layanan.aktivitasAnak(anak.getId(), 0);
            LocalDate batas = LocalDate.now().minusDays(hari - 1L);
            int total = 0;
            int login = 0;
            int hariAktif = 0;
            for (Aktivitas a : semua) {
                if (a.getTanggal().isBefore(batas)) {
                    continue;
                }
                total++;
                if (a.isLogin()) {
                    login++;
                }
                model.addRow(new Object[]{
                    tanggal.format(a.getTanggal()),
                    a.getJamTampil(),
                    a.getJenisTampil(),
                    a.getKategori().isBlank() ? "-"
                            : com.mycompany.tkceria.model.KategoriBelajar
                                    .dariKode(a.getKategori()).getLabel(),
                    a.getDetail()
                });
            }
            for (Integer nilai : harian.values()) {
                if (nilai != null && nilai > 0) {
                    hariAktif++;
                }
            }
            statHari.setNilai(String.valueOf(hariAktif));
            statHari.setCatatan("dari " + hari + " hari terakhir");
            statTotal.setNilai(String.valueOf(total));
            statTotal.setCatatan("catatan aktivitas");
            statLogin.setNilai(String.valueOf(login));
            statLogin.setCatatan("kali membuka aplikasi");
            lblJumlah.setText(total + " catatan");
            lblKosong.setVisible(total == 0);
        } catch (ServiceException ex) {
            host.error("Aktivitas anak belum bisa dimuat.\n" + ex.getMessage());
        }
    }
}
