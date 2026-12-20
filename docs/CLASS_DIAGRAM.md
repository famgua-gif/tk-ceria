# Class Diagram Final — TK Ceria

Diagram disusun dari kode sumber final `src/main/java/com/mycompany/tkceria`
(86 berkas sumber, 130 kelas hasil kompilasi). Panah `-->` menyatakan ketergantungan
(use/associate), `..|>` pewarisan, `..>` implementasi antarmuka.

## Lapisan dan tanggung jawab

| Paket | Tanggung jawab | Aturan |
|---|---|---|
| `com.mycompany.tkceria` | `Main`, `Database`, `Session` | Titik masuk, koneksi + skema, sesi login |
| `model` | Data + aturan domain + `PertanyaanFactory` | Validasi di konstruktor/setter, tanpa SQL/UI |
| `dao` | Akses SQLite (`*DAO`, `DataAwal`) | Hanya SQL/transaksi, tanpa `javax.swing`/`java.awt` |
| `service` | Aturan bisnis, transaksi, ekspor, autentikasi | Tanpa `javax.swing`; lempar `ServiceException` / `DataTidakValidException` |
| `ui` | `LoginFrame`, `MainFrame`, panel Swings | Hanya menangkap input, memanggil service, menampilkan pesan |
| `util` | `PasswordUtil`, `WaktuDB`, `Suara`, `AsetGambar`, art, exception | Utilitas lintas lapisan |

## Diagram kelas inti

