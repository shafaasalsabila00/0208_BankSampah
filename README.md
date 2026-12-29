## Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **BankSampah** berdasarkan tahapan perancangan dan riwayat commit repositori:

### 📅 Minggu 1 (9 – 15 November 2026)
- **Analisis Kebutuhan & Struktur Dokumen SRS (`SRS_BankSampah_v0.1`):** Penyusunan bagian pendahuluan (*Purpose*, *Document Conventions*, *Project Scope*, *References*) serta gambaran umum sistem (*Product Perspective*, *User Classes*, dan *Operating Environment*).
- **Spesifikasi Kebutuhan Fungsional & Non-Fungsional:** Perumusan 6 fitur utama sistem (`REQ-F1` s.d. `REQ-F6`) mencakup Autentikasi JWT, Kelola Jenis Sampah, Setoran, Hadiah, Penukaran Poin, dan Data Warga.

<img width="959" height="539" alt="Screenshot 2026-11-24 232024" src="https://github.com/user-attachments/assets/05010874-ff37-478d-a893-9abd9735688b" />


### 📅 Minggu 2 (16 – 22 November 2026)
- **Pemodelan Analisis & Diagram Sistem (`SRS_BankSampah_v0.2`):** Pembuatan diagram arsitektur sistem, *Use Case Diagram*, *Activity Diagram* / *Flow Diagram*, sketsa *wireframe* antarmuka (Material 3), serta perancangan *Entity Relationship Diagram* (ERD) untuk 5 tabel relasi MySQL (`users`, `jenis_sampah`, `setoran`, `hadiah`, `penukaran`).
- **Finalisasi Dokumentasi SRS:** Penyesuaian struktur dokumen ke templat standar SRS serta kelengkapan daftar pustaka dan versi komponen perangkat lunak.

<img width="959" height="539" alt="Screenshot 2026-11-24 232146" src="https://github.com/user-attachments/assets/e72ee41a-9efa-4de1-85c4-4d1f692a0372" />


### 📅 Minggu 3 (23 – 29 November 2026)
- **Project Android** (`506ab3c`): Commit awal project Android (Jetpack Compose).
- **README** (`e6b3874`, `eb2cff2`, `be08b51`, `414b3e3`): Progres Minggu 1 dan 2 beserta screenshot bukti, serta perapian struktur progres.


### 📅 Minggu 7 (21 – 27 Desember 2026)
- **Konfigurasi & Jaringan** (`e0db19c`, `a8a6bc7`, `9d1ce1a`, `5dc4355`, `280b444`, `e81f2b7`, `8494499`, `651e11f`, `fbf7f5f`, `4ce09c0`, `c18a598`, `f3ed2c5`): `minSdk` 26, izin internet, `http://10.0.2.2`, Retrofit, ViewModel Compose, Navigation Compose, dan helper pemanggilan API.
- **Autentikasi & Navigasi per Peran** (`6942aab`, `a155354`, `2481890`, `39007c0`, `0367f74`, `eb95130`, `6b1c493`, `c16bef9`, `737fe32`, `4bf179c`, `27cf74b`, `4dcd979`, `d1f9793`, `e79970d`, `924f1ba`, `73a9326`, `6e2879e`, `bfdb316`, `dd646fb`, `f0b54ed`, `a5e0e9f`, `96f5abb`, `d0e6cab`, `c81a2c0`, `69fc5ae`, `d80708b`, `5f5bd0e`, `31a7b24`, `862cf27`, `909fb74`, `a22c677`, `45a951b`, `1ad96be`): Register, login, logout, simpan token, cek sesi, auto refresh token, dan navigasi sesuai peran (MVVM).
- **Beranda & Profil** (`aa8b13a`, `3a60b35`, `3485310`, `0b7b601`, `56c1511`, `21a0767`, `5e92871`, `22354ed`, `a9d6532`, `14a47aa`, `6f5518c`, `ac7d4e7`, `37934e0`, `0762e7e`): Beranda petugas dan warga, saldo poin, ringkasan 3 setoran terbaru, dan informasi akun.
- **Kelola Jenis Sampah** (`22afa2d`, `54c5b29`, `d708602`, `bb994c7`, `151fb98`, `a1455f3`, `7f7da6e`, `fde8fdd`): Tambah, lihat, ubah, hapus, dan cari untuk petugas.
- **Kelola Hadiah** (`25884c2`, `3abee77`, `25f19d3`, `77fbce5`, `aaeb41c`, `5b6b3be`, `03c4f85`, `2a284d7`, `a08d3b3`): CRUDS untuk petugas, serta katalog dan pencarian untuk warga.
- **Kelola Data Warga** (`619ace7`, `dc0bebc`, `45cbc2e`, `4118a7f`, `3294852`, `e46d9d4`, `db5a677`, `0be08af`): Tambah, lihat, ubah, hapus, dan cari beserta saldo poin.
- **Kelola Setoran & Foto Bukti** (`11ef1d6`, `37a1f70`, `60643a0`, `2563d62`, `0dff9c2`, `bcbc6b4`, `21a62df`, `9fc9096`, `1d536a0`, `094736e`, `ffbae7e`, `60ff59c`, `470225c`, `0545480`, `17b60f7`, `063ef16`, `0a49b7e`, `f637f9c`, `b9bf0d9`): CRUDS setoran, foto dari galeri atau kamera, penyimpanan lokal, dan preview.
- **Penukaran Poin** (`c7d0085`, `79e674e`, `ab500c3`, `8f9c67e`, `0c8b468`, `18b8d0a`, `adfbc23`, `dfb01be`, `4dd1dad`, `d5e0476`): Tukar hadiah, riwayat, pencarian, ubah status, dan hapus catatan.
- **Perbaikan Model Data** (`43df876`, `ce33449`, `3ab28ad`, `2f973f1`, `c386891`): Melengkapi model request dan response.
- **Perapian Tampilan** (`c0ab059`, `5415aa0`, `3163114`, `b392c4e`, `0bbc0b4`, `a79606e`, `08180d3`, `0ca839e`, `339fbe9`, `aa3a114`): Palet dan tema hijau (terang/gelap), serta kartu, ikon, dan avatar di beranda, profil, dan daftar data.
- **Dokumentasi README** (`5aa0d89`, `90ab51b`, `b9ce5cf`, `611806d`, `a42d3cd`, `656f906`, `0252de6`, `2ab200b`, `4f04167`, `f33fa44`, `95a71b2`): Progres, status fitur, akun uji, dan cara menjalankan aplikasi.
- **Pengujian:** Tes manual peran petugas dan warga, server mati, dan auto refresh token.

