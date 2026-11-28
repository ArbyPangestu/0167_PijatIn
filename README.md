# PijatIn

**Sistem Pemesanan dan Manajemen Layanan Pijat Panggilan**

| Informasi | Keterangan |
|---|---|
| Nama | Arby Pangestu |
| NIM | 20240140167 |
| Mata kuliah | Pengembangan Aplikasi Mobile (2026) |
| Platform | Android (Kotlin, Jetpack Compose) |
| Teknologi | Kotlin, Jetpack Compose, Navigation Compose, MVVM, Retrofit, OkHttp, Jetpack DataStore, REST API (Laravel), JWT, MySQL |
| Versi Android | Android 7.0 (API 24) atau lebih baru |
| Status | Tahap perancangan dan penyusunan SRS, implementasi belum dimulai |

---

## 1. Ringkasan

PijatIn adalah aplikasi Android untuk memesan layanan pijat panggilan ke rumah. Pelanggan memilih paket layanan, memilih jadwal terapis yang masih tersedia, mengisi alamat kunjungan, lalu memantau status pesanannya. Admin mengelola layanan, terapis, jadwal, pesanan, dan akun pengguna. Pembayaran dilakukan secara tunai langsung kepada terapis.

## 2. Ruang Lingkup

**Termasuk**
- Registrasi Pelanggan, login satu pintu untuk Pelanggan dan Admin (JWT dan refresh token)
- Antarmuka berbasis peran (*role-based UI*)
- CRUDS lima entitas: layanan, terapis, jadwal, pesanan, dan pengguna
- Pemesanan layanan berdasarkan jadwal terapis yang tersedia
- Penyimpanan dan pembacaan bukti pesanan (.txt) di penyimpanan lokal perangkat

**Tidak termasuk**
- Pembayaran digital (*payment gateway*)
- Akun dan antarmuka untuk terapis
- Pelacakan posisi terapis secara *real-time*
- Fitur chat dan panggilan di dalam aplikasi
- Notifikasi *push*

## 3. Pengguna

| Role | Cara akun dibuat | Kegunaan |
|---|---|---|
| Admin | Seeder basis data | Kelola layanan, terapis, jadwal, pesanan, dan pengguna |
| Pelanggan | Registrasi lewat aplikasi | Memesan layanan, melihat riwayat pesanan, mengelola profil |

## 4. Entitas Basis Data

Lima entitas utama: **users**, **services**, **therapists**, **schedules**, dan **bookings**, ditambah tabel pendukung autentikasi **refresh_tokens**.

| Tabel | Kolom utama | Relasi |
|---|---|---|
| `users` | id, email, password, role, nama, no_whatsapp, alamat, link_maps | 1 user punya banyak `bookings` dan `refresh_tokens` |
| `services` | id, nama_layanan, deskripsi, durasi_menit, tarif | 1 layanan dipesan banyak `bookings` |
| `therapists` | id, nama, gender, status | 1 terapis punya banyak `schedules` |
| `schedules` | id, therapist_id, tanggal, jam, status | 1 jadwal dapat tercatat di `bookings` (hanya 1 pesanan aktif) |
| `bookings` | id, user_id, service_id, schedule_id, alamat, link_maps, status | milik 1 `users`, 1 `services`, 1 `schedules` |

Nilai status: jadwal *tersedia* atau *dipesan*; pesanan *menunggu*, *dikonfirmasi*, *selesai*, atau *dibatalkan*; terapis *aktif* atau *nonaktif*.

## 5. Status Fitur Aplikasi

| No | Fitur / Komponen | Target Peran | Status | Keterangan |
| :--- | :--- | :--- | :--- | :--- |
| 1 | Autentikasi (Register, Login, JWT & Refresh Token, Logout) | Pelanggan & Admin | Belum | Login satu pintu + *role-based UI* |
| 2 | CRUDS Layanan Pijat (`services`) | Admin (CRUDS), Pelanggan (Read/Search) | Belum | Nama, deskripsi, durasi, dan tarif layanan |
| 3 | CRUDS Data Terapis (`therapists`) | Admin (CRUDS) | Belum | Nama, gender, dan status aktif; Pelanggan melihat nama dan gender terapis pada daftar jadwal |
| 4 | CRUDS Jadwal (`schedules`) | Admin (CRUDS), Pelanggan (Read, filter tanggal dan gender) | Belum | Jadwal sesi per terapis, jam berkelipatan 2 jam, status tersedia atau dipesan |
| 5 | CRUDS Pemesanan Layanan (`bookings`) | Pelanggan (Create, Read, Update alamat, Batalkan, Search), Admin (Read, Update status, Delete, Search) | Belum | Pemesanan ke rumah berdasarkan jadwal; status menunggu, dikonfirmasi, selesai, dibatalkan |
| 6 | CRUDS Data Pengguna & Profil (`users`) | Admin (CRUDS), Pelanggan (Read, Update profil sendiri) | Belum | Manajemen akun dan profil (WhatsApp, alamat, tautan Google Maps) |
| 7 | Penyimpanan File Lokal (*Local File Storage*) | Pelanggan | Belum | Simpan dan baca bukti pesanan (.txt) di penyimpanan internal, dapat dibaca tanpa internet |

## 6. Cara Menjalankan

Akan diisi setelah implementasi: kebutuhan (Android Studio, PHP/Composer, MySQL), konfigurasi `.env`, menjalankan migrasi dan seeder, menjalankan backend, dan menjalankan aplikasi. Akun Admin demo dan tangkapan layar hasil aplikasi dicantumkan di bagian ini.

## 7. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek PijatIn. Minggu 1 sampai 3 berisi tahap perancangan dan penyusunan SRS, sehingga belum ada commit kode aplikasi.

### Minggu 1 (11 - 15 Nov 2026)

- **Penentuan Konsep dan Judul**: Penetapan judul **PijatIn** untuk aplikasi pemesanan layanan pijat panggilan.
- **Perancangan Entitas dan Hak Akses**: Perancangan 5 entitas data (**users**, **services**, **therapists**, **schedules**, **bookings**), relasi antar tabel, dan pembagian hak akses berdasarkan peran Admin dan Pelanggan.

### Minggu 2 (16 - 22 Nov 2026)

- **Perancangan Alur Pengguna**: Penyusunan alur pengguna (*user flow*) untuk Pelanggan dan Admin.
- **Penyusunan SRS Tahap Awal**: Penyusunan kerangka awal spesifikasi dan draf dokumen SRS versi 0.1 (17 Nov 2026).

### Minggu 3 (23 - 29 Nov 2026)

- **Pembuatan Repositori dan README** (`7ff4e8e`): Pembuatan repositori `0167_PijatIn` dan penyusunan tabel status fitur serta progress mingguan pada `README.md`.

### Minggu 4 (30 Nov 2026 dan seterusnya) - Rencana

- **Setup Project Android**: Inisialisasi project Jetpack Compose, struktur package MVVM, dan konfigurasi tema. Target minimal 3-5 commit.
