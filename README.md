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
- **Autentikasi:** Login petugas dan warga terhubung ke backend (MVVM), token sesi disimpan di perangkat.
- **Autentikasi selesai:** Register, login, logout, auto refresh token, dan cek sesi.
- **Navigasi per peran:** Beranda petugas dan warga, serta saldo poin warga.
- **Kelola Jenis Sampah:** Tambah, lihat, ubah, hapus, dan cari untuk petugas.
- **Kelola Hadiah:** CRUDS untuk petugas, serta katalog dan pencarian untuk warga.
- **Kelola Data Warga:** Tambah, lihat, ubah, hapus, dan cari beserta saldo poin.
- **Kelola Setoran:** Tambah, lihat, ubah, hapus, dan cari, dengan menu untuk kedua peran.
- **Foto Bukti:** Pilih dari galeri atau kamera, disimpan di penyimpanan lokal, serta preview di form dan daftar.
- **Penukaran Poin (awal):** Model data, service API, dan pendaftaran di Retrofit.



## Status Fitur Android

| Fitur | Status                           |
| --- |----------------------------------|
| Autentikasi & Sesi (JWT) | Selesai                          |
| Kelola Jenis Sampah | Selesai                          |
| Kelola Setoran & Foto Bukti | Selesai dibuat, tes ubah & hapus |
| Kelola Hadiah | Selesai                          |
| Penukaran Poin | Sedangkan dikerjakan             |
| Kelola Data Warga | Selesai                          |


## Akun Uji (database lokal)

| Peran | Email | Password |
| --- | --- | --- |
| Petugas | petugas@banksampah.com | rahasia123 |
| Warga | warga@banksampah.com | rahasia123 |