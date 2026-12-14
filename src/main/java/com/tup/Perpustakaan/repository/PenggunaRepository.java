package com.tup.Perpustakaan.repository;

import com.tup.Perpustakaan.model.Pengguna;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PenggunaRepository extends JpaRepository<Pengguna, Integer> {

    Optional<Pengguna> findByEmail(String email);

    Optional<Pengguna> findByNim(String nim);

    Optional<Pengguna> findByEmailAndPassword(String email, String password);

    boolean existsByEmail(String email);

    boolean existsByNim(String nim);

    List<Pengguna> findByStatus(String status);

    List<Pengguna> findByPeran(String peran);

    long countByPeran(String peran);

    long countByStatus(String status);
}
