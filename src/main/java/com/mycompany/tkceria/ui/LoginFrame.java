package com.mycompany.tkceria.ui;

import com.mycompany.tkceria.Session;
import com.mycompany.tkceria.model.KategoriBelajar;
import com.mycompany.tkceria.model.Pengguna;
import com.mycompany.tkceria.service.AuthService;
import com.mycompany.tkceria.util.ServiceException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Rectangle;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/** Layar masuk untuk akun guru, siswa, dan orang tua. */
public class LoginFrame extends JFrame {

    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JLabel lblError = new JLabel(" ");
    private final TombolBulat btnMasuk = new TombolBulat("Masuk ke TK Ceria", Tema.TEAL, Color.WHITE);
    private final AuthService auth = new AuthService();

    public LoginFrame() {
        setTitle("TK Ceria - Masuk Guru, Siswa, atau Orang Tua");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Rectangle area = Tema.areaKerja();
        int lebar = Math.min(1000, Math.max(900, area.width - 40));
        int tinggi = Math.min(640, Math.max(580, area.height - 40));
        setSize(lebar, tinggi);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);

        LatarPanel akar = new LatarPanel(new BorderLayout());
        akar.add(new PanelMerek(), BorderLayout.WEST);
        akar.add(buatForm(), BorderLayout.CENTER);
        setContentPane(akar);
        txtUsername.requestFocusInWindow();
    }

    private JPanel buatForm() {
        JPanel isi = new JPanel(new GridBagLayout());
        isi.setOpaque(false);

        KartuPanel kartu = new KartuPanel(Color.WHITE);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBorder(new EmptyBorder(28, 32, 26, 32));
        kartu.setPreferredSize(new Dimension(410, 472));

        JLabel badge = new JLabel("AKUN GURU, SISWA & ORANG TUA");
        badge.setFont(Tema.tebal(10));
        badge.setForeground(Tema.TEAL);
        badge.setAlignmentX(LEFT_ALIGNMENT);
        kartu.add(badge);
        kartu.add(Box.createVerticalStrut(5));

        JLabel judul = new JLabel("Selamat datang!");
        judul.setFont(Tema.judul(28));
        judul.setForeground(Tema.TINTA);
        judul.setAlignmentX(LEFT_ALIGNMENT);
        kartu.add(judul);
        kartu.add(Box.createVerticalStrut(3));

        JLabel sub = new JLabel("Masuk dengan akun dari sekolahmu.");
        sub.setFont(Tema.biasa(12));
        sub.setForeground(Tema.TINTA_LEMBUT);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        kartu.add(sub);
        kartu.add(Box.createVerticalStrut(20));

        JLabel labelUser = new JLabel("Nama pengguna");
        labelUser.setFont(Tema.tebal(11));
        labelUser.setForeground(Tema.TINTA);
        labelUser.setAlignmentX(LEFT_ALIGNMENT);
        kartu.add(labelUser);
        kartu.add(Box.createVerticalStrut(2));
        Tema.gayaField(txtUsername);
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtUsername.setAlignmentX(LEFT_ALIGNMENT);
        kartu.add(txtUsername);
        kartu.add(Box.createVerticalStrut(12));

        JLabel labelPass = new JLabel("Kata sandi");
        labelPass.setFont(Tema.tebal(11));
        labelPass.setForeground(Tema.TINTA);
        labelPass.setAlignmentX(LEFT_ALIGNMENT);
        kartu.add(labelPass);
        kartu.add(Box.createVerticalStrut(2));
        Tema.gayaField(txtPassword);
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtPassword.setAlignmentX(LEFT_ALIGNMENT);
        kartu.add(txtPassword);
        kartu.add(Box.createVerticalStrut(5));

        lblError.setFont(Tema.biasa(11));
        lblError.setForeground(Tema.MERAH);
        lblError.setAlignmentX(LEFT_ALIGNMENT);
        lblError.setPreferredSize(new Dimension(100, 18));
        lblError.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        kartu.add(lblError);
        kartu.add(Box.createVerticalStrut(8));

        btnMasuk.setFont(Tema.tebal(14));
        btnMasuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btnMasuk.setPreferredSize(new Dimension(300, 46));
        btnMasuk.setAlignmentX(LEFT_ALIGNMENT);
        btnMasuk.addActionListener(e -> masuk());
        kartu.add(btnMasuk);
        kartu.add(Box.createVerticalStrut(14));

        KartuPanel demo = new KartuPanel(Tema.KREM, new BorderLayout(8, 0));
        demo.setBorder(new EmptyBorder(8, 12, 8, 12));
        demo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));
        demo.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lblDemo = new JLabel("Akun demo");
        lblDemo.setFont(Tema.tebal(10));
        lblDemo.setForeground(Tema.TINTA_LEMBUT);
        JPanel daftarDemo = new JPanel(new GridLayout(3, 1, 0, 1));
        daftarDemo.setOpaque(false);
        JLabel guruDemo = new JLabel("Guru: guru / ceria123");
        guruDemo.setFont(Tema.tebal(10));
        guruDemo.setForeground(Tema.TINTA);
        JLabel siswaDemo = new JLabel("Siswa: aisyah / ceria123");
        siswaDemo.setFont(Tema.biasa(10));
        siswaDemo.setForeground(Tema.TINTA);
        JLabel ortuDemo = new JLabel("Orang tua: orangtua / ceria123");
        ortuDemo.setFont(Tema.biasa(10));
        ortuDemo.setForeground(Tema.TINTA);
        daftarDemo.add(guruDemo);
        daftarDemo.add(siswaDemo);
        daftarDemo.add(ortuDemo);
        demo.add(lblDemo, BorderLayout.WEST);
        demo.add(daftarDemo, BorderLayout.CENTER);
        kartu.add(demo);
        kartu.add(Box.createVerticalStrut(10));

        JLabel catatan = new JLabel("Orang tua memantau satu anak lewat akun yang dibuat guru.");
        catatan.setFont(Tema.biasa(10));
        catatan.setForeground(Tema.TINTA_LEMBUT);
        catatan.setAlignmentX(LEFT_ALIGNMENT);
        kartu.add(catatan);

        isi.add(kartu);
        getRootPane().setDefaultButton(btnMasuk);
        txtPassword.addActionListener(e -> masuk());
        return isi;
    }

    private void masuk() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            lblError.setText("Nama pengguna dan kata sandi wajib diisi.");
            return;
        }
        try {
            Pengguna pengguna = auth.login(user, pass);
            if (pengguna == null) {
                lblError.setText("Nama pengguna atau kata sandi belum tepat.");
                txtPassword.setText("");
                txtPassword.requestFocusInWindow();
                return;
            }
            if (pengguna.isSiswa() && pengguna.getAnakId() <= 0) {
                lblError.setText("Akun siswa belum terhubung ke data anak.");
                return;
            }
            if (pengguna.isOrangTua() && pengguna.getAnakId() <= 0) {
                lblError.setText("Akun orang tua belum terhubung ke data anak.");
                return;
            }
            Session.login(pengguna);
            auth.catatLogin(pengguna);
            dispose();
            new MainFrame().setVisible(true);
        } catch (ServiceException ex) {
            lblError.setText(ex.getMessage());
        }
    }

    /** Panel kiri dengan merek dan empat ikon kategori. */
    private static class PanelMerek extends JPanel {

        PanelMerek() {
            setOpaque(false);
            setPreferredSize(new Dimension(430, 0));
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(new EmptyBorder(32, 36, 28, 36));

            KartuPanel logo = new KartuPanel(Color.WHITE);
            logo.setLayout(new BorderLayout());
            logo.setPreferredSize(new Dimension(56, 56));
            logo.setMaximumSize(new Dimension(56, 56));
            logo.setAlignmentX(LEFT_ALIGNMENT);
            JLabel isiLogo = new JLabel("TK", JLabel.CENTER);
            isiLogo.setFont(Tema.judul(19));
            isiLogo.setForeground(Tema.TEAL_TUA);
            logo.add(isiLogo, BorderLayout.CENTER);
            add(logo);
            add(Box.createVerticalStrut(18));

            JLabel judul = new JLabel("TK CERIA");
            judul.setFont(Tema.judul(34));
            judul.setForeground(Color.WHITE);
            judul.setAlignmentX(LEFT_ALIGNMENT);
            add(judul);

            JLabel sub = new JLabel("Belajar sambil bermain");
            sub.setFont(Tema.biasa(13));
            sub.setForeground(Tema.transparan(0xFFFFFF, 210));
            sub.setAlignmentX(LEFT_ALIGNMENT);
            add(sub);
            add(Box.createVerticalStrut(18));

            JPanel grid = new JPanel(new GridLayout(2, 2, 10, 10));
            grid.setOpaque(false);
            grid.setMaximumSize(new Dimension(350, 296));
            grid.setAlignmentX(LEFT_ALIGNMENT);
            for (KategoriBelajar kategori : KategoriBelajar.values()) {
                KartuPanel kartu = new KartuPanel(Color.WHITE);
                kartu.setLayout(new BorderLayout(0, 1));
                kartu.setBorder(new EmptyBorder(7, 7, 7, 7));
                JLabel ikon = new JLabel();
                var gambar = Tema.ikon(kategori.getIkon(), 84, 92);
                if (gambar != null) {
                    ikon.setIcon(new javax.swing.ImageIcon(gambar));
                }
                ikon.setHorizontalAlignment(JLabel.CENTER);
                kartu.add(ikon, BorderLayout.CENTER);
                JLabel nama = new JLabel(kategori.getLabel(), JLabel.CENTER);
                nama.setFont(Tema.tebal(11));
                nama.setForeground(Tema.TINTA);
                kartu.add(nama, BorderLayout.SOUTH);
                grid.add(kartu);
            }
            add(grid);
            add(Box.createVerticalGlue());

            JLabel bawah = new JLabel("Hewan \u2022 Huruf \u2022 Angka \u2022 Bentuk");
            bawah.setFont(Tema.biasa(10));
            bawah.setForeground(Tema.transparan(0xFFFFFF, 185));
            bawah.setAlignmentX(LEFT_ALIGNMENT);
            add(Box.createVerticalStrut(14));
            add(bawah);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, Tema.TEAL_TUA, w, h, new Color(0x3DB79A)));
            g2.fillRect(0, 0, w, h);
            g2.setColor(Tema.transparan(0xFFFFFF, 25));
            g2.fillOval(-100, -120, 340, 340);
            g2.fillOval(w - 170, h - 160, 300, 300);
            g2.setColor(Tema.transparan(0xFFFFFF, 90));
            for (int i = 0; i < 7; i++) {
                int x = 34 + i * 53;
                int y = h - 92 + (i % 2) * 18;
                g2.fillOval(x, y, 4, 4);
            }
            g2.setColor(Tema.transparan(0xFFFFFF, 35));
            g2.fillOval(w - 70, 96, 18, 18);
            g2.fillOval(w - 118, 206, 10, 10);
            g2.dispose();
        }
    }
}
