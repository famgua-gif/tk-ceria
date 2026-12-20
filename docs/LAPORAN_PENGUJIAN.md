# Laporan Pengujian TK Ceria

Laporan ini merangkum pengujian black-box, perbaikan bug sebelum/sesudah, dan
pengujian otomatis untuk rilis final aplikasi **TK Ceria** (Java 21 + Swing +
SQLite). Seluruh pengujian berjalan pada **salinan database** di `build/qa/`;
database asli `tkceria.db` di root proyek tidak disentuh.

## 1. Ringkasan Hasil

| Jenis pengujian | Alat / berkas | Hasil |
|---|---|---|
| Pengujian black-box fungsional | 18 skenario manual + harness `QaUji` (DB baru) | 18/18 sesuai; `QaUji` **78 LULUS, 0 GAGAL** |
| Pengujian database lama (regresi migrasi) | harness `LegacyUji` pada salinan `tkceria.db` v4 | **28 LULUS, 0 GAGAL** |
| Pengujian unit JUnit 5 | 4 kelas, 25 test | **25 ditemukan, 25 berhasil, 0 gagal** |
| Pemeriksaan arsitektur sumber | pencarian teks di `src/main/java` | 0 pelanggaran lapisan |
| Uji jalan rilis | `java -jar TK_CERIA.jar` dari folder `dist` | jendela login muncul (`alive=True`) |

Bukti keluaran mentah tersimpan di:

- `build/rilis/evidence-qa.txt` - keluaran `QaUji`
- `build/rilis/evidence-legacy.txt` - keluaran `LegacyUji`
- `build/rilis/evidence-junit.txt` dan `evidence-junit-ringkas.txt` - keluaran JUnit 5
- `build/rilis/evidence-rilis.txt` - ukuran artefak, manifest, uji jalan, cek sumber

## 2. Lingkungan dan Metode

- JDK: `C:\Users\Administrator\Tools\jdk-21.0.13+9` (javac/java 21.0.13).
- Pustaka: `build/lib/sqlite.jar` (sqlite-jdbc 3.53.4.0), `build/lib/openpdf.jar`
  (OpenPDF 1.3.39), `build/lib/junit-platform-console-standalone.jar` (1.11.4).
- Basis kode final: 86 berkas sumber di `src/main/java/com/mycompany/tkceria`
  (130 kelas dikompilasi), 4 berkas test di `src/test/java`.
- Database uji:
  - `build/qa/fresh.db` - database baru (skema v5, data demo, akun `ceria123`).
  - `build/qa/legacy.db` - salinan `tkceria.db` asli (skema v4, 122.880 byte,
    hash SHA-256 lama, masih memuat akun Admin/Kasir).
  - `build/qa/junit/tkceria-junit.db` - database khusus `LayananIntegrasiTest`.
- Jalur database dipilih lewat properti JVM `-Dtkceria.db=...` sehingga tidak
  pernah menulis ke `tkceria.db` asli.
- Pengujian black-box dilakukan dengan menjalankan alur UI/logika sesuai peran
  (guru, siswa, orang tua) dan memverifikasi efeknya melalui `QaUji`/`LegacyUji`,
  JUnit, tangkapan layar `docs/screenshots/`, serta pembacaan kode sumber.

## 3. Skenario Black-Box

Keterangan jenis: **Positif** = alur normal, **Negatif** = input salah/ditolak,
**Batas** = nilai tepat di ambang aturan.

