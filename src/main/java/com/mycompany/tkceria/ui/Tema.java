package com.mycompany.tkceria.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;

/** Warna, font, ikon, dan gaya komponen yang dipakai di seluruh aplikasi. */
public final class Tema {

    public static final Color LATAR = new Color(0xFFF8EE);
    public static final Color LATAR_2 = new Color(0xFFF1DE);
    public static final Color KARTU = Color.WHITE;
    public static final Color TINTA = new Color(0x3C2F2F);
    public static final Color TINTA_LEMBUT = new Color(0x5F5149);
    public static final Color GARIS = new Color(0xF0E1D0);
    public static final Color KREM = new Color(0xFFF4E6);
    public static final Color KREM_TUA = new Color(0xF7E7D2);
    public static final Color TEAL = new Color(0x2A9D8F);
    public static final Color TEAL_TUA = new Color(0x1F6F64);
    public static final Color TEAL_MUDA = new Color(0xE3F5F0);
    public static final Color KORAL = new Color(0xEF6F7A);
    public static final Color KORAL_MUDA = new Color(0xFFE6E8);
    public static final Color KUNING = new Color(0xF2B705);
    public static final Color KUNING_MUDA = new Color(0xFFF2C4);
    public static final Color BIRU = new Color(0x3E8EF7);
    public static final Color BIRU_MUDA = new Color(0xE1F0FF);
    public static final Color UNGU = new Color(0x9B5DE5);
    public static final Color UNGU_MUDA = new Color(0xEFE4FF);
    public static final Color HIJAU = new Color(0x43AA8B);
    public static final Color HIJAU_MUDA = new Color(0xE7F7EF);
    public static final Color MERAH = new Color(0xD95C63);
    public static final Color MERAH_MUDA = new Color(0xFFE8E8);

    private static final String FAMILI_JUDUL = pilihFont("Comic Sans MS", "Segoe UI", "SansSerif");
    private static final String FAMILI_BODY = pilihFont("Segoe UI", "SansSerif");
    private static final String FAMILI_SIMBOL = pilihFont("Segoe UI Symbol", "Segoe UI Emoji",
            "Segoe UI", "SansSerif");
    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");
    private static final Map<String, BufferedImage> CACHE_GAMBAR = new HashMap<>();
    private static final Set<String> FONT_TERSEDIA = new HashSet<>();

    static {
        for (String f : GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames()) {
            FONT_TERSEDIA.add(f);
        }
    }

    private Tema() {
    }

    public static Font judul(int ukuran) {
        return new Font(FAMILI_JUDUL, Font.BOLD, ukuran);
    }

    public static Font tebal(int ukuran) {
        return new Font(FAMILI_BODY, Font.BOLD, ukuran);
    }

    public static Font biasa(int ukuran) {
        return new Font(FAMILI_BODY, Font.PLAIN, ukuran);
    }

    /** Font yang dipakai untuk simbol bintang/panah agar tidak tampil kotak. */
    public static Font simbol(int ukuran) {
        return new Font(FAMILI_SIMBOL, Font.PLAIN, ukuran);
    }

    public static Locale localeId() {
        return LOCALE_ID;
    }

    public static boolean perluSimbol(String teks) {
        if (teks == null) {
            return false;
        }
        for (int i = 0; i < teks.length(); i++) {
            char c = teks.charAt(i);
            if (c == '\u2605' || c == '\u2606' || c == '\u25B6'
                    || c == '\u2192' || c == '\u2190' || c == '\u2022') {
                return true;
            }
        }
        return false;
    }

    public static Color warnaAkurasi(double akurasi) {
        if (akurasi >= 80) {
            return HIJAU;
        }
        if (akurasi >= 60) {
            return KUNING;
        }
        return KORAL;
    }

