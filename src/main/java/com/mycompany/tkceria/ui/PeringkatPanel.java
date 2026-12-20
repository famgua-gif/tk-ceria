package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.Peringkat;
import com.mycompany.tkceria.model.Poin;
import com.mycompany.tkceria.service.PembelajaranService;
import com.mycompany.tkceria.util.ServiceException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Papan peringkat per TK dengan filter kelas.
 *
 * <p>Poin berasal dari frekuensi bermain dan kualitas jawaban. Tiga siswa
 * teratas tampil di podium, sedangkan tabel menampilkan seluruh siswa.</p>
 */
public class PeringkatPanel extends AppPanel {

    private final JComboBox<String> cmbKelas = new JComboBox<>(
            new String[]{PembelajaranService.SEMUA_KELAS, "TK A", "TK B"});
    private final JPanel podium = new JPanel(new GridLayout(1, 3, 12, 0));
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"#", "Nama", "Kelas", "Poin", "Sesi", "Akurasi", "Bintang"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JLabel lblInfo = new JLabel(" ");
    private final JLabel lblKosong = new JLabel("Belum ada siswa di TK ini.", JLabel.CENTER);
    private final List<Peringkat> daftar = new ArrayList<>();
    private final PembelajaranService layanan = new PembelajaranService();
    private boolean memuat;

    public PeringkatPanel(MainFrame host) {
        super(host);
        add(buatFilter(), BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.setOpaque(false);
        podium.setOpaque(false);
        podium.setPreferredSize(new Dimension(100, 108));
        isi.add(podium, BorderLayout.NORTH);
        isi.add(buatKartuTabel(), BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);

        cmbKelas.addActionListener(e -> {
            if (!memuat) {
                refresh();
            }
        });
    }

    private JPanel buatFilter() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(12, 0));
        kartu.setBorder(new EmptyBorder(8, 16, 8, 16));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        kiri.setOpaque(false);
        JLabel label = new JLabel("Tampilkan kelas");
        label.setFont(Tema.tebal(11));
        label.setForeground(Tema.TINTA);
        kiri.add(label);
        Tema.gayaCombo(cmbKelas);
        cmbKelas.setPreferredSize(new Dimension(150, 38));
        kiri.add(cmbKelas);
        lblInfo.setFont(Tema.biasa(10));
        lblInfo.setForeground(Tema.TINTA_LEMBUT);
        kiri.add(lblInfo);
        kartu.add(kiri, BorderLayout.WEST);

