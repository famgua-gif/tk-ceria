package com.mycompany.tkceria.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/**
 * Panel kartu yang bisa diklik. Dipakai untuk kartu anak dan kartu kategori.
 * Listener dipasang juga ke komponen anak agar seluruh area kartu responsif.
 */
public class KartuKlik extends JPanel {

    private Color warna;
    private int radius = 24;
    private Runnable aksi;
    private boolean hover;
    private Color aksen = Tema.TEAL;

    public KartuKlik(Color warna, Runnable aksi) {
        this.warna = warna;
        this.aksi = aksi;
        setLayout(new java.awt.BorderLayout());
        setOpaque(false);
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        getInputMap(JComponent.WHEN_FOCUSED).put(
                KeyStroke.getKeyStroke("SPACE"), "klik");
        getInputMap(JComponent.WHEN_FOCUSED).put(
                KeyStroke.getKeyStroke("ENTER"), "klik");
        getActionMap().put("klik", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                jalankan();
            }
        });
        pasang(this);
    }

    public void setAksen(Color aksen) {
        this.aksen = aksen;
        repaint();
    }

    public void setWarna(Color warna) {
        this.warna = warna;
        repaint();
    }

    public void setRadius(int radius) {
        this.radius = Math.max(0, radius);
        repaint();
    }

    public int getRadius() {
        return radius;
    }

    public void setAksi(Runnable aksi) {
        this.aksi = aksi;
    }

    @Override
    public void addImpl(Component comp, Object constraints, int index) {
        super.addImpl(comp, constraints, index);
        pasang(comp);
    }

    private void pasang(Component c) {
        if (!(c instanceof JComponent)) {
            return;
        }
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter listener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    jalankan();
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (!hover) {
                    hover = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (getMousePosition(true) == null && hover) {
                    hover = false;
                    repaint();
                }
            }
        };
        c.addMouseListener(listener);
        if (c instanceof Container cont) {
            for (Component anak : cont.getComponents()) {
                pasang(anak);
            }
        }
    }

    private void jalankan() {
        if (aksi != null) {
            aksi.run();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(Tema.transparan(0x5B3A29, 22));
        g2.fillRoundRect(2, 4, Math.max(0, w - 4), Math.max(0, h - 5), radius, radius);
        Color isi = hover ? TombolBulat.campur(warna, Color.WHITE, 0.18) : warna;
        g2.setColor(isi);
        g2.fillRoundRect(0, 0, Math.max(0, w - 2), Math.max(0, h - 2), radius, radius);
        if (hover || hasFocus()) {
            g2.setColor(aksen);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, Math.max(0, w - 4), Math.max(0, h - 4), radius, radius);
        }
        g2.dispose();
        // KartuKlik sengaja tidak memanggil super.paintComponent agar latar
        // kartu tetap bersih; komponen anak digambar oleh Swing setelah ini.
    }
}
