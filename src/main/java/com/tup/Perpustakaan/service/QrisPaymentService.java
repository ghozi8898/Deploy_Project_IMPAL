package com.tup.Perpustakaan.service;

import com.tup.Perpustakaan.model.DetailPembayaran;
import com.tup.Perpustakaan.model.DetailPeminjaman;
import com.tup.Perpustakaan.model.Pembayaran;
import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.repository.DetailPeminjamanRepository;
import com.tup.Perpustakaan.repository.PembayaranRepository;
import com.tup.Perpustakaan.repository.PenggunaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pembayaran denda lewat QRIS (simulasi) oleh mahasiswa dari halaman Peminjaman.
 *
 * Alur: checkout membuat transaksi PENDING, mahasiswa menekan "Simulasikan Pembayaran",
 * MockQrisService mengembalikan respons berhasil, status menjadi PAID, lalu denda pada
 * peminjaman ditandai lunas sehingga peminjam boleh meminjam lagi.
 */
@Service
public class QrisPaymentService {

    public static final int MENIT_KADALUARSA = 15;

    private final KasirService kasirService;
    private final MockQrisService mockQrisService;
    private final PembayaranRepository pembayaranRepository;
    private final DetailPeminjamanRepository detailPeminjamanRepository;
    private final PenggunaRepository penggunaRepository;

    @Autowired
    public QrisPaymentService(KasirService kasirService,
                              MockQrisService mockQrisService,
                              PembayaranRepository pembayaranRepository,
                              DetailPeminjamanRepository detailPeminjamanRepository,
                              PenggunaRepository penggunaRepository) {
        this.kasirService = kasirService;
        this.mockQrisService = mockQrisService;
        this.pembayaranRepository = pembayaranRepository;
        this.detailPeminjamanRepository = detailPeminjamanRepository;
        this.penggunaRepository = penggunaRepository;
    }

    /** Langkah 1: checkout. Membuat transaksi PENDING dari denda yang dipilih mahasiswa. */
    @Transactional
    public Pembayaran checkout(Integer idAnggota, List<Integer> idDetailDipilih) {
        Pengguna anggota = penggunaRepository.findById(idAnggota)
                .orElseThrow(() -> new IllegalArgumentException("Akun tidak ditemukan."));
        if (idDetailDipilih == null || idDetailDipilih.isEmpty()) {
            throw new IllegalArgumentException("Pilih minimal satu denda yang mau dibayar.");
        }
        if (pendingAktif(idAnggota).isPresent()) {
            throw new IllegalArgumentException("Masih ada pembayaran QRIS yang menunggu. Selesaikan atau batalkan dulu.");
        }

        long tarif = kasirService.tarifDenda();
        Pembayaran p = new Pembayaran();
        long subtotal = 0L;
        List<Integer> sudah = new ArrayList<>();
        for (KasirService.TagihanDenda t : kasirService.tagihanTertunda(idAnggota)) {
            if (!idDetailDipilih.contains(t.getIdDetail()) || sudah.contains(t.getIdDetail())) {
                continue;
            }
            sudah.add(t.getIdDetail());
            DetailPembayaran dp = new DetailPembayaran(t.getKodeBuku(), "Denda terlambat: " + t.getJudul(),
                    "DENDA", "hari", tarif, t.getHari());
            dp.setIdDetailPeminjaman(t.getIdDetail());
            p.tambahDetail(dp);
            subtotal += dp.getSubtotal();
        }
        if (sudah.size() != idDetailDipilih.size() || p.getDetailList().isEmpty()) {
            throw new IllegalArgumentException("Ada denda yang sudah dibayar atau bukan milikmu. Muat ulang halaman Peminjaman.");
        }

        LocalDateTime sekarang = LocalDateTime.now();
        p.setNoStruk(kasirService.buatNoStruk());
        p.setAnggota(anggota);
        p.setKasir(null);
        p.setWaktuBayar(sekarang);
        p.setWaktuKadaluarsa(sekarang.plusMinutes(MENIT_KADALUARSA));
        p.setMetode("QRIS");
        p.setStatus("PENDING");
        p.setSubtotal(subtotal);
        p.setDiskonPersen(0);
        p.setDiskonNominal(0L);
        p.setTotal(subtotal);
        p.setDibayar(0L);
        p.setKembalian(0L);
        return pembayaranRepository.save(p);
    }

