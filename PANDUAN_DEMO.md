# Panduan Pengguna dan Demo TK Ceria

Panduan ini menjelaskan cara memakai aplikasi **TK Ceria** untuk guru, siswa, dan
orang tua, sekaligus menjadi skenario demonstrasi singkat (sekitar 5-10 menit)
di depan dosen atau penguji. Semua data berjalan lokal di satu komputer.

## 1. Persiapan

1. Pastikan **Java 21** sudah terpasang (`java -version`).
2. Buka folder `dist/` di dalam proyek `01_Aplikasi`.
3. Jalankan:

   ```powershell
   cd dist
   java -jar TK_CERIA.jar
   ```

   Isi folder `dist/`: `TK_CERIA.jar`, `lib/sqlite.jar`, `lib/openpdf.jar`, dan
   `tkceria.db` bersih. Jendela yang muncul berjudul
   **"TK Ceria - Masuk Guru, Siswa, atau Orang Tua"**.

4. Jika `dist/tkceria.db` dihapus, aplikasi membuat database baru (skema v5)
   beserta data contoh dua TK saat dijalankan. Untuk mengulang demo dari awal,
   tutup aplikasi, cadangkan `dist/tkceria.db`, lalu hapus berkas tersebut.

> Alternatif dari NetBeans: **File > Open Project**, pilih folder `01_Aplikasi`,
> pastikan JDK 21 aktif, lalu **Run Project (F6)**. Main class:
> `com.mycompany.tkceria.Main`.

## 2. Akun Demo

Semua akun pada database baru memakai kata sandi `ceria123`.

| Sekolah | Peran | Nama | Username | Password |
|---|---|---|---|---|
| TK Ceria | Guru | Bu Rina | `guru` | `ceria123` |
| TK Ceria | Siswa | Aisyah Putri | `aisyah` | `ceria123` |
| TK Ceria | Siswa | Bima Pratama | `bima` | `ceria123` |
| TK Ceria | Siswa | Citra Lestari | `citra` | `ceria123` |
| TK Ceria | Siswa | Dimas Saputra | `dimas` | `ceria123` |
| TK Ceria | Siswa | Elsa Maharani | `elsa` | `ceria123` |
| TK Ceria | Siswa | Fajar Ramadhan | `fajar` | `ceria123` |
| TK Ceria | Orang Tua | Orang Tua Aisyah | `orangtua` | `ceria123` |
| TK Bunga Bangsa | Guru | Bu Sari | `guru2` | `ceria123` |
| TK Bunga Bangsa | Siswa | Rani Anggraini | `rani` | `ceria123` |
| TK Bunga Bangsa | Siswa | Sinta Maharani | `sinta` | `ceria123` |
| TK Bunga Bangsa | Siswa | Tono Wijaya | `tono` | `ceria123` |

Catatan:

- Username tidak membedakan huruf besar/kecil dan spasi di awal/akhir diabaikan
  (`  GURU ` tetap dikenali sebagai `guru`).
- Database lama (versi 4) tetap memakai password lama `12345`; password itu
  masih diterima saat login lalu hash-nya otomatis di-upgrade ke PBKDF2.
- Layar login menampilkan tiga contoh akun: `guru / ceria123`,
  `aisyah / ceria123`, dan `orangtua / ceria123`.

![Layar login TK Ceria](docs/screenshots/01-login.png)

## 3. Alur Guru

### A. Masuk dan melihat dashboard

1. Di halaman login, isi `guru` / `ceria123`, lalu klik **Masuk ke TK Ceria**.
2. Dashboard guru menampilkan:
   - kartu **Anak Terdaftar**, **Sesi Bermain**, **Rata-rata Nilai**, dan
     **Bintang Terkumpul**;
   - grafik **Kemampuan per Kategori** (rata-rata jawaban benar tiap kategori);
   - tabel **Aktivitas Terbaru** (waktu, anak, kategori, skor, nilai).
3. Sidebar guru berisi: Dashboard, Mulai Bermain, Data Anak, Kelola Soal,
   Progres Belajar, dan Peringkat.

![Dashboard guru](docs/screenshots/02-dashboard-guru.png)

