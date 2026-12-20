# Skema Database TK Ceria (SQLite, versi 5)

Database disimpan pada berkas `tkceria.db` di folder kerja aplikasi (jalur relatif).
Jalur dapat diganti lewat properti JVM `-Dtkceria.db=<path>` (dipakai harness QA dan JUnit;
`Database` membaca properti saat kelas dimuat sehingga harus diset sebelum kelas itu aktif).

- Versi skema: `PRAGMA user_version = 5` (`Database.VERSI = 5`).
- Setiap koneksi dari `Database.getConnection()` menjalankan `PRAGMA foreign_keys = ON`.
- `Database.initialize()` membuat tabel, menjalankan migrasi, lalu `DataAwal.siapkan` dalam
  **satu transaksi** (`setAutoCommit(false)`, `commit()`, `rollback()` bila gagal).
- Format waktu baku: `yyyy-MM-dd HH:mm:ss` (`WaktuDB`). Data lama berformat ISO/pecahan detik
  dinormalkan saat migrasi (`substr(waktu,1,19)` dengan `T` diganti spasi).

## Relasi antartabel

```mermaid
erDiagram
    sekolah ||--o{ anak : "memiliki"
    sekolah ||--o{ pengguna : "memiliki"
    sekolah ||--o{ soal_custom : "memiliki"
    sekolah ||--o{ gambar_soal : "memiliki"
    anak ||--o{ pengguna : "akun siswa/orang tua"
    anak ||--o{ hasil : "riwayat belajar"
    anak ||--|| peringkat : "rekap poin"
    anak ||--o{ aktivitas : "catatan aktivitas"
    pengguna ||--o{ aktivitas : "pelaku"
```

## Tabel

### 1. `sekolah` — identitas TK

| Kolom | Tipe | Aturan |
|---|---|---|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT |
| `nama` | TEXT | NOT NULL, UNIQUE |
| `alamat` | TEXT | boleh NULL |
| `kode` | TEXT | NOT NULL, UNIQUE |

Data bawaan: `TK Ceria` (`TK-CERIA`) dan `TK Bunga Bangsa` (`TK-BUNGA`).

### 2. `anak` — data anak

| Kolom | Tipe | Aturan |
|---|---|---|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT |
| `sekolah_id` | INTEGER | NOT NULL, DEFAULT 1, FK → `sekolah(id)` |
| `nama` | TEXT | NOT NULL |
| `usia` | INTEGER | NOT NULL (validasi model 3–7 tahun) |
| `kelas` | TEXT | NOT NULL |
| `warna` | TEXT | NOT NULL (kode warna hex avatar) |
| `dibuat` | TEXT | NOT NULL (waktu baku) |

Batasan: `UNIQUE(sekolah_id, nama)`.

### 3. `pengguna` — akun login (guru, siswa, orang tua)

| Kolom | Tipe | Aturan |
|---|---|---|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT |
| `sekolah_id` | INTEGER | FK → `sekolah(id)` |
| `anak_id` | INTEGER | FK → `anak(id)` ON DELETE CASCADE (untuk akun siswa/orang tua) |
| `username` | TEXT | NOT NULL, UNIQUE (disimpan huruf kecil) |
| `password` | TEXT | NOT NULL |
| `nama` | TEXT | NOT NULL |
| `peran` | TEXT | NOT NULL (`Guru Kelas`, `Siswa`, `Orang Tua`) |

Isi kolom `password`:

- Akun baru: `pbkdf2$120000$<garam Base64>$<hash Base64>` — PBKDF2WithHmacSHA256,
  120.000 iterasi, garam acak 16 byte, kunci 256 bit (`PasswordUtil`).
- Akun lama (database v4): SHA-256 heksadesimal 64 karakter tanpa garam. Masih diterima saat
  login lalu otomatis di-upgrade ke format `pbkdf2$...` (kolom tetap satu, tanpa tabel tambahan).
- Akun demo di database baru memakai kata sandi `ceria123`; database lama tetap memakai `12345`
  sampai login berhasil (lihat `LegacyUji`).

### 4. `hasil` — riwayat belajar anak

| Kolom | Tipe | Aturan |
|---|---|---|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT |
| `anak_id` | INTEGER | NOT NULL, FK → `anak(id)` ON DELETE CASCADE |
| `kategori` | TEXT | NOT NULL (`hewan`, `huruf`, `angka`, `bentuk`) |
| `benar` | INTEGER | NOT NULL |
| `total` | INTEGER | NOT NULL (validasi model `total > 0`, `0 ≤ benar ≤ total`) |
| `bintang` | INTEGER | NOT NULL (0–3) |
| `durasi` | INTEGER | NOT NULL (detik) |
| `poin` | INTEGER | NOT NULL, DEFAULT 0 |
| `waktu` | TEXT | NOT NULL (`yyyy-MM-dd HH:mm:ss`) |

