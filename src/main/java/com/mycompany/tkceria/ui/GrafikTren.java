package com.mycompany.tkceria.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/**
 * Grafik garis untuk tren nilai dari waktu ke waktu.
 *
 * <p>Dipakai di dashboard guru, halaman progres, dan dashboard orang tua.
 * Sumbu Y selalu 0-100 persen sehingga penurunan nilai langsung terlihat
 * tanpa perlu membaca angka di tabel.</p>
 */
public class GrafikTren extends JPanel {

    /** Satu titik data: label sumbu X dan nilai 0-100. */
    public record Titik(String label, double nilai) {

        public Titik {
            label = label == null ? "" : label;
            nilai = Math.max(0, Math.min(100, nilai));
        }
    }

    private final List<Titik> data = new ArrayList<>();
    private Color warna = Tema.TEAL;
    private String pesanKosong = "Belum ada data untuk ditampilkan.";

    public GrafikTren() {
        setOpaque(false);
        setPreferredSize(new Dimension(420, 190));
        setMinimumSize(new Dimension(220, 150));
    }

    public void setWarna(Color warna) {
        this.warna = warna == null ? Tema.TEAL : warna;
        repaint();
    }

    public void setPesanKosong(String pesan) {
        this.pesanKosong = pesan == null ? "Belum ada data." : pesan;
        repaint();
    }

    public void setData(List<Titik> dataBaru) {
        data.clear();
        if (dataBaru != null) {
            data.addAll(dataBaru);
        }
        repaint();
    }

    public boolean isEmpty() {
        return data.isEmpty();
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
            String teks = pesanKosong;
            g2.drawString(teks, (w - fm.stringWidth(teks)) / 2, h / 2);
            g2.dispose();
            return;
        }

        int kiri = 34;
        int kanan = 12;
        int atas = 18;
        int bawah = 26;
        int lebarPlot = Math.max(20, w - kiri - kanan);
        int tinggiPlot = Math.max(20, h - atas - bawah);

        g2.setFont(Tema.biasa(9));
        for (int i = 0; i <= 4; i++) {
            int nilai = i * 25;
            int y = atas + tinggiPlot - (int) Math.round(tinggiPlot * nilai / 100.0);
            g2.setColor(i == 0 ? new Color(0xE8D8C6) : new Color(0xF5EBDD));
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(kiri, y, kiri + lebarPlot, y);
            g2.setColor(Tema.TINTA_LEMBUT);
            String label = nilai + "";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, kiri - 6 - fm.stringWidth(label), y + 3);
        }

        int n = data.size();
        double[] xs = new double[n];
        double[] ys = new double[n];
        for (int i = 0; i < n; i++) {
            double porsi = n == 1 ? 0.5 : i / (double) (n - 1);
            xs[i] = kiri + porsi * lebarPlot;
            ys[i] = atas + tinggiPlot - (data.get(i).nilai() / 100.0) * tinggiPlot;
        }

        Path2D area = new Path2D.Double();
        area.moveTo(xs[0], atas + tinggiPlot);
        for (int i = 0; i < n; i++) {
            area.lineTo(xs[i], ys[i]);
        }
        area.lineTo(xs[n - 1], atas + tinggiPlot);
        area.closePath();
        g2.setPaint(new LinearGradientPaint(0, atas, 0, atas + tinggiPlot,
                new float[]{0f, 1f},
                new Color[]{Tema.transparan(warna.getRGB() & 0xFFFFFF, 70),
                    Tema.transparan(warna.getRGB() & 0xFFFFFF, 6)}));
        g2.fill(area);

        g2.setColor(warna);
        g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D garis = new Path2D.Double();
        garis.moveTo(xs[0], ys[0]);
        for (int i = 1; i < n; i++) {
            garis.lineTo(xs[i], ys[i]);
        }
        g2.draw(garis);

        g2.setFont(Tema.tebal(9));
        for (int i = 0; i < n; i++) {
            Color isi = Tema.warnaAkurasi(data.get(i).nilai());
            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Double(xs[i] - 5.5, ys[i] - 5.5, 11, 11));
            g2.setColor(isi);
            g2.fill(new Ellipse2D.Double(xs[i] - 3.6, ys[i] - 3.6, 7.2, 7.2));
        }

        if (n <= 7) {
            g2.setFont(Tema.tebal(9));
            FontMetrics fm = g2.getFontMetrics();
            for (int i = 0; i < n; i++) {
                String nilai = Tema.persen(data.get(i).nilai());
                int tx = (int) Math.round(xs[i] - fm.stringWidth(nilai) / 2.0);
                int ty = (int) Math.round(ys[i]) - 9;
                if (ty < fm.getAscent() + 2) {
                    ty = (int) Math.round(ys[i]) + 15;
                }
                tx = Math.max(2, Math.min(w - fm.stringWidth(nilai) - 2, tx));
                g2.setColor(Tema.TINTA);
                g2.drawString(nilai, tx, ty);
            }
        }

        g2.setFont(Tema.biasa(9));
        g2.setColor(Tema.TINTA_LEMBUT);
        FontMetrics fm = g2.getFontMetrics();
        int langkah = Math.max(1, (int) Math.ceil(n / 6.0));
        for (int i = 0; i < n; i += langkah) {
            String label = data.get(i).label();
            int tx = (int) Math.round(xs[i] - fm.stringWidth(label) / 2.0);
            tx = Math.max(1, Math.min(w - fm.stringWidth(label) - 1, tx));
            g2.drawString(label, tx, h - 8);
        }
        g2.dispose();
    }
}
