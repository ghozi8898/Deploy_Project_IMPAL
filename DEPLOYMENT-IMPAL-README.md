# Patch persiapan deployment Tubes IMPAL - Tel-U Booooook

Patch ini dibuat dari snapshot repository yang diunggah pada percakapan. Ekstrak isi ZIP ini ke **root repository** (folder yang berisi `pom.xml`) dan izinkan file yang sama ditimpa. Buat backup/commit Git sebelum menerapkan patch.

## Perubahan utama

## Repository hygiene sebelum push

Snapshot repository yang diunggah juga menyertakan `database.sql` berisi data akun contoh dan password plaintext. Patch ini menambahkan `database.sql` dan `db_perpustakaan.sql` ke `.gitignore`, tetapi `.gitignore` tidak otomatis menghapus file yang sudah telanjur dilacak Git. Hapus file lokal dari index Git sebelum push:

```powershell
git rm --cached database.sql
git add .gitignore
git commit -m "Remove local database dump from repository"
```

Simpan dump asli hanya di penyimpanan lokal yang privat. Jika dump pernah dipush ke repository publik, hapus juga dari riwayat Git dan ganti password akun contoh yang masih aktif; menghapus file pada commit terbaru saja tidak menghapus salinan pada commit lama.


1. Password pengguna yang sudah ada dimigrasikan otomatis dari plaintext ke BCrypt ketika aplikasi pertama kali dijalankan setelah patch. Password login tidak berubah; yang berubah hanya nilai simpanannya.
2. Registrasi, tambah pengguna, edit password, dan data akun seed baru menyimpan BCrypt. Hash password tidak lagi disimpan dalam object session.
3. Spring Session JDBC menyimpan sesi di TiDB agar session tidak hanya bergantung pada memori satu container. `Pengguna` dibuat `Serializable` karena atribut session diserialisasi oleh Spring Session JDBC.
4. Scheduler lokal tetap aktif secara default. Pada Vercel, set `APP_SCHEDULING_ENABLED=false` dan Vercel Cron akan memanggil endpoint terlindungi `/api/cron/notifikasi`.
5. `Dockerfile.vercel` mengemas seluruh aplikasi Spring Boot (bukan folder `public` saja).

## Sebelum menjalankan aplikasi setelah patch

### A. Buat tabel session di TiDB satu kali

Pilih database `db_perpustakaan` pada TiDB SQL Editor, lalu jalankan isi file `deployment/tidb-session-schema.sql`. Tabel tambahan yang dibuat adalah `SPRING_SESSION` dan `SPRING_SESSION_ATTRIBUTES`. Jangan jalankan ulang import dump database awal.

`spring.session.jdbc.initialize-schema=never` disengaja agar beberapa instance/container yang mulai bersamaan tidak mencoba membuat tabel session yang sama.

### B. Jalankan lokal melalui PowerShell

Gunakan environment variable TiDB yang sebelumnya sudah berhasil. Pastikan `DB_URL` memakai host TiDB, port `4000`, nama database `db_perpustakaan`, dan `sslMode=VERIFY_IDENTITY`. Username dan password tetap dari TiDB.

Untuk HTTP lokal, jalankan: `$env:SESSION_COOKIE_SECURE = "false"`. Kemudian jalankan: `./mvnw.cmd spring-boot:run`.

Pada startup pertama, log `[PasswordMigration] BCrypt migration completed...` menandakan nilai password lama telah di-hash. Coba login dengan password lama yang sama seperti sebelumnya. Jangan membagikan password ke chat atau memasukkannya ke Git.

### C. Environment variables untuk Vercel

Set variabel berikut pada Project Settings -> Environment Variables (Production):

- `DB_URL`: `jdbc:mysql://HOST_TIDB:4000/db_perpustakaan?sslMode=VERIFY_IDENTITY`
- `DB_USERNAME`: username TiDB lengkap (termasuk prefix)
- `DB_PASSWORD`: password TiDB terbaru
- `DB_DDL_AUTO`: `validate`
- `SESSION_COOKIE_SECURE`: `true`
- `SESSION_TIMEOUT`: `30m`
- `APP_SCHEDULING_ENABLED`: `false`
- `APP_SEED_ENABLED`: `false`
- `THYMELEAF_CACHE`: `true`
- `JPA_SHOW_SQL`: `false`
- `JPA_FORMAT_SQL`: `false`
- `CRON_SECRET`: nilai acak panjang yang dibuat khusus untuk cron; simpan rahasia

Jangan menambahkan file `.env` atau kredensial ke GitHub. `Dockerfile.vercel` menggunakan port `80` secara default, sama dengan port default container routing Vercel.

### D. Deploy

`Dockerfile.vercel` berada di root repository. Hubungkan repository ke Vercel dan gunakan Container Runtime. Vercel membangun OCI image dan merutekan HTTP ke container. Build JAR dilakukan di stage Maven dan runtime image hanya membawa JAR.

`vercel.json` mengatur cron harian pada `17:00 UTC` (sekitar tengah malam WIB hari berikutnya). Hobby Cron berjalan paling banyak sekali sehari dan dapat dipanggil kapan saja dalam jam yang dijadwalkan. Endpoint menolak request jika `CRON_SECRET` belum diatur atau token tidak cocok.

## Batasan penting

- Vercel Container Runtime masih Beta. Vercel Hobby memiliki kuota, termasuk 4 CPU-hours dan 360 GB-hours Provisioned Memory per bulan; ini bukan jaminan server selalu aktif. Container scale-to-zero setelah idle, sehingga ada cold start.
- Spring Session JDBC dan TiDB menambahkan dua tabel session di database.
- Password migration bersifat satu arah: simpan dump SQL lama secara privat dan jangan mengunggahnya ke repository. Jangan import ulang dump plaintext setelah migrasi.
- Build Maven/Docker tidak dapat dijalankan dari lingkungan pembuatan patch ini. Jalankan `./mvnw.cmd test` atau `./mvnw.cmd spring-boot:run` di komputer project dan tangani error pertama yang muncul sebelum deployment.
