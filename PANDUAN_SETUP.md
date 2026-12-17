# Panduan Setup Tel-u Booooook

Versi 2, 17 Desember 2026. Aplikasi peminjaman buku Perpustakaan Universitas Telkom: Spring Boot 4.1.2, Java 22, Thymeleaf, MySQL atau TiDB.

Panduan ini menggantikan versi lama. Isi yang berubah dari versi lama: versi Java, port, mode skema database, tabel session, aturan peminjaman, kasir QRIS, dan form register.

## 1. Kebutuhan

| Perangkat | Versi |
| :--- | :--- |
| JDK | 22 (sesuai `java.version` di `pom.xml`) |
| Maven | tidak perlu dipasang, pakai `mvnw` / `mvnw.cmd` di folder proyek |
| Database | MySQL (XAMPP atau Workbench) atau TiDB Cloud |

Cek `java -version`. Hasilnya harus 22, dan `JAVA_HOME` harus menunjuk ke JDK yang sama.

## 2. Menyiapkan database

Skema database tidak lagi dibuat otomatis oleh Hibernate. Default `DB_DDL_AUTO` adalah `validate`, jadi aplikasi hanya memeriksa tabel dan gagal start kalau tabelnya belum ada. Ada dua skrip yang dijalankan satu kali, berurutan:

1. `database.sql` membuat database `db_perpustakaan`, semua tabel, dan data contoh (akun demo, kategori, buku, tarif denda).
2. `deployment/tidb-session-schema.sql` membuat tabel `SPRING_SESSION` dan `SPRING_SESSION_ATTRIBUTES`. Tabel ini wajib juga di MySQL lokal, karena sesi login disimpan di database (`spring.session.jdbc.initialize-schema=never`).

Cara menjalankan: buka phpMyAdmin atau MySQL Workbench, import `database.sql`, pilih database `db_perpustakaan`, lalu import `deployment/tidb-session-schema.sql`.

Upgrade dari versi sebelumnya: tidak ada tabel atau kolom baru di versi ini, jadi database yang sudah berjalan tidak perlu diubah. Kolom diskon di tabel `pembayaran` tetap ada dan berisi 0 untuk transaksi baru.

## 3. Menjalankan di komputer sendiri

Pengaturan lokal lewat environment variable. Contoh PowerShell:

```powershell
cd "path\ke\Peminjaman_Buku_Perpustakaan_Universitas"

$env:DB_URL = "jdbc:mysql://localhost:3306/db_perpustakaan?serverTimezone=Asia/Jakarta"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = ""
$env:SESSION_COOKIE_SECURE = "false"

./mvnw.cmd spring-boot:run
```

Hal yang sering terlewat:

- Default `DB_URL` memakai port **3307**. Kalau MySQL Anda di port 3306, isi `DB_URL` seperti contoh di atas.
- `SESSION_COOKIE_SECURE=false` wajib untuk HTTP lokal. Tanpa ini, browser menolak cookie dan login selalu kembali ke halaman login.
- Port aplikasi default **8081**. Ganti dengan `$env:PORT = "8080"` kalau perlu.

Buka `http://localhost:8081/login`.

Saat start, aplikasi juga merapikan katalog tarif: semua layanan selain `DENDA` dihapus dari tabel `layanan_biaya`, dan `DENDA` dibuat kalau belum ada. Ini berjalan di setiap start, termasuk di produksi.

## 4. Akun demo

Akun dibuat otomatis kalau tabel `pengguna` kosong dan `APP_SEED_ENABLED` tidak diset `false`. Password disimpan sebagai BCrypt.

| Peran | Email atau NIM | Kata sandi |
| :--- | :--- | :--- |
| Admin | `admin@perpustakaan.com` atau `ADMIN001` | `admin123` |
| Mahasiswa | `andika@telkomuniversity.ac.id` atau `103112400247` | `user123` |
| Mahasiswa | `fathir@telkomuniversity.ac.id` atau `103112400216` | `user123` |

Login menerima email atau NIM. Kalau email sudah diganti lewat halaman Profil, pakai email yang baru.

## 5. Aturan sistem yang berlaku

| Aturan | Isi |
| :--- | :--- |
| Lama pinjam | Maksimal 7 hari dari tanggal pinjam. Tanggal jatuh tempo yang lebih dari 7 hari ditolak, di form dan di server. |
| Jumlah buku | Maksimal 3 buku per transaksi dan 3 buku aktif per anggota. |
| Denda | Rp 1.000 per hari keterlambatan, dihitung setelah jatuh tempo. |
| Peminjaman baru | Ditolak selama anggota masih punya denda yang belum dibayar. |
| Pembayaran | Hanya QRIS (simulasi). Tidak ada tunai dan tidak ada diskon. |
| Katalog kasir | Hanya denda keterlambatan (kode `DENDA`). |
| NIM saat daftar | Hanya angka, maksimal 20 digit. |
| Program studi saat daftar | Dipilih dari dropdown yang dikelompokkan per fakultas. Nilai di luar daftar ditolak server. |

