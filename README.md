_Welcome to RuangKu!_

Solusi digital untuk mempermudah mahasiswa, dosen, dan organisasi kampus dalam mencari serta meminjam ruangan di Fakultas Pertanian dan Teknik (Fapertek), Universitas Muhammadiyah Yogyakarta (UMY).

🌷 About RuangKu

RuangKu merupakan aplikasi peminjaman ruangan berbasis Android yang membantu pengguna melihat ketersediaan ruangan tanpa harus datang langsung ke gedung Fapertek.

Melalui aplikasi ini, pengguna dapat melihat informasi gedung, ruangan, fasilitas, jadwal penggunaan, serta mengajukan peminjaman ruangan.

✨ Main Features ✨

🔐 Registrasi dan Login pengguna.

🏢 Informasi gedung Fapertek.

🚪 Informasi dan detail ruangan.

🪑 Informasi fasilitas ruangan.

📅 Melihat jadwal penggunaan ruangan.

🔎 Memeriksa ketersediaan ruangan.

📝 Pengajuan peminjaman ruangan.

✅ Persetujuan dan penolakan oleh Admin.

🔔 Notifikasi status peminjaman.

📖 Riwayat peminjaman.

🛠️ Technologies

Technology

Description

🟢 Node.js

JavaScript Runtime

🚀 Express.js

Backend Framework

🐬 MySQL

Database

🔗 Sequelize

ORM

🔑 JWT

Authentication

🔒 Bcrypt

Password Hashing

⚙️ Dotenv

Environment Configuration

📦 Express Validator

Input Validation

🔔 Firebase FCM

Push Notifications


🚀 Installation & Setup

1. Clone repository

git clone YOUR_REPOSITORY_URL

2. Masuk ke folder backend

cd backend

3. Install dependencies

npm install

4. Konfigurasi environment

Buat file .env berdasarkan .env.example, kemudian sesuaikan konfigurasi database.

5. Jalankan server

npm run dev


📊 Development Progress

Berikut merupakan catatan perkembangan pengembangan project RuangKu berdasarkan aktivitas harian dan riwayat Git Commit.

📊 Development Progress

🗓️ **Minggu 1**

📌 **Progres 14 Desember 2026 — Inisialisasi Backend**

-Membuat struktur folder project backend RuangKu.
-Inisialisasi project Node.js menggunakan npm init.
-Instalasi dependencies Express.js dan library pendukung.
-Membuat konfigurasi awal package.json.
-Menyiapkan file .env dan .gitignore.
-Membuat dan menjalankan server awal menggunakan Express.js.

📌 **Progres 15 Desember 2026 – Konfigurasi Database dan Model**

- Membuat konfigurasi koneksi database MySQL menggunakan Sequelize.
- Menghubungkan backend dengan database MySQL.
- Membuat delapan model database, yaitu User, Building, Room, Facility, RoomFacility, Schedule, Booking, dan Notification.
- Mengatur relasi antar-model menggunakan Sequelize.
- Membuat tabel database berdasarkan model yang telah dibuat.
- Melakukan pengujian koneksi database dan memastikan seluruh tabel berhasil dibuat.

📌 **Progres 16 Desember 2026 – Pengembangan API Gedung dan Ruangan**

- Membuat API untuk mengelola data gedung (Building).
- Membuat API untuk mengelola data ruangan (Room).
- Mengimplementasikan fitur CRUD pada data gedung dan ruangan.
- Menambahkan fitur melihat daftar ruangan berdasarkan gedung.
- Menambahkan fitur melihat detail ruangan berdasarkan ID.
- Melakukan pengujian endpoint API menggunakan Postman.

📌 **Progres 17 Desember 2026 – Pengembangan API Fasilitas dan Jadwal**

