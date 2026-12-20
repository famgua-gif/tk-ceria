package com.mycompany.tkceria;

import com.mycompany.tkceria.ui.LoginFrame;
import com.mycompany.tkceria.ui.Tema;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Titik masuk aplikasi TK Ceria. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Tetap pakai look and feel bawaan Java.
            }
            Tema.siapkanDialog();
            try {
                Database.initialize();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null,
                        "Database tidak bisa disiapkan.\n" + ex.getMessage(),
                        "TK Ceria", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new LoginFrame().setVisible(true);
        });
    }
}