Daftar fakultas dan program studi ada di `config/ProgramStudiCatalog.java`. Untuk menambah prodi, ubah file itu saja. Dropdown dan validasi ikut berubah.

## 6. Fitur yang berubah di versi ini

### Register dan profil

- Register: NIM hanya menerima angka (huruf dan simbol langsung dibuang saat mengetik atau menempel), prodi berupa dropdown.
- Profil: kartu **Ganti Email**. Email dipakai untuk login, jadi perubahan butuh kata sandi saat ini. Email baru harus berformat benar dan belum dipakai akun lain. Setelah berhasil, login berikutnya memakai email baru.
- Profil: program studi juga memakai dropdown yang sama. Akun lama dengan prodi di luar daftar (misalnya akun Admin) tetap tampil apa adanya sampai diganti.
- Kolom NIM di Data Pengguna (menu Admin) tetap boleh berisi huruf, karena akun Admin memakai `ADMIN001`.

### Peminjaman

- Form peminjaman: tanggal jatuh tempo dibatasi otomatis maksimal 7 hari dari tanggal pinjam.
- Form edit transaksi (Admin): batas yang sama. Batas hanya diperiksa kalau tanggalnya diubah, jadi transaksi lama yang jatuh temponya lebih dari 7 hari tetap bisa diedit statusnya.

### Kasir Denda (Admin)

1. Pilih anggota. Denda yang belum dibayar muncul otomatis.
2. Tambahkan lewat tombol **Tambah**, atau ketik kode buku atau `DENDA` di kolom kode.
3. Total dihitung otomatis. Metode bayar tetap QRIS.
4. Tekan **Bayar QRIS dan cetak struk**. Transaksi langsung berstatus `PAID` dengan nomor referensi simulasi.
5. Struk tersedia di `/pembayaran/{id}/struk` (cetak 80 mm) dan `/pembayaran/{id}/struk.pdf`.

Struk lama yang pernah memakai diskon atau tunai tetap tampil dengan baris diskon dan kembalian aslinya. Struk baru tidak punya kedua baris itu.

Laporan pendapatan di `/laporan/pendapatan` sekarang menampilkan pendapatan bersih, pendapatan dari denda, dan jumlah transaksi.

### Pembayaran denda oleh mahasiswa

Dari halaman **Peminjaman**, panel Tagihan denda:

| Langkah | Yang terjadi |
| :--- | :--- |
| 1 | Mahasiswa mencentang denda dan menekan **Bayar dengan QRIS**. Transaksi `PENDING` dibuat, berlaku 15 menit. |
| 2 | Halaman `/pembayaran/{id}/qris` menampilkan kode QR simulasi, nominal, dan kode transaksi. |
| 3 | **Simulasikan Pembayaran** memanggil `MockQrisService`. Status menjadi `PAID` dan denda ditandai lunas. |
| 4 | Peminjaman baru boleh dibuat lagi. |

Status lain: `EXPIRED` (lewat 15 menit) dan `CANCELLED`. Keduanya tidak mengubah denda, jadi tagihan bisa dibuat ulang. Kode QR hanya tampilan dan tidak bisa dipindai.

### Tampilan

Warna burgundy, krem, dan font Space Mono tidak berubah. Rujukan visual: lil-boxes.com. Yang ditambahkan: judul besar, penanda navigasi berbentuk kotak, tombol dan kartu dengan bayangan offset yang naik saat disorot dan turun saat ditekan, nama aplikasi besar di footer, rak punggung buku di halaman login dan register, serta animasi masuk bertahap. Semua animasi mati otomatis bagi pengguna yang mengaktifkan "kurangi gerakan" di sistem operasinya.

Semua gaya tema ada di `src/main/resources/static/css/app-theme.css`. Lapisan baru ada di bagian paling bawah, di bawah judul "Lapisan kotak".

## 7. Deploy ke Vercel dan TiDB

1. Di TiDB SQL Editor, pilih `db_perpustakaan`, jalankan `database.sql` (kalau belum), lalu `deployment/tidb-session-schema.sql`.
2. Di Vercel, Project Settings, Environment Variables (Production):

