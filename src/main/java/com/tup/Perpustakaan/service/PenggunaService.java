package com.tup.Perpustakaan.service;

import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.repository.PeminjamanRepository;
import com.tup.Perpustakaan.repository.PenggunaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PenggunaService {

    private final PenggunaRepository penggunaRepository;
    private final PeminjamanRepository peminjamanRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public PenggunaService(PenggunaRepository penggunaRepository,
                           PeminjamanRepository peminjamanRepository,
                           PasswordEncoder passwordEncoder) {
        this.penggunaRepository = penggunaRepository;
        this.peminjamanRepository = peminjamanRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Pengguna> daftarSemua() {
        return penggunaRepository.findAll();
    }

    public Optional<Pengguna> findById(Integer id) {
        if (id == null) return Optional.empty();
        return penggunaRepository.findById(id);
    }

    public List<Pengguna> daftarPenggunaAktif() {
        return penggunaRepository.findByStatus("AKTIF");
    }

    /**
     * Otentikasi pengguna berdasarkan email atau NIM serta kata sandi.
     */
    public Pengguna authenticate(String identifier, String password) throws Exception {
        if (identifier == null || identifier.trim().isEmpty()) {
            throw new IllegalArgumentException("Email atau NIM wajib diisi!");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Kata sandi wajib diisi!");
        }

        String trimmedId = identifier.trim();

        // Cari berdasarkan email terlebih dahulu, atau berdasarkan NIM
        Optional<Pengguna> optionalPengguna = penggunaRepository.findByEmail(trimmedId);
        if (optionalPengguna.isEmpty()) {
            optionalPengguna = penggunaRepository.findByNim(trimmedId);
        }

        if (optionalPengguna.isEmpty()) {
            throw new Exception("Akun dengan Email/NIM tersebut tidak ditemukan!");
        }

        Pengguna pengguna = optionalPengguna.get();

        // Cek status akun
        if ("NONAKTIF".equalsIgnoreCase(pengguna.getStatus())) {
            throw new Exception("Akun Anda berstatus nonaktif. Silakan hubungi admin perpustakaan!");
        }

        // Verifikasi kata sandi
        if (pengguna.getPassword() == null || !passwordEncoder.matches(password, pengguna.getPassword())) {
            throw new Exception("Kata sandi yang Anda masukkan salah!");
        }

        return pengguna;
    }

    @Transactional
    public Pengguna tambahPengguna(Pengguna pengguna) {
        if (pengguna.getNama() == null || pengguna.getNama().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap wajib diisi!");
        }
        pengguna.setNama(pengguna.getNama().trim());

        if (pengguna.getEmail() == null || pengguna.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Alamat email wajib diisi!");
        }
        String emailTrimmed = pengguna.getEmail().trim().toLowerCase();
        if (penggunaRepository.existsByEmail(emailTrimmed)) {
            throw new IllegalArgumentException("Email '" + emailTrimmed + "' sudah terdaftar pada akun lain!");
        }
        pengguna.setEmail(emailTrimmed);

        if (pengguna.getNim() != null && !pengguna.getNim().trim().isEmpty()) {
            String nimTrimmed = pengguna.getNim().trim();
            if (penggunaRepository.existsByNim(nimTrimmed)) {
                throw new IllegalArgumentException("NIM '" + nimTrimmed + "' sudah digunakan oleh akun lain!");
            }
            pengguna.setNim(nimTrimmed);
        } else {
            pengguna.setNim(null);
        }

        if (pengguna.getPassword() == null || pengguna.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Kata sandi wajib diisi!");
        }
        if (pengguna.getPassword().trim().length() < 4) {
            throw new IllegalArgumentException("Kata sandi minimal 4 karakter!");
        }
        pengguna.setPassword(passwordEncoder.encode(pengguna.getPassword().trim()));

        if (pengguna.getPeran() == null || pengguna.getPeran().isBlank()) {
            pengguna.setPeran("USER");
        } else {
            pengguna.setPeran(pengguna.getPeran().trim().toUpperCase());
        }

        if (pengguna.getStatus() == null || pengguna.getStatus().isBlank()) {
            pengguna.setStatus("AKTIF");
        } else {
            pengguna.setStatus(pengguna.getStatus().trim().toUpperCase());
        }

        return penggunaRepository.save(pengguna);
    }

    @Transactional
    public Pengguna updatePengguna(Integer id, Pengguna dataBaru) {
        Pengguna existing = penggunaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Data pengguna dengan ID " + id + " tidak ditemukan!"));

        if (dataBaru.getNama() == null || dataBaru.getNama().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap wajib diisi!");
        }
        existing.setNama(dataBaru.getNama().trim());

        if (dataBaru.getEmail() == null || dataBaru.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email wajib diisi!");
        }
        String newEmail = dataBaru.getEmail().trim().toLowerCase();
        if (!newEmail.equalsIgnoreCase(existing.getEmail())) {
            if (penggunaRepository.existsByEmail(newEmail)) {
                throw new IllegalArgumentException("Email '" + newEmail + "' sudah digunakan oleh akun lain!");
            }
            existing.setEmail(newEmail);
        }

        if (dataBaru.getNim() != null && !dataBaru.getNim().trim().isEmpty()) {
            String newNim = dataBaru.getNim().trim();
            if (!newNim.equalsIgnoreCase(existing.getNim())) {
                if (penggunaRepository.existsByNim(newNim)) {
                    throw new IllegalArgumentException("NIM '" + newNim + "' sudah digunakan oleh akun lain!");
                }
                existing.setNim(newNim);
            }
        } else {
            existing.setNim(null);
        }

        existing.setNoTelepon(dataBaru.getNoTelepon() != null ? dataBaru.getNoTelepon().trim() : null);
        existing.setProgramStudi(dataBaru.getProgramStudi() != null ? dataBaru.getProgramStudi().trim() : null);

        if (dataBaru.getPeran() != null && !dataBaru.getPeran().isBlank()) {
            existing.setPeran(dataBaru.getPeran().trim().toUpperCase());
        }

        if (dataBaru.getStatus() != null && !dataBaru.getStatus().isBlank()) {
            existing.setStatus(dataBaru.getStatus().trim().toUpperCase());
        }

        // Jika password diisi, update password
        if (dataBaru.getPassword() != null && !dataBaru.getPassword().trim().isEmpty()) {
            if (dataBaru.getPassword().trim().length() < 4) {
                throw new IllegalArgumentException("Kata sandi minimal 4 karakter!");
            }
            existing.setPassword(passwordEncoder.encode(dataBaru.getPassword().trim()));
        }

        return penggunaRepository.save(existing);
    }

    @Transactional
    public String hapusPengguna(Integer idPengguna, Integer currentLoggedInUserId) {
        if (idPengguna == null) {
            throw new IllegalArgumentException("ID pengguna tidak valid!");
        }

        if (currentLoggedInUserId != null && currentLoggedInUserId.equals(idPengguna)) {
            throw new IllegalStateException("Anda tidak dapat menghapus akun Anda sendiri yang sedang aktif digunakan!");
        }

        Pengguna pengguna = penggunaRepository.findById(idPengguna)
                .orElseThrow(() -> new IllegalArgumentException("Pengguna tidak ditemukan!"));

        // Cek apakah ada pinjaman berstatus BERJALAN
        boolean adaPinjamanAktif = peminjamanRepository.existsByPeminjamIdPenggunaAndStatus(idPengguna, "BERJALAN");
        if (adaPinjamanAktif) {
            throw new IllegalStateException("Pengguna '" + pengguna.getNama() + "' masih memiliki transaksi peminjaman aktif yang belum dikembalikan! Harap selesaikan peminjaman terlebih dahulu.");
        }

        // Cek apakah memiliki histori transaksi (sebagai peminjam atau sebagai admin)
        boolean punyaHistoriPinjam = peminjamanRepository.existsByPeminjamIdPengguna(idPengguna);
        boolean punyaHistoriAdmin = peminjamanRepository.existsByAdminIdPengguna(idPengguna);

        if (punyaHistoriPinjam || punyaHistoriAdmin) {
            // Soft delete untuk menjaga integritas foreign key
            pengguna.setStatus("NONAKTIF");
            penggunaRepository.save(pengguna);
            return "Pengguna memiliki riwayat transaksi peminjaman di database. Status akun berhasil diubah menjadi NONAKTIF.";
        } else {
            penggunaRepository.delete(pengguna);
            return "Pengguna '" + pengguna.getNama() + "' berhasil dihapus permanen dari database.";
        }
    }

    public Optional<Pengguna> findByEmail(String email) {
        return penggunaRepository.findByEmail(email);
    }

    public Optional<Pengguna> findByNim(String nim) {
        return penggunaRepository.findByNim(nim);
    }

    @Transactional
    public Pengguna save(Pengguna pengguna) {
        // Preserve the stored password when an edit form leaves it blank.
        if (pengguna.getIdPengguna() != null
                && (pengguna.getPassword() == null || pengguna.getPassword().isBlank())) {
            penggunaRepository.findById(pengguna.getIdPengguna())
                    .ifPresent(existing -> pengguna.setPassword(existing.getPassword()));
        }

        // Encode new/changed raw passwords, but never hash an existing BCrypt value twice.
        String storedPassword = pengguna.getPassword();
        if (storedPassword != null && !storedPassword.isBlank() && !isBcryptHash(storedPassword)) {
            pengguna.setPassword(passwordEncoder.encode(storedPassword.trim()));
        }
        return penggunaRepository.save(pengguna);
    }

    private boolean isBcryptHash(String value) {
        return value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$");
    }
}