        KartuPanel rumus = new KartuPanel(Tema.KREM);
        rumus.setBorder(new EmptyBorder(7, 12, 7, 12));
        JLabel lblRumus = new JLabel("Poin: " + Poin.rumus());
        lblRumus.setFont(Tema.biasa(10));
        lblRumus.setForeground(Tema.TINTA_LEMBUT);
        rumus.add(lblRumus);
        kartu.add(rumus, BorderLayout.EAST);
        return kartu;
    }

    private JPanel buatKartuTabel() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(0, 6));
        kartu.setBorder(new EmptyBorder(12, 18, 10, 18));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel judul = new JLabel("Peringkat Siswa");
        judul.setFont(Tema.tebal(15));
        judul.setForeground(Tema.TINTA);
        header.add(judul, BorderLayout.WEST);
        JLabel ket = new JLabel("Diperbarui otomatis dari setiap sesi belajar.");
        ket.setFont(Tema.biasa(10));
        ket.setForeground(Tema.TINTA_LEMBUT);
        header.add(ket, BorderLayout.EAST);
        kartu.add(header, BorderLayout.NORTH);

        Tema.gayaTabel(tabel);
        tabel.setRowHeight(31);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowSelectionAllowed(false);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(42);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(220);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(75);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(75);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(55);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(70);
        tabel.getColumnModel().getColumn(6).setPreferredWidth(65);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, false, false,
                        row, column);
                if (row < 0 || row >= daftar.size()) {
                    return c;
                }
                Peringkat p = daftar.get(row);
                boolean milikSaya = punyaSaya(p);
                setOpaque(true);
                setBackground(milikSaya ? new Color(0xFFF4D6)
                        : (row % 2 == 0 ? Color.WHITE : new Color(0xFFFCF7)));
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setForeground(Tema.TINTA);
                setFont(Tema.biasa(12));
                if (column == 0) {
                    setHorizontalAlignment(CENTER);
                    setFont(Tema.tebal(13));
                    setForeground(warnaPeringkat(p.getNomor()));
                } else if (column == 1) {
                    setHorizontalAlignment(LEFT);
                    if (milikSaya) {
                        setFont(Tema.tebal(12));
                        setForeground(Tema.TEAL_TUA);
                    }
                } else if (column == 3) {
                    setHorizontalAlignment(CENTER);
                    setFont(Tema.tebal(13));
                    setForeground(Tema.TEAL_TUA);
                } else if (column == 4 || column == 5) {
                    setHorizontalAlignment(CENTER);
                } else if (column == 6) {
                    setHorizontalAlignment(CENTER);
                    setFont(Tema.simbol(11));
                    setForeground(new Color(0xB07A00));
                } else {
                    setHorizontalAlignment(LEFT);
                }
                return c;
            }
        };
        for (int i = 0; i < tabel.getColumnModel().getColumnCount(); i++) {
            tabel.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        kartu.add(Tema.scroll(tabel), BorderLayout.CENTER);

        lblKosong.setFont(Tema.biasa(11));
        lblKosong.setForeground(Tema.TINTA_LEMBUT);
        lblKosong.setBorder(new EmptyBorder(4, 0, 2, 0));
        kartu.add(lblKosong, BorderLayout.SOUTH);
        return kartu;
    }

    @Override
    public void refresh() {
        String kelas = (String) cmbKelas.getSelectedItem();
        try {
            daftar.clear();
            daftar.addAll(layanan.peringkat(host.getSekolahId(), kelas));
        } catch (ServiceException ex) {
            host.error("Papan peringkat belum bisa dimuat.\n" + ex.getMessage());
            return;
        }

        isiPodium();
        model.setRowCount(0);
        int totalSesi = 0;
        for (Peringkat p : daftar) {
            totalSesi += p.getSesi();
            model.addRow(new Object[]{
                p.getNomor() + "",
                p.getAnak().getNama(),
                p.getAnak().getKelas(),
                p.getPoinTampil(),
                p.getSesi(),
                p.getAkurasiTampil(),
                Tema.bintangTeks(p.getBintang())
            });
        }
        lblKosong.setVisible(daftar.isEmpty());

        Peringkat milikSaya = null;
        if (host.isModeSiswa() && host.getAnakSiswa() != null) {
            milikSaya = layanan.peringkatAnak(daftar, host.getAnakSiswa().getId());
        }
        if (milikSaya != null) {
            lblInfo.setText("Peringkatmu #" + milikSaya.getNomor() + " dari "
                    + daftar.size() + "  \u2022  " + milikSaya.getPoin() + " poin");
            lblInfo.setForeground(Tema.TEAL_TUA);
        } else {
            lblInfo.setText(daftar.size() + " siswa  \u2022  " + totalSesi + " sesi belajar");
            lblInfo.setForeground(Tema.TINTA_LEMBUT);
        }
        podium.revalidate();
        podium.repaint();
    }

    private void isiPodium() {
        podium.removeAll();
        int[] urutan = {1, 0, 2};
        for (int indeks : urutan) {
            Peringkat p = indeks < daftar.size() ? daftar.get(indeks) : null;
            podium.add(buatKartuPodium(p, indeks + 1));
        }
        podium.revalidate();
        podium.repaint();
    }

    private JPanel buatKartuPodium(Peringkat p, int posisi) {
        Color latar = switch (posisi) {
            case 1 -> Tema.KUNING_MUDA;
            case 2 -> new Color(0xF1F5F8);
            default -> new Color(0xFBE9DF);
        };
        KartuPanel kartu = new KartuPanel(latar, new BorderLayout(7, 0));
        kartu.setBorder(new EmptyBorder(7, 12, 7, 12));
        if (p == null) {
            JLabel kosong = new JLabel("Posisi #" + posisi, JLabel.CENTER);
            kosong.setFont(Tema.biasa(11));
            kosong.setForeground(Tema.TINTA_LEMBUT);
            kartu.add(kosong, BorderLayout.CENTER);
            return kartu;
        }
        JLabel medali = new JLabel("#" + posisi, JLabel.CENTER);
        medali.setFont(Tema.judul(15));
        medali.setForeground(warnaPeringkat(posisi));
        medali.setPreferredSize(new Dimension(38, 38));
        kartu.add(medali, BorderLayout.WEST);
        kartu.add(new Avatar(p.getAnak(), 38), BorderLayout.EAST);

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new javax.swing.BoxLayout(teks, javax.swing.BoxLayout.Y_AXIS));
        JLabel nama = new JLabel(p.getAnak().getNama());
        nama.setFont(Tema.tebal(12));
        nama.setForeground(Tema.TINTA);
        JLabel kelas = new JLabel(p.getAnak().getKelas() + "  \u2022  " + p.getSesi() + " sesi");
        kelas.setFont(Tema.biasa(9));
        kelas.setForeground(Tema.TINTA_LEMBUT);
        JLabel poin = new JLabel(p.getPoin() + " poin");
        poin.setFont(Tema.judul(14));
        poin.setForeground(posisi == 1 ? new Color(0x9A6B00) : Tema.TEAL_TUA);
        teks.add(nama);
        teks.add(kelas);
        teks.add(poin);
        kartu.add(teks, BorderLayout.CENTER);
        return kartu;
    }

    private boolean punyaSaya(Peringkat p) {
        return host.isModeSiswa() && host.getAnakSiswa() != null
                && p.getAnak().getId() == host.getAnakSiswa().getId();
    }

    private Color warnaPeringkat(int nomor) {
        return switch (nomor) {
            case 1 -> new Color(0xB07A00);
            case 2 -> new Color(0x607D8B);
            case 3 -> new Color(0xA45F32);
            default -> Tema.TINTA_LEMBUT;
        };
    }
}