- Membuat API untuk mengelola data fasilitas (Facility).
- Membuat API untuk menghubungkan fasilitas dengan ruangan (RoomFacility).
- Membuat API untuk mengelola jadwal penggunaan ruangan (Schedule).
- Menambahkan fitur melihat fasilitas pada setiap ruangan.
- Menambahkan validasi waktu mulai dan waktu selesai.
- Menambahkan pengecekan bentrok jadwal penggunaan ruangan.

📌 **Progres 18 Desember 2026 – Implementasi Autentikasi dan Keamanan**

- Mengembangkan fitur registrasi dan login pengguna.
- Mengimplementasikan hashing password menggunakan Bcrypt.
- Menggunakan JSON Web Token (JWT) untuk autentikasi pengguna.
- Membuat middleware untuk verifikasi token.
- Menerapkan pembatasan hak akses berdasarkan role User dan Admin.
- Mengimplementasikan mekanisme Refresh Token.
- Menambahkan fitur logout.
- Melakukan pengujian autentikasi menggunakan Postman.

📌 **Progres 19 Desember 2026 – Pengembangan API Peminjaman Ruangan**

- Membuat API untuk pengajuan peminjaman ruangan.
- Menambahkan fitur melihat riwayat peminjaman pengguna.
- Menambahkan fitur melihat detail peminjaman.
- Mengembangkan fitur persetujuan dan penolakan peminjaman oleh Admin.
- Menambahkan fitur pembatalan peminjaman oleh User.
- Membuat validasi bentrok antara jadwal kuliah dan peminjaman yang telah disetujui.
- Menambahkan pengecekan ulang ketersediaan ruangan sebelum persetujuan peminjaman.
- Mengimplementasikan database transaction pada proses peninjauan peminjaman.

📌 **Progres 20 Desember 2026 – Pengembangan API Notifikasi**

- Membuat model dan API notifikasi pengguna.
- Menambahkan fitur mengambil daftar notifikasi berdasarkan pengguna yang login.
- Menambahkan fitur menandai notifikasi sebagai telah dibaca.
- Menambahkan fitur menandai seluruh notifikasi sebagai telah dibaca.
- Menyiapkan integrasi Firebase Cloud Messaging (FCM) untuk push notification.

🗓️ Minggu 2

📌 **Progres 21–23 Desember 2026 – Pengujian dan Persiapan Integrasi**

- Melakukan pengujian berbagai endpoint API menggunakan Postman.
- Menguji proses registrasi dan login pengguna.
- Menguji akses endpoint berdasarkan role User dan Admin.
- Menguji proses pengajuan dan pembatalan peminjaman.
- Memastikan koneksi backend dengan database MySQL berjalan dengan baik.
- Memastikan server Express.js dapat berjalan pada port 3000.
- Menyiapkan konfigurasi Firebase pada project Android RuangKu.
- Melakukan konfigurasi Firebase Cloud Messaging pada project Android.
-Initial commit frontend

📌 **Progres 24 Desember 2026 – Pengembangan Tampilan dan Struktur Autentikasi Frontend**

- Mengembangkan tampilan halaman Login menggunakan Jetpack Compose.
- Mengembangkan tampilan halaman Registrasi menggunakan Jetpack Compose.
- Menerapkan tema dan skema warna aplikasi RuangKu.
- Membuat navigasi antarhalaman menggunakan Navigation Compose.
- Membuat tampilan awal halaman Dashboard.
- Membuat model data autentikasi pada AuthModel.kt.
- Membuat layanan API autentikasi pada AuthApi.kt.
- Mengonfigurasi Retrofit pada ApiConfig.kt.
- Membuat AuthRepository untuk menghubungkan ViewModel dengan layanan API.
- Membuat AuthViewModel untuk mengelola proses autentikasi pengguna.
- Menyiapkan struktur frontend untuk integrasi Login dan Registrasi dengan backend RuangKu.

📌 **Progres 25 Desember 2026 – Integrasi Autentikasi Android dan Pengelolaan Sesi Login**

