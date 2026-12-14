package com.tup.Perpustakaan.repository;

import com.tup.Perpustakaan.model.Peminjaman;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PeminjamanRepository extends JpaRepository<Peminjaman, Integer> {
    List<Peminjaman> findByPeminjamIdPengguna(Integer idPengguna);
    List<Peminjaman> findByPeminjamIdPenggunaOrderByTglPinjamDescIdPeminjamanDesc(Integer idPengguna);
    List<Peminjaman> findByStatus(String status);
    List<Peminjaman> findAllByOrderByTglPinjamDescIdPeminjamanDesc();
    boolean existsByPeminjamIdPenggunaAndStatus(Integer idPengguna, String status);
    boolean existsByPeminjamIdPengguna(Integer idPengguna);
    boolean existsByAdminIdPengguna(Integer idPengguna);
    long countByStatus(String status);
    long countByPeminjamIdPengguna(Integer idPengguna);
    long countByPeminjamIdPenggunaAndStatus(Integer idPengguna, String status);
}