    public static Color transparan(int rgb, int alpha) {
        return new Color((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF,
                Math.max(0, Math.min(255, alpha)));
    }

    public static String bintangTeks(int bintang) {
        int n = Math.max(0, Math.min(3, bintang));
        return "\u2605".repeat(n) + "\u2606".repeat(3 - n);
    }

    public static String persen(double nilai) {
        return String.format(Locale.US, "%.0f%%", nilai);
    }

    public static String sapaan() {
        int jam = LocalDateTime.now().getHour();
        if (jam < 11) {
            return "Selamat pagi";
        }
        if (jam < 15) {
            return "Selamat siang";
        }
        if (jam < 18) {
            return "Selamat sore";
        }
        return "Selamat malam";
    }

    public static String tanggalIndo() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern(
                "EEEE, d MMMM yyyy", LOCALE_ID));
    }

    public static Rectangle areaKerja() {
        return GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
    }

    public static BufferedImage ikon(String path, int lebar, int tinggi) {
        String kunci = path + "#" + lebar + "x" + tinggi;
        BufferedImage gambar = CACHE_GAMBAR.get(kunci);
        if (gambar != null) {
            return gambar;
        }
        try (InputStream in = Tema.class.getResourceAsStream(path)) {
            if (in == null) {
                return null;
            }
            BufferedImage asli = ImageIO.read(in);
            if (asli == null) {
                return null;
            }
            BufferedImage hasil = new BufferedImage(lebar, tinggi, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = hasil.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Image skala = asli.getScaledInstance(lebar, tinggi, Image.SCALE_SMOOTH);
            g.drawImage(skala, 0, 0, null);
            g.dispose();
            CACHE_GAMBAR.put(kunci, hasil);
            return hasil;
        } catch (Exception ex) {
            return null;
        }
    }

    public static void gayaField(JTextField field) {
        field.setFont(biasa(14));
        field.setForeground(TINTA);
        field.setCaretColor(TINTA);
        field.setBackground(Color.WHITE);
        field.setBorder(new CompoundBorder(
                new LineBorder(GARIS, 1, true), new EmptyBorder(8, 12, 8, 12)));
        field.setPreferredSize(new Dimension(220, 40));
    }

    public static void gayaCombo(JComboBox<?> combo) {
        combo.setFont(biasa(14));
        combo.setForeground(TINTA);
        combo.setBackground(Color.WHITE);
        combo.setBorder(new CompoundBorder(
                new LineBorder(GARIS, 1, true), new EmptyBorder(2, 8, 2, 4)));
        combo.setPreferredSize(new Dimension(220, 40));
        combo.setMaximumRowCount(8);
    }

    public static void gayaTabel(JTable tabel) {
        tabel.setFont(biasa(13));
        tabel.setForeground(TINTA);
        tabel.setBackground(Color.WHITE);
        tabel.setRowHeight(32);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setGridColor(new Color(0xF6ECE0));
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setSelectionBackground(new Color(0xFFF0D1));
        tabel.setSelectionForeground(TINTA);
        tabel.setFillsViewportHeight(true);
        tabel.setFocusable(false);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getTableHeader().setFont(tebal(12));
        tabel.getTableHeader().setForeground(TINTA_LEMBUT);
        tabel.getTableHeader().setBackground(KREM);
        tabel.getTableHeader().setPreferredSize(new Dimension(0, 34));
        tabel.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS));

        DefaultTableCellRenderer header = new DefaultTableCellRenderer();
        header.setOpaque(true);
        header.setBackground(KREM);
        header.setForeground(TINTA_LEMBUT);
        header.setFont(tebal(12));
        header.setBorder(new EmptyBorder(8, 10, 8, 10));
        tabel.getTableHeader().setDefaultRenderer(header);

        DefaultTableCellRenderer sel = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected,
                        false, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        };
        tabel.setDefaultRenderer(Object.class, sel);
    }

    public static JScrollPane scroll(Component isi) {
        JScrollPane sp = new JScrollPane(isi);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        sp.setBackground(Color.WHITE);
        sp.setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        return sp;
    }

    public static void siapkanDialog() {
        javax.swing.UIManager.put("OptionPane.messageFont", biasa(13));
        javax.swing.UIManager.put("OptionPane.buttonFont", tebal(13));
        javax.swing.UIManager.put("OptionPane.background", KARTU);
        javax.swing.UIManager.put("Panel.background", KARTU);
    }

    public static void garisTebal(Graphics2D g, float tebal, Color warna) {
        g.setStroke(new BasicStroke(tebal, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(warna);
    }

    private static String pilihFont(String... pilihan) {
        Set<String> ada = new HashSet<>();
        for (String f : GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames()) {
            ada.add(f.toLowerCase(Locale.ROOT));
        }
        for (String p : pilihan) {
            if (ada.contains(p.toLowerCase(Locale.ROOT))) {
                return p;
            }
        }
        return "SansSerif";
    }

    public static Insets padding(int atas, int kiri, int bawah, int kanan) {
        return new Insets(atas, kiri, bawah, kanan);
    }
}