- Memperbaiki konfigurasi dan error pada Android Studio.
- Mengintegrasikan fitur registrasi pengguna dengan backend.
- Mengintegrasikan fitur login pengguna menggunakan Retrofit.
- Menghubungkan aplikasi Android dengan backend Node.js Express.
- Mengimplementasikan penyimpanan token JWT menggunakan DataStore Preferences.
- Membuat TokenManager untuk menyimpan, membaca, dan menghapus token.
- Mengimplementasikan pemeriksaan sesi login pengguna.
- Menerapkan login otomatis ketika token masih valid.
- Mengimplementasikan fungsi logout dan penghapusan token.
- Mengatur navigasi Login, Register, dan Dashboard berdasarkan sesi pengguna.
- Melakukan pengujian autentikasi menggunakan Android Emulator.
- Memastikan aplikasi berhasil di-build dan dijalankan.

📌 **Progres 24–28 Desember 2026 – Pengembangan Backend dan Integrasi Fitur**

- Menyempurnakan autentikasi dan otorisasi User dan Admin.
- Mengembangkan fitur pengelolaan gedung, ruangan, dan fasilitas.
- Mengembangkan fitur pengajuan, pengubahan, dan pembatalan peminjaman.
- Mengembangkan fitur persetujuan dan penolakan peminjaman oleh Admin.
- Mengembangkan fitur riwayat peminjaman dan notifikasi pengguna.
- Mengembangkan fitur pengelolaan profil pengguna.
- Menguji berbagai endpoint REST API menggunakan Postman.
- Melakukan validasi data dan hak akses berdasarkan role pengguna.
- Menginstal Firebase Admin SDK pada backend RuangKu.
- Mengonfigurasi Firebase Cloud Messaging menggunakan service account.
- Mengamankan konfigurasi Firebase menggunakan environment variables.
- Menyiapkan backend untuk integrasi dengan aplikasi Android RuangKu.

🗓️ Minggu 3 (Final)

📌 **Progres 29–30 Desember 2026 – Penyelesaian Fitur, Validasi Terpusat, dan Finalisasi Project**

- Membuat konfigurasi dan helper validasi terpusat pada backend (`validationConfig.js`, `commonValidator.js`) serta frontend (`RuangKuValidationConfig`, `ValidationUtils`).
- Memperketat validasi nama lengkap (minimal 2 huruf, menolak angka/simbol saja) pada registrasi dan edit biodata.
- Menerapkan kewajiban email domain UMY (`@umy.ac.id` dan `@mail.umy.ac.id`) pada registrasi dan login User sambil tetap mempertahankan login Admin.
- Menyempurnakan endpoint Profil, Edit Biodata, dan menambahkan endpoint `GET /api/profile/users` khusus Admin.
- Memindahkan kolom lokasi lantai (`Lantai Dasar`, `Lantai 1–3`) dari Gedung ke Ruangan (beserta skrip migrasi aman `addLokasiToRooms.js`) dan membatasi kapasitas ruangan maksimal 300 orang.
- Menambahkan endpoint `GET /api/rooms/:id/availability` untuk pengecekan ketersediaan ruangan berdasarkan jadwal kegiatan dan peminjaman yang disetujui.
- Menerapkan validasi nama kegiatan jadwal, tujuan peminjaman, kalender dinamis tahun berjalan (`Asia/Jakarta`), dan jam peminjaman kampus 07.00–19.00 WIB.
- Menyempurnakan integrasi notifikasi database dan pengiriman push notification melalui Firebase Admin SDK (FCM).
- Menambahkan fitur pencarian (CRUDS penuh) pada 5 modul utama serta penyimpanan file lokal pada aplikasi Android.
- Menambahkan unit test validasi backend (`tests/validationTest.js`) dan frontend (`ValidationUtilsTest.kt`) serta memverifikasi seluruh build dan pengujian berjalan sukses.

