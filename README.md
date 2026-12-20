# TK Ceria

Aplikasi desktop **game belajar untuk anak TK** yang dibuat dengan **Java 21 + Swing + SQLite**.
Aplikasi menggabungkan permainan sederhana, pencatatan hasil belajar, akun guru/siswa/orang tua,
bank soal buatan guru, laporan dengan ekspor CSV/PDF, serta papan peringkat per taman kanak-kanak.

![Login TK Ceria](docs/screenshots/01-login.png)

## Fitur Utama

- **Empat kategori belajar**: Hewan, Huruf, Angka, dan Bentuk.
- **Delapan hewan bawaan** (kucing, anjing, kelinci, ikan, gajah, singa, burung, kura-kura)
  memakai foto asli yang terbundel di dalam aplikasi untuk Kuis Bergambar dan Tebak Kata.
- **Dua cara bermain**: Kuis Bergambar (pilihan ganda) dan Tebak Kata (mengisi huruf yang hilang).
  Satu sesi terdiri dari lima soal dengan umpan balik langsung dan suara. Di Tebak Kata,
  pilihan huruf dibatasi menjadi jumlah huruf hilang + 2 pengecoh (misalnya 3 huruf hilang
  = 5 pilihan, 5 huruf hilang = 7 pilihan) agar anak TK tidak bingung melihat seluruh alfabet.
- **Tiga peran dengan hak akses berbeda** (tanpa Admin/Kasir/Transaksi):

  | Peran | Halaman yang tersedia |
  |---|---|
  | Guru | Dashboard, Mulai Bermain, Data Anak, Kelola Soal, Progres Belajar, Peringkat |
  | Siswa | Beranda ("Ayo Main!" dan "Bintangku"), Mulai Bermain (khusus dirinya), Peringkat |
  | Orang Tua | Ringkasan Anak (Aisyah Putri), Aktivitas & Login |

- **Data anak dan akun siswa**:
  - Guru menambah/mengubah/menghapus anak sekaligus akun siswanya dalam **satu transaksi**
    (gagal di salah satu langkah = batal semua).
  - Username kosong dibuat otomatis dari nama anak; password akun baru minimal 6 karakter.
  - Pencarian langsung berbasis SQL `LIKE` dengan jeda ketik 250 ms.
- **Akun & keamanan**:
  - Password disimpan dengan **PBKDF2WithHmacSHA256** (120.000 iterasi, garam acak 16 byte,
    format `pbkdf2$iterasi$garam$hash`).
  - Hash SHA-256 dari database lama tetap bisa login lalu **otomatis di-upgrade** ke PBKDF2.
  - Username dinormalkan (`trim` + huruf kecil); login tidak membedakan huruf besar/kecil.
  - Setiap query guru/siswa/orang tua dibatasi `sekolah_id` sehingga data antar-TK terpisah.
- **Bank soal buatan guru**: tambah/ubah/hapus soal per kategori di halaman Kelola Soal,
  sekaligus ganti gambar soal bawaan. Soal guru dipakai lebih dulu saat anak bermain.
- **Progres Belajar**:
  - Riwayat belajar dari `INNER JOIN` hasil + anak + akun (menampilkan nama guru/orang tua).
  - Filter anak, kategori, rentang tanggal (`yyyy-MM-dd`), dan pencarian langsung.
  - Ringkasan bar dihitung SQL: jumlah sesi, total bintang, total poin, rata-rata akurasi.
  - **Void Sesi** membatalkan satu sesi dan menghitung ulang poin peringkat secara atomik.
  - Ekspor **CSV** (BOM UTF-8, pemisah `;`, sel berawalan rumus dinetralkan) dan **PDF**
    (OpenPDF) dengan judul sesuai TK aktif.
- **Poin dan peringkat**:
  - Poin sesi dihitung dari jawaban benar, bintang, dan bonus sesi.
  - Peringkat per TK dapat difilter per kelas (`Semua Kelas`, `TK A`, `TK B`).
- **Tampilan ramah anak**: warna pastel, kartu membulat, avatar, bintang, ikon kategori,
  dan animasi ringan.

## Akun Demo

Database bersih yang disertakan di `dist/tkceria.db` sudah berisi data contoh dua TK
(TK Ceria dan TK Bunga Bangsa). Semua akun demo pada database baru memakai kata sandi
`ceria123`.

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

