package com.tup.Perpustakaan.service;

import com.tup.Perpustakaan.model.DetailPeminjaman;
import com.tup.Perpustakaan.repository.DetailPeminjamanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class PengembalianService {

    private final DetailPeminjamanRepository detailPeminjamanRepository;

    @Autowired
    public PengembalianService(DetailPeminjamanRepository detailPeminjamanRepository) {
        this.detailPeminjamanRepository = detailPeminjamanRepository;
    }

    // ==========================================
    // OPERASI RANCANGAN SESUAI DPPL HALAMAN 11 (FR-08)
    // ==========================================
    public void kembalikanBuku(Integer idDetail) {
        detailPeminjamanRepository.findById(idDetail).ifPresent(detail -> {
            detail.setTglKembali(LocalDate.now());
            detail.prosesPengembalian();
            detailPeminjamanRepository.save(detail);
        });
    }

    public int hitungHariTerlambat(Integer idDetail) {
        return detailPeminjamanRepository.findById(idDetail)
                .map(DetailPeminjaman::getHariTerlambat)
                .orElse(0);
    }
}
