package com.tup.Perpustakaan.service;

import com.tup.Perpustakaan.model.Buku;
import com.tup.Perpustakaan.model.DetailPeminjaman;
import com.tup.Perpustakaan.model.Peminjaman;
import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.repository.BukuRepository;
import com.tup.Perpustakaan.repository.DetailPeminjamanRepository;
import com.tup.Perpustakaan.repository.PeminjamanRepository;
import com.tup.Perpustakaan.repository.PenggunaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class PeminjamanService {

    /** Lama pinjam maksimal. Lewat dari ini dihitung terlambat dan kena denda. */
    public static final int MAKS_HARI_PINJAM = 7;

    private final PeminjamanRepository peminjamanRepository;
    private final DetailPeminjamanRepository detailPeminjamanRepository;
    private final PenggunaRepository penggunaRepository;
    private final BukuRepository bukuRepository;

    @Autowired
    public PeminjamanService(PeminjamanRepository peminjamanRepository,
                             DetailPeminjamanRepository detailPeminjamanRepository,
                             PenggunaRepository penggunaRepository,
                             BukuRepository bukuRepository) {
        this.peminjamanRepository = peminjamanRepository;
        this.detailPeminjamanRepository = detailPeminjamanRepository;
        this.penggunaRepository = penggunaRepository;
        this.bukuRepository = bukuRepository;
    }

    public List<Peminjaman> daftarSemua() {
        return peminjamanRepository.findAllByOrderByTglPinjamDescIdPeminjamanDesc();
    }

    public List<Peminjaman> daftarBerdasarkanPeminjam(Integer idPeminjam) {
        if (idPeminjam == null) return Collections.emptyList();
        return peminjamanRepository.findByPeminjamIdPenggunaOrderByTglPinjamDescIdPeminjamanDesc(idPeminjam);
    }

    public Optional<Peminjaman> findById(Integer id) {
        if (id == null) return Optional.empty();
        return peminjamanRepository.findById(id);
    }

    public Optional<DetailPeminjaman> findDetailById(Integer idDetail) {
        if (idDetail == null) return Optional.empty();
        return detailPeminjamanRepository.findById(idDetail);
    }

    public boolean validasiKuota(Integer idPengguna, int jumlahBukuBaru) {
        long sedangDipinjam = detailPeminjamanRepository.countByPeminjamanPeminjamIdPenggunaAndStatus(idPengguna, "DIPINJAM");
        return (sedangDipinjam + jumlahBukuBaru) <= 3;
    }

    @Transactional
    public Peminjaman prosesTambahPeminjaman(Integer idPeminjam,
                                             Integer idAdmin,
                                             List<String> kodeBukuList,
                                             LocalDate tglPinjam,
                                             LocalDate tglJatuhTempo) {
        if (idPeminjam == null) {
            throw new IllegalArgumentException("Peminjam wajib dipilih!");
        }

        Pengguna peminjam = penggunaRepository.findById(idPeminjam)
                .orElseThrow(() -> new IllegalArgumentException("Data peminjam tidak ditemukan!"));

        if (!"AKTIF".equalsIgnoreCase(peminjam.getStatus())) {
            throw new IllegalArgumentException("Akun peminjam '" + peminjam.getNama() + "' berstatus NONAKTIF dan tidak dapat melakukan transaksi!");
        }

        // Aturan lanjutan pembayaran denda: peminjaman baru baru boleh setelah denda dibayar (QRIS di halaman Peminjaman).
        int hariDendaBelumDibayar = 0;
        for (DetailPeminjaman d : detailPeminjamanRepository.findByPeminjamanPeminjamIdPengguna(idPeminjam)) {
            hariDendaBelumDibayar += d.sisaHariDenda();
        }
        if (hariDendaBelumDibayar > 0) {
            throw new IllegalArgumentException("'" + peminjam.getNama() + "' masih punya denda keterlambatan yang belum dibayar ("
                    + hariDendaBelumDibayar + " hari). Bayar dulu lewat QRIS di halaman Peminjaman.");
        }

        Pengguna admin = null;
        if (idAdmin != null) {
            admin = penggunaRepository.findById(idAdmin).orElse(null);
        }
        if (admin == null) {
            // Fallback cari admin pertama yang ada
            List<Pengguna> admins = penggunaRepository.findByPeran("ADMIN");
            if (!admins.isEmpty()) {
                admin = admins.get(0);
            } else {
                admin = peminjam;
            }
        }

        if (kodeBukuList == null || kodeBukuList.isEmpty()) {
            throw new IllegalArgumentException("Pilih minimal 1 buku untuk dipinjam!");
        }

        // Hapus duplikasi jika ada
        List<String> cleanedList = new ArrayList<>();
        for (String kb : kodeBukuList) {
            if (kb != null && !kb.trim().isEmpty() && !cleanedList.contains(kb.trim())) {
                cleanedList.add(kb.trim());
            }
        }

        if (cleanedList.isEmpty()) {
            throw new IllegalArgumentException("Pilih minimal 1 buku yang valid!");
        }

        if (cleanedList.size() > 3) {
            throw new IllegalArgumentException("Dalam satu transaksi peminjaman hanya diperbolehkan maksimal 3 buku (Aturan BR-01)!");
        }

        // Validasi kuota pinjaman aktif peminjam (BR-02: Total maks 3 buku aktif)
        long bukuSedangDipinjam = detailPeminjamanRepository.countByPeminjamanPeminjamIdPenggunaAndStatus(idPeminjam, "DIPINJAM");
        if ((bukuSedangDipinjam + cleanedList.size()) > 3) {
            throw new IllegalArgumentException("Batas maksimal adalah 3 buku aktif per pengguna. Saat ini '" +
                    peminjam.getNama() + "' sedang meminjam " + bukuSedangDipinjam +
                    " buku. Maksimal buku yang dapat ditambahkan sekarang adalah " + (3 - bukuSedangDipinjam) + " buku!");
        }

        if (tglPinjam == null) {
            tglPinjam = LocalDate.now();
        }
        if (tglJatuhTempo == null) {
            tglJatuhTempo = tglPinjam.plusDays(7);
        }
        if (tglJatuhTempo.isBefore(tglPinjam)) {
            throw new IllegalArgumentException("Tanggal jatuh tempo tidak boleh sebelum tanggal pinjam!");
        }
        if (tglJatuhTempo.isAfter(tglPinjam.plusDays(MAKS_HARI_PINJAM))) {
            throw new IllegalArgumentException("Lama peminjaman maksimal " + MAKS_HARI_PINJAM
                    + " hari. Jatuh tempo paling lambat " + tglPinjam.plusDays(MAKS_HARI_PINJAM) + ". Lewat dari itu dihitung terlambat dan kena denda.");
        }

        // Validasi setiap buku: harus ada di database, statusData AKTIF, dan statusKetersediaan TERSEDIA
        List<Buku> bukuEntities = new ArrayList<>();
        for (String kode : cleanedList) {
            Buku b = bukuRepository.findById(kode)
                    .orElseThrow(() -> new IllegalArgumentException("Buku dengan kode '" + kode + "' tidak ditemukan!"));

            if (!"AKTIF".equalsIgnoreCase(b.getStatusData())) {
                throw new IllegalArgumentException("Buku '" + b.getJudul() + "' (" + kode + ") berstatus NONAKTIF dan tidak dapat dipinjam!");
            }

            if (!"TERSEDIA".equalsIgnoreCase(b.getStatusKetersediaan())) {
                throw new IllegalArgumentException("Buku '" + b.getJudul() + "' (" + kode + ") sedang DIPINJAM dan belum tersedia!");
            }
            bukuEntities.add(b);
        }

        // Generate Kode Transaksi unik
        String tglStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String kodeTransaksi = "TRX-" + tglStr + "-" + String.format("%04d", (int)(Math.random() * 9000) + 1000);

        // Buat objek Peminjaman
        Peminjaman peminjaman = new Peminjaman();
        peminjaman.setKodeTransaksi(kodeTransaksi);
        peminjaman.setPeminjam(peminjam);
        peminjaman.setAdmin(admin);
        peminjaman.setTglPinjam(tglPinjam);
        peminjaman.setTglJatuhTempo(tglJatuhTempo);
        peminjaman.setStatus("BERJALAN");

        Peminjaman savedPeminjaman = peminjamanRepository.save(peminjaman);

        // Buat Detail Peminjaman & ubah status buku menjadi DIPINJAM
        for (Buku b : bukuEntities) {
            DetailPeminjaman detail = new DetailPeminjaman();
            detail.setPeminjaman(savedPeminjaman);
            detail.setBuku(b);
            detail.setStatus("DIPINJAM");
            detail.setHariTerlambat(0);
            detail.setTglKembali(null);
            detailPeminjamanRepository.save(detail);

            // Update status ketersediaan buku
            b.setStatusKetersediaan("DIPINJAM");
            bukuRepository.save(b);
        }

        return savedPeminjaman;
    }

    @Transactional
    public void kembalikanBuku(Integer idDetail) {
        DetailPeminjaman detail = detailPeminjamanRepository.findById(idDetail)
                .orElseThrow(() -> new IllegalArgumentException("Detail peminjaman tidak ditemukan!"));

        if ("DIKEMBALIKAN".equalsIgnoreCase(detail.getStatus())) {
            return; // sudah dikembalikan sebelumnya
        }

        LocalDate today = LocalDate.now();
        detail.setTglKembali(today);
        detail.setStatus("DIKEMBALIKAN");

        Peminjaman peminjaman = detail.getPeminjaman();
        if (peminjaman != null && peminjaman.getTglJatuhTempo() != null) {
            if (today.isAfter(peminjaman.getTglJatuhTempo())) {
                long telat = ChronoUnit.DAYS.between(peminjaman.getTglJatuhTempo(), today);
                detail.setHariTerlambat((int) telat);
            } else {
                detail.setHariTerlambat(0);
            }
        }
        detailPeminjamanRepository.save(detail);

        // Kembalikan status buku menjadi TERSEDIA
        Buku buku = detail.getBuku();
        if (buku != null) {
            buku.setStatusKetersediaan("TERSEDIA");
            bukuRepository.save(buku);
        }

        // Cek apakah seluruh detail pada transaksi ini sudah dikembalikan
        if (peminjaman != null) {
            List<DetailPeminjaman> allDetails = detailPeminjamanRepository.findByPeminjamanIdPeminjaman(peminjaman.getIdPeminjaman());
            boolean semuaKembali = allDetails.stream().allMatch(d -> "DIKEMBALIKAN".equalsIgnoreCase(d.getStatus()));
            if (semuaKembali) {
                peminjaman.setStatus("SELESAI");
                peminjamanRepository.save(peminjaman);
            }
        }
    }

    @Transactional
    public void kembalikanSemuaBuku(Integer idPeminjaman) {
        Peminjaman peminjaman = peminjamanRepository.findById(idPeminjaman)
                .orElseThrow(() -> new IllegalArgumentException("Data peminjaman tidak ditemukan!"));

        List<DetailPeminjaman> details = detailPeminjamanRepository.findByPeminjamanIdPeminjaman(idPeminjaman);
        LocalDate today = LocalDate.now();

        for (DetailPeminjaman detail : details) {
            if ("DIPINJAM".equalsIgnoreCase(detail.getStatus())) {
                detail.setTglKembali(today);
                detail.setStatus("DIKEMBALIKAN");
                if (peminjaman.getTglJatuhTempo() != null && today.isAfter(peminjaman.getTglJatuhTempo())) {
                    long telat = ChronoUnit.DAYS.between(peminjaman.getTglJatuhTempo(), today);
                    detail.setHariTerlambat((int) telat);
                } else {
                    detail.setHariTerlambat(0);
                }
                detailPeminjamanRepository.save(detail);

                Buku b = detail.getBuku();
                if (b != null) {
                    b.setStatusKetersediaan("TERSEDIA");
                    bukuRepository.save(b);
                }
            }
        }

        peminjaman.setStatus("SELESAI");
        peminjamanRepository.save(peminjaman);
    }

    @Transactional
    public void updatePeminjaman(Integer idPeminjaman, LocalDate tglJatuhTempo, String status) {
        Peminjaman peminjaman = peminjamanRepository.findById(idPeminjaman)
                .orElseThrow(() -> new IllegalArgumentException("Data peminjaman tidak ditemukan!"));

        if (tglJatuhTempo != null) {
            if (peminjaman.getTglPinjam() != null && tglJatuhTempo.isBefore(peminjaman.getTglPinjam())) {
                throw new IllegalArgumentException("Tanggal jatuh tempo tidak boleh sebelum tanggal pinjam!");
            }
            // Batas 7 hari hanya diperiksa kalau tanggalnya memang diubah, supaya data lama tetap bisa diedit statusnya.
            boolean berubah = !tglJatuhTempo.equals(peminjaman.getTglJatuhTempo());
            if (berubah && peminjaman.getTglPinjam() != null
                    && tglJatuhTempo.isAfter(peminjaman.getTglPinjam().plusDays(MAKS_HARI_PINJAM))) {
                throw new IllegalArgumentException("Lama peminjaman maksimal " + MAKS_HARI_PINJAM
                        + " hari. Jatuh tempo paling lambat " + peminjaman.getTglPinjam().plusDays(MAKS_HARI_PINJAM) + ".");
            }
            peminjaman.setTglJatuhTempo(tglJatuhTempo);
        }

        if (status != null && !status.isBlank()) {
            String newStatus = status.trim().toUpperCase();
            if ("SELESAI".equals(newStatus) && !"SELESAI".equalsIgnoreCase(peminjaman.getStatus())) {
                // Selesaikan semua buku
                kembalikanSemuaBuku(idPeminjaman);
                return;
            } else {
                peminjaman.setStatus(newStatus);
            }
        }

        peminjamanRepository.save(peminjaman);
    }

    @Transactional
    public void hapusPeminjaman(Integer idPeminjaman) {
        Peminjaman peminjaman = peminjamanRepository.findById(idPeminjaman)
                .orElseThrow(() -> new IllegalArgumentException("Data peminjaman tidak ditemukan!"));

        List<DetailPeminjaman> details = detailPeminjamanRepository.findByPeminjamanIdPeminjaman(idPeminjaman);
        for (DetailPeminjaman d : details) {
            // Jika buku masih berstatus DIPINJAM, kembalikan ketersediaannya
            if ("DIPINJAM".equalsIgnoreCase(d.getStatus())) {
                Buku b = d.getBuku();
                if (b != null) {
                    b.setStatusKetersediaan("TERSEDIA");
                    bukuRepository.save(b);
                }
            }
            detailPeminjamanRepository.delete(d);
        }

        peminjamanRepository.delete(peminjaman);
    }

    public Peminjaman buatPeminjaman(Peminjaman peminjaman) {
        peminjaman.buatTransaksi();
        return peminjamanRepository.save(peminjaman);
    }

    public void prosesPengembalian(Integer idDetail, LocalDate tglKembali) {
        kembalikanBuku(idDetail);
    }

    public int hitungTerlambat(Integer idDetail) {
        return detailPeminjamanRepository.findById(idDetail)
                .map(DetailPeminjaman::getHariTerlambat)
                .orElse(0);
    }
}
