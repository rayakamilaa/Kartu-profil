# Proyek Kartu Profil — Pertemuan 9–12 (Tema Spider-Man UI)

Aplikasi Android **Kartu Profil** (`com.example.belajarmobile`) yang dikembangkan menggunakan **Kotlin**, **XML Layout**, **Material Design Components**, dan **Android Studio** berbasis **Gradle**. Pada pengembangan Pertemuan 9 hingga 12, proyek ini dilengkapi dengan tampilan visual *Glassmorphic Card* bertema **Spider-Man**, penyimpanan data lokal persisten (**SharedPreferences** dan **Database Room**), pemrosesan data asinkron berbasis **Kotlin Coroutines** (`suspend fun`, `lifecycleScope`, `withContext`) untuk **REST API** (**Retrofit** + **Gson** + **RecyclerView**), serta eksplorasi **Fitur Perangkat HTP** (**Kamera Bawaan**, **Lokasi GPS**, dan **Notifikasi Lokal**).

---

## 🛠️ Teknologi & Komponen Utama

*   **Bahasa & UI:** Kotlin, Material Design Components 3, XML Layout (`activity_main.xml`, `activity_second.xml`, `activity_user_list.xml`, `activity_device.xml`, `item_user.xml`), serta Custom Drawables (`bg_spiderman.jpg`, `img_profile.jpg`, `bg_form_card.xml`, `bg_input_field.xml`).
*   **Eksplorasi Fitur Perangkat (P12):** 
    *   **Notifikasi Lokal:** `NotificationCompat.Builder`, `NotificationChannel` (Android 8+), `POST_NOTIFICATIONS` runtime permission (Android 13+), dan `PendingIntent` (`FLAG_IMMUTABLE`).
    *   **Kamera Bawaan:** `ActivityResultContracts.TakePicturePreview` (tanpa butuh izin `CAMERA`), menampilkan thumbnail ke `ShapeableImageView`.
    *   **Lokasi GPS Terakhir:** `LocationManager`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, dan `getLastKnownLocation`.
*   **Pemrosesan Asinkron (P11):** Kotlin Coroutines (`suspend fun`, `lifecycleScope.launch`, `withContext(Dispatchers.IO)`, `CancellationException`, `delay(3000)`).
*   **Penyimpanan Lokal (P9):** 
    *   **SharedPreferences:** Menyimpan dan memuat otomatis data profil terakhir (Nama, Email, Tahun Lahir, Umur, dan Kategori) saat aplikasi dibuka kembali.
    *   **Room Database:** Kerangka database lokal persisten berbasis SQLite (`AppDatabase.kt`, `CatatanDao.kt`, dan entitas `Catatan.kt`).
*   **Jaringan & Daftar Data (P10):** Retrofit 2, Converter Gson, dan RecyclerView (`ApiService.kt`, `User.kt`, `UserAdapter.kt`, `UserListActivity.kt`).

---

## 🚀 Fitur Utama & Alur Pengujian

1.  **Form Profil, Validasi & Perhitungan Usia:**
    *   Mengisi data diri (**Nama Lengkap**, **Alamat Email**, **Tahun Lahir**).
    *   Validasi berlapis (Email harus valid memuat `@` dan `.`, Tahun Lahir angka 1950–tahun saat ini).
    *   Perhitungan umur otomatis beserta kategori usia (*Anak*, *Remaja*, *Dewasa*, *Lansia*).
    *   Tombol **Batal** mengosongkan kolom input & tanda error.
    *   Tombol **Hapus Data** menghapus penyimpanan lokal `SharedPreferences` dan mengosongkan formulir.
    *   Tombol **Simpan** menyimpan data lokal dan membawa data olahan ke layar **Tentang Saya** (`SecondActivity`).
2.  **Muat Otomatis Saat Buka Ulang Aplikasi:**
    *   Saat aplikasi ditutup lalu dibuka kembali, seluruh kolom input (Nama, Email, Tahun Lahir) otomatis terisi kembali dengan data profil terakhir yang tersimpan.
3.  **Halaman Kedua — Tentang Saya (`SecondActivity`):**
    *   Tampilan estetik rata tengah (*center aligned*) berdesain kartu transparan dengan foto profil berbentuk lingkaran sempurna dan badge kategori umur.
