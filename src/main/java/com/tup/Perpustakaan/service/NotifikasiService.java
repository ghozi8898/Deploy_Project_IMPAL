package com.tup.Perpustakaan.service;

import com.tup.Perpustakaan.model.DetailPeminjaman;
import com.tup.Perpustakaan.model.Notifikasi;
import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.repository.DetailPeminjamanRepository;
import com.tup.Perpustakaan.repository.NotifikasiRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Notifikasi keterlambatan (SKPL FR-10, BR-08).
 * Setiap detail yang terlambat hanya memiliki satu notifikasi (UQ id_detail)
 * yang diperbarui setiap hari, bukan dibuat berulang.
 */
@Service
public class NotifikasiService {

    private final NotifikasiRepository notifikasiRepository;
    private final DetailPeminjamanRepository detailPeminjamanRepository;

    @Autowired
    public NotifikasiService(NotifikasiRepository notifikasiRepository,
                             DetailPeminjamanRepository detailPeminjamanRepository) {
        this.notifikasiRepository = notifikasiRepository;
        this.detailPeminjamanRepository = detailPeminjamanRepository;
    }

    /** Dipanggil scheduler setiap hari pukul 00.00 (DPPL 2.2). */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void periksaKeterlambatan() {
        periksaKeterlambatanPada(LocalDate.now());
    }

    @Transactional
    public void periksaKeterlambatanPada(LocalDate hariIni) {
        for (DetailPeminjaman detail : detailPeminjamanRepository.findByStatus("DIPINJAM")) {
            LocalDate jatuhTempo = detail.getPeminjaman().getTglJatuhTempo();
            if (jatuhTempo == null || !jatuhTempo.isBefore(hariIni)) {
                continue;
            }
            long hariTerlambat = ChronoUnit.DAYS.between(jatuhTempo, hariIni);
            Pengguna peminjam = detail.getPeminjaman().getPeminjam();
            String judul = detail.getBuku() != null ? detail.getBuku().getJudul() : "-";

            Notifikasi notifikasi = notifikasiRepository
                    .findByDetailPeminjamanIdDetail(detail.getIdDetail())
                    .orElseGet(Notifikasi::new);
            notifikasi.setPengguna(peminjam);
            notifikasi.setDetailPeminjaman(detail);
            notifikasi.setPesan("Buku \"" + judul + "\" terlambat " + hariTerlambat + " hari. Segera kembalikan ke perpustakaan.");
            notifikasi.setTglKirim(LocalDateTime.now());
            notifikasi.setStatusBaca(false);
            notifikasiRepository.save(notifikasi);
        }
    }

    public void upsertNotifikasi(Notifikasi notifikasi) {
        notifikasiRepository.save(notifikasi);
    }

    public List<Notifikasi> getNotifikasiPengguna(Integer idPengguna) {
        return notifikasiRepository.findByPenggunaIdPengguna(idPengguna);
    }

    @Transactional
    public void tandaiDibaca(Integer idNotifikasi, Integer idPengguna) {
        Optional<Notifikasi> opt = notifikasiRepository.findById(idNotifikasi);
        opt.filter(n -> n.getPengguna() != null && n.getPengguna().getIdPengguna().equals(idPengguna))
           .ifPresent(n -> {
               n.setStatusBaca(true);
               notifikasiRepository.save(n);
           });
    }
}