- Database lama (versi 4) tetap memakai password lamanya (`12345` untuk akun demo lama);
  password tersebut masih diterima saat login lalu hash-nya otomatis di-upgrade ke PBKDF2.
- Username siswa baru dibuat dari nama depan; jika sudah dipakai, aplikasi menambah angka
  (misalnya `aisyah2`).
- Akun orang tua memantau Aisyah Putri (anak pertama TK Ceria).

## Cara Menjalankan

### Aplikasi Windows `.exe` (tanpa perlu Java)

Folder `rilis/` berisi dua paket siap pakai untuk Windows 10/11 64-bit:

- `rilis/TK-Ceria-Setup-1.0.0.exe` (42,2 MB) - installer per pengguna (tidak perlu
  hak administrator), membuat shortcut Desktop dan Start Menu.
- `rilis/TK-Ceria-Portable-1.0.0.zip` (39,5 MB) - ekstrak, lalu jalankan
  `TK Ceria/TK Ceria.exe`; tidak perlu instalasi.

Database bersih, gambar, dan runtime Java sudah dibundel di dalam paket, sehingga
pengguna tidak perlu memasang Java 21. Semua akun demo tetap memakai password
`ceria123`. Data aplikasi tersimpan di folder `app/tkceria.db` di dalam folder
aplikasi terpasang/teraekstrak.

### Paket rilis `dist/` (tanpa installer, perlu Java 21)

Folder `dist/` sudah berisi aplikasi siap pakai untuk dijalankan lewat JAR:

```text
dist/
  TK_CERIA.jar      1.218.884 byte  (kelas + assets, manifest Class-Path)
  lib/sqlite.jar     12.002.370 byte (sqlite-jdbc 3.53.4.0)
  lib/openpdf.jar     3.610.596 byte (OpenPDF 1.3.39)
  tkceria.db             90.112 byte (database bersih skema v5 + data demo)
```

Prasyarat: **Java 21**.

```powershell
cd dist
java -jar TK_CERIA.jar
```

Seluruh folder `dist/` bisa disalin ke komputer lain (JAR, folder `lib/`, dan `tkceria.db`
harus berada dalam susunan seperti di atas). Jika `tkceria.db` dihapus, aplikasi membuat
database baru beserta data demo saat dijalankan.

### Membuka di Apache NetBeans / Maven

1. Buka **NetBeans**, pilih **File > Open Project**, arahkan ke folder `01_Aplikasi`.
2. Pastikan **Tools > Java Platforms** memakai **JDK 21**.
3. Tekan **F6** (Run Project). Main class: `com.mycompany.tkceria.Main`.
4. Untuk menjalankan test: klik kanan proyek > **Test**.

Jika Maven tersedia di terminal:

```bash
mvn clean test
mvn clean package
java -jar target/TK_CERIA-1.0.jar
```

`pom.xml` sudah memuat dependensi sqlite-jdbc 3.53.4.0, OpenPDF 1.3.39, JUnit Jupiter 5.11.4,
surefire 3.5.2, dan shade plugin dengan main class `com.mycompany.tkceria.Main`.

### Lokasi database

- Nama berkas: `tkceria.db`, jalur relatif terhadap folder kerja aplikasi.
- Jalur dapat diganti lewat properti JVM `-Dtkceria.db=<path>` (dipakai pengujian).
- Skema versi 5 dimigrasikan otomatis dari database versi 4 tanpa menggandakan data demo.
- Rincian tabel, relasi, dan indeks ada di [docs/SKEMA_DATABASE.md](docs/SKEMA_DATABASE.md).

## Alur Demo Singkat

1. Masuk sebagai **guru**: `guru` / `ceria123`.
2. Buka **Data Anak**, klik **+ Anak Baru**, isi data, lalu **Simpan Profil & Akun**.
3. Buka **Mulai Bermain**, pilih anak, pilih kategori, lalu pilih **Kuis Bergambar** atau
   **Tebak Kata**. Jawab lima soal.
4. Lihat poin dan peringkat di halaman hasil.
5. Buka **Progres Belajar**: coba filter tanggal, pencarian, **Void Sesi**, **Ekspor CSV**,
   dan **Ekspor PDF**.
6. Buka **Kelola Soal** untuk menambah soal buatan guru, lalu buka **Peringkat** dan coba
   filter kelas `TK A` / `TK B`.
