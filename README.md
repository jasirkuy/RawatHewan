# 🐾 RawatHewan

Aplikasi Android untuk mengatur **jadwal pakan hewan peliharaan** dan menghitung **kebutuhan kalori harian** kucing dan anjing. Data pakan diambil dari **Open Pet Food Facts**.

Tugas Akhir mata kuliah **Pemrograman Perangkat Bergerak**, Teknologi Rekayasa Perangkat Lunak (TRPL). Ide aplikasi no. 13: *Rawat Hewan*.

---

## ✨ Fitur

| Fitur | Keterangan |
|---|---|
| **Kelola hewan** | Tambah, ubah, hapus, dan cari hewan (nama, jenis, berat, umur, status steril). Validasi input pada form |
| **Swipe hapus + Urungkan** | Geser untuk menghapus. Tombol *Urungkan* mengembalikan hewan beserta jadwal dan riwayatnya |
| **Kebutuhan kalori** | Menghitung RER, faktor, dan DER dari jenis, umur, berat, dan status steril |
| **Jadwal pakan** | Jam, nama pakan, porsi, dan kalori pakan per hewan. Bisa diaktifkan atau dinonaktifkan |
| **Cari pakan (API)** | Mencari produk di Open Pet Food Facts lewat nama atau barcode, lengkap dengan gambar dan kalori |
| **Saran porsi** | Menghitung gram per kali makan dari kebutuhan kalori dan kalori pakan |
| **Status asupan** | Membandingkan kalori terjadwal dengan kebutuhan harian: kurang, sesuai, atau melebihi |
| **Hari Ini** | Daftar jadwal aktif hari ini dengan centang "Sudah" dan progress |
| **Pengingat** | Notifikasi pada jam makan dengan tombol *Sudah diberi* |
| **Riwayat 7 hari** | Catatan pakan yang sudah diberikan |

## 📸 Tampilan

| Daftar Hewan | Detail Hewan | Jadwal |
|---|---|---|
| ![](screenshots/daftar_hewan.png) | ![](screenshots/detail_hewan.png) | ![](screenshots/jadwal.png) |

| Hari Ini | Cari Pakan | Notifikasi |
|---|---|---|
| ![](screenshots/hari_ini.png) | ![](screenshots/cari_pakan.png) | ![](screenshots/notifikasi.png) |

## 🧱 Teknologi

- **Bahasa:** Kotlin
- **UI:** Material Components, ViewBinding, RecyclerView + DiffUtil
- **Navigasi:** Navigation Component + Safe Args, Bottom Navigation
- **Database lokal:** Room (3 tabel, relasi foreign key, migrasi)
- **Arsitektur:** MVVM (Fragment, ViewModel, Repository, DAO) dengan LiveData dan Coroutines
- **Jaringan:** Retrofit, OkHttp, Gson
- **Gambar:** Glide
- **Pengingat:** AlarmManager, BroadcastReceiver, Notification

| Komponen | Versi |
|---|---|
| Android Gradle Plugin | 9.4.0 |
| Kotlin | 2.2.21 |
| Room | 2.8.5 |
| Navigation | 2.10.2 |
| Retrofit | 3.0.0 |
| Glide | 5.0.7 |
| compileSdk / minSdk / targetSdk | 37 / 24 / 36 |

## 🏗️ Struktur Project

```
app/src/main/java/com/trpl/rawathewan/
├── MainActivity.kt
├── data/
│   ├── model/        Hewan, JadwalPakan, RiwayatPakan
│   ├── local/        AppDatabase, HewanDao, JadwalDao, RiwayatDao
│   ├── remote/       ApiKlien, ApiLayanan, PakanDto
│   └── repository/   Hewan/Jadwal/Pakan/RiwayatRepository
├── ui/
│   ├── hewan/        Daftar, Form, Detail, Adapter, ViewModel
│   ├── jadwal/       Daftar, Form, Adapter, ViewModel
│   ├── harini/       Hari Ini, Riwayat, Adapter, ViewModel
│   └── pakan/        Cari pakan, Adapter, ViewModel
├── util/             KalkulatorKalori, Waktu
└── notifikasi/       Pengingat, PengingatReceiver, BootReceiver
```

### Alur data

