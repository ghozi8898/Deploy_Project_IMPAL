package com.tup.Perpustakaan.service;

import com.tup.Perpustakaan.model.Buku;
import com.tup.Perpustakaan.model.Kategori;
import com.tup.Perpustakaan.repository.BukuRepository;
import com.tup.Perpustakaan.repository.DetailPeminjamanRepository;
import com.tup.Perpustakaan.repository.KategoriRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.Optional;

@Service
public class BukuService {

    private final BukuRepository bukuRepository;
    private final KategoriRepository kategoriRepository;
    private final DetailPeminjamanRepository detailPeminjamanRepository;

    @Autowired
    public BukuService(BukuRepository bukuRepository,
                       KategoriRepository kategoriRepository,
                       DetailPeminjamanRepository detailPeminjamanRepository) {
        this.bukuRepository = bukuRepository;
        this.kategoriRepository = kategoriRepository;
        this.detailPeminjamanRepository = detailPeminjamanRepository;
    }

    public List<Buku> daftar() {
        return bukuRepository.findAll();
    }

    public Optional<Buku> findById(String kodeBuku) {
        if (kodeBuku == null || kodeBuku.trim().isEmpty()) {
            return Optional.empty();
        }
        return bukuRepository.findById(kodeBuku.trim());
    }

    public List<Buku> cari(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return daftar();
        }
        return bukuRepository.findByJudulContainingIgnoreCase(keyword.trim());
    }

    public List<Buku> daftarBukuTersedia() {
        return bukuRepository.findByStatusKetersediaanAndStatusData("TERSEDIA", "AKTIF");
    }

    @Transactional
    public Buku tambahBuku(Buku buku, Integer idKategori) {
        if (buku.getKodeBuku() == null || buku.getKodeBuku().trim().isEmpty()) {
            throw new IllegalArgumentException("Kode buku wajib diisi!");
        }
        String kodeTrimmed = buku.getKodeBuku().trim().toUpperCase();
        if (bukuRepository.existsById(kodeTrimmed)) {
            throw new IllegalArgumentException("Kode buku '" + kodeTrimmed + "' sudah terdaftar! Gunakan kode buku lain.");
        }
        buku.setKodeBuku(kodeTrimmed);

        if (buku.getJudul() == null || buku.getJudul().trim().isEmpty()) {
            throw new IllegalArgumentException("Judul buku wajib diisi!");
        }
        buku.setJudul(buku.getJudul().trim());

        if (buku.getPengarang() == null || buku.getPengarang().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pengarang wajib diisi!");
        }
        buku.setPengarang(buku.getPengarang().trim());

        if (idKategori == null) {
            throw new IllegalArgumentException("Kategori buku wajib dipilih!");
        }
        Kategori kategori = kategoriRepository.findById(idKategori)
                .orElseThrow(() -> new IllegalArgumentException("Kategori yang dipilih tidak valid!"));
        buku.setKategori(kategori);

        if (buku.getTahunTerbit() != null) {
            int currentYear = Year.now().getValue();
            if (buku.getTahunTerbit() < 1800 || buku.getTahunTerbit() > currentYear + 1) {
                throw new IllegalArgumentException("Tahun terbit harus antara tahun 1800 hingga " + (currentYear + 1) + "!");
            }
        }

        if (buku.getStatusKetersediaan() == null || buku.getStatusKetersediaan().isBlank()) {
            buku.setStatusKetersediaan("TERSEDIA");
        }
        if (buku.getStatusData() == null || buku.getStatusData().isBlank()) {
            buku.setStatusData("AKTIF");
        }

        return bukuRepository.save(buku);
    }

    @Transactional
    public Buku updateBuku(String kodeBuku, Buku dataBaru, Integer idKategori) {
        Buku existing = bukuRepository.findById(kodeBuku)
                .orElseThrow(() -> new IllegalArgumentException("Data buku dengan kode '" + kodeBuku + "' tidak ditemukan!"));

        if (dataBaru.getJudul() == null || dataBaru.getJudul().trim().isEmpty()) {
            throw new IllegalArgumentException("Judul buku wajib diisi!");
        }
        existing.setJudul(dataBaru.getJudul().trim());

        if (dataBaru.getPengarang() == null || dataBaru.getPengarang().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pengarang wajib diisi!");
        }
        existing.setPengarang(dataBaru.getPengarang().trim());

        existing.setPenerbit(dataBaru.getPenerbit() != null ? dataBaru.getPenerbit().trim() : null);

        if (dataBaru.getTahunTerbit() != null) {
            int currentYear = Year.now().getValue();
            if (dataBaru.getTahunTerbit() < 1800 || dataBaru.getTahunTerbit() > currentYear + 1) {
                throw new IllegalArgumentException("Tahun terbit harus antara tahun 1800 hingga " + (currentYear + 1) + "!");
            }
        }
        existing.setTahunTerbit(dataBaru.getTahunTerbit());

        if (idKategori != null) {
            Kategori kategori = kategoriRepository.findById(idKategori)
                    .orElseThrow(() -> new IllegalArgumentException("Kategori tidak valid!"));
            existing.setKategori(kategori);
        }

        if (dataBaru.getStatusKetersediaan() != null && !dataBaru.getStatusKetersediaan().isBlank()) {
            existing.setStatusKetersediaan(dataBaru.getStatusKetersediaan().toUpperCase());
        }

        if (dataBaru.getStatusData() != null && !dataBaru.getStatusData().isBlank()) {
            existing.setStatusData(dataBaru.getStatusData().toUpperCase());
        }

        return bukuRepository.save(existing);
    }

    @Transactional
    public String hapusBuku(String kodeBuku) {
        Buku buku = bukuRepository.findById(kodeBuku)
                .orElseThrow(() -> new IllegalArgumentException("Buku dengan kode '" + kodeBuku + "' tidak ditemukan!"));

        // Cek apakah buku sedang dipinjam aktif
        boolean sedangDipinjam = detailPeminjamanRepository.existsByBukuKodeBukuAndStatus(kodeBuku, "DIPINJAM");
        if (sedangDipinjam) {
            throw new IllegalStateException("Buku '" + buku.getJudul() + "' (" + kodeBuku + ") sedang dipinjam oleh anggota! Tidak dapat dihapus.");
        }

        // Cek apakah buku memiliki riwayat peminjaman di masa lalu
        boolean punyaRiwayat = detailPeminjamanRepository.existsByBukuKodeBuku(kodeBuku);
        if (punyaRiwayat) {
            // Soft delete untuk menjaga integritas foreign key di database
            buku.setStatusData("NONAKTIF");
            bukuRepository.save(buku);
            return "Buku memiliki riwayat transaksi peminjaman. Status data buku berhasil diubah menjadi NONAKTIF.";
        } else {
            // Hard delete aman karena belum pernah dipinjam
            bukuRepository.delete(buku);
            return "Data buku '" + buku.getJudul() + "' (" + kodeBuku + ") berhasil dihapus permanen dari database.";
        }
    }

    public Buku simpan(Buku buku) {
        return bukuRepository.save(buku);
    }

    public void nonaktifkan(String kodeBuku) {
        Optional<Buku> opt = bukuRepository.findById(kodeBuku);
        opt.ifPresent(buku -> {
            buku.nonaktifkan();
            bukuRepository.save(buku);
        });
    }
}
