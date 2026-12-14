package com.tup.Perpustakaan.repository;

import com.tup.Perpustakaan.model.DetailPeminjaman;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetailPeminjamanRepository extends JpaRepository<DetailPeminjaman, Integer> {
    List<DetailPeminjaman> findByPeminjamanIdPeminjaman(Integer idPeminjaman);
    List<DetailPeminjaman> findByStatus(String status);
    List<DetailPeminjaman> findByBukuKodeBuku(String kodeBuku);
    boolean existsByBukuKodeBukuAndStatus(String kodeBuku, String status);
    boolean existsByBukuKodeBuku(String kodeBuku);
    long countByPeminjamanPeminjamIdPenggunaAndStatus(Integer idPengguna, String status);
    List<DetailPeminjaman> findByPeminjamanPeminjamIdPengguna(Integer idPengguna);
}