```
Fragment  →  ViewModel  →  Repository  →  DAO  →  Room
                                      └→  Retrofit  →  Open Pet Food Facts
   ↑______________ LiveData ______________|
```

## 🗄️ Database

| Tabel | Isi | Relasi |
|---|---|---|
| `hewan` | Data hewan | |
| `jadwal_pakan` | Jadwal pakan per hewan | `hewanId` → `hewan.id` (CASCADE) |
| `riwayat_pakan` | Catatan jadwal yang sudah diberi pada satu tanggal | `jadwalId` → `jadwal_pakan.id` (CASCADE), unik per jadwal dan tanggal |

Versi database saat ini **3** (dengan migrasi 2→3 sehingga data lama tidak hilang).

## 🌐 API

**Open Pet Food Facts** (`https://world.openpetfoodfacts.org/`)

| Fungsi | Endpoint |
|---|---|
| Cari nama produk | `GET cgi/search.pl?search_terms=...&json=1` |
| Cari barcode | `GET api/v2/product/{barcode}.json` |

- Server membatasi sekitar 10 pencarian dan 15 permintaan produk per menit. Aplikasi menampilkan pesan jika batas tercapai.
- Setiap permintaan mengirim header `User-Agent` sesuai ketentuan layanan.
- Kalori diambil dari `energy-kcal_100g`. Jika hanya ada `energy_100g` (kJ), nilainya dikonversi ke kkal (dibagi 4,184).
- Jika data kalori tidak tersedia, pengguna dapat mengisi kalori secara manual.

## 🧮 Rumus Kalori

```
RER = 70 × berat^0,75
DER = RER × faktor
Gram per hari = DER ÷ kkal per 100 g × 100
Porsi per kali = gram per hari ÷ jumlah jadwal aktif
```

| Kondisi | Anjing | Kucing |
|---|---|---|
| Anak (di bawah 4 bulan) | 3,0 | 2,5 |
| Remaja (4–11 bulan) | 2,0 | 2,0 |
| Dewasa, steril | 1,6 | 1,2 |
| Dewasa, belum steril | 1,8 | 1,4 |

**Status asupan:** kalori terjadwal dibagi DER. Di bawah 0,9 berarti **kurang**, 0,9–1,1 **sesuai**, di atas 1,1 **melebihi**.

> Hasil perhitungan hanya perkiraan umum. Untuk kebutuhan hewan dengan kondisi khusus, konsultasikan dengan dokter hewan.

## ▶️ Cara Menjalankan

1. Clone repository ini.
   ```bash
   git clone [https://github.com/jasirkuy/RawatHewan.git]
   ```
2. Buka folder project dengan **Android Studio** (versi terbaru yang mendukung AGP 9.4).
3. Tunggu **Gradle Sync** selesai. Pastikan `gradle.properties` berisi:
   ```
   android.builtInKotlin=false
   android.newDsl=false
   ```
4. Pilih emulator atau HP (Android 7.0 / API 24 ke atas), lalu klik **Run**.
5. Saat pertama dibuka, izinkan **notifikasi** agar pengingat berfungsi. Perangkat harus terhubung internet untuk fitur Cari Pakan.

## ⏰ Catatan Pengingat

- Pengingat memakai alarm hemat baterai, jadi bisa **terlambat beberapa menit**.
- Jika aplikasi di-*Force stop* dari pengaturan, Android membatalkan alarm sampai aplikasi dibuka lagi.
- Setelah HP restart, alarm dipasang ulang otomatis.
- Alarm mengikuti **jam dan zona waktu perangkat**.

## ⚠️ Batasan

- Saran porsi menganggap semua jadwal satu hewan memakai pakan yang sama.
- Data kalori produk dari API tidak selalu lengkap.
- Pencarian dibatasi oleh batas permintaan server.

## 👤 Pembuat

**Muhammad Jasir N**
NIM: H243600309
Teknologi Rekayasa Perangkat Lunak (TRPL)
[Politeknik Pertanian Negeri Samarinda]

## 📄 Lisensi

Dibuat untuk keperluan tugas kuliah. Data produk bersumber dari [Open Pet Food Facts](https://world.openpetfoodfacts.org/) (lisensi ODbL).
