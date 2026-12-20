package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.Anak;
import com.mycompany.tkceria.model.BarisLaporan;
import com.mycompany.tkceria.model.HasilBelajar;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.model.RingkasanLaporan;
import com.mycompany.tkceria.service.EksporService;
import com.mycompany.tkceria.service.PembelajaranService;
import com.mycompany.tkceria.util.ServiceException;
import com.mycompany.tkceria.util.Suara;
import com.mycompany.tkceria.util.WaktuDB;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Halaman monitoring hasil belajar per anak dan per kategori. */
public class ProgresPanel extends AppPanel {

    private final JComboBox<String> cmbAnak = new JComboBox<>();
    private final JComboBox<String> cmbKategori = new JComboBox<>();
    private final JTextField txtCari = new JTextField(20);
    private final JTextField txtDari = new JTextField(9);
    private final JTextField txtSampai = new JTextField(9);
    private final JLabel lblCari = new JLabel("Cari: ");
    private final List<Anak> daftarAnak = new ArrayList<>();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Waktu", "Anak", "Kategori", "Skor", "Akurasi", "Bintang",
                "Guru / Orang Tua"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final KartuStat statSesi = new KartuStat("Sesi Ditampilkan", "S", Tema.KREM, Tema.TEAL, Color.WHITE);
    private final KartuStat statNilai = new KartuStat("Rata-rata Akurasi", "%", Tema.HIJAU_MUDA, Tema.HIJAU, Color.WHITE);
    private final KartuStat statBintang = new KartuStat("Bintang", "\u2605", Tema.KUNING_MUDA, Tema.KUNING, Color.WHITE);
    private final JLabel lblJumlah = new JLabel(" ");
    private final JLabel lblRingkasan = new JLabel(" ");
    private final JLabel lblPesan = new JLabel(" ");
    private final JLabel lblKosong = new JLabel("Belum ada data untuk filter ini.", JLabel.CENTER);
    private final TombolBulat btnVoid = new TombolBulat("Void Sesi", Color.WHITE, Tema.MERAH);
    private final DateTimeFormatter format = DateTimeFormatter.ofPattern(
            "dd MMM HH:mm", Tema.localeId());
    private final PembelajaranService layanan = new PembelajaranService();
    private final EksporService ekspor = new EksporService();
    private final javax.swing.Timer timerCari = new javax.swing.Timer(250, e -> muatHasil());
    private final javax.swing.Timer timerTanggal = new javax.swing.Timer(400, e -> muatHasil());
    private List<BarisLaporan> hasilTampil = new ArrayList<>();
    private RingkasanLaporan ringkasan = new RingkasanLaporan(0, 0, 0, 0);
    private boolean memuat;

