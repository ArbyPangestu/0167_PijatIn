**PijatIn: Sistem Pemesanan dan Manajemen Layanan Pijat Panggilan**

* **Nama:** Arby Pangestu
* **NIM:** 20240140167
* **Mata Kuliah:** Pengembangan Aplikasi Mobile (2026)
* **Teknologi:** Kotlin, Jetpack Compose, Navigation Compose, MVVM, REST API, JWT, MySQL

---

## Status Fitur Aplikasi

| No | Fitur / Komponen | Target Peran | Status | Keterangan |
| :--- | :--- | :--- | :--- | :--- |
| 1 | Autentikasi (Register, Login, JWT & Refresh Token, Logout) | Pelanggan & Admin | Belum | Login satu pintu + *role-based UI* |
| 2 | CRUDS Layanan Pijat (`services`) | Admin (CRUDS), Pelanggan (Read/Search) | Belum | Katalog layanan, durasi, tarif, foto |
| 3 | CRUDS Data Terapis (`therapists`) | Admin (CRUDS), Pelanggan (Read/Search) | Belum | Profil, spesialisasi, status ketersediaan |
| 4 | CRUDS Jadwal Operasional (`schedules`) | Admin (CRUDS), Pelanggan (Read/Search) | Belum | Slot tanggal & jam sesi tersedia |
| 5 | CRUDS Pemesanan Layanan (`bookings`) | Pelanggan (Create/Read/Search), Admin (CRUDS) | Belum | Pemesanan ke rumah & penugasan terapis |
| 6 | CRUDS Data Pengguna & Profil (`users`) | Admin (CRUDS), Pelanggan (Read/Update) | Belum | Manajemen akun & profil pribadi |
| 7 | Penyimpanan File Lokal (*Local File Storage*) | Pelanggan | Belum | Simpan & baca berkas bukti pesanan luring |

---

## Log Progress Mingguan

| Minggu Ke- | Tanggal | Rincian Progress Pengerjaan | Status | Keterangan Commit |
| :--- | :--- | :--- | :--- | :--- |
| 1 | 11–15 Nov 2026 | Penentuan judul **PijatIn**, perancangan 5 entitas data, relasi tabel, dan pembagian hak akses peran | Selesai | Inisiasi konsep proyek |
| 2 | 16–22 Nov 2026 | Perancangan alur pengguna (*user flow*) dan penyusunan kerangka awal spesifikasi | Proses | Persiapan dokumen SRS |
| 3 | 23 Nov 2026 | Pembuatan repositori GitHub `0167_PijatIn` dan penyusunan tabel progress `README.md` | Proses | Commit awal `README.md` |
| 4 | *(isi tanggal)* | *(Setup project Android Jetpack Compose, struktur package MVVM, dan konfigurasi tema)* | Belum | Target minimal 3–5 commit |
