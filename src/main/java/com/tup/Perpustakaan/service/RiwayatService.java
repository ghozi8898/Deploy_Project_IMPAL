package com.tup.Perpustakaan.service;

import com.tup.Perpustakaan.model.Peminjaman;
import com.tup.Perpustakaan.repository.PeminjamanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RiwayatService {

    private final PeminjamanRepository peminjamanRepository;

    @Autowired
    public RiwayatService(PeminjamanRepository peminjamanRepository) {
        this.peminjamanRepository = peminjamanRepository;
    }

    // ==========================================
    // OPERASI RANCANGAN SESUAI DPPL HALAMAN 11 (FR-09)
    // ==========================================
    public List<Peminjaman> getRiwayatUser(Integer idPengguna) {
        return peminjamanRepository.findByPeminjamIdPengguna(idPengguna);
    }
}