7. Keluar, lalu masuk sebagai **siswa**: `aisyah` / `ceria123`. Siswa hanya melihat Beranda,
   Mulai Bermain, Bintangku, dan Peringkat.
8. Masuk sebagai **orang tua**: `orangtua` / `ceria123` untuk melihat Ringkasan Anak dan
   Aktivitas & Login.
9. Masuk sebagai `guru2` / `ceria123` untuk membuktikan data **TK Bunga Bangsa** terpisah.

Panduan langkah demi langkah lengkap dengan tangkapan layar ada di
[PANDUAN_DEMO.md](PANDUAN_DEMO.md).

## Aturan Poin dan Peringkat

Satu sesi terdiri dari lima soal. Poin setiap sesi:

```text
Poin = (jumlah benar x 10) + (jumlah bintang x 15) + 5
```

| Jawaban benar | Bintang | Poin sesi |
|---|---|---|
| 5 / 5 | 3 | 100 |
| 4 / 5 | 3 | 90 |
| 3 / 5 | 2 | 65 |
| 2 / 5 | 1 | 40 |
| 1 / 5 | 1 | 30 |
| 0 / 5 | 0 | 5 |

Urutan papan peringkat:

1. Total poin terbesar.
2. Akurasi rata-rata terbesar.
3. Jumlah sesi terbanyak.
4. Nama siswa (A-Z) sebagai penentu terakhir.

Filter kelas menghitung ulang peringkat hanya di dalam kelas yang dipilih. Poin
`hasil` dan cache `peringkat` selalu dihitung ulang dalam transaksi yang sama saat
simpan atau void sesi.

## Tangkapan Layar

Tangkapan layar diambil dari aplikasi yang berjalan dengan database showcase.

| Dashboard Guru | Data Anak dan Akun |
|---|---|
| ![Dashboard guru](docs/screenshots/02-dashboard-guru.png) | ![Data anak](docs/screenshots/03-data-anak.png) |

| Progres Belajar | Kelola Soal |
|---|---|
| ![Progres belajar](docs/screenshots/04-progres-laporan.png) | ![Kelola soal](docs/screenshots/05-kelola-soal.png) |

| Beranda Siswa | Pilih Permainan |
|---|---|
| ![Beranda siswa](docs/screenshots/06-beranda-siswa.png) | ![Pilih permainan](docs/screenshots/07-pilih-permainan.png) |

| Bintangku (Progres Siswa) | Ringkasan Orang Tua |
|---|---|
| ![Bintangku](docs/screenshots/08-bintangku.png) | ![Dashboard orang tua](docs/screenshots/09-dashboard-orangtua.png) |

| Aktivitas Orang Tua | Login |
|---|---|
| ![Aktivitas orang tua](docs/screenshots/10-aktivitas-orangtua.png) | ![Login](docs/screenshots/01-login.png) |

## Struktur Proyek