| ID | Skenario | Peran | Jenis | Hasil Diharapkan | Hasil Aktual | Status |
|---|---|---|---|---|---|---|
| BB-01 | Login guru `guru` / `ceria123` | Guru | Positif | Masuk dashboard guru | Login berhasil, judul halaman "Dashboard", 6 menu guru tampil (`docs/screenshots/02-dashboard-guru.png`) | LULUS |
| BB-02 | Login username `  GURU ` / `ceria123` | Guru | Batas | Username dinormalkan (trim + huruf kecil) | Login berhasil; `QaUji`: "login guru (trim + case-insensitive) berhasil" | LULUS |
| BB-03 | Login password salah `salah123`; field kosong | Semua | Negatif | Ditolak dengan pesan jelas | `QaUji`: password salah ditolak, username kosong ditolak, password kosong ditolak; UI menampilkan "Nama pengguna atau kata sandi belum tepat." / "Nama pengguna dan kata sandi wajib diisi." | LULUS |
| BB-04 | Login database lama dengan password lama | Guru (DB v4) | Positif | Login berhasil, hash otomatis di-upgrade | `LegacyUji`: login `guru`/`12345` berhasil, hash berubah ke `pbkdf2$...`, login ulang tetap berhasil; akun siswa/orang tua lama juga naik ke PBKDF2 | LULUS |
| BB-05 | RBAC siswa: buka halaman guru | Siswa | Negatif | Halaman terlarang tidak dapat dibuka | Menu siswa hanya Beranda, Mulai Bermain, Bintangku, Peringkat. `MainFrame.bolehKe` menolak `ANAK`, `SOAL`, `AKTIVITAS`; `showPage`/`navigasi` mengalihkan ke `DASHBOARD`; permainan selalu memakai anak milik sesi | LULUS |
| BB-06 | RBAC orang tua: buka permainan/data anak | Orang Tua | Negatif | Hanya ringkasan dan aktivitas anak sendiri | Menu hanya Ringkasan Anak dan Aktivitas & Login; `bolehKe("MULAI")`, `bolehKe("ANAK")`, `bolehKe("SOAL")`, `bolehKe("PROGRES")` bernilai `false`; `showMenuGame`/`showGame`/`showKata` keluar lebih awal untuk mode orang tua | LULUS |
| BB-07 | Tambah anak + akun siswa valid | Guru | Positif | Anak dan akun tersimpan; akun bisa login | `QaUji`: username kosong dibuat otomatis (`zaskiaamalia`), password tersimpan PBKDF2, `auth.login("zaskiaamalia","rahasia1")` berhasil; status UI hanya menampilkan username ("Tersimpan. Login siswa: ...") | LULUS |
| BB-08 | Tambah anak dengan username duplikat (`aisyah`) | Guru | Negatif | Ditolak dan tidak menyisakan data setengah jadi | `QaUji`: "username duplikat -> rollback"; anak baru tidak tersimpan dan akun lama tidak berubah | LULUS |
| BB-09 | Password akun baru 5 karakter lalu 6 karakter | Guru | Batas | 5 karakter ditolak + rollback; 6 karakter diterima | `QaUji`: "password pendek -> rollback, anak tidak tersimpan", "anak gagal tidak meninggalkan akun", "validasi password minimal 6", "validasi password batas 6 dan kosong-opsional lolos"; `PasswordUtilTest` (6 test) lulus | LULUS |
| BB-10 | Username kosong otomatis; username tidak valid; ubah anak tanpa ganti password | Guru | Positif/Negatif | Aturan username konsisten | `QaUji`: username otomatis dari nama, username tidak valid rollback, ubah anak + username tanpa ganti password berhasil, username kosong untuk akun lama ditolak | LULUS |
| BB-11 | Pencarian langsung Data Anak `ais` | Guru | Positif | Menemukan Aisyah, tidak bocor lintas TK | `QaUji`: "cari anak LIKE 'ais' menemukan Aisyah" dan "cari anak sekolah lain tidak bocor"; debounce 250 ms di UI | LULUS |
| BB-12 | Simpan hasil permainan (1 sesi) | Siswa/Guru | Positif | Hasil tersimpan dan poin peringkat bertambah | `QaUji`: `simpanHasil` mengembalikan id, "poin peringkat bertambah sesuai hasil", "cache peringkat = SUM(hasil.poin)"; `LayananIntegrasiTest` lulus | LULUS |
| BB-13 | Void sesi milik sendiri, void ulang, void oleh TK lain | Guru | Positif/Negatif | Void mengembalikan poin; void kedua dan lintas TK gagal | `QaUji`: "void oleh sekolah lain ditolak", "void oleh sekolah sendiri berhasil", "poin kembali setelah void", "void kedua kali = false"; `LayananIntegrasiTest` lulus | LULUS |
| BB-14 | Filter rentang tanggal laporan: hari ini, masa lalu, format salah, rentang terbalik | Guru | Positif/Negatif/Batas | Filter SQL benar; input salah ditolak dengan pesan | `QaUji`: filter hari ini memuat sesi baru, tanggal masa lalu tidak memuat sesi hari ini, ringkasan kosong = 0. UI: format salah menampilkan "Format tanggal harus yyyy-MM-dd, contoh 2026-12-01." dan tidak memuat ulang; rentang terbalik ditukar otomatis | LULUS |
| BB-15 | Ekspor CSV laporan terfilter | Guru | Positif | BOM UTF-8, pemisah `;`, kolom lengkap, sel rumus dinetralkan, judul TK aktif | `QaUji`: CSV diawali BOM, memuat kolom Nama Guru/Nama Orang Tua dan baris data, sel berawalan rumus dinetralkan; judul memakai `host.getSekolahNama()` (TK Ceria / TK Bunga Bangsa) | LULUS |
| BB-16 | Ekspor PDF laporan terfilter | Guru | Positif | Berkas PDF valid dengan judul TK aktif | `QaUji`: ukuran > 1000 byte dan berheader `%PDF`; `LayananIntegrasiTest`: "Ekspor CSV menetralkan sel berawalan rumus dan PDF berheader %PDF" lulus | LULUS |
| BB-17 | Isolasi antar-TK dan soal kustom | Guru TK lain | Negatif | Tidak bisa baca/ubah/hapus data TK lain | `QaUji`: `anakById` sekolah lain `null`, laporan hanya milik sekolah sendiri, hapus anak sekolah lain tidak berefek, hapus soal sekolah lain ditolak; `LayananIntegrasiTest`: "Soal kustom sekolah lain tidak bisa dihapus" lulus | LULUS |
| BB-18 | Validasi model & validasi gabungan | Guru | Batas/Negatif | Nilai di luar aturan ditolak tanpa efek samping | `QaUji`: usia 2 dan 8 ditolak, nama kosong ditolak, simpan hasil `total=0` ditolak; `ModelValidasiTest` (6 test) lulus; `LayananIntegrasiTest`: "Simpan anak + akun atomik: password pendek membatalkan semuanya" lulus | LULUS |