| Variabel | Nilai |
| :--- | :--- |
| `DB_URL` | `jdbc:mysql://HOST_TIDB:4000/db_perpustakaan?sslMode=VERIFY_IDENTITY` |
| `DB_USERNAME` | username TiDB lengkap, termasuk prefix |
| `DB_PASSWORD` | password TiDB |
| `DB_DDL_AUTO` | `validate` |
| `SESSION_COOKIE_SECURE` | `true` |
| `SESSION_TIMEOUT` | `30m` |
| `APP_SCHEDULING_ENABLED` | `false` |
| `APP_SEED_ENABLED` | `false` |
| `THYMELEAF_CACHE` | `true` |
| `JPA_SHOW_SQL` | `false` |
| `JPA_FORMAT_SQL` | `false` |
| `CRON_SECRET` | teks acak panjang, simpan rahasia |

3. `Dockerfile.vercel` membangun seluruh aplikasi Spring Boot dengan Java 22. `vercel.json` memanggil `/api/cron/notifikasi` setiap hari pukul 17:00 UTC.
4. Jangan commit `.env`, kredensial, atau dump database berisi akun ke Git.

## 8. Struktur proyek

```
src/main/java/com/tup/Perpustakaan/
  config/       DataInitializer, KatalogLayananPembersih, ProgramStudiCatalog, ProgramStudiAdvice, PasswordConfig
  controller/   Auth, Register, Profil, Peminjaman, Pengembalian, Kasir, Pembayaran, Laporan, Pendapatan, dll.
  model/        Pengguna, Buku, Kategori, Peminjaman, DetailPeminjaman, Pembayaran, DetailPembayaran, LayananBiaya
  repository/   Spring Data JPA
  service/      PeminjamanService, KasirService, QrisPaymentService, ProfilService, StrukPdfService, dll.

src/main/resources/
  templates/    halaman Thymeleaf; fragments/prodi.html adalah opsi dropdown prodi
  static/       css/app-theme.css, js/kasir.js
  application.properties
```

## 9. Masalah umum
| Gejala | Penyebab dan solusi |
| :--- | :--- |
| Aplikasi gagal start, pesan `Schema-validation: missing table` | `database.sql` belum diimport, atau `DB_URL` menunjuk database lain. |
| Gagal start, pesan `SPRING_SESSION doesn't exist` | Skrip `deployment/tidb-session-schema.sql` belum dijalankan. |
| Login berhasil tapi langsung kembali ke halaman login | `SESSION_COOKIE_SECURE` masih `true` di HTTP lokal. Set `false`. |
| `Communications link failure` | MySQL belum jalan, atau port di `DB_URL` salah (default 3307, XAMPP biasanya 3306). |
| `Port 8081 was already in use` | Set `$env:PORT` ke port lain. |
| Ganti email ditolak, "Kata sandi saat ini salah" | Kata sandi yang diisi harus kata sandi akun yang sedang login. |

---

## 💳 4. Modul Kasir Denda (Fitur Point of Sale)

Menu baru untuk **Admin**: *Kasir Denda*, *Riwayat Bayar*, dan tab *Pendapatan denda* di menu *Laporan*. Anggota melihat menu *Pembayaran Saya*.

| No | Fitur POS | Lokasi |
|----|-----------|--------|
| 1 | Masukkan kode buku atau kode DENDA, keluar nama dan harga satuan | `/kasir` (kolom "Tambah item") |
| 2 | Masukkan jumlah item/hari, keluar total | `/kasir` (keranjang) |
| 3 | Total tagihan dihitung otomatis dan dibayar lewat QRIS | `/kasir` |
| 4 | Cetak struk: halaman cetak 80 mm dan PDF | `/pembayaran/{id}/struk` dan `/pembayaran/{id}/struk.pdf` |
| 5 | Keranjang tagihan (banyak item, ubah jumlah, hapus) | `/kasir` |
| 6 | Metode bayar hanya QRIS (simulasi), tanpa diskon | `/kasir` |
| 7 | Riwayat transaksi pembayaran per anggota | `/pembayaran` |
| 8 | Laporan pendapatan harian/bulanan | `/laporan/pendapatan` |

**Kode item untuk demo:** kode buku (`BK001`, dst) menagih denda keterlambatan, `DENDA` untuk denda manual. Katalog hanya berisi denda keterlambatan. Tarif denda default Rp 1.000/hari (tabel `layanan_biaya`, kode `DENDA`).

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

Halaman **Kasir Denda** milik Admin (pembayaran QRIS simulasi oleh Admin) tetap ada sebagai jalur kedua.
