# LOLOT 1.0

Aplikasi video pendek vertikal untuk Android. Package: `com.sontoloyo.lolot`.
Kotlin · Jetpack Compose · Media3 ExoPlayer · tanpa layanan berbayar.

## Status build (baca dulu)

**Proyek ini BELUM pernah di-build atau dijalankan.** Lingkungan tempat kode ini ditulis tidak punya Android SDK dan tidak bisa mengunduh dependensi Google, jadi tidak ada pengujian kompilasi maupun uji di perangkat. Kode ditulis dengan hati-hati dan diperiksa manual (nama package, folder, dan referensi resource konsisten), tetapi kemungkinan masih ada kesalahan kompilasi kecil yang baru muncul saat build pertama. Kalau ada galat, kirim pesan galatnya dan saya perbaiki.

## Cara build

Syarat: Android Studio terbaru (Ladybug atau lebih baru), JDK 17+, koneksi internet untuk mengunduh dependensi.

1. Buka folder `LOLOT` di Android Studio (File > Open).
2. Tunggu Gradle sync selesai. Android Studio akan menawarkan memasang Android SDK 35 jika belum ada.
3. Jalankan pada emulator atau HP Android 8.0+ (API 26+), atau lewat terminal:
   ```
   ./gradlew assembleDebug
   ```
   APK debug ada di `app/build/outputs/apk/debug/`.

## Fitur versi 1.0

| Fitur | Keterangan |
|---|---|
| Feed vertikal layar penuh | `VerticalPager`, satu video per halaman |
| Auto-play / auto-pause | Hanya halaman aktif yang diputar; dijeda saat pindah halaman atau aplikasi ke latar belakang |
| Ketuk = jeda, ketuk dua kali = suka | |
| Suka, komentar, bagikan | Bagikan memakai lembar berbagi Android (teks) |
| Tab Mengikuti / Untuk Anda | Mengikuti menampilkan video dari kreator yang diikuti |
| Cari | Cari di deskripsi dan nama kreator, hasil berupa grid |
| Unggah video | Pilih dari galeri (Photo Picker), disalin ke penyimpanan aplikasi |
| Profil | Video milik sendiri, hapus video, statistik |
| Pengaturan akun | Nama pengguna, nama tampilan, bio, suara, atur ulang data |
| Navigasi bawah | Beranda, Cari, Unggah, Profil, Pengaturan |

## Batasan versi 1.0 (jujur)

- **Semua data tersimpan di perangkat** (SharedPreferences dan folder `files/videos`). Tidak ada akun sungguhan, login, atau sinkronisasi antar perangkat.
- **Video demo** diambil dari berkas contoh publik Google (`storage.googleapis.com/gtv-videos-bucket/sample/`) dan butuh internet. Alamat ini belum bisa saya verifikasi dari lingkungan penulisan; jika ada yang tidak terputar, ganti URL di `data/SeedData.kt`. Kreator dan deskripsi demo adalah fiksi, dan angka suka demo hanyalah angka contoh.
- Video unggahan hanya terlihat di perangkat yang mengunggahnya.
- Tidak ada thumbnail video (grid memakai kartu berwarna agar ringan).
- Komentar hanya dari pengguna perangkat ini.

## Kebutuhan server untuk versi online

Agar LOLOT menjadi aplikasi sosial sungguhan (banyak pengguna), diperlukan backend:

1. **Autentikasi**: pendaftaran dan login (email/OTP atau Google).
2. **Penyimpanan video**: object storage + CDN. Idealnya transkoding ke HLS/DASH beberapa resolusi (Media3 sudah mendukung HLS/DASH dengan menambah modul `media3-exoplayer-hls` / `-dash`).
3. **API feed**: endpoint untuk Untuk Anda (rekomendasi atau terbaru) dan Mengikuti, dengan paginasi.
4. **Interaksi**: endpoint suka, komentar, ikuti, laporan konten.
5. **Unggah**: unggah berkas besar (resumable) dan moderasi konten.
6. **Pencarian**: pencarian teks di sisi server.

Pilihan backend gratis untuk tahap awal yang bisa dipertimbangkan: paket gratis Firebase atau Supabase (ada batas kuota), atau PocketBase yang dijalankan sendiri di komputer/VPS. Cek batas dan syarat terbaru masing-masing sebelum memilih, karena bisa berubah. Lapisan data sudah dipisah di `LolotRepository`, jadi penggantian ke server cukup menukar isi repository tanpa mengubah UI.

## Struktur folder

```
LOLOT/
├── build.gradle.kts, settings.gradle.kts, gradle.properties
├── gradlew, gradlew.bat, gradle/wrapper/
└── app/
    ├── build.gradle.kts, proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/ (values, drawable, mipmap-anydpi-v26, xml)
        └── java/com/sontoloyo/lolot/
            ├── MainActivity.kt
            ├── data/   Models.kt, SeedData.kt, LolotRepository.kt
            └── ui/
                ├── LolotApp.kt, LolotViewModel.kt
                ├── theme/Theme.kt
                ├── components/Common.kt
                ├── feed/    FeedScreen, VideoPage, VideoPlayer, CommentsSheet
                ├── search/  SearchScreen
                ├── upload/  UploadScreen
                ├── profile/ ProfileScreen
                └── settings/SettingsScreen
```

## Identitas visual

Logo dan ikon LOLOT adalah desain orisinal (huruf "L" putih dengan titik kuning di latar ungu), dibuat sebagai vector drawable di `res/drawable/`. Tidak ada aset atau identitas TikTok.
