package com.mycompany.tkceria.ui;

/** Kontrak sesi permainan yang bisa ditinggalkan lewat navigasi sidebar. */
public interface SesiPermainan {

    /**
     * Dipanggil sebelum berpindah halaman. Mengembalikan {@code true} bila
     * pengguna boleh pergi, atau {@code false} bila sesi masih ingin
     * dilanjutkan.
     */
    boolean konfirmasiKeluarTanpaPindah();
}
