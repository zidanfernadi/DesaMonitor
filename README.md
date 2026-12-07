# DesaMonitor

Aplikasi desktop (JavaFX) untuk memantau dan melaporkan kondisi infrastruktur desa: jalan, lampu jalan, jembatan, drainase, dan fasilitas umum.
Proyek akhir mata kuliah Pemrograman Berorientasi Objek (PBO), Ilmu Komputer, Universitas Lampung.

## Fitur

**Masyarakat (tanpa login)**
- Peta sebaran titik infrastruktur dengan warna sesuai kondisi, tabel data, filter jenis, dan pencarian.
- Klik titik di peta atau baris di tabel untuk melihat detail.
- Kirim laporan kerusakan, lalu cek status laporan dengan kode laporan.

**Admin / petugas desa (login)**
- Dashboard: ringkasan angka, infrastruktur yang perlu ditangani, laporan yang menunggu.
- Kelola infrastruktur: tambah data baru, ubah nama, lokasi, koordinat, kondisi, dan foto.
- Kelola laporan: terima, tolak (wajib beri alasan), dan tandai selesai.

Akun contoh: `admin` / `admin123` dan `petugas` / `petugas123`.
Data disimpan di memori, jadi kembali ke data contoh setiap aplikasi dijalankan ulang.

## Struktur MVC

```
src/main/java/com/mycompany/desamonitor
├── Main.java                  titik masuk program
├── model/                     data dan aturan bisnis (tanpa kode tampilan)
│   ├── Infrastruktur.java     superclass; Jalan, LampuJalan, Jembatan, Drainase, FasilitasUmum turunannya
│   ├── Laporan.java           laporan masyarakat beserta alur statusnya
│   ├── Admin.java             akun admin
│   ├── SistemDesa.java        penyimpanan data (ArrayList)
│   └── Validasi.java          pemeriksaan input yang dipakai bersama
├── controller/
│   └── DesaController.java    menerima isian dari View, memvalidasi, memanggil Model
└── view/                      tampilan JavaFX (tanpa logika bisnis)
    ├── DesaMonitorApp.java    jendela utama, header, tab, dialog login
    ├── PetaView, LaporanFormView, CekLaporanView           halaman masyarakat
    ├── DashboardView, KelolaInfraView, KelolaLaporanView   halaman admin
    └── Halaman, Komponen, PemilihFoto                      kelas bantu tampilan
src/main/resources/css/desamonitor.css    gaya tampilan
src/test/java/...                          unit test JUnit 5
```

## Cara menjalankan

Prasyarat: JDK 17 atau lebih baru dan Maven 3.8+ (JavaFX diunduh otomatis oleh Maven).

```
mvn javafx:run
```

Bisa juga dibuka sebagai project Maven di NetBeans, IntelliJ IDEA, atau VS Code lalu menjalankan `com.mycompany.desamonitor.Main`.

## Cara menjalankan pengujian

```
mvn test
```

Unit test memakai JUnit 5 dengan pola Arrange-Act-Assert dan mencakup skenario normal, kasus batas, dan exception pada Model serta Controller (`ValidasiTest`, `InfrastrukturTest`, `LaporanTest`, `DesaControllerTest`). Di IDE, jalankan folder `src/test/java` dengan tombol Run Tests.

## Materi PBO yang diterapkan

| Materi | Penerapan |
|---|---|
| Class & Object (Pert. 3) | `Infrastruktur`, `Laporan`, `Admin`, `SistemDesa` |
| Encapsulation (Pert. 4) | Field `private`, setter dengan validasi, daftar data tidak bisa diubah langsung dari luar |
| Inheritance (Pert. 6) | `Jalan`, `LampuJalan`, `Jembatan`, `Drainase`, `FasilitasUmum` extends `Infrastruktur` |
| Polymorphism (Pert. 7) | `getJenis()`, `getOpsiKondisi()`, `getEkstra()`, `getDetail()` di-override tiap subclass |
| Exception & ArrayList (Pert. 10) | `IllegalArgumentException` dan `IllegalStateException` pada Model, `try-catch` pada View, `ArrayList` di `SistemDesa` |
| MVC dan JavaFX (Pert. 14) | Paket `model`, `view`, `controller`; View hanya menampilkan dan meneruskan event |
| Code Quality, Code Smell, Refactoring (Pert. 15) | Lihat tabel di bawah |
| Debugging dan Code Review (Pert. 15) | Lihat catatan di bawah |
| Unit Testing JUnit 5 (Pert. 15) | `src/test/java` |
| Dokumentasi (Pert. 15) | Javadoc (`@param`, `@return`, `@throws`) pada kelas dan method publik, dan README ini |

## Code smell yang ditemukan dan perbaikannya

| Temuan pada kode versi konsol | Perbaikan |
|---|---|
| God Class dan Long Method: `Main` 500+ baris mencampur tampilan, input, dan logika | Dipecah menjadi Model, View, dan Controller |
| Model memanggil `System.out.println` (`tampilkanInfo()`) | Diganti `getDetail()` yang mengembalikan data; View yang menampilkannya |
| Duplicated Code: pemeriksaan teks kosong ditulis berulang di 6 setter | Satu method `Validasi.teksWajib()` |
| Magic Numbers: batas koordinat, jumlah percobaan login, ukuran peta | Konstanta bernama (`LATITUDE_MAKS`, `MAKS_PERCOBAAN_LOGIN`, dst.) |
| Variabel `static` `jumlahLaporan` pada `Laporan` membuat kode laporan bergantung pada urutan eksekusi dan sulit diuji | Kode dibuat oleh `SistemDesa.buatKodeLaporan()` |
| Logic error: `setLatitude(NaN)` lolos validasi karena semua perbandingan dengan NaN bernilai false | Dicek eksplisit di `Validasi` dan diuji |
| `getDaftarInfrastruktur()` mengembalikan `ArrayList` asli sehingga bisa diubah dari luar | Mengembalikan `List` yang tidak bisa diubah |

## Catatan debugging dan code review

- Saat menulis unit test, `LaporanTest.testJenisTidakDikenalMelemparException` gagal dengan `NullPointerException`. Penyebabnya `List.of(...).contains(null)` melempar NPE, bukan mengembalikan `false`. Perbaikannya: nilai `null` diperiksa lebih dulu di `Laporan` dan `Infrastruktur.setKondisi()`, lalu ditambahkan test untuk kasus tersebut.
- Controller memastikan aksi admin (tambah dan ubah data, proses laporan) hanya berjalan setelah login.
- `ubahInfrastruktur()` bersifat semua-atau-tidak: jika satu isian tidak valid, semua nilai dikembalikan seperti semula.
