package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.model.Anak;
import com.mycompany.tkceria.model.Pengguna;
import com.mycompany.tkceria.service.AuthService;
import com.mycompany.tkceria.service.PembelajaranService;
import com.mycompany.tkceria.util.DataTidakValidException;
import com.mycompany.tkceria.util.ServiceException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Halaman guru untuk menambah, mengubah, dan menghapus profil anak. */
public class DataAnakPanel extends AppPanel {

    private static final String[] NAMA_WARNA = {
        "Coral", "Biru", "Ungu", "Teal", "Kuning", "Oranye", "Pink"
    };
    private static final String[] HEX_WARNA = {
        "#EF7B8A", "#4D96FF", "#9B5DE5", "#2A9D8F", "#F2B705", "#F4845F", "#F78FB3"
    };

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Nama", "Kelas", "Usia", "Akun", "Sesi", "Bintang"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final List<Anak> daftar = new ArrayList<>();
    private final List<Anak> semua = new ArrayList<>();
    private final Map<Integer, String> akunSiswa = new HashMap<>();
    private final AuthService auth = new AuthService();
    private final PembelajaranService layanan = new PembelajaranService();
    private final JTextField txtCari = new JTextField(20);
    private final JLabel lblCari = new JLabel("Cari: ");
    private final JTextField txtNama = new JTextField();
    private final JTextField txtUsername = new JTextField();
    private final javax.swing.JPasswordField txtPassword = new javax.swing.JPasswordField();
    private final JComboBox<Integer> cmbUsia = new JComboBox<>(new Integer[]{3, 4, 5, 6, 7});
    private final JComboBox<String> cmbKelas = new JComboBox<>(new String[]{"TK A", "TK B"});
    private final JComboBox<String> cmbWarna = new JComboBox<>(NAMA_WARNA);
    private final Avatar avatar = new Avatar("A", Tema.KORAL, 52);
    private final JLabel lblFormJudul = new JLabel("Anak Baru");
    private final JLabel lblStatus = new JLabel(" ");
    private final JLabel lblAkunInfo = new JLabel(" ");
    private final JLabel lblJumlah = new JLabel(" ");
    private final JLabel lblKosong = new JLabel("Belum ada anak terdaftar.", JLabel.CENTER);
    private final TombolBulat btnHapus = new TombolBulat("Hapus", Color.WHITE, Tema.MERAH);
    private final javax.swing.Timer timerCari = new javax.swing.Timer(250, e -> beriCari());
    private int idTerpilih;
    private Pengguna akunTerpilih;

