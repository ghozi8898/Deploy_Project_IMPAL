package com.tup.Perpustakaan.config;

import com.tup.Perpustakaan.model.Buku;
import com.tup.Perpustakaan.model.Kategori;
import com.tup.Perpustakaan.model.LayananBiaya;
import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.repository.BukuRepository;
import com.tup.Perpustakaan.repository.KategoriRepository;
import com.tup.Perpustakaan.repository.LayananBiayaRepository;
import com.tup.Perpustakaan.repository.PenggunaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private final PenggunaRepository penggunaRepository;
    private final KategoriRepository kategoriRepository;
    private final BukuRepository bukuRepository;
    private final LayananBiayaRepository layananBiayaRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(PenggunaRepository penggunaRepository,
                        KategoriRepository kategoriRepository,
                        BukuRepository bukuRepository,
                        LayananBiayaRepository layananBiayaRepository,
                        PasswordEncoder passwordEncoder) {
        this.penggunaRepository = penggunaRepository;
        this.kategoriRepository = kategoriRepository;
        this.bukuRepository = bukuRepository;
        this.layananBiayaRepository = layananBiayaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        try {
            // Seed Pengguna jika belum ada
            if (penggunaRepository.count() == 0) {
                Pengguna admin = new Pengguna(
                        "ADMIN001",
                        "Administrator Perpustakaan",
                        "admin@perpustakaan.com",
                        "081234567890",
                        "Pengelola Perpustakaan",
                        passwordEncoder.encode("admin123"),
                        "ADMIN",
                        "AKTIF"
                );
                penggunaRepository.save(admin);

                Pengguna user1 = new Pengguna(
                        "103112400247",
                        "Andika Arya Saputra",
                        "andika@telkomuniversity.ac.id",
                        "081298765432",
                        "S1 Informatika",
                        passwordEncoder.encode("user123"),
                        "USER",
                        "AKTIF"
                );
                penggunaRepository.save(user1);

                Pengguna user2 = new Pengguna(
                        "103112400216",
                        "Muhammad Fathir Al-Ghozi",
                        "fathir@telkomuniversity.ac.id",
                        "081298765433",
                        "S1 Informatika",
                        passwordEncoder.encode("user123"),
                        "USER",
                        "AKTIF"
                );
                penggunaRepository.save(user2);

                System.out.println(">>> [DataInitializer] Berhasil menginisialisasi akun awal Pengguna (Admin & User).");
            }

            // Seed Kategori dan Buku contoh untuk sistem peminjaman
            if (kategoriRepository.count() == 0) {
                Kategori kat1 = kategoriRepository.save(new Kategori("Informatika & Komputer"));
                Kategori kat2 = kategoriRepository.save(new Kategori("Sains & Teknologi"));
                Kategori kat3 = kategoriRepository.save(new Kategori("Literatur & Novel"));

                bukuRepository.save(new Buku("BK001", kat1, "Implementasi dan Pengujian Perangkat Lunak", "Roger S. Pressman", "Informatika Press", 2023, "TERSEDIA", "AKTIF"));
                bukuRepository.save(new Buku("BK002", kat1, "Clean Code: A Handbook of Agile Software Craftsmanship", "Robert C. Martin", "Prentice Hall", 2021, "TERSEDIA", "AKTIF"));
                bukuRepository.save(new Buku("BK003", kat2, "Pengantar Sains Data", "Telkom University Press", "Telkom Press", 2022, "TERSEDIA", "AKTIF"));
                bukuRepository.save(new Buku("BK004", kat3, "Laskar Pelangi", "Andrea Hirata", "Bentang Pustaka", 2018, "TERSEDIA", "AKTIF"));

                System.out.println(">>> [DataInitializer] Berhasil menginisialisasi data awal Buku dan Kategori.");
            }

            // Seed katalog layanan kasir (fitur Point of Sale). Kode "DENDA" dipakai sebagai tarif denda per hari.
            if (layananBiayaRepository.count() == 0) {
                layananBiayaRepository.save(new LayananBiaya("DENDA", "Denda keterlambatan", 1000, "hari"));
                layananBiayaRepository.save(new LayananBiaya("LYN001", "Laminasi dokumen", 3000, "lembar"));
                layananBiayaRepository.save(new LayananBiaya("LYN002", "Penggantian kartu anggota hilang", 15000, "kartu"));
                layananBiayaRepository.save(new LayananBiaya("LYN003", "Biaya administrasi buku hilang", 25000, "buku"));
                layananBiayaRepository.save(new LayananBiaya("LYN004", "Fotokopi", 500, "lembar"));
                System.out.println(">>> [DataInitializer] Berhasil menginisialisasi katalog layanan kasir.");
            }
        } catch (Exception e) {
            System.err.println(">>> [DataInitializer] Peringatan: " + e.getMessage());
        }
    }
}