    public ProgresPanel(MainFrame host) {
        super(host);
        timerCari.setRepeats(false);
        timerTanggal.setRepeats(false);
        add(buatFilter(), BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setOpaque(false);
        JPanel statistik = new JPanel(new GridLayout(1, 3, 14, 0));
        statistik.setOpaque(false);
        statistik.add(statSesi);
        statistik.add(statNilai);
        statistik.add(statBintang);
        isi.add(statistik, BorderLayout.NORTH);
        isi.add(buatKartuTabel(), BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);

        cmbKategori.addItem("Semua Kategori");
        for (KategoriBelajar k : KategoriBelajar.values()) {
            cmbKategori.addItem(k.getLabel());
        }
        cmbKategori.addActionListener(e -> {
            if (!memuat) {
                muatHasil();
            }
        });
        cmbAnak.addActionListener(e -> {
            if (!memuat) {
                muatHasil();
            }
        });
        txtCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                timerCari.restart();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                timerCari.restart();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                timerCari.restart();
            }
        });
        javax.swing.event.DocumentListener ubahTanggal
                = new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                timerTanggal.restart();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                timerTanggal.restart();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                timerTanggal.restart();
            }
        };
        txtDari.getDocument().addDocumentListener(ubahTanggal);
        txtSampai.getDocument().addDocumentListener(ubahTanggal);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                btnVoid.setEnabled(tabel.getSelectedRow() >= 0);
            }
        });
        btnVoid.setEnabled(false);
    }

    private JPanel buatFilter() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(0, 6));
        kartu.setBorder(new EmptyBorder(10, 16, 10, 16));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.setOpaque(false);
        JLabel label = new JLabel("Tampilkan");
        label.setFont(Tema.tebal(11));
        label.setForeground(Tema.TINTA);
        kiri.add(label);
        Tema.gayaCombo(cmbAnak);
        cmbAnak.setPreferredSize(new Dimension(185, 38));
        Tema.gayaCombo(cmbKategori);
        cmbKategori.setPreferredSize(new Dimension(155, 38));
        kiri.add(cmbAnak);
        kiri.add(cmbKategori);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        cari.setOpaque(false);
        lblCari.setFont(Tema.biasa(10));
        lblCari.setForeground(Tema.TINTA_LEMBUT);
        cari.add(lblCari);
        Tema.gayaField(txtCari);
        txtCari.setMaximumSize(new Dimension(160, 26));
        cari.add(txtCari);
        kiri.add(cari);
        kartu.add(kiri, BorderLayout.NORTH);

        JPanel bawah = new JPanel(new BorderLayout(8, 0));
        bawah.setOpaque(false);
        JPanel periode = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        periode.setOpaque(false);
        JLabel lblDari = new JLabel("Periode");
        lblDari.setFont(Tema.tebal(10));
        lblDari.setForeground(Tema.TINTA);
        periode.add(lblDari);
        siapkanTanggal(txtDari);
        periode.add(txtDari);
        JLabel sampai = new JLabel("s.d.");
        sampai.setFont(Tema.biasa(10));
        sampai.setForeground(Tema.TINTA_LEMBUT);
        periode.add(sampai);
        siapkanTanggal(txtSampai);
        periode.add(txtSampai);
        TombolBulat terapkan = new TombolBulat("Terapkan", Tema.TEAL, Color.WHITE);
        terapkan.setFont(Tema.tebal(10));
        terapkan.setPreferredSize(new Dimension(96, 30));
        terapkan.addActionListener(e -> muatHasil());
        periode.add(terapkan);
        TombolBulat semua = new TombolBulat("Semua", Color.WHITE, Tema.TINTA);
        semua.setGayaGaris(true);
        semua.setWarnaGaris(Tema.GARIS);
        semua.setFont(Tema.tebal(10));
        semua.setPreferredSize(new Dimension(80, 30));
        semua.addActionListener(e -> {
            txtDari.setText("");
            txtSampai.setText("");
            muatHasil();
        });
        periode.add(semua);
        bawah.add(periode, BorderLayout.WEST);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        aksi.setOpaque(false);
        btnVoid.setGayaGaris(true);
        btnVoid.setWarnaGaris(Tema.GARIS);
        btnVoid.setFont(Tema.tebal(10));
        btnVoid.setPreferredSize(new Dimension(96, 32));
        btnVoid.addActionListener(e -> batalkanTerpilih());
        TombolBulat csv = new TombolBulat("Ekspor CSV", Color.WHITE, Tema.TEAL);
        csv.setGayaGaris(true);
        csv.setWarnaGaris(Tema.GARIS);
        csv.setFont(Tema.tebal(10));
        csv.setPreferredSize(new Dimension(105, 32));
        csv.addActionListener(e -> eksporCsv());
        TombolBulat pdf = new TombolBulat("Ekspor PDF", Tema.TEAL, Color.WHITE);
        pdf.setFont(Tema.tebal(10));
        pdf.setPreferredSize(new Dimension(105, 32));
        pdf.addActionListener(e -> eksporPdf());
        aksi.add(btnVoid);
        aksi.add(csv);
        aksi.add(pdf);
        bawah.add(aksi, BorderLayout.EAST);
        kartu.add(bawah, BorderLayout.SOUTH);

        lblPesan.setFont(Tema.biasa(10));
        lblPesan.setForeground(Tema.MERAH);
        lblPesan.setBorder(new EmptyBorder(2, 2, 0, 2));
        kartu.add(lblPesan, BorderLayout.CENTER);
        return kartu;
    }

    private void siapkanTanggal(JTextField field) {
        Tema.gayaField(field);
        field.setToolTipText("Format yyyy-MM-dd, misalnya 2026-12-01");
        field.setMaximumSize(new Dimension(92, 28));
        field.setPreferredSize(new Dimension(92, 28));
    }

    private JPanel buatKartuTabel() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(0, 6));
        kartu.setBorder(new EmptyBorder(16, 18, 12, 18));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel judul = new JLabel("Riwayat Belajar");
        judul.setFont(Tema.tebal(15));
        judul.setForeground(Tema.TINTA);
        header.add(judul, BorderLayout.WEST);
        lblJumlah.setFont(Tema.biasa(10));
        lblJumlah.setForeground(Tema.TINTA_LEMBUT);
        header.add(lblJumlah, BorderLayout.EAST);
        kartu.add(header, BorderLayout.NORTH);

        Tema.gayaTabel(tabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(106);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(112);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(62);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(50);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(54);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(46);
        tabel.getColumnModel().getColumn(6).setPreferredWidth(110);
        DefaultTableCellRenderer nilai = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected,
                        false, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    try {
                        double angka = Double.parseDouble(value.toString().replace("%", ""));
                        setForeground(Tema.warnaAkurasi(angka));
                    } catch (NumberFormatException ex) {
                        setForeground(Tema.TINTA);
                    }
                }
                setFont(Tema.tebal(11));
                return c;
            }
        };
        DefaultTableCellRenderer bintang = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected,
                        false, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(JLabel.LEFT);
                if (!isSelected) {
                    setForeground(new Color(0xB07A00));
                }
                setFont(Tema.simbol(13));
                return c;
            }
        };
        tabel.getColumnModel().getColumn(4).setCellRenderer(nilai);
        tabel.getColumnModel().getColumn(5).setCellRenderer(bintang);
        kartu.add(Tema.scroll(tabel), BorderLayout.CENTER);

        lblKosong.setFont(Tema.biasa(11));
        lblKosong.setForeground(Tema.TINTA_LEMBUT);
        lblKosong.setBorder(new EmptyBorder(2, 0, 1, 0));
        lblRingkasan.setFont(Tema.tebal(11));
        lblRingkasan.setForeground(Tema.TEAL_TUA);
        lblRingkasan.setBorder(new EmptyBorder(8, 0, 2, 0));
        JPanel kaki = new JPanel();
        kaki.setOpaque(false);
        kaki.setLayout(new javax.swing.BoxLayout(kaki, javax.swing.BoxLayout.Y_AXIS));
        kaki.add(lblKosong);
        kaki.add(lblRingkasan);
        kartu.add(kaki, BorderLayout.SOUTH);
        return kartu;
    }

    @Override
    public void refresh() {
        try {
            daftarAnak.clear();
            daftarAnak.addAll(layanan.anakSemua(host.getSekolahId()));
        } catch (ServiceException ex) {
            host.error(ex.getMessage());
            return;
        }
        int lama = cmbAnak.getSelectedIndex();
        memuat = true;
        cmbAnak.removeAllItems();
        cmbAnak.addItem("Semua Anak");
        for (Anak anak : daftarAnak) {
            cmbAnak.addItem(anak.getNama());
        }
        if (lama > 0 && lama < cmbAnak.getItemCount()) {
            cmbAnak.setSelectedIndex(lama);
        } else {
            cmbAnak.setSelectedIndex(0);
        }
        memuat = false;
        muatHasil();
    }

    /** Membaca filter aktif lalu meminta laporan dari lapisan service. */
    private void muatHasil() {
        int idxAnak = cmbAnak.getSelectedIndex();
        Integer anakId = idxAnak > 0 && idxAnak - 1 < daftarAnak.size()
                ? daftarAnak.get(idxAnak - 1).getId() : null;
        int idxKategori = cmbKategori.getSelectedIndex();
        KategoriBelajar kategori = idxKategori > 0
                ? KategoriBelajar.values()[idxKategori - 1] : null;
        LocalDate dari = WaktuDB.bacaTanggal(txtDari.getText());
        LocalDate sampai = WaktuDB.bacaTanggal(txtSampai.getText());
        if ((!txtDari.getText().isBlank() && dari == null)
                || (!txtSampai.getText().isBlank() && sampai == null)) {
            lblPesan.setText("Format tanggal harus yyyy-MM-dd, contoh 2026-12-01.");
            lblPesan.setForeground(Tema.MERAH);
            return;
        }
        lblPesan.setText(" ");
        if (dari == null && sampai != null) {
            dari = sampai;
        }
        if (sampai == null && dari != null) {
            sampai = dari;
        }
        if (dari != null && sampai != null && dari.isAfter(sampai)) {
            LocalDate tukar = dari;
            dari = sampai;
            sampai = tukar;
        }
        String kata = txtCari.getText().trim();
        String keyword = kata.isEmpty() ? null : kata;
        try {
            hasilTampil = layanan.laporan(host.getSekolahId(), anakId, kategori,
                    dari, sampai, keyword);
            ringkasan = layanan.ringkasanLaporan(host.getSekolahId(), anakId,
                    kategori, dari, sampai, keyword);
        } catch (ServiceException ex) {
            host.error(ex.getMessage());
            return;
        }
        tampilkan();
    }

    /** Mengisi tabel, kartu statistik, dan ringkasan dari data terfilter. */
    private void tampilkan() {
        model.setRowCount(0);
        for (BarisLaporan b : hasilTampil) {
            HasilBelajar h = b.getHasil();
            model.addRow(new Object[]{
                h.getWaktu().format(format),
                h.getAnak().getNama(),
                h.getKategori().getLabel(),
                h.getSkorTampil(),
                h.getAkurasiTampil(),
                Tema.bintangTeks(h.getBintang()),
                b.getGuruAtauOrangTua()
            });
        }
        tabel.clearSelection();
        btnVoid.setEnabled(false);

        statSesi.setNilai(String.valueOf(ringkasan.getSesi()));
        statSesi.setCatatan("dihitung SQL dari filter aktif");
        statNilai.setNilai(Tema.persen(ringkasan.getAkurasi()));
        statNilai.setCatatan("rata-rata jawaban benar");
        statBintang.setNilai(String.valueOf(ringkasan.getBintang()));
        statBintang.setCatatan("total bintang sesi terfilter");
        lblJumlah.setText(hasilTampil.size() + " sesi");
        lblRingkasan.setText("Ringkasan: " + ringkasan.getSesi() + " sesi   \u2022   "
                + ringkasan.getBintang() + " bintang   \u2022   "
                + ringkasan.getPoin() + " poin   \u2022   akurasi "
                + Tema.persen(ringkasan.getAkurasi()));
        lblKosong.setVisible(hasilTampil.isEmpty());
    }

    /**
     * Tombol Void: membatalkan satu sesi lalu menghitung ulang poin peringkat
     * di dalam satu transaksi service (Pertemuan 10 & 11).
     */
    private void batalkanTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= hasilTampil.size()) {
            host.info("Pilih satu baris riwayat yang ingin dibatalkan.");
            return;
        }
        BarisLaporan b = hasilTampil.get(baris);
        String pesan = "Batalkan sesi " + b.getNamaAnak() + " ("
                + b.getHasil().getKategori().getLabel() + ", "
                + b.getHasil().getWaktuTampil() + ")?\n"
                + "Poin dan bintang anak akan dihitung ulang.";
        if (!host.konfirmasi(pesan)) {
            return;
        }
        try {
            boolean terhapus = layanan.batalkanHasil(host.getSekolahId(),
                    b.getHasil().getId());
            if (!terhapus) {
                host.info("Sesi tersebut sudah tidak ada di database.");
            }
            Suara.klik();
            muatHasil();
            host.info("Sesi dibatalkan. Poin peringkat sudah diperbarui.");
        } catch (ServiceException ex) {
            host.error(ex.getMessage());
        }
    }

    private void eksporCsv() {
        File file = pilihBerkas("Simpan laporan CSV", "progres-tk-ceria.csv",
                new FileNameExtensionFilter("Berkas CSV (*.csv)", "csv"), "csv");
        if (file == null) {
            return;
        }
        try {
            ekspor.eksporCsv(hasilTampil, file, host.getSekolahNama(), periodeTeks());
            Suara.klik();
            host.info("Laporan disimpan ke:\n" + file.getAbsolutePath());
        } catch (ServiceException ex) {
            host.error(ex.getMessage());
        }
    }

    private void eksporPdf() {
        File file = pilihBerkas("Simpan laporan PDF", "progres-tk-ceria.pdf",
                new FileNameExtensionFilter("Berkas PDF (*.pdf)", "pdf"), "pdf");
        if (file == null) {
            return;
        }
        try {
            ekspor.eksporPdf(hasilTampil, file, host.getSekolahNama(), periodeTeks());
            Suara.klik();
            host.info("Laporan PDF disimpan ke:\n" + file.getAbsolutePath());
        } catch (ServiceException ex) {
            host.error(ex.getMessage());
        }
    }

    private File pilihBerkas(String judul, String namaAwal,
            FileNameExtensionFilter filter, String ekstensi) {
        if (hasilTampil.isEmpty()) {
            host.info("Belum ada data untuk diekspor.");
            return null;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(judul);
        chooser.setSelectedFile(new File(namaAwal));
        chooser.setFileFilter(filter);
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith("." + ekstensi)) {
            file = new File(file.getAbsolutePath() + "." + ekstensi);
        }
        return file;
    }

    /** Periode laporan dibaca langsung dari isi kolom tanggal. */
    private String periodeTeks() {
        LocalDate dari = WaktuDB.bacaTanggal(txtDari.getText());
        LocalDate sampai = WaktuDB.bacaTanggal(txtSampai.getText());
        if (dari == null && sampai != null) {
            dari = sampai;
        }
        if (sampai == null && dari != null) {
            sampai = dari;
        }
        if (dari == null || sampai == null) {
            return "Semua data";
        }
        if (dari.isAfter(sampai)) {
            LocalDate tukar = dari;
            dari = sampai;
            sampai = tukar;
        }
        return WaktuDB.tanggal(dari) + " s.d. " + WaktuDB.tanggal(sampai);
    }
}
