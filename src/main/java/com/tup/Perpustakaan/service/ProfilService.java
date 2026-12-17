package com.tup.Perpustakaan.service;

import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.repository.PenggunaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ProfilService {

    private final PenggunaRepository penggunaRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public ProfilService(PenggunaRepository penggunaRepository, PasswordEncoder passwordEncoder) {
        this.penggunaRepository = penggunaRepository;
        this.passwordEncoder = passwordEncoder;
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

    /**
     * Ganti email akun. Email dipakai untuk login, jadi kata sandi saat ini wajib dan email baru harus unik.
     * Melempar IllegalArgumentException dengan pesan yang siap ditampilkan.
     */
    public Pengguna ubahEmail(Integer idPengguna, String emailBaru, String kataSandiSaatIni) {
        Pengguna user = penggunaRepository.findById(idPengguna)
                .orElseThrow(() -> new IllegalArgumentException("Akun tidak ditemukan."));
        String baru = emailBaru == null ? "" : emailBaru.trim().toLowerCase();
        if (!baru.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || baru.length() > 100) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }
        if (baru.equalsIgnoreCase(user.getEmail())) {
            throw new IllegalArgumentException("Email baru sama dengan email yang terdaftar sekarang.");
        }
        if (kataSandiSaatIni == null || kataSandiSaatIni.isBlank()
                || user.getPassword() == null
                || !passwordEncoder.matches(kataSandiSaatIni.trim(), user.getPassword())) {
            throw new IllegalArgumentException("Kata sandi saat ini salah, email belum diganti.");
        }
        if (penggunaRepository.existsByEmail(baru)) {
            throw new IllegalArgumentException("Email itu sudah dipakai akun lain.");
        }
        user.setEmail(baru);
        return penggunaRepository.save(user);
    }
}
