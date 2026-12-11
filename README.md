# Dailyfe — Your Daily Life Companion

<p align="center">
  <b>Organize Your Day, Manage Your Life, and Grow Together!</b>
</p>

<p align="center">
  Aplikasi mobile berbasis Android yang dirancang untuk membantu pengguna mengelola aktivitas sehari-hari, keuangan pribadi, kebiasaan, jadwal, serta produktivitas dalam satu aplikasi.
</p>

---

## About Dailyfe

**Dailyfe** merupakan aplikasi Android yang dikembangkan untuk membantu pengguna mengelola berbagai kebutuhan dan aktivitas sehari-hari secara lebih praktis dan terorganisir.

Dailyfe mengintegrasikan enam modul utama, yaitu pengelolaan keuangan, To-do List, Habit Tracker, pengingat dan tagihan rutin, jurnal dan mood harian, serta Split Bill.

Dengan berbagai fitur yang saling melengkapi, Dailyfe hadir sebagai teman digital untuk mendukung gaya hidup yang lebih produktif dan teratur.

## ✨ Features

| No. | Feature | Description |
|---|---|---|
| 1 | 💰 **DompetKu** | Mencatat transaksi pemasukan dan pengeluaran serta mengelola anggaran bulanan. |
| 2 | ✅ **To-do List & Jadwal Kuliah** | Mengatur daftar tugas dan jadwal perkuliahan agar aktivitas lebih terorganisir. |
| 3 | 🌱 **Habit Tracker** | Memantau dan membangun kebiasaan positif melalui pencatatan aktivitas harian. |
| 4 | 🔔 **Pengingat & Tagihan Rutin** | Mengelola pengingat aktivitas dan pembayaran tagihan secara berkala. |
| 5 | 📖 **Jurnal & Mood Harian** | Mencatat pengalaman, aktivitas, dan suasana hati setiap hari. |
| 6 | 💸 **Split Bill** | Mempermudah pembagian dan pencatatan tagihan bersama. |

## 🛠️ Tech Stack

- **Kotlin** — Bahasa pemrograman utama.
- **Android Studio** — Integrated Development Environment (IDE).
- **Jetpack Compose** — Framework untuk membangun antarmuka Android.
- **Supabase** — Backend untuk autentikasi dan pengelolaan data.
- **Git & GitHub** — Version control dan kolaborasi tim.

## 📂 Project Structure

```text
Dailyfe/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/com/example/kostliv/
│           │   ├── navigation/
│           │   ├── screens/
│           │   ├── viewmodel/
│           │   ├── data/
│           │   └── ...
│           │
│           ├── res/
│           └── AndroidManifest.xml
│
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

*Catatan: Struktur folder di atas merupakan gambaran umum project.*

## 🚀 Getting Started

### 1. Clone Repository

```bash
git clone https://github.com/elfridagyn/Dailyfe.git
```

### 2. Open Project

- Buka Android Studio.
- Pilih **Open**.
- Pilih folder project `Dailyfe`.
- Tunggu proses Gradle Sync hingga selesai.

### 3. Configure Supabase

Siapkan konfigurasi Supabase yang dibutuhkan project:

- Supabase Project URL
- Supabase Anon/Publishable Key

Masukkan konfigurasi sesuai mekanisme konfigurasi yang digunakan dalam project.

### 4. Run Application

- Hubungkan perangkat Android atau jalankan emulator.
- Klik tombol **Run ▶** di Android Studio.
- Tunggu hingga aplikasi berhasil di-build dan dijalankan.

## 👥 Development Team

Dailyfe dikembangkan oleh enam mahasiswa yang bertanggung jawab atas pengembangan modul utama masing-masing.

| No. | NIM | Nama Lengkap | Penanggung Jawab Fitur Utama |
|---|---|---|---|
| 1 | 215150600111005 | Intan Nur Azizah | **Fitur 1:** DompetKu (Catatan Transaksi dan Anggaran Bulanan) |
| 2 | 245150600111014 | Ikrima Maisya Anwar | **Fitur 2:** Modul To-do List dan Jadwal Kuliah |
| 3 | 245150607111003 | Salsabila Zalyyatul Ummah | **Fitur 3:** Modul Habit Tracker (Kebiasaan Harian) |
| 4 | 245150607111024 | Syifa Kamila Purwanti | **Fitur 4:** Modul Pengingat dan Tagihan Rutin |
| 5 | 245150601111022 | Syifa Zahra Amelia Shofa | **Fitur 5:** Modul Jurnal dan Mood Harian |
| 6 | 245150607111007 | Elfrida Gyon Widad | **Fitur 6:** Modul Split Bill |

## 🌱 Development

Project dikembangkan secara kolaboratif menggunakan Git dan GitHub.

Branch utama pengembangan:

```bash
develop
```

Setiap anggota mengembangkan fitur melalui branch masing-masing, kemudian menggabungkan perubahan ke branch development melalui proses integrasi.

## 🎯 Project Goals

Dailyfe dikembangkan untuk:

- Membantu pengguna mengelola keuangan pribadi.
- Meningkatkan produktivitas dan manajemen waktu.
- Membentuk kebiasaan positif secara konsisten.
- Mempermudah pengelolaan jadwal dan pengingat.
- Mendukung pencatatan jurnal serta pemantauan mood.
- Mempermudah pembagian tagihan bersama.

---

<p align="center">
  Made with 💜 by <b>Dailyfe Team</b>
  <br>
  <i>Make Every Day Count!</i>
</p>