    public DataAnakPanel(MainFrame host) {
        super(host);
        timerCari.setRepeats(false);
        add(buatHeader(), BorderLayout.NORTH);
        JPanel isi = new JPanel(new GridBagLayout());
        isi.setOpaque(false);
        GridBagConstraints kiri = new GridBagConstraints();
        kiri.gridx = 0;
        kiri.gridy = 0;
        kiri.weightx = 0.62;
        kiri.weighty = 1;
        kiri.fill = GridBagConstraints.BOTH;
        kiri.insets = new Insets(0, 0, 0, 16);
        isi.add(buatKartuTabel(), kiri);
        GridBagConstraints kanan = new GridBagConstraints();
        kanan.gridx = 1;
        kanan.gridy = 0;
        kanan.weightx = 0.38;
        kanan.weighty = 1;
        kanan.fill = GridBagConstraints.BOTH;
        isi.add(buatForm(), kanan);
        add(isi, BorderLayout.CENTER);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int baris = tabel.getSelectedRow();
                if (baris >= 0 && baris < daftar.size()) {
                    isiForm(daftar.get(baris));
                }
            }
        });
        txtCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void update() {
                timerCari.restart();
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                update();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                update();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                update();
            }
        });
        bersih();
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel judul = new JLabel("Daftar anak didik");
        judul.setFont(Tema.judul(21));
        judul.setForeground(Tema.TINTA);
        JLabel sub = new JLabel("Pilih baris untuk mengubah data, atau tambahkan anak baru.");
        sub.setFont(Tema.biasa(11));
        sub.setForeground(Tema.TINTA_LEMBUT);
        teks.add(judul);
        teks.add(sub);
        header.add(teks, BorderLayout.WEST);

        TombolBulat baru = new TombolBulat("+  Anak Baru", Tema.TEAL, Color.WHITE);
        baru.setFont(Tema.tebal(11));
        baru.setPreferredSize(new Dimension(126, 36));
        baru.addActionListener(e -> {
            bersih();
            txtNama.requestFocusInWindow();
        });
        header.add(baru, BorderLayout.EAST);
        return header;
    }

    private JPanel buatKartuTabel() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(0, 8));
        kartu.setBorder(new EmptyBorder(16, 18, 12, 18));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setOpaque(false);
        JLabel judul = new JLabel("Profil Anak");
        judul.setFont(Tema.tebal(15));
        judul.setForeground(Tema.TINTA);
        kiri.add(judul);
        lblJumlah.setFont(Tema.biasa(10));
        lblJumlah.setForeground(Tema.TINTA_LEMBUT);
        kiri.add(lblJumlah);
        header.add(kiri, BorderLayout.WEST);
        JPanel cari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        cari.setOpaque(false);
        lblCari.setFont(Tema.biasa(10));
        lblCari.setForeground(Tema.TINTA_LEMBUT);
        cari.add(lblCari);
        Tema.gayaField(txtCari);
        txtCari.setMaximumSize(new Dimension(180, 26));
        cari.add(txtCari);
        header.add(cari, BorderLayout.EAST);
        kartu.add(header, BorderLayout.NORTH);

        Tema.gayaTabel(tabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(175);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(60);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(45);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(105);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(48);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(60);
        DefaultTableCellRenderer tengah = new DefaultTableCellRenderer();
        tengah.setHorizontalAlignment(JLabel.CENTER);
        DefaultTableCellRenderer akun = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected,
                        false, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    setForeground(Tema.TEAL_TUA);
                }
                setFont(Tema.biasa(11));
                return c;
            }
        };
        DefaultTableCellRenderer bintang = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected,
                        false, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    setForeground(new Color(0xB07A00));
                }
                setFont(Tema.tebal(12));
                return c;
            }
        };
        tabel.getColumnModel().getColumn(1).setCellRenderer(tengah);
        tabel.getColumnModel().getColumn(2).setCellRenderer(tengah);
        tabel.getColumnModel().getColumn(3).setCellRenderer(akun);
        tabel.getColumnModel().getColumn(4).setCellRenderer(tengah);
        tabel.getColumnModel().getColumn(5).setCellRenderer(bintang);
        kartu.add(Tema.scroll(tabel), BorderLayout.CENTER);

        lblKosong.setFont(Tema.biasa(11));
        lblKosong.setForeground(Tema.TINTA_LEMBUT);
        lblKosong.setBorder(new EmptyBorder(4, 0, 2, 0));
        kartu.add(lblKosong, BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel buatForm() {
        KartuPanel kartu = new KartuPanel(Color.WHITE, new BorderLayout(0, 8));
        kartu.setBorder(new EmptyBorder(13, 18, 10, 18));

        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.add(avatar, BorderLayout.WEST);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        lblFormJudul.setFont(Tema.judul(18));
        lblFormJudul.setForeground(Tema.TINTA);
        JLabel sub = new JLabel("Isi profil anak dengan lengkap.");
        sub.setFont(Tema.biasa(10));
        sub.setForeground(Tema.TINTA_LEMBUT);
        teks.add(lblFormJudul);
        teks.add(sub);
        header.add(teks, BorderLayout.CENTER);
        kartu.add(header, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 2, 0);
        fields.add(label("Nama lengkap"), g);

        g.gridy++;
        g.insets = new Insets(0, 0, 8, 0);
        Tema.gayaField(txtNama);
        txtNama.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        fields.add(txtNama, g);

        g.gridy++;
        g.insets = new Insets(0, 0, 2, 0);
        JPanel dua = new JPanel(new GridLayout(1, 2, 10, 0));
        dua.setOpaque(false);
        dua.add(kolom("Usia", cmbUsia));
        dua.add(kolom("Kelas", cmbKelas));
        fields.add(dua, g);

        g.gridy++;
        g.insets = new Insets(6, 0, 2, 0);
        fields.add(label("Warna avatar"), g);
        g.gridy++;
        g.insets = new Insets(0, 0, 6, 0);
        Tema.gayaCombo(cmbWarna);
        cmbWarna.setRenderer(new RendererWarna());
        cmbWarna.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        fields.add(cmbWarna, g);

        g.gridy++;
        g.insets = new Insets(2, 0, 2, 0);
        fields.add(label("Akun siswa (untuk masuk di rumah)"), g);

        g.gridy++;
        g.insets = new Insets(0, 0, 3, 0);
        JPanel akun = new JPanel(new GridLayout(1, 2, 10, 0));
        akun.setOpaque(false);
        txtUsername.setToolTipText("Username untuk login siswa di rumah");
        akun.add(kolom("Username", txtUsername));
        akun.add(kolom("Password", txtPassword));
        fields.add(akun, g);

        g.gridy++;
        g.insets = new Insets(0, 0, 5, 0);
        lblAkunInfo.setFont(Tema.biasa(9));
        lblAkunInfo.setForeground(Tema.TINTA_LEMBUT);
        fields.add(lblAkunInfo, g);

        g.gridy++;
        g.insets = new Insets(0, 0, 5, 0);
        TombolBulat simpan = new TombolBulat("Simpan Profil & Akun", Tema.TEAL, Color.WHITE);
        simpan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        simpan.setPreferredSize(new Dimension(240, 40));
        simpan.addActionListener(e -> simpan());
        fields.add(simpan, g);

        g.gridy++;
        g.insets = new Insets(0, 0, 5, 0);
        JPanel aksi = new JPanel(new GridLayout(1, 2, 10, 0));
        aksi.setOpaque(false);
        btnHapus.setGayaGaris(true);
        btnHapus.setWarnaGaris(Tema.GARIS);
        btnHapus.setFont(Tema.tebal(11));
        btnHapus.setPreferredSize(new Dimension(100, 34));
        btnHapus.addActionListener(e -> hapus());
        TombolBulat bersih = new TombolBulat("Bersihkan", Color.WHITE, Tema.TINTA);
        bersih.setGayaGaris(true);
        bersih.setWarnaGaris(Tema.GARIS);
        bersih.setFont(Tema.tebal(11));
        bersih.setPreferredSize(new Dimension(100, 34));
        bersih.addActionListener(e -> bersih());
        aksi.add(btnHapus);
        aksi.add(bersih);
        fields.add(aksi, g);

        g.gridy++;
        g.weighty = 1;
        g.insets = new Insets(2, 0, 0, 0);
        lblStatus.setFont(Tema.biasa(10));
        lblStatus.setForeground(Tema.HIJAU);
        fields.add(lblStatus, g);
        kartu.add(fields, BorderLayout.CENTER);

        txtNama.getDocument().addDocumentListener(new DocumentListener() {
            private void ubah() {
                String teks = txtNama.getText().trim();
                avatar.setInisial(teks.isEmpty() ? "?" : teks.substring(0, 1).toUpperCase());
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                ubah();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                ubah();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                ubah();
            }
        });
        cmbWarna.addActionListener(e -> avatar.setWarna(warnaTerpilih()));
        return kartu;
    }

    private JPanel kolom(String judul, javax.swing.JComponent komponen) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel label = label(judul);
        label.setAlignmentX(LEFT_ALIGNMENT);
        komponen.setAlignmentX(LEFT_ALIGNMENT);
        if (komponen instanceof JComboBox<?> combo) {
            Tema.gayaCombo(combo);
            combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        } else if (komponen instanceof JTextField field) {
            Tema.gayaField(field);
            field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        }
        panel.add(label);
        panel.add(Box.createVerticalStrut(2));
        panel.add(komponen);
        return panel;
    }

    private JLabel label(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(Tema.tebal(10));
        label.setForeground(Tema.TINTA);
        return label;
    }

    @Override
    public void refresh() {
        try {
            semua.clear();
            semua.addAll(layanan.anakSemua(host.getSekolahId()));
            akunSiswa.clear();
            akunSiswa.putAll(auth.usernameSiswa(host.getSekolahId()));
        } catch (ServiceException ex) {
            host.error(ex.getMessage());
            return;
        }
        tampilkan(semua);
    }

    /** Menyalin satu daftar anak ke tabel tanpa menyentuh database. */
    private void tampilkan(List<Anak> sumber) {
        daftar.clear();
        daftar.addAll(sumber);
        model.setRowCount(0);
        for (Anak anak : daftar) {
            model.addRow(new Object[]{
                anak.getNama(), anak.getKelas(), anak.getUsia(),
                akunSiswa.getOrDefault(anak.getId(), "-"),
                anak.getTotalSesi(), anak.getTotalBintang()
            });
        }
        lblJumlah.setText(daftar.size() + " anak");
        lblKosong.setVisible(daftar.isEmpty());
        if (idTerpilih > 0) {
            int baris = cariBaris(idTerpilih);
            if (baris >= 0) {
                tabel.setRowSelectionInterval(baris, baris);
            } else {
                bersih();
            }
        }
    }

    /**
     * Filter daftar lewat pencarian SQL {@code WHERE nama LIKE ?}, sesuai
     * pola Pertemuan 9. Pencarian di database lebih tepat daripada memfilter
     * daftar yang mungkin sudah berubah.
     */
    private void beriCari() {
        String kata = txtCari.getText().trim();
        if (kata.isEmpty()) {
            tampilkan(semua);
            return;
        }
        try {
            tampilkan(layanan.cariAnak(host.getSekolahId(), kata));
        } catch (ServiceException ex) {
            status(ex.getMessage(), Tema.MERAH);
        }
    }

    private void isiForm(Anak anak) {
        idTerpilih = anak.getId();
        txtNama.setText(anak.getNama());
        cmbUsia.setSelectedItem(anak.getUsia());
        cmbKelas.setSelectedItem(anak.getKelas());
        int idx = indexWarna(anak.getWarna());
        cmbWarna.setSelectedIndex(idx);
        avatar.setInisial(anak.getInisial());
        avatar.setWarna(anak.getWarnaAwt());
        lblFormJudul.setText("Ubah Profil");
        btnHapus.setEnabled(true);
        lblStatus.setText(" ");
        try {
            akunTerpilih = auth.akunSiswa(anak.getId());
        } catch (ServiceException ex) {
            akunTerpilih = null;
        }
        if (akunTerpilih == null) {
            txtUsername.setText("");
            txtPassword.setText("");
            lblAkunInfo.setText("Belum punya akun. Isi password minimal 6 karakter.");
            lblAkunInfo.setForeground(Tema.KORAL);
        } else {
            txtUsername.setText(akunTerpilih.getUsername());
            txtPassword.setText("");
            lblAkunInfo.setText("Akun aktif. Kosongkan password bila tidak ingin mengganti.");
            lblAkunInfo.setForeground(Tema.TINTA_LEMBUT);
        }
    }

    private void bersih() {
        idTerpilih = 0;
        akunTerpilih = null;
        tabel.clearSelection();
        txtNama.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        cmbUsia.setSelectedItem(5);
        cmbKelas.setSelectedItem("TK A");
        cmbWarna.setSelectedIndex(0);
        avatar.setInisial("A");
        avatar.setWarna(Tema.KORAL);
        lblFormJudul.setText("Anak Baru");
        lblAkunInfo.setText("Username kosong akan dibuat otomatis dari nama anak.");
        lblAkunInfo.setForeground(Tema.TINTA_LEMBUT);
        btnHapus.setEnabled(false);
        lblStatus.setText(" ");
    }

    private void simpan() {
        try {
            Anak anak = new Anak(idTerpilih, host.getSekolahId(), txtNama.getText(),
                    (Integer) cmbUsia.getSelectedItem(),
                    (String) cmbKelas.getSelectedItem(), warnaHexTerpilih());
            String username = txtUsername.getText().trim().toLowerCase(java.util.Locale.ROOT);
            String password = new String(txtPassword.getPassword());
            Anak tersimpan = layanan.simpanAnakDenganAkun(host.getSekolahId(), anak,
                    username, password);
            idTerpilih = tersimpan.getId();
            refresh();
            int baris = cariBaris(idTerpilih);
            if (baris >= 0) {
                tabel.setRowSelectionInterval(baris, baris);
            }
            Pengguna akun = auth.akunSiswa(idTerpilih);
            String userTampil = akun == null ? username : akun.getUsername();
            status("Tersimpan. Login siswa: " + userTampil, Tema.HIJAU);
        } catch (DataTidakValidException ex) {
            status(ex.getMessage(), Tema.MERAH);
        } catch (ServiceException ex) {
            status(ex.getMessage(), Tema.MERAH);
        }
    }

    private void hapus() {
        if (idTerpilih <= 0) {
            return;
        }
        if (!host.konfirmasi("Hapus anak ini beserta seluruh riwayat belajarnya?")) {
            return;
        }
        try {
            layanan.hapusAnak(host.getSekolahId(), idTerpilih);
            bersih();
            refresh();
            status("Data anak sudah dihapus.", Tema.HIJAU);
        } catch (ServiceException ex) {
            status(ex.getMessage(), Tema.MERAH);
        }
    }

    private void status(String pesan, Color warna) {
        lblStatus.setText(pesan);
        lblStatus.setForeground(warna);
    }

    private int cariBaris(int id) {
        for (int i = 0; i < daftar.size(); i++) {
            if (daftar.get(i).getId() == id) {
                return i;
            }
        }
        return -1;
    }

    private int indexWarna(String hex) {
        for (int i = 0; i < HEX_WARNA.length; i++) {
            if (HEX_WARNA[i].equalsIgnoreCase(hex)) {
                return i;
            }
        }
        return 0;
    }

    private String warnaHexTerpilih() {
        int idx = Math.max(0, cmbWarna.getSelectedIndex());
        return HEX_WARNA[idx];
    }

    private Color warnaTerpilih() {
        return Color.decode(warnaHexTerpilih());
    }

    private class RendererWarna extends DefaultListCellRenderer {

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index,
                    isSelected, cellHasFocus);
            int i = index;
            if (i < 0 || i >= HEX_WARNA.length) {
                i = Math.max(0, cmbWarna.getSelectedIndex());
            }
            if (i < 0 || i >= HEX_WARNA.length) {
                i = 0;
            }
            label.setIcon(new IkonWarna(Color.decode(HEX_WARNA[i])));
            label.setIconTextGap(8);
            label.setBorder(new EmptyBorder(2, 6, 2, 6));
            return label;
        }
    }

    private static class IkonWarna implements javax.swing.Icon {

        private final Color warna;

        IkonWarna(Color warna) {
            this.warna = warna;
        }

        @Override
        public void paintIcon(Component c, java.awt.Graphics g, int x, int y) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warna);
            g2.fillOval(x, y, 12, 12);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 12;
        }

        @Override
        public int getIconHeight() {
            return 12;
        }
    }
}
