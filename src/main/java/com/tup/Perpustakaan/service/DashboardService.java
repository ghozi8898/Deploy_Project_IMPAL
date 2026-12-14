package com.tup.Perpustakaan.service;

import com.tup.Perpustakaan.repository.BukuRepository;
import com.tup.Perpustakaan.repository.PeminjamanRepository;
import com.tup.Perpustakaan.repository.PenggunaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import com.tup.Perpustakaan.model.Buku;
import com.tup.Perpustakaan.repository.DetailPeminjamanRepository;

@Service
public class DashboardService {

    private final BukuRepository bukuRepository;
    private final PenggunaRepository penggunaRepository;
    private final PeminjamanRepository peminjamanRepository;
    private final DetailPeminjamanRepository detailPeminjamanRepository;

    @Autowired
    public DashboardService(BukuRepository bukuRepository,
                            PenggunaRepository penggunaRepository,
                            PeminjamanRepository peminjamanRepository,
                            DetailPeminjamanRepository detailPeminjamanRepository) {
        this.bukuRepository = bukuRepository;
        this.penggunaRepository = penggunaRepository;
        this.peminjamanRepository = peminjamanRepository;
        this.detailPeminjamanRepository = detailPeminjamanRepository;
    }

    // ==========================================
    // OPERASI RANCANGAN SESUAI DPPL HALAMAN 11 (FR-11)
    // ==========================================
    public Map<String, Object> getRingkasan() {
        Map<String, Object> ringkasan = new HashMap<>();
        ringkasan.put("totalBuku", bukuRepository.count());
        ringkasan.put("bukuTersedia", bukuRepository.countByStatusKetersediaan("TERSEDIA"));
        ringkasan.put("bukuDipinjam", bukuRepository.countByStatusKetersediaan("DIPINJAM"));
        ringkasan.put("totalUser", penggunaRepository.count());
        ringkasan.put("totalAdmin", penggunaRepository.countByPeran("ADMIN"));
        ringkasan.put("totalMahasiswa", penggunaRepository.countByPeran("USER"));
        ringkasan.put("totalTransaksi", peminjamanRepository.count());
        ringkasan.put("transaksiAktif", peminjamanRepository.countByStatus("BERJALAN"));
        ringkasan.put("transaksiSelesai", peminjamanRepository.countByStatus("SELESAI"));
        return ringkasan;
    }

    /** Buku yang dipilih admin untuk tampil di bagian Terpopuler, diurutkan dari jumlah peminjaman terbanyak. */
    public List<Map<String, Object>> getBukuTerpopuler() {
        return bukuRepository.findByTampilTerpopulerTrue().stream()
                .map(b -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("buku", b);
                    item.put("jumlah", detailPeminjamanRepository.findByBukuKodeBuku(b.getKodeBuku()).size());
                    return item;
                })
                .sorted(Comparator.comparing((Map<String, Object> m) -> (Integer) m.get("jumlah")).reversed())
                .collect(Collectors.toList());
    }

    /** Buku yang dipilih admin untuk tampil di Koleksi Terbaru, diurutkan dari kode terbesar. */
    public List<Buku> getBukuTerbaru() {
        return bukuRepository.findByTampilTerbaruTrue().stream()
                .sorted((x, y) -> y.getKodeBuku().compareTo(x.getKodeBuku()))
                .collect(Collectors.toList());
    }

    /** Admin menyimpan pilihan koleksi yang tampil di dashboard user. */
    public void simpanKoleksi(List<String> terpopuler, List<String> terbaru) {
        Set<String> pilihPopuler = terpopuler == null ? new HashSet<>() : new HashSet<>(terpopuler);
        Set<String> pilihTerbaru = terbaru == null ? new HashSet<>() : new HashSet<>(terbaru);
        List<Buku> semua = bukuRepository.findAll();
        for (Buku b : semua) {
            b.setTampilTerpopuler(pilihPopuler.contains(b.getKodeBuku()));
            b.setTampilTerbaru(pilihTerbaru.contains(b.getKodeBuku()));
        }
        bukuRepository.saveAll(semua);
    }

    /** Jumlah peminjaman per kode buku, dipakai untuk mengisi koleksi secara otomatis. */
    public Map<String, Integer> jumlahPinjamPerBuku() {
        Map<String, Integer> hasil = new HashMap<>();
        detailPeminjamanRepository.findAll().forEach(d -> {
            if (d.getBuku() != null) {
                hasil.merge(d.getBuku().getKodeBuku(), 1, Integer::sum);
            }
        });
        return hasil;
    }
}