Rumus poin (`Poin.dari`): `benar * 10 + bintang * 15 + 5` bila `total > 0`.

### 5. `peringkat` — rekap poin per anak (cache terhitung)

| Kolom | Tipe | Aturan |
|---|---|---|
| `anak_id` | INTEGER | PRIMARY KEY, FK → `anak(id)` ON DELETE CASCADE |
| `poin` | INTEGER | NOT NULL, DEFAULT 0 |
| `sesi` | INTEGER | NOT NULL, DEFAULT 0 |
| `bintang` | INTEGER | NOT NULL, DEFAULT 0 |
| `benar` | INTEGER | NOT NULL, DEFAULT 0 |
| `total` | INTEGER | NOT NULL, DEFAULT 0 |
| `diperbarui` | TEXT | waktu baku terakhir dihitung |

Rekap selalu dihitung ulang dari tabel `hasil` (`PeringkatDAO.hitungUlang` /
`hitungUlangSemua`) di dalam transaksi yang sama saat simpan atau void sesi.

### 6. `aktivitas` — catatan aktivitas untuk halaman orang tua

| Kolom | Tipe | Aturan |
|---|---|---|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT |
| `pengguna_id` | INTEGER | boleh NULL (tidak memakai FK; akun lama yang dihapus tidak menghapus riwayat) |
| `anak_id` | INTEGER | boleh NULL (dihapus eksplisit saat anak dihapus) |
| `jenis` | TEXT | NOT NULL (`MASUK`, `MULAI`, `SELESAI`, `LOGOUT`) |
| `kategori` | TEXT | boleh NULL |
| `detail` | TEXT | boleh NULL |
| `waktu` | TEXT | NOT NULL (waktu baku) |

### 7. `soal_custom` — bank soal buatan guru

| Kolom | Tipe | Aturan |
|---|---|---|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT |
| `sekolah_id` | INTEGER | NOT NULL, FK → `sekolah(id)` |
| `kategori` | TEXT | NOT NULL |
| `teks` | TEXT | NOT NULL |
| `pilihan_a` .. `pilihan_d` | TEXT | NOT NULL |
| `jawaban` | TEXT | NOT NULL (salah satu pilihan) |
| `fakta` | TEXT | boleh NULL |
| `gambar` | TEXT | boleh NULL (path gambar) |
| `aktif` | INTEGER | NOT NULL, DEFAULT 1 |
| `dibuat` | TEXT | NOT NULL (waktu baku, `WaktuDB`) |

Pembaruan dan penghapusan selalu dibatasi `sekolah_id` pemanggil.

### 8. `gambar_soal` — gambar soal tambahan per sekolah

| Kolom | Tipe | Aturan |
|---|---|---|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT |
| `sekolah_id` | INTEGER | NOT NULL, FK → `sekolah(id)` |
| `kategori` | TEXT | NOT NULL |
| `kunci` | TEXT | NOT NULL |
| `gambar` | TEXT | NOT NULL |
| `dibuat` | TEXT | NOT NULL |

Batasan: `UNIQUE(sekolah_id, kategori, kunci)`.

## Indeks

| Nama indeks | Tabel (kolom) | Dipakai untuk |
|---|---|---|
| `idx_anak_sekolah` | `anak(sekolah_id)` | daftar anak per sekolah |
| `idx_hasil_anak` | `hasil(anak_id)` | riwayat per anak, join laporan |
| `idx_hasil_waktu` | `hasil(waktu)` | filter periode & urutan terbaru |
| `idx_pengguna_anak` | `pengguna(anak_id)` | akun siswa/orang tua per anak |
| `idx_aktivitas_anak` | `aktivitas(anak_id)` | aktivitas per anak |
| `idx_aktivitas_waktu` | `aktivitas(waktu)` | urutan aktivitas terbaru |
| `idx_soal_sekolah` | `soal_custom(sekolah_id, kategori)` | bank soal per sekolah/kategori |

## Catatan migrasi v4 → v5

1. `user_version` 4 → 5; kolom `sekolah_id`/`anak_id` pada `pengguna` diisi untuk data lama.
2. Semua `hasil.waktu` dan `aktivitas.waktu` dinormalkan ke `yyyy-MM-dd HH:mm:ss`.
3. `hasil.poin` yang masih 0 dihitung ulang dari `benar`, `bintang`, `total`.
4. Akun peran lama `Admin`/`Kasir` (tanpa aktivitas) dihapus; data demo tidak pernah digandakan
   (`DataAwal.siapkan` hanya mengisi data contoh bila `user_version == 0`).
5. Hash SHA-256 lama tidak diubah saat migrasi; di-upgrade saat login pertama berhasil.
6. `peringkat` disamakan dengan `SUM(hasil.poin)` (`PeringkatDAO.hitungUlangSemua`).