## Status Fitur Android

| Fitur | Status |
| --- | --- |
| Autentikasi & Sesi (JWT) | Selesai |
| Kelola Jenis Sampah | Selesai |
| Kelola Setoran & Foto Bukti | Selesai |
| Kelola Hadiah | Selesai |
| Penukaran Poin | Selesai |
| Kelola Data Warga | Selesai |

## Cara Menjalankan

Aplikasi ini terdiri dari dua bagian: backend (REST API dan database MySQL) dan aplikasi Android. Jalankan backend lebih dulu.

### 1. Backend dan Database

**Yang perlu dipasang:** Git, Node.js (v20 atau lebih baru), dan XAMPP (MySQL).

1. Unduh kode backend dan pasang dependensinya:

```powershell
git clone https://github.com/shafaasalsabila00/0208_API_BankSampah.git
cd 0208_API_BankSampah
npm install
```

2. Salin file contoh konfigurasi:

```powershell
Copy-Item .env.example .env
```

3. Buka `.env`, lalu isi `JWT_ACCESS_SECRET` dan `JWT_REFRESH_SECRET` dengan dua teks acak yang panjang dan berbeda. Sesuaikan `DB_USER` dan `DB_PASSWORD` jika pengaturan MySQL berbeda dari bawaan XAMPP.
4. Nyalakan **MySQL** (dan **Apache** untuk phpMyAdmin) di XAMPP Control Panel.
5. Buka `http://localhost/phpmyadmin`, pilih menu **Import**, lalu impor file dari folder `database` secara berurutan:
   1. `schema.sql` (membuat database `db_banksampah` beserta lima tabel)
   2. `seed.sql` (membuat akun petugas awal)

   Langkah ini untuk database baru. Jika tabel sudah ada, tidak perlu diimpor ulang.
6. Jalankan server:

```powershell
npm run dev
```

7. Buka `http://localhost:3000/api/health` di browser. Jika berhasil, muncul `{"status":"ok","database":"terhubung"}`.

### 2. Aplikasi Android

**Yang perlu dipasang:** Android Studio versi terbaru dan Android SDK API 37. Aplikasi mendukung Android 8.0 (API 26) ke atas dan diuji di emulator Pixel 3a XL API 30.

1. Pastikan backend sudah berjalan (bagian 1).
2. Unduh kode aplikasi:

```powershell
git clone https://github.com/shafaasalsabila00/0208_BankSampah.git
```

3. Buka folder `0208_BankSampah` di Android Studio (**File → Open**), lalu tunggu Gradle Sync selesai. Saat pertama kali, proses ini membutuhkan internet.
4. Buat atau pilih emulator di **Device Manager**.
5. Klik **Run**, lalu masuk memakai akun uji di bawah.

**Catatan jaringan:** aplikasi mengakses server di `http://10.0.2.2:3000/api/`. Alamat `10.0.2.2` adalah cara emulator menjangkau komputer tempat server berjalan, sehingga pengaturan ini hanya berlaku untuk emulator. Untuk HP asli, alamat di `RetrofitClient.kt` dan `network_security_config.xml` perlu diganti dengan IP komputer.

## Akun Uji (database lokal)

| Peran | Email | Password |
| --- | --- | --- |
| Petugas | petugas@banksampah.com | rahasia123 |
| Warga | siti@banksampah.com | rahasia123 |

Akun petugas dibuat oleh `seed.sql`. Akun `siti@banksampah.com` tidak termasuk di dalamnya, jadi pada database baru daftarkan dulu lewat menu **Daftar** di aplikasi dengan email dan password di atas.

Warga yang ditambahkan petugas lewat menu Data Warga memakai password awal `Warga123!`.