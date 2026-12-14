package com.tup.Perpustakaan.repository;

import com.tup.Perpustakaan.model.Buku;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BukuRepository extends JpaRepository<Buku, String> {
    List<Buku> findByStatusKetersediaan(String statusKetersediaan);
    List<Buku> findByStatusKetersediaanAndStatusData(String statusKetersediaan, String statusData);
    List<Buku> findByJudulContainingIgnoreCase(String keyword);
    boolean existsByKodeBuku(String kodeBuku);
    long countByStatusKetersediaan(String statusKetersediaan);
    long countByStatusData(String statusData);
    long countByKategoriIdKategori(Integer idKategori);
    List<Buku> findByTampilTerpopulerTrue();
    List<Buku> findByTampilTerbaruTrue();
}
