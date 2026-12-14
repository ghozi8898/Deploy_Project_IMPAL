package com.tup.Perpustakaan.service;

import com.tup.Perpustakaan.model.Peminjaman;
import com.tup.Perpustakaan.repository.PeminjamanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class LaporanService {

    private final PeminjamanRepository peminjamanRepository;

    @Autowired
    public LaporanService(PeminjamanRepository peminjamanRepository) {
        this.peminjamanRepository = peminjamanRepository;
    }

    // ==========================================
    // OPERASI RANCANGAN SESUAI DPPL HALAMAN 11 (FR-12)
    // ==========================================
    public List<Peminjaman> buatLaporan(LocalDate startDate, LocalDate endDate) {
        // Skeleton method: Mengambil transaksi dan detail peminjaman per periode
        return peminjamanRepository.findAll();
    }
}
