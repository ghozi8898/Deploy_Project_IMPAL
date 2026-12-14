package com.tup.Perpustakaan.repository;

import com.tup.Perpustakaan.model.LogAktivitas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LogAktivitasRepository extends JpaRepository<LogAktivitas, Integer> {
    List<LogAktivitas> findByPenggunaIdPengguna(Integer idPengguna);
}
