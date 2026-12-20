package com.mycompany.tkceria.ui;

import java.awt.BorderLayout;
import java.awt.LayoutManager;
import javax.swing.JPanel;

/** Base class halaman utama. Setiap halaman wajib bisa memuat ulang datanya. */
public abstract class AppPanel extends JPanel {

    protected final MainFrame host;

    public AppPanel(MainFrame host) {
        this(host, new BorderLayout(0, 14));
    }

    public AppPanel(MainFrame host, LayoutManager layout) {
        this.host = host;
        setOpaque(false);
        setLayout(layout);
    }

    /** Dipanggil setiap halaman ditampilkan agar data selalu segar. */
    public abstract void refresh();
}
