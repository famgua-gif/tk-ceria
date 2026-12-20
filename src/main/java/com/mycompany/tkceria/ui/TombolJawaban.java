package com.mycompany.tkceria.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import javax.swing.JButton;

/** Tombol jawaban besar dengan status benar/salah yang jelas. */
public class TombolJawaban extends JButton {

    public enum Status {
        NORMAL, BENAR, SALAH, PUDAR
    }

    private Status status = Status.NORMAL;
    private final Color aksen;
    private boolean hover;

    public TombolJawaban(String teks, Color aksen) {
        super(teks);
        this.aksen = aksen;
        setFont(Tema.tebal(18));
        setForeground(Tema.TINTA);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    public void setStatus(Status status) {
        this.status = status;
        repaint();
    }

    public Status getStatus() {
        return status;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        Color isi;
        Color garis;
        Color teks;
        switch (status) {
            case BENAR -> {
                isi = Tema.HIJAU_MUDA;
                garis = Tema.HIJAU;
                teks = Tema.TEAL_TUA;
            }
            case SALAH -> {
                isi = Tema.MERAH_MUDA;
                garis = Tema.MERAH;
                teks = new Color(0x9E3B42);
            }
            case PUDAR -> {
                isi = new Color(0xFDFAF6);
                garis = new Color(0xEDE2D5);
                teks = Tema.TINTA_LEMBUT;
            }
            default -> {
                isi = hover && isEnabled() ? TombolBulat.campur(aksen, Color.WHITE, 0.90)
                        : Color.WHITE;
                garis = hover && isEnabled() ? aksen : Tema.GARIS;
                teks = Tema.TINTA;
            }
        }
        g2.setColor(Tema.transparan(0x5B3A29, 16));
        g2.fillRoundRect(2, 4, Math.max(0, w - 4), Math.max(0, h - 5), 18, 18);
        g2.setColor(isi);
        g2.fillRoundRect(0, 0, Math.max(0, w - 2), Math.max(0, h - 2), 18, 18);
        g2.setColor(garis);
        g2.setStroke(new BasicStroke(status == Status.NORMAL ? 1.4f : 2.2f));
        g2.drawRoundRect(1, 1, Math.max(0, w - 4), Math.max(0, h - 4), 18, 18);

        String label = getText();
        g2.setFont(getFont());
        g2.setColor(teks);
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(label)) / 2;
        int ty = (h - 2 - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(label, tx, ty);

        if (status == Status.BENAR || status == Status.SALAH) {
            int cx = w - 25;
            int cy = h / 2 - 1;
            g2.setColor(status == Status.BENAR ? Tema.HIJAU : Tema.MERAH);
            g2.fillOval(cx - 10, cy - 10, 20, 20);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (status == Status.BENAR) {
                Path2D cek = new Path2D.Double();
                cek.moveTo(cx - 5, cy);
                cek.lineTo(cx - 1, cy + 4);
                cek.lineTo(cx + 6, cy - 5);
                g2.draw(cek);
            } else {
                g2.drawLine(cx - 4, cy - 4, cx + 4, cy + 4);
                g2.drawLine(cx + 4, cy - 4, cx - 4, cy + 4);
            }
        }
        g2.dispose();
    }
}
