package com.tup.Perpustakaan.repository;

import com.tup.Perpustakaan.model.Kategori;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface KategoriRepository extends JpaRepository<Kategori, Integer> {
    Optional<Kategori> findByNamaKategori(String namaKategori);
}
