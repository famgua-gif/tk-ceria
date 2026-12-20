package com.mycompany.tkceria.util;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Nada pendek untuk memberi umpan balik saat anak menjawab.
 *
 * <p>Tidak memakai file audio, sehingga aplikasi tetap ringan. Semua error
 * audio diabaikan agar game tetap berjalan di komputer tanpa speaker.</p>
 */
public final class Suara {

    private static final int SAMPLE_RATE = 44100;
    private static volatile boolean aktif = true;

    private Suara() {
    }

    public static void setAktif(boolean nilai) {
        aktif = nilai;
    }

    public static boolean isAktif() {
        return aktif;
    }

    public static void benar() {
        mainkan(new double[]{523.25, 659.25, 783.99}, 95, 0.16);
    }

    public static void salah() {
        mainkan(new double[]{293.66, 246.94}, 150, 0.13);
    }

    public static void selesai() {
        mainkan(new double[]{523.25, 659.25, 783.99, 1046.50}, 130, 0.15);
    }

    public static void klik() {
        mainkan(new double[]{880.00}, 45, 0.08);
    }

    private static void mainkan(double[] frekuensi, int durasiMs, double volume) {
        if (!aktif) {
            return;
        }
        Thread t = new Thread(() -> {
            SourceDataLine line = null;
            try {
                AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
                line = AudioSystem.getSourceDataLine(format);
                line.open(format);
                line.start();
                for (double f : frekuensi) {
                    byte[] data = nada(f, durasiMs, volume);
                    line.write(data, 0, data.length);
                }
                line.drain();
            } catch (Exception ignored) {
                // Perangkat audio tidak tersedia: abaikan saja.
            } finally {
                if (line != null) {
                    try {
                        line.stop();
                        line.close();
                    } catch (Exception ignored) {
                        // abaikan
                    }
                }
            }
        }, "nada-tk-ceria");
        t.setDaemon(true);
        t.start();
    }

    private static byte[] nada(double frekuensi, int durasiMs, double volume) {
        int jumlahSample = (int) (SAMPLE_RATE * durasiMs / 1000.0);
        byte[] data = new byte[jumlahSample * 2];
        for (int i = 0; i < jumlahSample; i++) {
            double waktu = i / (double) SAMPLE_RATE;
            double envelope = 1.0;
            int fade = Math.max(1, jumlahSample / 8);
            if (i < fade) {
                envelope = i / (double) fade;
            } else if (i > jumlahSample - fade) {
                envelope = (jumlahSample - i) / (double) fade;
            }
            double nilai = Math.sin(2 * Math.PI * frekuensi * waktu) * volume * envelope;
            short sample = (short) (nilai * Short.MAX_VALUE);
            data[i * 2] = (byte) (sample & 0xff);
            data[i * 2 + 1] = (byte) ((sample >> 8) & 0xff);
        }
        return data;
    }
}
