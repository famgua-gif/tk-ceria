package com.mycompany.tkceria;

import com.mycompany.tkceria.model.Pengguna;

/** Menyimpan guru yang sedang masuk selama aplikasi berjalan. */
public final class Session {

    private static Pengguna pengguna;

    private Session() {
    }

    public static void login(Pengguna p) {
        pengguna = p;
    }

    public static Pengguna getPengguna() {
        return pengguna;
    }

    public static boolean adaSesi() {
        return pengguna != null;
    }

    public static void logout() {
        pengguna = null;
    }
}
