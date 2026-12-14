package com.tup.Perpustakaan.service;

import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.repository.PenggunaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ProfilService {

    private final PenggunaRepository penggunaRepository;

    @Autowired
    public ProfilService(PenggunaRepository penggunaRepository) {
        this.penggunaRepository = penggunaRepository;
    }

    // ==========================================
    // OPERASI RANCANGAN SESUAI DPPL HALAMAN 11 (FR-13)
    // ==========================================
    public Optional<Pengguna> getProfil(Integer idPengguna) {
        return penggunaRepository.findById(idPengguna);
    }

    public Pengguna updateProfil(Integer idPengguna, String noTelepon, String programStudi) {
        return penggunaRepository.findById(idPengguna).map(user -> {
            if (noTelepon != null) user.setNoTelepon(noTelepon);
            if (programStudi != null) user.setProgramStudi(programStudi);
            return penggunaRepository.save(user);
        }).orElse(null);
    }
}