    /** Transaksi PENDING milik anggota yang belum kedaluwarsa. Yang kedaluwarsa otomatis menjadi EXPIRED. */
    @Transactional
    public Optional<Pembayaran> pendingAktif(Integer idAnggota) {
        Pembayaran aktif = null;
        for (Pembayaran p : pembayaranRepository.findByAnggotaIdPenggunaAndStatus(idAnggota, "PENDING")) {
            if (kedaluwarsa(p)) {
                p.setStatus("EXPIRED");
                pembayaranRepository.save(p);
            } else if (aktif == null) {
                aktif = p;
            }
        }
        return Optional.ofNullable(aktif);
    }

    /** Langkah 3 sampai 6: simulasi scan, konfirmasi lewat MockQrisService, status PAID, denda lunas. */
    @Transactional
    public Pembayaran simulasiBayar(Integer idPembayaran, Integer idAnggota) {
        Pembayaran p = ambilMilik(idPembayaran, idAnggota);
        if (p.isPaid()) {
            return p; // sudah lunas, tidak diproses dua kali
        }
        if (!p.isPending()) {
            throw new IllegalArgumentException("Transaksi ini berstatus " + p.getStatus() + " dan tidak bisa dibayar. Buat tagihan baru dari halaman Peminjaman.");
        }
        if (kedaluwarsa(p)) {
            p.setStatus("EXPIRED");
            pembayaranRepository.save(p);
            throw new IllegalArgumentException("Waktu pembayaran habis (" + MENIT_KADALUARSA + " menit). Buat tagihan baru dari halaman Peminjaman.");
        }

        // Pastikan denda yang ditagihkan belum dibayar lewat jalur lain.
        List<DetailPeminjaman> dilunasi = new ArrayList<>();
        for (DetailPembayaran dp : p.getDetailList()) {
            if (dp.getIdDetailPeminjaman() == null) continue;
            DetailPeminjaman d = detailPeminjamanRepository.findById(dp.getIdDetailPeminjaman())
                    .orElseThrow(() -> new IllegalArgumentException("Data peminjaman untuk denda tidak ditemukan."));
            if (d.sisaHariDenda() < dp.getJumlah()) {
                p.setStatus("CANCELLED");
                pembayaranRepository.save(p);
                throw new IllegalArgumentException("Denda pada tagihan ini sudah dibayar. Tagihan dibatalkan.");
            }
            dilunasi.add(d);
        }

        MockQrisService.Respons respons = mockQrisService.konfirmasi(p.getNoStruk(), p.getTotal());
        if (!respons.isBerhasil()) {
            throw new IllegalArgumentException("Pembayaran ditolak gateway: " + respons.getPesan());
        }

        p.setStatus("PAID");
        p.setWaktuBayar(respons.getWaktu());
        p.setDibayar(p.getTotal());
        p.setKembalian(0L);
        p.setRefQris(respons.getReferensi());
        pembayaranRepository.save(p);

        for (DetailPembayaran dp : p.getDetailList()) {
            for (DetailPeminjaman d : dilunasi) {
                if (d.getIdDetail().equals(dp.getIdDetailPeminjaman())) {
                    d.setDendaDibayarHari(d.getDendaDibayarHari() + dp.getJumlah());
                    detailPeminjamanRepository.save(d);
                }
            }
        }
        return p;
    }

    @Transactional
    public void batalkan(Integer idPembayaran, Integer idAnggota) {
        Pembayaran p = ambilMilik(idPembayaran, idAnggota);
        if (!p.isPending()) {
            throw new IllegalArgumentException("Hanya transaksi yang menunggu pembayaran yang bisa dibatalkan.");
        }
        p.setStatus("CANCELLED");
        pembayaranRepository.save(p);
    }

    /** Sisa detik sebelum QR kedaluwarsa, 0 kalau sudah lewat atau bukan PENDING. */
    public long sisaDetik(Pembayaran p) {
        if (!p.isPending() || p.getWaktuKadaluarsa() == null) return 0L;
        long d = java.time.Duration.between(LocalDateTime.now(), p.getWaktuKadaluarsa()).getSeconds();
        return Math.max(0L, d);
    }

    private boolean kedaluwarsa(Pembayaran p) {
        return p.getWaktuKadaluarsa() != null && LocalDateTime.now().isAfter(p.getWaktuKadaluarsa());
    }

    private Pembayaran ambilMilik(Integer idPembayaran, Integer idAnggota) {
        Pembayaran p = pembayaranRepository.findById(idPembayaran)
                .orElseThrow(() -> new IllegalArgumentException("Transaksi tidak ditemukan."));
        if (p.getAnggota() == null || !p.getAnggota().getIdPengguna().equals(idAnggota)) {
            throw new IllegalArgumentException("Transaksi ini bukan milikmu.");
        }
        return p;
    }
}
