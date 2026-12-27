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


### 📅 Minggu 7 (21 – 27 Desember 2026)
- **Inisialisasi Aplikasi Android:** Project Jetpack Compose berhasil dijalankan di emulator (API 30).
- **Konfigurasi SDK:** `minSdk` diubah menjadi 26 sesuai SRS.
- **Jaringan:** Izin internet, konfigurasi `http://10.0.2.2`, dan Retrofit terpasang.
- **Autentikasi:** Register, login, logout, simpan token, cek sesi, dan auto refresh token (MVVM).
- **Navigasi per peran:** Beranda petugas dan warga, serta saldo poin warga.
- **Kelola Jenis Sampah:** Tambah, lihat, ubah, hapus, dan cari untuk petugas.
- **Kelola Hadiah:** CRUDS untuk petugas, serta katalog dan pencarian untuk warga.
- **Kelola Data Warga:** Tambah, lihat, ubah, hapus, dan cari beserta saldo poin.
- **Kelola Setoran:** Tambah, lihat, ubah, hapus, dan cari, dengan menu untuk kedua peran.
- **Foto Bukti:** Pilih dari galeri atau kamera, disimpan di penyimpanan lokal, serta preview di form dan daftar.
- **Penukaran Poin:** Tukar hadiah, riwayat, pencarian, ubah status, dan hapus catatan.
- **Beranda dan Profil:** Ringkasan 3 setoran terbaru dan informasi akun.
- **Tema:** Palet hijau untuk mode terang dan gelap.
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