package com.mycompany.tkceria.util;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Menyimpan dan membaca gambar soal milik guru.
 *
 * <p>Gambar disalin ke folder {@code assets/gambar-soal} di samping file
 * database. Yang disimpan di database hanya path relatifnya, sehingga proyek
 * tetap bisa dipindah tanpa kehilangan gambar. Paket rilis memakai
 * {@code -Dtkceria.data=<folder aplikasi>} agar path tetap benar dari direktori
 * kerja mana pun. Gambar bawaan yang terbundel di dalam JAR juga dibaca lewat
 * classpath bila tidak ada di folder data.</p>
 */
public final class AsetGambar {

    public static final String FOLDER = "assets/gambar-soal";
    private static final String[] EKSTENSI = {"png", "jpg", "jpeg", "gif", "bmp"};
    private static final DateTimeFormatter CAP = DateTimeFormatter.ofPattern(
            "yyyyMMdd-HHmmss-SSS", Locale.ROOT);
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();
    private static final Path BASIS = Path.of(System.getProperty("tkceria.data", "."));

    private AsetGambar() {
    }

    private static Path path(String relatif) {
        return BASIS.resolve(relatif);
    }

    public static Path folder() {
        Path path = path(FOLDER);
        try {
            Files.createDirectories(path);
        } catch (IOException ex) {
            // Folder dibuat saat menyimpan; membaca tetap jalan tanpa folder.
        }
        return path;
    }

    /** Salin gambar pilihan guru ke folder aset, lalu kembalikan path relatifnya. */
    public static String simpan(File sumber) throws IOException {
        if (sumber == null || !sumber.isFile()) {
            throw new IOException("Berkas gambar tidak ditemukan.");
        }
        String nama = sumber.getName();
        int titik = nama.lastIndexOf('.');
        String ekstensi = titik >= 0 ? nama.substring(titik + 1).toLowerCase(Locale.ROOT) : "";
        if (!didukung(ekstensi)) {
            throw new IOException("Format gambar harus PNG, JPG, GIF, atau BMP.");
        }
        String dasar = titik > 0 ? nama.substring(0, titik) : nama;
        String bersih = dasar.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        if (bersih.isBlank()) {
            bersih = "gambar";
        }
        if (bersih.length() > 28) {
            bersih = bersih.substring(0, 28);
        }
        String namaBaru = bersih + "-" + LocalDateTime.now().format(CAP) + "." + ekstensi;
        Path tujuan = folder().resolve(namaBaru);
        Files.copy(sumber.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);
        CACHE.clear();
        return FOLDER + "/" + namaBaru;
    }

    public static boolean didukung(String ekstensi) {
        if (ekstensi == null) {
            return false;
        }
        String e = ekstensi.toLowerCase(Locale.ROOT);
        for (String d : EKSTENSI) {
            if (d.equals(e)) {
                return true;
            }
        }
        return false;
    }

    public static boolean ada(String path) {
        if (path == null || path.isBlank()) {
            return false;
        }
        if (Files.isRegularFile(path(path))) {
            return true;
        }
        return AsetGambar.class.getResource("/" + path) != null;
    }

    /** Membaca gambar apa adanya, dengan cache agar tidak disk baca berulang. */
    public static BufferedImage muat(String path) {
        if (!ada(path)) {
            return null;
        }
        BufferedImage gambar = CACHE.get(path);
        if (gambar != null) {
            return gambar;
        }
        try {
            File berkas = path(path).toFile();
            if (berkas.isFile()) {
                gambar = ImageIO.read(berkas);
            } else {
                try (InputStream in = AsetGambar.class.getResourceAsStream("/" + path)) {
                    if (in != null) {
                        gambar = ImageIO.read(in);
                    }
                }
            }
            if (gambar != null) {
                CACHE.put(path, gambar);
            }
            return gambar;
        } catch (IOException ex) {
            return null;
        }
    }

    /** Mengubah ukuran gambar agar muat di kotak tanpa merusak proporsi. */
    public static BufferedImage sesuaikan(BufferedImage asli, int lebar, int tinggi) {
        if (asli == null || lebar <= 0 || tinggi <= 0) {
            return null;
        }
        double skala = Math.min(lebar / (double) asli.getWidth(),
                tinggi / (double) asli.getHeight());
        int w = Math.max(1, (int) Math.round(asli.getWidth() * skala));
        int h = Math.max(1, (int) Math.round(asli.getHeight() * skala));
        BufferedImage hasil = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = hasil.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(asli.getScaledInstance(w, h, Image.SCALE_SMOOTH), 0, 0, null);
        g.dispose();
        return hasil;
    }

    /** Menggambar gambar agar muat di kotak tanpa merusak proporsi. */
    public static boolean gambarPas(Graphics2D g, String path, int x, int y,
            int lebar, int tinggi) {
        BufferedImage asli = muat(path);
        if (asli == null) {
            return false;
        }
        BufferedImage pas = sesuaikan(asli, lebar, tinggi);
        if (pas == null) {
            return false;
        }
        g.drawImage(pas, x + (lebar - pas.getWidth()) / 2,
                y + (tinggi - pas.getHeight()) / 2, null);
        return true;
    }

    public static void kosongkanCache() {
        CACHE.clear();
    }
}
