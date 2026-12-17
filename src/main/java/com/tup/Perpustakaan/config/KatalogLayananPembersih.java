package com.tup.Perpustakaan.config;

import com.tup.Perpustakaan.model.LayananBiaya;
import com.tup.Perpustakaan.repository.LayananBiayaRepository;
import com.tup.Perpustakaan.service.KasirService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Katalog kasir hanya berisi denda keterlambatan (kode DENDA).
 * Dijalankan setiap start, tidak bergantung pada app.seed.enabled, supaya data lama
 * di database (laminasi, kartu hilang, buku hilang, fotokopi) ikut terhapus.
 * Struk lama tetap utuh karena nama dan harga item disalin ke detail pembayaran.
 */
@Component
public class KatalogLayananPembersih implements CommandLineRunner {

    private final LayananBiayaRepository layananBiayaRepository;

    public KatalogLayananPembersih(LayananBiayaRepository layananBiayaRepository) {
        this.layananBiayaRepository = layananBiayaRepository;
    }

    @Override
    public void run(String... args) {
        try {
            List<LayananBiaya> selainDenda = layananBiayaRepository.findAll().stream()
                    .filter(l -> !KasirService.KODE_DENDA.equals(l.getKodeLayanan()))
                    .toList();
            if (!selainDenda.isEmpty()) {
                layananBiayaRepository.deleteAll(selainDenda);
                System.out.println(">>> [KatalogLayanan] Menghapus " + selainDenda.size() + " layanan selain denda.");
            }
            if (!layananBiayaRepository.existsById(KasirService.KODE_DENDA)) {
                layananBiayaRepository.save(new LayananBiaya(KasirService.KODE_DENDA, "Denda keterlambatan",
                        KasirService.TARIF_DENDA_DEFAULT, "hari"));
            }
        } catch (Exception e) {
            System.err.println(">>> [KatalogLayanan] Peringatan: " + e.getMessage());
        }
    }
}
