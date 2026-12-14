package com.tup.Perpustakaan.service;

import com.tup.Perpustakaan.model.Kategori;
import com.tup.Perpustakaan.repository.BukuRepository;
import com.tup.Perpustakaan.repository.KategoriRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Kelola kategori/genre (SKPL FR-04). Nama unik; hapus ditolak bila masih dipakai buku. */
@Service
public class KategoriService {

    private final KategoriRepository kategoriRepository;
    private final BukuRepository bukuRepository;

    @Autowired
    public KategoriService(KategoriRepository kategoriRepository, BukuRepository bukuRepository) {
        this.kategoriRepository = kategoriRepository;
        this.bukuRepository = bukuRepository;
    }

    public List<Kategori> daftar() {
        return kategoriRepository.findAll();
    }

    @Transactional
    public Kategori tambah(String nama) {
        validasiNama(nama, null);
        Kategori kategori = new Kategori();
        kategori.setNamaKategori(nama.trim());
        return kategoriRepository.save(kategori);
    }

    @Transactional
    public Kategori ubah(Integer id, String namaBaru) {
        Kategori kategori = kategoriRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Kategori tidak ditemukan."));
        validasiNama(namaBaru, id);
        kategori.setNamaKategori(namaBaru.trim());
        return kategoriRepository.save(kategori);
    }

    @Transactional
    public void hapus(Integer id) {
        Kategori kategori = kategoriRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Kategori tidak ditemukan."));
        if (bukuRepository.countByKategoriIdKategori(id) > 0) {
            throw new IllegalArgumentException("Kategori tidak dapat dihapus karena masih dipakai oleh buku.");
        }
        kategoriRepository.delete(kategori);
    }

    private void validasiNama(String nama, Integer idKecuali) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama kategori wajib diisi.");
        }
        kategoriRepository.findByNamaKategori(nama.trim())
                .filter(k -> idKecuali == null || !k.getIdKategori().equals(idKecuali))
                .ifPresent(k -> { throw new IllegalArgumentException("Nama kategori sudah ada."); });
    }
}
