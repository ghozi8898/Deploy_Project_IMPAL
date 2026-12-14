package com.tup.Perpustakaan.service;

import com.tup.Perpustakaan.model.LogAktivitas;
import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.repository.LogAktivitasRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LogAktivitasService {

    private final LogAktivitasRepository logAktivitasRepository;

    @Autowired
    public LogAktivitasService(LogAktivitasRepository logAktivitasRepository) {
        this.logAktivitasRepository = logAktivitasRepository;
    }

    public void catat(Pengguna pengguna, String aktivitas, String objek) {
        LogAktivitas log = new LogAktivitas(pengguna, aktivitas, objek);
        logAktivitasRepository.save(log);
    }

    public List<LogAktivitas> getLogByPengguna(Integer idPengguna) {
        return logAktivitasRepository.findByPenggunaIdPengguna(idPengguna);
    }
}