```text
01_Aplikasi/
|-- pom.xml
|-- README.md
|-- PANDUAN_DEMO.md
|-- tkceria.db                     # database lama (v4) - tidak diubah pengujian
|-- dist/                          # paket rilis siap pakai
|   |-- TK_CERIA.jar
|   |-- lib/sqlite.jar, openpdf.jar
|   `-- tkceria.db                 # database bersih v5
|-- rilis/                         # paket Windows (.exe)
|   |-- TK-Ceria-Setup-1.0.0.exe   # installer per pengguna
|   `-- TK-Ceria-Portable-1.0.0.zip
|-- packaging/                     # ikon aplikasi (.ico/.png)
|-- docs/
|   |-- LAPORAN_PENGUJIAN.md       # black-box, bug sebelum/sesudah, JUnit
|   |-- SKEMA_DATABASE.md          # skema v5 + ERD + migrasi
|   |-- CLASS_DIAGRAM.md           # class diagram final
|   |-- screenshots/               # 10 tangkapan layar aplikasi
|   `-- pertemuan/                 # bukti kode P09-P14
|-- src/main/java/com/mycompany/tkceria/
|   |-- Main.java, Database.java, Session.java
|   |-- model/                     # Anak, HasilBelajar, Pengguna, SoalKustom, ...
|   |-- dao/                       # AnakDAO, HasilDAO, PenggunaDAO, PeringkatDAO,
|   |                              # AktivitasDAO, SoalKustomDAO, GambarSoalDAO, DataAwal
|   |-- service/                   # PembelajaranService, AuthService, SoalService,
|   |                              # EksporService, BankSoal, BankKata
|   |-- ui/                        # LoginFrame, MainFrame, halaman AppPanel, dialog, Tema
|   `-- util/                      # PasswordUtil, WaktuDB, Suara, AsetGambar, exception
|-- src/main/resources/assets/     # ikon kategori + folder hewan/ (8 foto bawaan)
|-- src/test/java/com/mycompany/tkceria/   # 5 kelas JUnit 5 (28 test)
`-- build/                         # artefak pengujian & harness (diabaikan Git)
```

## Dokumen

- [docs/LAPORAN_PENGUJIAN.md](docs/LAPORAN_PENGUJIAN.md) - 18 skenario black-box,
  perbaikan QA-01 s.d. QA-09 sebelum/sesudah, JUnit 5 (28/28), `QaUji` (78/78),
  `LegacyUji` (28/28), dan perintah mengulang pengujian.
- [docs/SKEMA_DATABASE.md](docs/SKEMA_DATABASE.md) - 8 tabel, relasi, indeks, catatan migrasi v4 -> v5.
- [docs/CLASS_DIAGRAM.md](docs/CLASS_DIAGRAM.md) - pembagian lapisan dan class diagram Mermaid.
- [PANDUAN_DEMO.md](PANDUAN_DEMO.md) - panduan pengguna dan skenario demonstrasi.
- `docs/pertemuan/` - kartu bukti kode per pertemuan (P09-P14).
- `docs/screenshots/` - tangkapan layar antarmuka.

## Pengujian

| Pengujian | Hasil |
|---|---|
| JUnit 5 (`PasswordUtilTest`, `WaktuDBTest`, `ModelValidasiTest`, `LayananIntegrasiTest`, `SoalKataTest`) | 28/28 lulus |
| `QaUji` pada database baru | 78 lulus, 0 gagal |
| `LegacyUji` pada salinan database v4 | 28 lulus, 0 gagal |
| Pemeriksaan lapisan (`dao` tanpa Swing/AWT, `service` tanpa Swing, `ui` tanpa SQL) | 0 pelanggaran |

Cara menjalankan ulang pengujian ada di bagian 6 `docs/LAPORAN_PENGUJIAN.md`.

## Penerapan Materi PBO

| Konsep | Penerapan |
|---|---|
| **Class & object** | `Anak`, `Pengguna`, `HasilBelajar`, `Peringkat`, `SoalKustom`, komponen UI. |
| **Encapsulation** | Field private; validasi di konstruktor/setter `Anak`, `HasilBelajar`, `SoalKustom`. |
| **Inheritance** | `Pertanyaan` -> `SoalHewan`/`SoalHuruf`/`SoalAngka`/`SoalBentuk`/`SoalKata`/`PertanyaanKustom`; `AppPanel` -> halaman. |
| **Polymorphism** | `getTeks()`, `getPilihan()`, `getVisual()` dioverride tiap jenis soal. |
| **Abstraction** | `Pertanyaan` dan `AppPanel` abstract class. |
| **Interface** | `Penilaian` diimplementasikan `PenilaianBintang`. |
| **Composition** | `HasilBelajar` memuat `Anak` dan `KategoriBelajar`; `BarisLaporan` memuat `HasilBelajar`. |
| **Enum** | `KategoriBelajar`. |
| **Factory** | `PertanyaanFactory`, `BankSoal`, `BankKata`. |
| **Exception** | `DataTidakValidException`, `ServiceException`. |
| **DAO & JDBC** | `AnakDAO`, `HasilDAO`, `PenggunaDAO`, `PeringkatDAO`, `AktivitasDAO`, `SoalKustomDAO`. |
| **Collection** | `List`, `Map`, `EnumMap` untuk data anak, hasil, laporan, dan grafik. |

## Catatan Ruang Lingkup

- Aplikasi lokal satu perangkat; sinkronisasi multi-perangkat belum termasuk.
- Satu berkas SQLite dengan pemisahan data melalui `sekolah_id`.
- Halaman login tetap menampilkan akun demo (`guru`, `aisyah`, `orangtua` dengan `ceria123`)
  untuk keperluan demonstrasi.
- Aset gambar kategori digunakan sebagai media belajar anak.