Catatan BB-18/BB-07: validasi usia memakai rentang 3-7 tahun dan nama 2-30
huruf. Penghapusan anak oleh sekolah sendiri dibersihkan dalam satu transaksi
(`pengguna`, `aktivitas`, `hasil`, `peringkat`, `anak`); `QaUji` memverifikasi
akun, hasil, dan peringkat ikut hilang, sedangkan `DELETE FROM aktivitas` pada
anak yang sama diperiksa lewat kode sumber `AnakDAO.hapus`.

## 4. Perbaikan Bug Sebelum -> Sesudah

Temuan asli berasal dari `build/qa_out/LAPORAN_QA_TK_CERIA.md` (tidak diubah).

| ID | Sebelum (temuan audit) | Sesudah (kode final) | Bukti uji |
|---|---|---|---|
| QA-01 (P0) | Timestamp berpecahan detik/ISO membuat `WaktuDB.baca` gagal dan jatuh ke `now()`; filter tanggal & urutan salah | `WaktuDB` membaca format baku, ISO `T`, pecahan detik, dan offset zona; semua penulisan memakai `WaktuDB` (`yyyy-MM-dd HH:mm:ss`); `Database.migrasiWaktu` menormalkan data lama; `VERSI = 5` | `WaktuDBTest` 5 test; `LegacyUji` memeriksa semua waktu `hasil`/`aktivitas` berformat baku; `QaUji` cek format waktu & filter tanggal |
| QA-02 (P0) | Service/DAO mengakses entitas berdasarkan ID tanpa `sekolah_id` (bocor lintas TK) | Semua operasi anak, hasil, soal kustom, dan pengguna dibatasi `sekolah_id` di DAO/service; `SoalKustomDAO.simpan` memakai `WHERE id=? AND sekolah_id=?` dan melempar error bila 0 baris berubah | `QaUji` 8 cek lintas sekolah; `LayananIntegrasiTest` cek hapus soal sekolah lain |
| QA-03 (P1) | `showPage` publik tanpa guard peran; panel guru terdaftar untuk kasir; menu `DAFTAR` tidak terdaftar | Peran Admin/Kasir dihapus dari aplikasi; `MainFrame.bolehKe` menjadi allowlist per peran; `navigasi`/`showPage` mengalihkan halaman terlarang ke `DASHBOARD`; menu `DAFTAR` dihapus; `showMenuGame`/`showGame` menolak mode orang tua | Kode `MainFrame.bolehKe`/`navigasi`; tangkapan layar dashboard tiap peran (`02`, `06`, `09`); `QaUji` memastikan tidak ada akun Admin/Kasir |
| QA-04 (P1) | SHA-256 tunggal tanpa salt; password default `12345`; password tampil di status; login case-sensitive | PBKDF2WithHmacSHA256 120.000 iterasi + garam acak 16 byte + kunci 256 bit (`pbkdf2$iter$salt$hash`); hash SHA-256 lama diterima lalu di-upgrade saat login; username `trim().toLowerCase(Locale.ROOT)`; akun baru wajib password minimal 6 karakter; status UI hanya menampilkan username; demo memakai `ceria123` | `PasswordUtilTest` 6 test; `LegacyUji` cek upgrade hash saat login; `QaUji` cek semua password PBKDF2 dan login case-insensitive. Catatan: audit menyarankan minimum 8 karakter, implementasi memakai minimum 6 karakter agar sesuai konteks anak TK (password demo `ceria123` tetap 8 karakter) |
| QA-05 (P1) | Simpan anak lalu akun siswa dua transaksi terpisah; `DialogSoal` memutasi objek `asli` sebelum DB tersimpan | `PembelajaranService.simpanAnakDenganAkun` memakai satu `Connection` + `setAutoCommit(false)`, `commit()` hanya bila semua langkah sukses, `rollback()` pada semua cabang gagal; `DialogSoal` membuat `SoalKustom` baru (salinan) dan tidak mengubah `asli`; `KelolaSoalPanel` menyimpan ke DB sebelum memperbarui model tabel | `QaUji`: rollback password pendek/username duplikat/username tidak valid; `LayananIntegrasiTest`: "Simpan anak + akun atomik..." lulus |
| QA-06 (P1) | Hapus anak meninggalkan baris `aktivitas` yatim | `AnakDAO.hapus` menjalankan `DELETE FROM pengguna`, `aktivitas`, `hasil`, `peringkat`, lalu `anak` di dalam satu transaksi; `PRAGMA foreign_keys=ON` di setiap koneksi | Kode `AnakDAO.hapus`; `QaUji` cek "hapus anak membersihkan akun, hasil, peringkat"; `LayananIntegrasiTest` cek pembersihan saat hapus anak |
| QA-07 (P2) | Sumber poin tidak konsisten (`ringkasan` pakai kolom `h.poin`, daftar hitung ulang) | `hasil.poin` selalu diisi hasil `Poin.dari` saat simpan; `ringkasanLaporan` memakai `SUM(h.poin)`; `PeringkatDAO.hitungUlang`/`hitungUlangSemua` menghitung ulang dari `hasil.poin` di transaksi yang sama | `QaUji`: "cache peringkat = SUM(hasil.poin)", "ringkasan dashboard sesi >= jumlah laporan"; `LayananIntegrasiTest`: poin bertambah/menyusut sesuai hasil dan void |
| QA-08 (P2) | Ekspor CSV rentan formula injection; judul laporan/PDF di-hardcode "TK Ceria" | `EksporService.aman` menambahkan awalan `'` untuk sel berawalan `=`, `+`, `-`, `@`, TAB; judul CSV/PDF memakai `judulSekolah(sekolah)` dari `host.getSekolahNama()`; CSV memakai BOM UTF-8 dan pemisah `;` | `QaUji`: sel rumus dinetralkan, judul "Laporan Hasil Belajar TK Ceria"; `LayananIntegrasiTest`: cek CSV + `%PDF` |
| QA-09 (P2) | Header Data Anak tumpang tindih (dua komponen `BorderLayout.EAST`); pencarian memicu query tiap ketikan | Header memakai satu komponen `EAST`; pencarian `DataAnakPanel` dan `ProgresPanel` memakai `javax.swing.Timer` 250 ms (non-repeat) sebelum query | Kode `DataAnakPanel`/`ProgresPanel`; tangkapan layar `03-data-anak.png` dan `04-progres-laporan.png` |

