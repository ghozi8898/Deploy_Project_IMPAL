package com.tup.Perpustakaan.repository;

import com.tup.Perpustakaan.model.LayananBiaya;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LayananBiayaRepository extends JpaRepository<LayananBiaya, String> {
    List<LayananBiaya> findByStatusOrderByKodeLayananAsc(String status);
}