```mermaid
classDiagram
    direction TB

    class Main {
        +main(String[] args)
    }
    class Database {
        +VERSI = 5
        +getConnection() Connection
        +initialize()
        +sekolahId(Connection, String, String, String) int
        +tabelAda(Connection, String) boolean
        +kolomAda(Connection, String, String) boolean
    }
    class Session {
        +login(Pengguna)
        +logout()
        +getPengguna() Pengguna
    }

    class Pengguna {
        -id: int
        -sekolahId: int
        -anakId: int
        -username: String
        -password: String
        -nama: String
        -peran: String
        +isGuru() boolean
        +isSiswa() boolean
        +isOrangTua() boolean
    }
    class Anak {
        -id: int
        -sekolahId: int
        -nama: String
        -usia: int
        -kelas: String
        -warna: String
        +validasi()
        +isBaru() boolean
    }
    class HasilBelajar {
        -id: int
        -anak: Anak
        -kategori: KategoriBelajar
        -benar: int
        -total: int
        -bintang: int
        -durasi: int
        -poin: int
        -waktu: LocalDateTime
        +getAkurasi() double
        +getSkorTampil() String
        +getWaktuTampil() String
    }
    class BarisLaporan {
        -hasil: HasilBelajar
        -namaGuru: String
        -namaOrangTua: String
        +getGuruAtauOrangTua() String
        +getNamaAnak() String
    }
    class RingkasanLaporan {
        -sesi: int
        -bintang: int
        -poin: int
        -akurasi: double
    }
    class RingkasanHasil {
        -sesi: int
        -anakAktif: int
        -bintang: int
        -poin: int
        -akurasi: double
    }
    class RekapKategori {
        -kategori: KategoriBelajar
        -sesi: int
        -akurasi: double
    }
    class Peringkat {
        -anak: Anak
        -poin: int
        -sesi: int
        -bintang: int
        -benar: int
        -total: int
        -diperbarui: LocalDateTime
    }
    class Aktivitas {
        -id: int
        -penggunaId: int
        -anakId: int
        -jenis: String
        -kategori: String
        -detail: String
        -waktu: LocalDateTime
        +isLogin() boolean
        +isSelesai() boolean
    }
    class SoalKustom {
        -id: int
        -sekolahId: int
        -kategori: KategoriBelajar
        -teks: String
        -pilihan: List~String~
        -jawaban: String
        -fakta: String
        -gambar: String
        -aktif: boolean
        -dibuat: LocalDateTime
        +validasi()
    }
    class KategoriBelajar {
        <<enumeration>>
        HEWAN
        HURUF
        ANGKA
        BENTUK
        +getKode() String
        +getLabel() String
        +dariKode(String) KategoriBelajar
    }
    class Pertanyaan {
        <<abstract>>
        +getTeks() String
        +getPilihan() List~String~
        +getJawaban() String
        +getFakta() String
    }
    class SoalHewan
    class SoalHuruf
    class SoalAngka
    class SoalBentuk
    class SoalKata
    class PertanyaanKustom
    class PertanyaanFactory {
        +buat(KategoriBelajar, Random) Pertanyaan
    }
    class Penilaian {
        +hitung(Pertanyaan, String) PenilaianBintang
    }
    class PenilaianBintang {
        +getBintang() int
        +getPoin() int
    }
    class Poin {
        +dari(int benar, int bintang, int total) int
    }

    Pertanyaan <|-- SoalHewan
    Pertanyaan <|-- SoalHuruf
    Pertanyaan <|-- SoalAngka
    Pertanyaan <|-- SoalBentuk
    Pertanyaan <|-- SoalKata
    Pertanyaan <|-- PertanyaanKustom
    PertanyaanFactory ..> Pertanyaan : membuat
    Penilaian ..> Pertanyaan
    Penilaian ..> Poin
    PenilaianBintang ..> Poin
    SoalKustom ..> KategoriBelajar
    HasilBelajar --> Anak
    HasilBelajar --> KategoriBelajar
    BarisLaporan --> HasilBelajar
    Peringkat --> Anak
    Aktivitas ..> KategoriBelajar

    class AnakDAO {
        +save(Connection, Anak) int
        +update(Connection, Anak)
        +delete(Connection, int sekolahId, int anakId)
        +findById(int sekolahId, int id) Anak
        +cari(int sekolahId, String keyword) List~Anak~
        +semua(int sekolahId) List~Anak~
    }
    class HasilDAO {
        +insert(Connection, HasilBelajar) int
        +delete(Connection, int idHasil) boolean
        +findById(Connection, int sekolahId, int idHasil) HasilBelajar
        +cari(int sekolahId, String keyword, Integer anakId) List~HasilBelajar~
        +laporan(int sekolahId, Integer anakId, KategoriBelajar, LocalDate, LocalDate, String) List~BarisLaporan~
        +ringkasanLaporan(...) RingkasanLaporan
        +ringkasan(int sekolahId) RingkasanHasil
        +terbaru(int sekolahId, int batas) List~HasilBelajar~
    }
    class PenggunaDAO {
        +login(String username, String password) Pengguna
        +akunSiswa(int anakId) Pengguna
        +usernameSiswa(int sekolahId) Map~Integer,String~
        +simpanAkunSiswa(Connection, int, int, String, String, String) Pengguna
        +usernameDipakai(Connection, String, int) boolean
        +usernameOtomatis(Connection, String) String
    }
    class PeringkatDAO {
        +updatePoin(Connection, int anakId, int poin, int bintang, int sesi, int benar, int total)
        +hitungUlang(Connection, int anakId)
        +hitungUlangSemua(Connection)
        +teratas(int sekolahId, String kelas, int batas) List~Peringkat~
    }
    class AktivitasDAO {
        +catat(Pengguna, Anak, String jenis, KategoriBelajar, String detail)
        +aktivitasAnak(int anakId, int batas) List~Aktivitas~
        +loginTerakhir(int anakId) LocalDateTime
        +aktivitasTerakhir(int anakId) Aktivitas
    }
    class SoalKustomDAO {
        +semua(int sekolahId) List~SoalKustom~
        +perKategori(int sekolahId, KategoriBelajar) List~SoalKustom~
        +aktif(int sekolahId, KategoriBelajar) List~SoalKustom~
        +simpan(SoalKustom) int
        +hapus(int sekolahId, int id) boolean
    }
    class GambarSoalDAO
    class DataAwal {
        +PASSWORD = "ceria123"
        +siapkan(Connection, int versi)
    }

    AnakDAO ..> Anak
    HasilDAO ..> HasilBelajar
    HasilDAO ..> BarisLaporan
    HasilDAO ..> RingkasanLaporan
    HasilDAO ..> RingkasanHasil
    HasilDAO ..> RekapKategori
    PenggunaDAO ..> Pengguna
    PeringkatDAO ..> Peringkat
    AktivitasDAO ..> Aktivitas
    SoalKustomDAO ..> SoalKustom
    DataAwal ..> Database : skema + seed

    class PembelajaranService {
        +anakSemua(int sekolahId) List~Anak~
        +cariAnak(int sekolahId, String keyword) List~Anak~
        +simpanAnakDenganAkun(int sekolahId, Anak, String username, String password) Anak
        +hapusAnak(int sekolahId, int anakId)
        +simpanHasilPermainan(HasilBelajar) int
        +batalkanHasil(int sekolahId, int idHasil) boolean
        +cariHasil(int sekolahId, String, Integer) List~HasilBelajar~
        +laporan(int sekolahId, Integer, KategoriBelajar, LocalDate, LocalDate, String) List~BarisLaporan~
        +ringkasanLaporan(int sekolahId, Integer, KategoriBelajar, LocalDate, LocalDate, String) RingkasanLaporan
        +ringkasan(int sekolahId) RingkasanHasil
        +peringkat(int sekolahId, String kelas, int batas) List~Peringkat~
    }
    class AuthService {
        +login(String username, String password) Pengguna
        +akunSiswa(int anakId) Pengguna
        +usernameSiswa(int sekolahId) Map~Integer,String~
        +catatLogin(Pengguna)
    }
    class SoalService {
        +soalSemua(int sekolahId) List~SoalKustom~
        +soalAktif(int sekolahId, KategoriBelajar) List~SoalKustom~
        +simpanSoal(SoalKustom) int
        +hapusSoal(int sekolahId, int idSoal)
    }
    class EksporService {
        +eksporCsv(List~BarisLaporan~, File, String sekolah, String periode)
        +eksporPdf(List~BarisLaporan~, File, String sekolah, String periode)
    }
    class BankSoal
    class BankKata

    PembelajaranService --> AnakDAO
    PembelajaranService --> HasilDAO
    PembelajaranService --> PenggunaDAO
    PembelajaranService --> PeringkatDAO
    PembelajaranService --> AktivitasDAO
    PembelajaranService --> SoalKustomDAO
    AuthService --> PenggunaDAO
    AuthService --> AktivitasDAO
    SoalService --> SoalKustomDAO
    EksporService ..> BarisLaporan
    BankSoal ..> Pertanyaan
    BankKata ..> SoalKata
    PembelajaranService ..> PasswordUtil

    class PasswordUtil {
        +MIN_PANJANG = 6
        +hash(String) String
        +cocok(String, String) boolean
        +adalahHashBaru(String) boolean
        +perluDitingkatkan(String) boolean
        +validasi(String, boolean)
    }
    class WaktuDB {
        +tulis(LocalDateTime) String
        +sekarang() String
        +tanggal(LocalDate) String
        +baca(String) LocalDateTime
        +bacaTanggal(String) LocalDate
    }
    class ServiceException
    class DataTidakValidException
    class Suara
    class AsetGambar

    PenggunaDAO ..> PasswordUtil
    HasilDAO ..> WaktuDB
    AktivitasDAO ..> WaktuDB
    SoalKustomDAO ..> WaktuDB
    PembelajaranService ..> ServiceException
    PasswordUtil ..> DataTidakValidException

    class LoginFrame {
        -masuk()
    }
    class MainFrame {
        -pengguna: Pengguna
        -modeSiswa: boolean
        -modeOrangTua: boolean
        +bolehKe(String kunci) boolean
        +navigasi(String kunci)
        +showMenuGame(Anak)
        +showGame(Anak, KategoriBelajar)
        +kembaliKeMenu()
        +kembaliKePilihAnak()
    }
    class AppPanel {
        <<abstract>>
        #host: MainFrame
        +refresh()
    }
    class DashboardPanel
    class DataAnakPanel
    class KelolaSoalPanel
    class ProgresPanel
    class PeringkatPanel
    class DashboardSiswaPanel
    class HomeSiswaPanel
    class MenuGamePanel
    class GamePanel
    class GameKataPanel
    class DashboardOrangTuaPanel
    class AktivitasOrangTuaPanel
    class PilihAnakPanel
    class DialogSoal
    class DialogMode
    class Tema
    class KartuPanel
    class KartuStat
    class KartuAksi
    class TombolBulat

    Main ..> Database
    Main ..> LoginFrame
    LoginFrame --> AuthService
    LoginFrame --> Session
    LoginFrame ..> MainFrame
    MainFrame --> Session
    MainFrame --> PembelajaranService
    MainFrame --> AuthService
    MainFrame --> SoalService
    MainFrame ..> Tema
    AppPanel <|-- DashboardPanel
    AppPanel <|-- DataAnakPanel
    AppPanel <|-- KelolaSoalPanel
    AppPanel <|-- ProgresPanel
    AppPanel <|-- PeringkatPanel
    AppPanel <|-- DashboardSiswaPanel
    AppPanel <|-- HomeSiswaPanel
    AppPanel <|-- MenuGamePanel
    AppPanel <|-- GamePanel
    AppPanel <|-- GameKataPanel
    AppPanel <|-- DashboardOrangTuaPanel
    AppPanel <|-- AktivitasOrangTuaPanel
    AppPanel <|-- PilihAnakPanel
    AppPanel --> MainFrame
    MainFrame ..> DashboardPanel
    MainFrame ..> DataAnakPanel
    MainFrame ..> KelolaSoalPanel
    MainFrame ..> ProgresPanel
    MainFrame ..> PeringkatPanel
    MainFrame ..> DashboardSiswaPanel
    MainFrame ..> HomeSiswaPanel
    MainFrame ..> MenuGamePanel
    MainFrame ..> GamePanel
    MainFrame ..> GameKataPanel
    MainFrame ..> DashboardOrangTuaPanel
    MainFrame ..> AktivitasOrangTuaPanel
    DataAnakPanel --> PembelajaranService
    DataAnakPanel --> AuthService
    DataAnakPanel --> DialogMode
    KelolaSoalPanel --> SoalService
    KelolaSoalPanel --> DialogSoal
    ProgresPanel --> PembelajaranService
    ProgresPanel --> EksporService
    PeringkatPanel --> PembelajaranService
    DashboardPanel --> PembelajaranService
    DashboardSiswaPanel --> PembelajaranService
    DashboardOrangTuaPanel --> PembelajaranService
    AktivitasOrangTuaPanel --> PembelajaranService
    MenuGamePanel ..> AsetGambar
    GamePanel --> BankSoal
    GamePanel --> Penilaian
    GameKataPanel --> BankKata
    GamePanel ..> Suara
    GameKataPanel ..> Suara
    Tema ..> AsetGambar
    KartuStat ..> IkonBulat
    KartuAksi ..> IkonBulat
```

## Catatan desain final

- **Arah dependensi satu arah:** `ui → service → dao → Database/model`; `model` dan `util`
  tidak pernah mengimpor `ui`, `service` tidak mengimpor `javax.swing`, `dao` tidak mengimpor
  `java.awt`/`javax.swing`.
- **Transaksi atomik** dipegang `PembelajaranService` (`simpanAnakDenganAkun`,
  `simpanHasilPermainan`, `batalkanHasil`, `hapusAnak`) memakai satu `Connection` dengan
  `setAutoCommit(false)`, `commit()`, `rollback()`.
- **RBAC** dipusatkan di `MainFrame.bolehKe(String)`; halaman yang tidak diizinkan
  dialihkan ke `DASHBOARD`, dan `showMenuGame`/`showGame` ditolak untuk orang tua.
- **Laporan** memakai `BarisLaporan` hasil `INNER JOIN` + subquery guru/orang tua;
  ringkasan tabel dihitung SQL (`COUNT`, `SUM`, `AVG`) lewat `HasilDAO.ringkasanLaporan`.
- **Ekspor** hanya di `EksporService` (`eksporCsv`, `eksporPdf`); tampilan hanya memilih
  berkas lewat `JFileChooser`.