Perbaikan kecil tambahan yang ikut diverifikasi:

- `SoalService.hapusSoal(int sekolahId, int idSoal)` melempar `ServiceException`
  bila soal bukan milik sekolah pemanggil; `SoalKustomDAO.hapus` dibatasi
  `sekolah_id`.
- `Tema.TINTA_LEMBUT` digelapkan ke `#5F5149`, ukuran minimum jendela 900x600.
- `RingkasanLaporan` menahan nilai negatif menjadi 0 (`ModelValidasiTest`).

## 5. Pengujian Otomatis

### 5.1 JUnit 5 (25 test, 4 kelas)

| Kelas test | Jumlah | Cakupan |
|---|---|---|
| `PasswordUtilTest` | 6 | Format hash, garam acak, verifikasi password benar/salah, hash lama perlu upgrade, validasi panjang 6 dan kosong opsional |
| `WaktuDBTest` | 5 | Roundtrip tulis/baca, format ISO `T` + pecahan detik, akhiran zona waktu, format tanggal, input kosong/tidak valid |
| `ModelValidasiTest` | 6 | Batas usia 3-7, nama 2-30 huruf, soal kustom, `HasilBelajar` total 0/benar melebihi total, `RingkasanLaporan` |
| `LayananIntegrasiTest` | 8 | Laporan `INNER JOIN` + filter tanggal + pencarian + summary bar; username otomatis/duplikat/login; hapus soal lintas sekolah; login tiga peran; hapus anak cascade; CSV formula + PDF; simpan/void hasil; atomisitas simpan anak + akun |

