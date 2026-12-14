package com.tup.Perpustakaan.repository;

import com.tup.Perpustakaan.model.Notifikasi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotifikasiRepository extends JpaRepository<Notifikasi, Integer> {
    Optional<Notifikasi> findByDetailPeminjamanIdDetail(Integer idDetail);
    List<Notifikasi> findByPenggunaIdPengguna(Integer idPengguna);
    List<Notifikasi> findByPenggunaIdPenggunaAndStatusBaca(Integer idPengguna, Boolean statusBaca);
}