### B. Menambah anak dan akun siswa

1. Buka menu **Data Anak**.
2. Klik tombol **+ Anak Baru**.
3. Isi **Nama**, pilih **Usia** (3-7 tahun), **Kelas** (`TK A`/`TK B`), dan
   **Warna avatar**.
4. Pada bagian akun siswa:
   - **Username** boleh dikosongkan; aplikasi membuat otomatis dari nama depan
     (contoh: "Budi Santoso" -> `budi`). Jika username sudah dipakai, aplikasi
     menolak dan menyimpan ulang tidak terjadi (rollback).
   - **Password** wajib diisi untuk akun baru, minimal 6 karakter.
5. Klik **Simpan Profil & Akun**. Jika berhasil, muncul status
   "Tersimpan. Login siswa: `<username>`" (password tidak ditampilkan).
6. Untuk mengubah anak: pilih baris tabel, ubah data, lalu **Simpan Profil &
   Akun**. Kosongkan password bila tidak ingin mengganti password lama.
7. Tombol **Hapus** menghapus anak beserta akun, riwayat hasil, peringkat, dan
   aktivitasnya setelah konfirmasi.
8. Kotak **Cari** menyaring daftar langsung ke database (`LIKE`, tidak
   membedakan huruf besar/kecil) dengan jeda 250 ms.

Aturan validasi: nama 2-30 huruf, usia 3-7, username 3-20 karakter (huruf kecil,
angka, titik, garis bawah). Semua perubahan anak dan akun disimpan dalam satu
transaksi.

![Data anak dan akun](docs/screenshots/03-data-anak.png)

### C. Mengajak anak bermain

1. Buka **Mulai Bermain**.
2. Pilih salah satu anak, misalnya **Aisyah Putri**.
3. Klik gambar kategori: **Hewan**, **Huruf**, **Angka**, atau **Bentuk**.
4. Pada dialog **Pilih Cara Bermain**, pilih:
   - **Kuis Bergambar** - lihat gambar lalu pilih satu dari empat jawaban;
   - **Tebak Kata** - isi huruf yang hilang. Pilihan huruf yang tampil dibatasi
     (jumlah huruf hilang + 2 pengecoh), misalnya 3 huruf hilang = 5 pilihan dan
     5 huruf hilang = 7 pilihan, supaya anak tidak bingung dengan seluruh alfabet.
5. Jawab lima soal. Setiap jawaban diberi umpan balik dan suara.
6. Setelah selesai, halaman hasil menampilkan jumlah jawaban benar, bintang,
   poin sesi, total poin anak, dan peringkat terbaru. Poin sesi dihitung
   `(benar x 10) + (bintang x 15) + 5`.

### D. Mengelola soal buatan guru

1. Buka **Kelola Soal**. Ada dua tab:
   - **Soal Buatan Guru** - daftar soal kustom (kolom Kategori, Pertanyaan,
     Jawaban Benar, Gambar, Status) dengan tombol **Tambah Soal**, **Ubah**,
     **Hapus**.
   - **Gambar Soal Bawaan** - ganti gambar bawaan tiap kategori dengan gambar
     lain (misalnya foto kucing hasil unduhan).
2. Pada dialog soal, isi kategori, pertanyaan, empat pilihan jawaban (tandai
   satu sebagai jawaban benar dengan tombol radio), fakta, dan gambar (opsional
   lewat **Pilih Gambar**).
3. Soal buatan guru yang aktif dipakai lebih dulu saat anak bermain pada
   kategori tersebut. Soal hanya bisa diubah/dihapus oleh TK pemiliknya.

![Kelola soal](docs/screenshots/05-kelola-soal.png)

### E. Memantau progres dan mengekspor laporan

1. Buka **Progres Belajar**.
2. Gunakan filter di bagian atas:
   - **Tampilkan** anak dan kategori;
   - **Periode** `dari` dan `s.d.` dengan format `yyyy-MM-dd` (contoh
     `2026-12-01`); hanya mengisi salah satu berarti satu hari tersebut; bila
     tanggal awal lebih besar dari tanggal akhir, keduanya ditukar otomatis;
   - **Cari** untuk mencari nama anak (langsung, debounce 250 ms).