Kelas `LayananIntegrasiTest` memakai `@BeforeAll`, tiga kelas lain memakai
`@BeforeEach`; seluruh kelas memakai `@DisplayName`, pola Arrange-Act-Assert,
dan `assertThrows` untuk kasus gagal.

Hasil: **25 tests found, 25 tests successful, 0 tests failed** (7 container).

### 5.2 `QaUji` - database baru (78 cek)

Cakupan: skema v5 & data demo, `PasswordUtil` & validasi, `WaktuDB`, login tiga
peran, isolasi sekolah & pencarian `LIKE`, simpan anak + akun atomik (rollback
dan username otomatis/duplikat), hasil & void beserta poin peringkat, laporan
`INNER JOIN`/filter tanggal/pencarian, summary bar SQL, ekspor CSV/PDF, hapus
anak, soal kustom, validasi model, dan pembersihan data uji. Hasil akhir:
`LULUS=78 GAGAL=0` (daftar lengkap di `build/rilis/evidence-qa.txt`).

### 5.3 `LegacyUji` - salinan database lama (28 cek)

Cakupan: salinan awal benar v4 (hash SHA-256 64 heksadesimal, masih ada akun
Admin/Kasir, jumlah anak/hasil/aktivitas tetap), migrasi ke v5 (versi naik,
akun Admin/Kasir dihapus, akun guru/siswa/orang tua tetap, semua waktu
berformat baku, cache peringkat = `SUM(hasil.poin)`), login password lama
`12345` berhasil dan hash naik ke PBKDF2, login ulang tetap berhasil, laporan
`INNER JOIN` berisi data lama, summary bar cocok, pencarian `LIKE` berjalan,
riwayat lama terbaca, `PRAGMA integrity_check = ok`. Hasil akhir:
`LULUS=28 GAGAL=0`.

