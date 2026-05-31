# Aplikasi Manajemen Data Mahasiswa Berbasis Desktop (JavaFX & SQLite)

Tugas Akhir Pemrograman Berorientasi Objek (PBO)  
Program Studi Teknik Informatika / Sistem Informasi / Teknologi Informasi

---

## 📌 Deskripsi Proyek

Aplikasi **Manajemen Data Mahasiswa** ini merupakan sistem administrasi data akademik berbasis desktop yang dirancang menggunakan teknologi **JavaFX** dan didukung oleh media penyimpanan persisten **SQLite**. Proyek ini didekasikan untuk memenuhi persyaratan Tugas Akhir mata kuliah **Pemrograman Berorientasi Objek (PBO)**.

Tujuan utama dari aplikasi ini adalah mengimplementasikan konsep struktur data dinamis **LinkedList** (`java.util.LinkedList`) sebagai penyimpanan memori sementara (*in-memory cache*) yang disinkronisasikan secara *real-time* dengan basis data relasional berbasis file SQLite (`mahasiswa.db`). Aplikasi ini dilengkapi dengan antarmuka grafis (GUI) modern yang intuitif, sistem pencarian langsung, pengunggahan foto profil mahasiswa, serta validasi integritas data.

---

## 🚀 Fitur Utama

Aplikasi ini dilengkapi dengan fitur penunjang operasional administrasi yang lengkap:

1. **Operasi CRUD (Create, Read, Update, Delete) Lengkap**:
   - **Create**: Menambahkan data mahasiswa baru beserta foto profil pilihan melalui sistem dialog file (`FileChooser`).
   - **Read**: Menampilkan seluruh data mahasiswa secara terstruktur di dalam komponen `TableView` interaktif. Memilih baris pada tabel akan memicu penayangan detail lengkap beserta foto mahasiswa pada panel formulir secara dinamis.
   - **Update**: Memperbarui informasi mahasiswa (termasuk mengganti atau memperbarui foto profil).
   - **Delete**: Menghapus data mahasiswa secara aman baik dari memori caching maupun dari penyimpanan basis data SQLite.

2. **In-Memory Cache dengan LinkedList**:
   - Struktur data **LinkedList** bertindak sebagai media penampung data utama selama aplikasi berjalan (*runtime*). Setiap perubahan data di GUI akan dialirkan ke dalam objek LinkedList sebelum disinkronkan ke dalam basis data fisik SQLite untuk meminimalkan beban I/O disk.

3. **Pencarian Real-Time (Live Search)**:
   - Pengguna dapat menyaring data mahasiswa secara langsung berdasarkan kata kunci **Nama**, **NIM**, atau **Jurusan**. Penyaringan ini dilakukan secara instan seiring pengguna mengetikkan karakter pada kolom pencarian.

4. **Sistem Pengarsipan Foto Mandiri**:
   - Aplikasi secara otomatis menyalin berkas gambar pilihan pengguna ke direktori internal proyek (`src/database/images/`) dengan penamaan berbasis NIM dan timestamp unik. Apabila mahasiswa tidak memiliki foto, sistem akan memuat ikon avatar bawaan (*fallback placeholder*) secara otomatis tanpa memicu galat.

5. **Validasi & Integritas Data**:
   - Memastikan keunikan NIM (Primary Key) untuk mencegah duplikasi data mahasiswa.
   - Memvalidasi sintaksis penulisan alamat email yang benar.
   - Mencegah penyimpanan formulir kosong (*empty fields*).

---

## 🛠️ Penerapan Konsep PBO (Object-Oriented Programming)

Aplikasi ini dibangun dengan mengedepankan prinsip-prinsip utama desain berorientasi objek demi menjaga skalabilitas dan kemudahan pemeliharaan kode (*maintainability*):

*   **Encapsulation (Pengkapsulan)**: Diimplementasikan pada kelas `MahasiswaModel.java` di mana seluruh variabel instans dideklarasikan sebagai `private` dan hanya dapat diakses atau diubah melalui *getter-setter* bermodel properti JavaFX (`StringProperty`, `IntegerProperty`).
*   **Abstraction (Abstraksi)**: Memisahkan detail teknis interaksi basis data (`DatabaseHandler.java`) dari logika pengendali antarmuka pengguna (`PBOController.java`).
*   **Inheritance (Pewarisan)**: Menggunakan pewarisan sifat dari kelas pustaka utama JavaFX, yaitu mewarisi kelas `javafx.application.Application` pada kelas `PBO.java` untuk menginisiasi siklus hidup aplikasi desktop.
*   **Polymorphism (Polimorfisme)**: Tercermin pada metode penanganan aksi antarmuka dan penggunaan tipe antarmuka koleksi umum untuk manipulasi elemen data.

---

## 📂 Struktur Direktori Proyek

```
├── build.gradle          # Konfigurasi dependensi Gradle (JavaFX, SQLite JDBC)
├── settings.gradle       # Pengaturan nama proyek Gradle
├── shell.nix             # Konfigurasi dependensi Nix-Shell (opsional bagi pengguna NixOS)
├── src
│   ├── database          # Penyimpanan file basis data persisten
│   │   ├── mahasiswa.db  # File SQLite format database
│   │   ├── default_avatar.png # Gambar placeholder bawaan
│   │   └── images        # Direktori penyimpanan foto profil terunggah
│   └── main
│       ├── java
│       │   └── pbo       # Source code utama aplikasi Java
│       │       ├── PBO.java              # Titik masuk utama program (Main Entry Point)
│       │       ├── PBOController.java    # Logika pengendali komponen GUI & sinkronisasi
│       │       ├── DatabaseHandler.java  # Operasi query database persisten
│       │       └── MahasiswaModel.java   # Model data representasi mahasiswa
│       └── resources
│           └── pbo.fxml  # File konfigurasi desain layout UI (Scene Builder XML)
```

---

## 🏁 Prasyarat & Cara Menjalankan

### Prasyarat Sistem
*   **Java Development Kit (JDK)**: Versi 21 atau yang lebih baru.
*   **Gradle**: Sistem otomatisasi pembuatan proyek (sudah disertakan pembungkus Gradle/Gradle Wrapper).

### Langkah Menjalankan Aplikasi

1.  **Kloning atau Unduh Repositori**:
    Pastikan seluruh berkas proyek berada pada struktur direktori yang benar.

2.  **Jalankan Menggunakan Gradle**:
    Buka terminal/command prompt pada direktori utama proyek (`java/pbo/`), lalu jalankan perintah berikut:
    ```bash
    ./gradlew run
    ```
    *Atau jika Anda menggunakan Nix OS dengan `nix-shell`:*
    ```bash
    nix-shell --run "gradle run"
    ```

3.  **Koneksi Database & Tabel Otomatis**:
    Pada saat pertama kali dijalankan, sistem akan mendeteksi keberadaan file database `src/database/mahasiswa.db`. Jika file belum ada, sistem akan membuat direktori basis data beserta tabel `mahasiswa` secara otomatis tanpa memerlukan konfigurasi manual tambahan.

---

## 🖥️ Spesifikasi Teknologi

*   **Bahasa Pemrograman**: Java (JDK 21)
*   **GUI Framework**: JavaFX 21 (Kontrol Tabel, Image Cropping, Dialog File)
*   **Database Engine**: SQLite 3 via SQLite JDBC Driver
*   **Build Tool**: Gradle
*   **Struktur Data Cache**: `java.util.LinkedList`