4.  **Daftar Pengguna REST API Coroutine (`UserListActivity`):**
    *   Membuka halaman Daftar Pengguna melalui tombol **Lihat Pengguna**.
    *   Mengambil data secara asinkron dari endpoint `https://jsonplaceholder.typicode.com/users` menggunakan **`suspend fun` Retrofit + Coroutines** dan menampilkannya dalam **RecyclerView**.
    *   Disediakan tombol **Muat Ulang** dan **Simulasi (3 Detik)** yang menangani pemuatan asinkron serta pembatalan `CancellationException` dengan mulus.
5.  **Eksplorasi Fitur Perangkat (`DeviceActivity` - P12):**
    *   Membuka halaman fitur perangkat melalui tombol **Fitur Perangkat (P12)** di halaman utama.
    *   **Notifikasi Lokal:** Mengirim notifikasi lokal ke panel atas HP.
    *   **Kamera Bawaan:** Membuka kamera bawaan HP dan menampilkan thumbnail foto hasil potret ke layar.
    *   **Lokasi Terakhir:** Membaca koordinat lintang dan bujur GPS perangkat HP secara langsung.

---

## 📸 Dokumentasi Tangkapan Layar (Screenshots)

Berikut adalah tabel dokumentasi tampilan aplikasi:

| No | Tampilan | Gambar | Keterangan |
| :--- | :--- | :--- | :--- |
| **1** | **Tampilan Awal Form Profil (Kosong)** | ![Tampilan Awal Form Profil](screenshots/01_form_kosong.png) | Halaman utama (`activity_main.xml`) bertema Spider-Man dengan kolom Nama, Email, dan Tahun Lahir yang masih kosong. |
| **2** | **Pengisian Form Data Diri** | ![Form Data Diri Terisi](screenshots/02_form_terisi.png) | Halaman utama setelah ketiga kolom input (Nama, Email, Tahun Lahir) telah diisi data lengkap. |
| **3** | **Halaman Kedua — Tentang Saya** | ![Halaman Tentang Saya](screenshots/03_tentang_saya.png) | Halaman kedua (`SecondActivity`) setelah klik tombol Simpan, menampilkan foto profil lingkaran, nama, email, dan badge kategori umur di tengah layar. |
| **4** | **Data Tersimpan Saat Aplikasi Dibuka Ulang** | ![Data Tersimpan Auto Load](screenshots/04_auto_load.png) | Tampilan aplikasi saat dibuka kembali, di mana seluruh kolom input otomatis terisi kembali oleh SharedPreferences. |
| **5** | **Halaman Daftar Pengguna Coroutine** | ![Daftar Pengguna Online](screenshots/05_api_online.png) | Halaman Daftar Pengguna (`UserListActivity`) diproses dengan Coroutines saat internet aktif, menampilkan daftar pengguna dalam RecyclerView. |
| **6** | **Halaman Fitur Perangkat (P12)** | ![Fitur Perangkat](screenshots/06_device_features.png) | Halaman Eksplorasi Fitur Perangkat (`DeviceActivity`) bertema Spider-Man dengan tombol Notifikasi, Kamera, dan Lokasi GPS. |
| **7** | **Hasil Potret Kamera Bawaan** | ![Hasil Kamera](screenshots/07_camera_result.png) | Menampilkan thumbnail foto hasil jepretan kamera bawaan pada `ImageView` `DeviceActivity`. |
| **8** | **Hasil Pembacaan Lokasi GPS** | ![Hasil Lokasi GPS](screenshots/08_location_result.png) | Menampilkan koordinat lintang dan bujur lokasi terakhir perangkat pada `TextView` status. |

> 💡 **Catatan:** Simpan foto *screenshot* Anda ke dalam folder `screenshots/` di dalam direktori proyek dengan nama file sesuai link gambar pada tabel di atas.

---

## 💻 Cara Menjalankan Aplikasi

1. Buka folder proyek (`proyek-kartu-profil-p4-p6`) di **Android Studio**.
2. Tunggu proses **Gradle Sync** selesai hingga tidak ada error konfigurasi.
3. Hubungkan HP Android (dengan *USB Debugging* aktif) atau jalankan **Emulator** di Android Studio.
4. Klik tombol **Run** (ikon play hijau `Shift + F10`) di Android Studio untuk membangun (*build*) dan memasang aplikasi ke perangkat.
