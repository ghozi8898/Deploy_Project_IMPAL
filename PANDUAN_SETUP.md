# 📚 Panduan Konfigurasi & Menjalankan Aplikasi Perpustakaan (Modul Login & MySQL)

Proyek ini telah dikonfigurasi dengan arsitektur **Model-View-Controller (MVC)** menggunakan **Spring Boot** dan terhubung ke basis data **MySQL**. Saat ini sistem difokuskan pada modul **Autentikasi / Tampilan Login** serta persiapan skema basis data untuk sirkulasi peminjaman buku perpustakaan.

---

## 🛠️ 1. Persiapan Basis Data (MySQL)

### A. Konfigurasi `application.properties`
File konfigurasi terletak di:  
[`src/main/resources/application.properties`](file:///d:/Semester%205/IMPAL%20(Implementasi%20Dan%20Pengujian%20Perangkat%20Lunak)/MVC/Perpustakaan/Perpustakaan/src/main/resources/application.properties)

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/db_perpustakaan?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta
spring.datasource.username=root
spring.datasource.password=
```
> **Catatan:**
> - Jika MySQL Anda menggunakan password (misal `root` atau `admin`), ubah baris `spring.datasource.password=`.
> - Parameter `createDatabaseIfNotExist=true` akan membuat database `db_perpustakaan` secara otomatis jika belum ada.
> - `spring.jpa.hibernate.ddl-auto=update` akan membuat tabel-tabel secara otomatis ketika aplikasi pertama kali dijalankan.

### B. Opsi Skrip SQL Manual (`database.sql`)
Telah disediakan skrip database lengkap sesuai dokumen analisis kebutuhan (SKPL & Class Diagram) di file:  
[`database.sql`](file:///d:/Semester%205/IMPAL%20(Implementasi%20Dan%20Pengujian%20Perangkat%20Lunak)/MVC/Perpustakaan/Perpustakaan/database.sql)

Anda dapat mengimpor file ini melalui **phpMyAdmin** atau **MySQL Workbench** jika ingin mengisi tabel secara manual.

---

## 🚀 2. Cara Menjalankan Aplikasi

### Persyaratan Java

Gunakan **JDK 25 (LTS)** untuk menjalankan dan membangun proyek ini. Pastikan `JAVA_HOME` menunjuk ke instalasi JDK 25 dan `java -version` menampilkan versi 25. Maven Wrapper menggunakan Maven 3.10.0.

1. **Pastikan Layanan MySQL Sudah Aktif:**
   - Jalankan MySQL melalui **XAMPP Control Panel** (klik *Start* pada MySQL) atau pastikan service MySQL Server Anda berjalan.

2. **Jalankan Aplikasi melalui Terminal / Command Prompt:**
   ```bash
   # Masuk ke direktori proyek
   cd "D:\Semester 5\IMPAL (Implementasi Dan Pengujian Perangkat Lunak)\MVC\Perpustakaan\Perpustakaan"

   # Jalankan Spring Boot
   .\mvnw.cmd spring-boot:run
   ```
   *(Atau buka proyek ini di **IntelliJ IDEA / Eclipse / VS Code** dan klik tombol **Run** pada kelas `PerpustakaanApplication.java`).*

3. **Buka di Browser:**
   Akses URL berikut:  
   👉 **http://localhost:8080** atau **http://localhost:8080/login**

---

## 🔑 3. Akun Pengujian (Demo Login)

Aplikasi telah dilengkapi kelas `DataInitializer.java` yang otomatis menginisialisasi akun awal saat database pertama kali terhubung:

| Peran (Role) | Email / NIM | Kata Sandi | Keterangan |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin@perpustakaan.com` *(atau `ADMIN001`)* | `admin123` | Administrator pengelola sistem perpustakaan |
| **Mahasiswa / User** | `andika@telkomuniversity.ac.id` *(atau `103112400247`)* | `user123` | Akun anggota mahasiswa |
| **Mahasiswa 2** | `fathir@telkomuniversity.ac.id` *(atau `103112400216`)* | `user123` | Akun anggota mahasiswa |

> 💡 **Fitur Cepat:** Di halaman login terdapat tombol demo (*Pilih Akun Demo Uji Coba*). Cukup klik tombol tersebut untuk mengisi email dan password secara instan!

---

## 📂 4. Struktur Arsitektur MVC yang Diterapkan

```
src/main/java/com/tup/Perpustakaan/
│
├── config/
│   └── DataInitializer.java        # Inisialisasi data awal (Admin, User, Kategori, Buku)
│
├── controller/
│   ├── AuthController.java         # Controller MVC penangan alur Login & Logout
│   └── DashboardController.java    # Controller MVC halaman setelah berhasil login
│
├── model/                          # Entitas Domain (JPA Hibernate)
│   ├── Pengguna.java               # Entitas Akun Pengguna (Admin & User)
│   ├── Kategori.java               # Entitas Kategori Buku
│   ├── Buku.java                   # Entitas Buku
│   ├── Peminjaman.java             # Entitas Transaksi Peminjaman
│   └── DetailPeminjaman.java       # Entitas Detail Buku yang dipinjam
│
├── repository/                     # Data Access Layer (Spring Data JPA)
│   ├── PenggunaRepository.java     # Query pengguna berdasarkan Email / NIM
│   ├── KategoriRepository.java
│   └── BukuRepository.java
│
└── service/
    └── PenggunaService.java        # Logika bisnis autentikasi & validasi status akun

src/main/resources/
├── templates/                      # View Layer (Thymeleaf UI)
│   ├── login.html                  # Antarmuka Tampilan Login Modern & Responsif
│   └── dashboard.html              # Antarmuka Dashboard pasca-login
└── application.properties          # Konfigurasi Koneksi MySQL & Server
```

---

## 💳 4. Modul Kasir Denda (Fitur Point of Sale)

Menu baru untuk **Admin**: *Kasir Denda*, *Riwayat Bayar*, dan tab *Pendapatan denda* di menu *Laporan*. Anggota melihat menu *Pembayaran Saya*.

| No | Fitur POS | Lokasi |
|----|-----------|--------|
| 1 | Masukkan kode buku/layanan, keluar nama dan harga satuan | `/kasir` (kolom "Tambah item") |
| 2 | Masukkan jumlah item/hari, keluar total | `/kasir` (keranjang) |
| 3 | Masukkan jumlah uang, keluar kembalian, validasi uang kurang | `/kasir` |
| 4 | Cetak struk: halaman cetak 80 mm dan PDF | `/pembayaran/{id}/struk` dan `/pembayaran/{id}/struk.pdf` |
| 5 | Keranjang tagihan (banyak item, ubah jumlah, hapus) | `/kasir` |
| 6 | Metode tunai/QRIS (simulasi) dan diskon/pembebasan denda dengan alasan | `/kasir` |
| 7 | Riwayat transaksi pembayaran per anggota | `/pembayaran` |
| 8 | Laporan pendapatan harian/bulanan | `/laporan/pendapatan` |

**Kode item untuk demo:** kode buku (`BK001`, dst) menagih denda keterlambatan, kode layanan: `LYN001` laminasi, `LYN002` kartu hilang, `LYN003` buku hilang, `LYN004` fotokopi, `DENDA` denda manual. Tarif denda default Rp 1.000/hari (tabel `layanan_biaya`, kode `DENDA`).

**Cara demo cepat:** login Admin, buka *Peminjaman*, buat peminjaman dengan jatuh tempo kemarin atau lebih lama, lalu buka *Kasir Denda*, pilih anggota. Denda yang belum dibayar muncul otomatis. Tabel baru (`layanan_biaya`, `pembayaran`, `detail_pembayaran`) dan kolom `denda_dibayar` dibuat otomatis oleh Hibernate.

---

## 📲 5. Pembayaran Denda via QRIS (Mahasiswa, simulasi)

Mahasiswa membayar denda dari halaman **Peminjaman**, panel *Tagihan denda*. Hanya QRIS, dan kode QR-nya hanya tampilan (tidak bisa dipindai).

| Langkah | Yang terjadi |
|---------|--------------|
| 1. Checkout | Mahasiswa memilih denda lalu menekan **Bayar dengan QRIS**. Sistem membuat transaksi berstatus `PENDING` (berlaku 15 menit) |
| 2. QRIS | Halaman `/pembayaran/{id}/qris` menampilkan gambar QR simulasi, nominal, dan kode transaksi |
| 3. Simulasi scan | Mahasiswa menekan **Simulasikan Pembayaran** |
| 4. Konfirmasi | Backend memanggil `MockQrisService`, yang meniru respons berhasil dari payment gateway |
| 5. Status | Status berubah menjadi `PAID`, lalu tampil bukti pembayaran digital (bisa dicetak atau diunduh PDF) |
| 6. Lanjutan | Denda pada peminjaman ditandai lunas. **Aturan aplikasi:** selama masih ada denda belum dibayar, peminjaman baru ditolak. Setelah `PAID`, mahasiswa bisa meminjam lagi |

Status lain: `EXPIRED` (lewat 15 menit) dan `CANCELLED` (dibatalkan). Keduanya tidak mengubah denda, jadi tagihan bisa dibuat ulang.

**Denda dihitung per hari.** Buku yang sudah dikembalikan terlambat: dendanya tetap. Buku yang masih dipinjam: denda bertambah tiap hari, dan hanya hari yang belum dibayar yang ditagih berikutnya.

**Demo cepat:** (1) login Admin, buat peminjaman dengan jatuh tempo beberapa hari lalu atau kembalikan buku yang sudah lewat jatuh tempo, (2) login sebagai mahasiswa tersebut, buka *Peminjaman*, (3) centang denda, bayar dengan QRIS, simulasikan, lihat bukti pembayaran.

Halaman **Kasir Denda** milik Admin (pembayaran tunai di loket, ada kembalian) tetap ada sebagai jalur kedua.
