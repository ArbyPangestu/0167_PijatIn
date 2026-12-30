# 0167_PijatIn

Aplikasi Android **PijatIn** untuk memesan layanan pijat panggilan ke rumah (home service). Pelanggan memilih paket pijat, memilih jadwal terapis yang tersedia, lalu mengisi data diri dan alamat kunjungan. Admin mengelola layanan, terapis, jadwal, pesanan, dan akun pengguna. Pembayaran dilakukan tunai kepada terapis setelah layanan selesai.

Aplikasi ini memakai REST API pada repositori [0167_API_PijatIn](https://github.com/ArbyPangestu/0167_API_PijatIn).

- Nama: Arby Pangestu
- NIM: 20240140167
- Mata kuliah: Pengembangan Aplikasi Mobile 2026

## 1. Teknologi
- Kotlin dan Jetpack Compose (Material Design 3), minSdk 24 (Android 7.0)
- Arsitektur MVVM: View (Compose) → ViewModel → Repository → ServiceApi
- Navigation Compose dengan route per halaman (`Destinasi*`)
- Retrofit + kotlinx.serialization + OkHttp (logging hanya saat debug)
- OkHttp Interceptor untuk header `Authorization: Bearer` dan Authenticator untuk pembaruan access token dengan refresh token
- Jetpack DataStore untuk menyimpan access token, refresh token, dan peran
- Penyimpanan internal (`filesDir`) untuk berkas bukti pesanan `.txt`

## 2. Struktur Folder (`app/src/main/java/com/example/pijatin`)
- `modeldata/` : data class respons dan request API serta nilai ENUM (peran, gender, status, jam sesi)
- `apiservice/` : interface Retrofit `ServiceApi*` untuk setiap endpoint
- `repositori/` : `ContainerApp` (Retrofit, OkHttp, token otomatis), `SesiLogin` (DataStore), `Repository*` (jaringan), `RepositoryBukti` (berkas lokal), dan `AplikasiPijatIn`
- `viewmodel/` : ViewModel setiap halaman, `PenyediaViewModel` (factory), aturan validasi `Validasi.kt`, dan `StatusSimpan`
- `view/` : halaman Compose `Halaman*`, `PijatInTopAppBar`, dan komponen umum
- `uicontroller/` : `PetaNavigasi` (NavHost) dan `route/Destinasi*`
- `res/values/` : semua teks di `strings.xml` dan ukuran di `dimens.xml`

## 3. Cara Menjalankan
1. Jalankan backend [0167_API_PijatIn](https://github.com/ArbyPangestu/0167_API_PijatIn) di laptop (MySQL Laragon, lalu `npm run dev` pada port 3000).
2. Buka project ini di Android Studio, lalu lakukan Sync Gradle.
3. Alamat backend diatur di `app/build.gradle.kts` (`BASE_URL = http://10.0.2.2:3000/api/v1/`). Alamat `10.0.2.2` adalah localhost laptop jika dibuka dari emulator.
4. Jalankan aplikasi di emulator (diuji pada Pixel 3a XL API 30).

Akun Admin awal: `admin@pijatin.com` / `Admin12345`. Akun Pelanggan dibuat melalui halaman Register.

## 4. Fitur per Peran
**Umum**
- Splash: memeriksa sesi tersimpan. Tanpa token membuka Login; dengan token meminta data akun lalu membuka halaman sesuai peran; jika server tidak terhubung membuka halaman sesuai peran yang tersimpan.
- Login dan Register (akun dari Register selalu berperan Pelanggan).
- Token kedaluwarsa diperbarui otomatis. Jika refresh token juga tidak berlaku, sesi dihapus dan aplikasi kembali ke Login.

**Pelanggan** (menu bawah: Layanan, Riwayat, Bukti, Profil)
- Daftar dan pencarian layanan, detail layanan, tombol Pesan.
- Pilih jadwal tersedia dengan filter tanggal dan gender terapis.
- Form pemesanan yang terisi otomatis dari profil.
- Riwayat pesanan dengan pencarian nama layanan dan filter status.
- Detail pesanan: total tagihan dan keterangan bayar tunai, tautan Google Maps yang dapat dibuka di aplikasi peta atau browser, Ubah alamat dan Batalkan (saat menunggu), serta Simpan Bukti.
- Bukti Tersimpan: daftar dan isi berkas `bukti_pesanan_[nomor].txt`, dapat dibuka tanpa internet.
- Profil: ubah data diri dan Keluar.

**Admin** (Dashboard dengan menu dan tombol Keluar)
- Kelola Layanan: daftar, pencarian nama, tambah, detail, ubah, dan hapus dengan konfirmasi.
- Kelola Terapis: daftar, pencarian nama, filter gender, tambah, detail, ubah (termasuk status aktif atau nonaktif), dan hapus dengan konfirmasi.
- Kelola Jadwal: daftar urut tanggal dan jam, filter tanggal, gender terapis, dan status, tambah, ubah, dan hapus dengan konfirmasi.
- Kelola Pengguna: daftar, pencarian nama atau email, filter peran, tambah akun, ubah data diri, dan hapus dengan konfirmasi.
- Kelola Pesanan: pencarian nama Pelanggan, filter tanggal dan status, serta tombol Konfirmasi, Selesai, Batalkan, dan Hapus sesuai status.

## 5. Validasi Input
Aturan di aplikasi sama dengan backend, sehingga kesalahan terlihat sebelum data dikirim. Pesan dari server tetap ditampilkan jika data ditolak.
- Email: wajib, format email, maksimal 100 karakter.
- Password: 8 sampai 64 karakter, berisi huruf dan angka, tanpa spasi.
- Nama (pengguna, terapis, layanan): hanya huruf dan spasi, 3 sampai 100 karakter.
- Nomor WhatsApp: hanya angka, 10 sampai 15 digit, diawali 08 atau 62.
- Alamat: 10 sampai 500 karakter, berisi huruf, angka, spasi, dan tanda . , / -
- Tautan Google Maps: opsional, jika diisi harus tautan Google Maps yang valid.
- Deskripsi 10 sampai 500 karakter, durasi 1 sampai 90 menit, tarif 1 sampai 10.000.000 (kolom angka hanya menerima angka).
- Tanggal jadwal tidak dapat memilih tanggal yang sudah lewat; jam memakai pilihan jam sesi.
- Pesan kesalahan muncul setelah kolom diisi atau diubah. Kolom wajib yang dikosongkan kembali menampilkan pesan "... wajib diisi".
- Setiap kolom isian menampilkan petunjuk di bawah kolom (contoh isian atau batas karakter), lalu berganti menjadi pesan kesalahan berwarna merah jika isian tidak valid.
- Tombol simpan nonaktif sampai semua isian valid, dan menampilkan indikator loading selama proses.

## 6. Progress Mingguan (Weekly Progress)
Berikut adalah linimasa pengembangan aplikasi Android PijatIn berdasarkan riwayat git commit:

### Minggu 1 (23-11-2026)
- **Inisialisasi Repositori** (`7ff4e8e`, `40082a1`): README awal repositori.

### Minggu 2 (30 Desember 2026)
- **Pembuatan Project** (`4c973a4`): project Android Studio Jetpack Compose dengan package `com.example.pijatin`.
- **Dependency** (`c6fa289`): Retrofit, kotlinx.serialization, OkHttp, Navigation Compose, ViewModel, dan Jetpack DataStore.
- **Model Data dan Service API** (`f0a8989`, `0d0c1c1`): data class untuk 6 entitas serta interface Retrofit untuk seluruh endpoint.
- **Sesi Login dan Repository** (`20abefe`, `faacbc3`): penyimpanan token dan peran di DataStore serta repository setiap entitas.
- **Container dan Token Otomatis** (`69a5818`): Interceptor Bearer, Authenticator refresh token, dan logging khusus debug.
- **Tema dan Resource** (`df23c7f`): warna tema, strings.xml, dimens.xml, dan gambar loading.
- **Validasi dan Komponen Umum** (`526a4d3`, `04060e3`): aturan validasi yang sama dengan backend, top app bar, loading, error, kolom cari, dan dialog konfirmasi.
- **Autentikasi dan Navigasi Peran** (`c05cd00`, `382faae`, `5362c53`, `37ff7a7`, `0e95563`): Splash, Login, Register, Beranda Pelanggan, Dashboard Admin, Keluar, dan kembali ke Login saat sesi habis.
- **Halaman Pelanggan** (`e705822`, `0a940b8`, `b47bc99`, `04220be`, `4a93a23`, `57a35b6`, `718b27b`, `c784b8f`, `83159c8`): alur pemesanan lengkap, riwayat, detail pesanan, bukti tersimpan, dan profil.
- **Halaman Admin** (`d1547e0`, `befa990`, `c1c11f1`, `8d1c4db`, `3001954`, `e14c5c9`, `2682e46`): CRUDS layanan, terapis, jadwal, dan pengguna, serta pengelolaan status pesanan.
- **Penyempurnaan Tampilan** (`e77910d`, `379a652`, `51ef6dc`, `3c8899b`, `e00f0a2`, `62900c4`, `6bfbb36`, `f5fc169`, `a8e7803`): palet warna nuansa spa (hijau sage, terakota, krem), logo teratai, header sapaan, kartu daftar, label status, dan tautan Google Maps yang dapat dibuka.
- **Validasi dan Kesesuaian SRS** (`d8a548b`, `e308719`): pesan "wajib diisi" pada kolom yang dikosongkan kembali, dan filter Kelola Terapis disesuaikan dengan REQ-24 (pencarian nama dan filter gender).

## 7. Status Fitur
| Fitur | Status |
|---|---|
| Splash, Login, Register, dan Keluar | Selesai |
| Pembaruan token otomatis (refresh token) | Selesai |
| Menu sesuai peran (Admin dan Pelanggan) | Selesai |
| Daftar, pencarian, dan detail layanan | Selesai |
| Pilih jadwal dan pemesanan | Selesai |
| Riwayat dan detail pesanan Pelanggan | Selesai |
| Bukti pesanan lokal (.txt) | Selesai |
| Profil Pelanggan | Selesai |
| Kelola Layanan | Selesai |
| Kelola Terapis | Selesai |
| Kelola Jadwal | Selesai |
| Kelola Pesanan | Selesai |
| Kelola Pengguna | Selesai |