3. Jika format tanggal salah, muncul pesan merah
   "Format tanggal harus yyyy-MM-dd, contoh 2026-12-01." dan tabel tidak berubah.
4. Tabel riwayat memiliki kolom: Waktu, Anak, Kategori, Skor, Akurasi, Bintang,
   dan Guru / Orang Tua (hasil `INNER JOIN`).
5. Baris ringkasan di bawah tabel dihitung SQL dari filter aktif:
   `Ringkasan: N sesi - N bintang - N poin - akurasi N%`.
6. Pilih satu baris lalu klik **Void Sesi** untuk membatalkan sesi. Setelah
   konfirmasi, sesi dihapus dan poin/bintang anak dihitung ulang otomatis.
   Void kedua kali pada sesi yang sama akan gagal.
7. Klik **Ekspor CSV** atau **Ekspor PDF**, pilih lokasi simpan. CSV memakai BOM
   UTF-8 dan pemisah `;` agar rapi di Excel; judul laporan memakai nama TK aktif
   (TK Ceria atau TK Bunga Bangsa).

![Progres belajar dan laporan](docs/screenshots/04-progres-laporan.png)

### F. Melihat papan peringkat

1. Buka **Peringkat**. Tiga siswa teratas tampil di podium, tabel di bawahnya
   menampilkan seluruh siswa TK aktif.
2. Filter **Tampilkan kelas**: `Semua Kelas`, `TK A`, atau `TK B`. Peringkat
   dihitung ulang di dalam kelas yang dipilih.
3. Urutan: total poin terbesar, lalu akurasi rata-rata, jumlah sesi, dan nama
   siswa (A-Z).

## 4. Alur Siswa

1. Keluar dari akun guru (tombol keluar di sidebar), lalu masuk sebagai
   `aisyah` / `ceria123`.
2. **Beranda** siswa hanya berisi sapaan dan dua kartu besar:
   - **Ayo Main!** - membuka pilihan permainan;
   - **Bintangku** - membuka halaman progres/bintang siswa.
3. Sidebar siswa hanya berisi Beranda, Mulai Bermain, Bintangku, dan Peringkat.
   Halaman guru (Data Anak, Kelola Soal, Progres Belajar) tidak terdaftar dan
   permintaan membuka halaman terlarang dialihkan kembali ke Beranda.
4. Klik **Ayo Main!** lalu pilih kategori dan cara bermain. Siswa selalu bermain
   sebagai dirinya sendiri; tidak ada pilihan anak lain.

| Beranda siswa | Pilih permainan |
|---|---|
| ![Beranda siswa](docs/screenshots/06-beranda-siswa.png) | ![Pilih permainan](docs/screenshots/07-pilih-permainan.png) |

![Bintangku - progres siswa](docs/screenshots/08-bintangku.png)

5. Di **Peringkat**, baris siswa yang sedang masuk dapat dikenali; siswa hanya
   melihat peringkat TK-nya sendiri.

## 5. Alur Orang Tua

1. Masuk sebagai `orangtua` / `ceria123`. Akun ini terhubung ke **Aisyah Putri**
   (TK Ceria).
2. Menu yang tersedia hanya:
   - **Ringkasan Anak** - kartu Terakhir Masuk, Pelajaran Terakhir, Rata-rata
     Akurasi, Sesi Selesai, grafik Tren Nilai Anak, Akurasi per Kategori, dan
     Kegiatan Terakhir;
   - **Aktivitas & Login** - riwayat masuk dan kegiatan belajar anak.
3. Orang tua tidak dapat membuka permainan, data anak, kelola soal, atau
   progres guru; permintaan tersebut dialihkan ke Ringkasan Anak.

| Ringkasan Anak | Aktivitas & Login |
|---|---|
| ![Dashboard orang tua](docs/screenshots/09-dashboard-orangtua.png) | ![Aktivitas orang tua](docs/screenshots/10-aktivitas-orangtua.png) |

## 6. Demonstrasi Pemisahan Data Antar-TK

