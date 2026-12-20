package com.mycompany.tkceria.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/**
 * Grafik batang untuk jumlah aktivitas per hari.
 *
 * <p>Dipakai halaman orang tua. Batang yang tinggi berarti anak banyak membuka
 * aplikasi hari itu, sedangkan batang kosong menandakan hari tanpa aktivitas.
 * Perbedaan seperti ini lebih cepat terbaca daripada tabel angka.</p>
 */
public class GrafikBatang extends JPanel {

    /** Satu batang: label hari dan jumlah aktivitas. */
    public record Batang(String label, int nilai) {

        public Batang {
            label = label == null ? "" : label;
            nilai = Math.max(0, nilai);
        }
    }

    private final List<Batang> data = new ArrayList<>();
    private Color warna = Tema.TEAL;
    private String pesanKosong = "Belum ada aktivitas.";

    public GrafikBatang() {
        setOpaque(false);
        setPreferredSize(new Dimension(420, 170));
        setMinimumSize(new Dimension(220, 130));
    }

    public void setWarna(Color warna) {
        this.warna = warna == null ? Tema.TEAL : warna;
        repaint();
    }

    public void setPesanKosong(String pesan) {
        this.pesanKosong = pesan == null ? "Belum ada aktivitas." : pesan;
        repaint();
    }

    public void setData(List<Batang> dataBaru) {
        data.clear();
        if (dataBaru != null) {
            data.addAll(dataBaru);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        if (data.isEmpty()) {
            g2.setFont(Tema.biasa(11));
            g2.setColor(Tema.TINTA_LEMBUT);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(pesanKosong, (w - fm.stringWidth(pesanKosong)) / 2, h / 2);
            g2.dispose();
            return;
        }

        int kiri = 30;
        int kanan = 10;
        int atas = 22;
        int bawah = 26;
        int lebarPlot = Math.max(20, w - kiri - kanan);
        int tinggiPlot = Math.max(20, h - atas - bawah);

        int maks = 1;
        for (Batang b : data) {
            maks = Math.max(maks, b.nilai());
        }
        int skalaAtas = Math.max(2, maks);

        g2.setFont(Tema.biasa(9));
        for (int i = 0; i <= 2; i++) {
            int nilai = (int) Math.round(skalaAtas * i / 2.0);
            int y = atas + tinggiPlot - (int) Math.round(tinggiPlot * i / 2.0);
            g2.setColor(i == 0 ? new Color(0xE8D8C6) : new Color(0xF5EBDD));
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(kiri, y, kiri + lebarPlot, y);
            g2.setColor(Tema.TINTA_LEMBUT);
            String label = String.valueOf(nilai);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, kiri - 6 - fm.stringWidth(label), y + 3);
        }

        int n = data.size();
        double jarak = lebarPlot / (double) n;
        double lebarBatang = Math.max(6, Math.min(34, jarak * 0.56));

        for (int i = 0; i < n; i++) {
            Batang b = data.get(i);
            double tinggi = b.nilai() == 0 ? 0
                    : Math.max(4, tinggiPlot * b.nilai() / (double) skalaAtas);
            double cx = kiri + jarak * i + jarak / 2.0;
            double x = cx - lebarBatang / 2.0;
            double y = atas + tinggiPlot - tinggi;
            if (tinggi > 0) {
                g2.setColor(Tema.transparan(warna.getRGB() & 0xFFFFFF, 35));
                g2.fill(new RoundRectangle2D.Double(x, atas, lebarBatang,
                        Math.max(tinggi, tinggiPlot * 0.02), lebarBatang, lebarBatang));
                g2.setColor(warna);
                g2.fill(new RoundRectangle2D.Double(x, y, lebarBatang, tinggi,
                        lebarBatang, lebarBatang));
            } else {
                g2.setColor(new Color(0xEFE3D4));
                g2.fill(new RoundRectangle2D.Double(x, atas + tinggiPlot - 3,
                        lebarBatang, 3, 3, 3));
            }
            if (b.nilai() > 0) {
                g2.setFont(Tema.tebal(9));
                g2.setColor(Tema.TINTA);
                String nilai = String.valueOf(b.nilai());
                FontMetrics fm = g2.getFontMetrics();
                int tx = (int) Math.round(cx - fm.stringWidth(nilai) / 2.0);
                tx = Math.max(2, Math.min(w - fm.stringWidth(nilai) - 2, tx));
                g2.drawString(nilai, tx, (int) Math.round(y) - 5);
            }
            g2.setFont(Tema.biasa(9));
            g2.setColor(Tema.TINTA_LEMBUT);
            String label = b.label();
            FontMetrics fm = g2.getFontMetrics();
            int tx = (int) Math.round(cx - fm.stringWidth(label) / 2.0);
            tx = Math.max(1, Math.min(w - fm.stringWidth(label) - 1, tx));
            g2.drawString(label, tx, h - 8);
        }
        g2.dispose();
    }
}
