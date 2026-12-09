# TernakKU — UCP 2 PAM 2026

**TernakKU** merupakan aplikasi manajemen katalog hewan ternak berbasis Android yang terintegrasi dengan RESTful API. Aplikasi ini dikembangkan untuk memenuhi penugasan UCP 2 mata kuliah Pengembangan Aplikasi Mobile.

## Identitas Mahasiswa

| Keterangan | Informasi |
| :--- | :--- |
| **Nama** | Rara Andini Batrisyia |
| **NIM** | 20240140152 |
| **Kelas** | [Isi Kelas] |
| **Mata Kuliah** | Pengembangan Aplikasi Mobile |
| **Penugasan** | UCP 2 |

## Fitur Aplikasi

- **Authentication**: Registrasi akun baru serta login menggunakan username/email dan kata sandi.
- **Authorization**: Pengamanan akses API menggunakan JWT Bearer Token melalui `AuthInterceptor` dengan penyimpanan sesi lokal menggunakan Jetpack DataStore.
- **Dashboard Ringkasan**: Menampilkan total ternak, jumlah ternak tersedia/terjual, estimasi nilai aset, dan daftar terbaru.
- **Create**: Menambahkan data hewan ternak baru lengkap dengan pemilih tanggal lahir dan validasi input.
- **Read**: Menampilkan daftar katalog dan detail spesifikasi hewan ternak.
- **Update**: Mengubah informasi hewan ternak yang sudah terdaftar.
- **Delete**: Menghapus data hewan dengan dialog konfirmasi.
- **Search & Filter**: Mencari data hewan melalui RESTful API serta menyaring berdasarkan status (`Semua`, `Tersedia`, `Terjual`).
- **Logout**: Mengakhiri sesi pengguna beserta penghapusan token dari perangkat.
- **Error Handling**: Menampilkan kondisi *loading*, *error* (dengan opsi muat ulang), *empty state*, serta penanganan otomatis saat sesi habis (`401`/`403`).

## Teknologi yang Digunakan

### Mobile Application
- Kotlin
- Jetpack Compose
- Material Design 3
- MVVM Architecture
- Navigation Compose
- Retrofit 2 & Gson Converter
- OkHttp 3 (`AuthInterceptor` & `HttpLoggingInterceptor`)
- Jetpack DataStore (Preferences)
- Kotlin Coroutines & StateFlow

### Backend
- Node.js
- Express.js
- MySQL
- Sequelize ORM
- JSON Web Token (JWT)
- Bcrypt

## Arsitektur Aplikasi

Aplikasi menggunakan arsitektur **Model-View-ViewModel (MVVM)** untuk memisahkan antarmuka pengguna, pengelolaan state, logika bisnis, dan akses data.

```text
View (Jetpack Compose)
          ↓
      ViewModel
          ↓
      Repository
          ↓
Retrofit API Service & DataStore
          ↓
    RESTful Backend
          ↓
     MySQL Database
```

## Struktur Package

```text
com.example.ternakku/
├── data/
│   ├── local/
│   ├── model/
│   ├── remote/
│   └── repository/
├── ui/
│   ├── components/
│   ├── navigation/
│   ├── screens/
│   ├── theme/
│   └── viewmodel/
├── MainActivity.kt
└── TernakKUApplication.kt
```

## Struktur Branch

| Branch | Keterangan |
| :--- | :--- |
| `main` | Source code aplikasi Android menggunakan Kotlin dan Jetpack Compose |
| `backend` | Source code RESTful API menggunakan Node.js dan Express |

## Cara Menjalankan Aplikasi

1. Jalankan database MySQL (melalui XAMPP atau layanan MySQL lokal).
2. Jalankan RESTful API yang tersedia pada branch `backend` (`npm start`).
3. Buka project Android menggunakan **Android Studio**.
4. Lakukan **Gradle Sync**.
5. Sesuaikan Base URL pada file `data/remote/ApiConfig.kt`.
6. Jalankan aplikasi menggunakan Android Emulator atau perangkat Android.
7. Daftar akun baru atau login menggunakan akun yang terdaftar pada database.

### Base URL Android Emulator

```text
[http://10.0.2.2:3000/api/v1/](http://10.0.2.2:3000/api/v1/)
```

## Dokumentasi API (Postman)

- Dokumentasi Postman: `https://documenter.getpostman.com/view/58264679/2sBYPxzr7Z`

## Akun Demonstrasi Lokal

| Keterangan | Nilai |
| :--- | :--- |
| **Username** | `raraa` |
| **Email** | `raraandinib@gmail.com` |
| **Password** | `password123` |

## Referensi

- Materi Praktikum PAM Pertemuan 11.
- Ketentuan UCP 2 PAM 2026.
- Backend awal: https://github.com/PascalPPshaa/ternak-bexz