1. Keluar dari akun orang tua atau siswa.
2. Masuk sebagai `guru2` / `ceria123` (TK Bunga Bangsa, Bu Sari).
3. Tunjukkan **Dashboard** dan **Data Anak**:
   - hanya ada Rani, Sinta, dan Tono;
   - data TK Ceria tidak terlihat.
4. Buka **Progres Belajar** dan **Peringkat**: isinya hanya data TK Bunga Bangsa,
   dan judul ekspor memakai "TK Bunga Bangsa".
5. Kembali masuk sebagai `guru` untuk menunjukkan data TK Ceria tetap utuh.
   Setiap operasi berdasarkan ID (baca, ubah, hapus, void) dibatasi
   `sekolah_id` pemilik sesi.

## 7. Poin Penting yang Bisa Dijelaskan

- **Guru** mengelola profil anak, akun siswa, bank soal, dan memantau laporan.
- **Siswa** belajar dengan identitasnya sendiri dan hanya melihat datanya.
- **Orang tua** memantau satu anak melalui akun yang dibuat guru.
- **Password** disimpan dengan PBKDF2WithHmacSHA256 (120.000 iterasi, garam acak
  16 byte); password lama SHA-256 di-upgrade otomatis saat login berhasil.
- **Transaksi atomik**: simpan anak + akun, simpan hasil + peringkat, void +
  hitung ulang poin, dan hapus anak berjalan dalam satu transaksi.
- **Laporan** memakai `INNER JOIN`, filter SQL, ringkasan `COUNT`/`SUM`/`AVG`,
  serta ekspor CSV/PDF dengan judul TK aktif.
- **PBO** diterapkan melalui abstract class, inheritance, interface,
  polymorphism, encapsulation, enum, factory, exception, composition, dan DAO.

## 8. Jika Terjadi Kendala

### Login gagal

- Pastikan memakai password database baru `ceria123` (bukan `12345`, kecuali
  database lama yang belum pernah dimigrasikan).
- Periksa username; spasi berlebih dan huruf besar/kecil tidak masalah.
- Pesan "Akun siswa belum terhubung ke data anak." atau "Akun orang tua belum
  terhubung ke data anak." berarti data akun tidak lengkap.

### Data lama tidak muncul atau judul laporan salah

- Aplikasi memigrasikan database v4 ke v5 secara otomatis saat pertama
  dijalankan; data anak, hasil, dan aktivitas lama dipertahankan.
- Jika perlu memulai dari awal, tutup aplikasi, cadangkan `tkceria.db`, lalu
  hapus/rename berkasnya. Pastikan folder kerja adalah folder tempat `tkceria.db`
  berada (misalnya folder `dist/`).

### Suara tidak terdengar

- Aplikasi tetap bisa digunakan tanpa suara. Periksa volume perangkat dan
  pengaturan audio Java.

### Tampilan terlalu kecil atau terlalu besar

- Gunakan skala tampilan Windows 100-125%. Jendela dapat diperbesar; ukuran
  minimumnya 900 x 600 piksel.

### Ekspor gagal

- Pastikan berkas tujuan tidak sedang dibuka di aplikasi lain (Excel/PDF
  viewer) dan folder tujuan dapat ditulis.

## 9. Checklist Demo Cepat

- [ ] Login guru `guru` / `ceria123` berhasil.
- [ ] Dashboard guru menampilkan kartu ringkasan, grafik kategori, aktivitas.
- [ ] Data Anak: tambah anak + akun, cari "ais", coba username duplikat.
- [ ] Kelola Soal: tambah soal buatan guru lalu ubah.
- [ ] Mulai Bermain: pilih anak, kategori, cara bermain, jawab lima soal.
- [ ] Hasil menyimpan poin dan bintang.
- [ ] Progres Belajar: filter tanggal, cari, Void Sesi, ekspor CSV dan PDF.
- [ ] Peringkat: filter kelas `TK A` / `TK B`.
- [ ] Login siswa `aisyah` / `ceria123`: Beranda, Ayo Main!, Bintangku.
- [ ] Login orang tua `orangtua` / `ceria123`: Ringkasan Anak, Aktivitas.
- [ ] Login `guru2` / `ceria123`: data TK Bunga Bangsa terpisah.