### 5.4 Pemeriksaan arsitektur sumber

| Pemeriksaan | Hasil |
|---|---|
| `System.out.println` / `printStackTrace` di `src/main/java` | 0 |
| `import javax.swing` di paket `service` | 0 |
| `import java.sql` di paket `ui` | 0 |
| `import javax.swing` / `java.awt` di paket `dao` | 0 |

## 6. Cara Mengulang Pengujian

Jalankan dari folder proyek `TUGAS_TK_CERIA\01_Aplikasi` dengan PowerShell.
Pastikan `javac`/`java` JDK 21 ada di `PATH` (contoh di bawah memakai path JDK
lokal).

```powershell
$jdk = 'C:\Users\Administrator\Tools\jdk-21.0.13+9\bin'

# 1) Kompilasi utama
& "$jdk\javac.exe" -encoding UTF-8 --release 21 -nowarn -d build\qa\classes `
  -cp "build/lib/sqlite.jar;build/lib/openpdf.jar" "@build/qa/sources.txt"

# 2) Kompilasi test
& "$jdk\javac.exe" -encoding UTF-8 --release 21 -nowarn -d build\qa\test-classes `
  -cp "build/qa/classes;build/lib/sqlite.jar;build/lib/openpdf.jar;build/lib/junit-platform-console-standalone.jar" `
  "@build/qa/test-sources.txt"

# 3) JUnit 5
& "$jdk\java.exe" '-Dfile.encoding=UTF-8' '-Dstdout.encoding=UTF-8' `
  -jar build\lib\junit-platform-console-standalone.jar execute `
  --class-path "build/qa/classes;build/qa/test-classes;build/lib/sqlite.jar;build/lib/openpdf.jar" `
  --scan-class-path --details=summary --disable-ansi-colors

# 4) QaUji pada database baru
Remove-Item build\qa\fresh.db* -Force -ErrorAction SilentlyContinue
& "$jdk\java.exe" '-Dtkceria.db=build/qa/fresh.db' `
  -cp "build/qa/classes;build/lib/sqlite.jar;build/lib/openpdf.jar" QaUji

# 5) LegacyUji pada salinan database asli
Copy-Item tkceria.db build\qa\legacy.db -Force
& "$jdk\java.exe" '-Dtkceria.db=build/qa/legacy.db' `
  -cp "build/qa/classes;build/lib/sqlite.jar;build/lib/openpdf.jar" LegacyUji
```

Uji jalan rilis:

```powershell
Set-Location dist
& "$jdk\java.exe" -jar TK_CERIA.jar
```

## 7. Catatan dan Batasan

- Database asli `tkceria.db` di root proyek tetap versi 4 dan tidak diubah oleh
  pengujian (ukuran 122.880 byte, SHA-256
  `3DA770BE6AA66E37F8A4C7645B244FCCB210B2C217A78BD7D9740946C274B97C`).
- Pengujian RBAC dan tampilan UI diverifikasi lewat pembacaan kode
  `MainFrame.bolehKe`/`navigasi` dan tangkapan layar hasil harness
  `BuktiGui`; belum ada test otomatis yang menggerakkan komponen Swing secara
  langsung (mis. AssertJ Swing).
- Halaman kredensial demo di layar login tetap menampilkan `guru / ceria123`,
  `aisyah / ceria123`, dan `orangtua / ceria123` untuk kebutuhan demonstrasi.
- Rekomendasi audit yang tidak dikerjakan seluruhnya (mis. kewajiban ganti
  password saat login pertama, token aktivasi sekali pakai, pembersihan
  `aktivitas` pada database lama yang sudah terlanjur yatim) dicatat sebagai
  pengembangan lanjutan; fokus rilis ini adalah seluruh temuan P0/P1 dan P2
  terpilih di atas.
- Folder `build/` berisi artefak pengujian (kelas, harness, salinan DB) dan
  bukan bagian dari paket rilis. Paket rilis ada di `dist/`.
