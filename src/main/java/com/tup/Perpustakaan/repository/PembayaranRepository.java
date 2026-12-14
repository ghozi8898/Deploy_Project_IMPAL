package com.tup.Perpustakaan.repository;

import com.tup.Perpustakaan.model.Pembayaran;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PembayaranRepository extends JpaRepository<Pembayaran, Integer> {
    List<Pembayaran> findAllByOrderByWaktuBayarDescIdPembayaranDesc();
    List<Pembayaran> findByAnggotaIdPenggunaOrderByWaktuBayarDescIdPembayaranDesc(Integer idPengguna);
    List<Pembayaran> findByWaktuBayarBetweenOrderByWaktuBayarAsc(LocalDateTime awal, LocalDateTime akhir);
    List<Pembayaran> findByAnggotaIdPenggunaAndStatus(Integer idPengguna, String status);
    boolean existsByNoStruk(String noStruk);
    long countByWaktuBayarBetween(LocalDateTime awal, LocalDateTime akhir);
}
