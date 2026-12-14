package com.tup.Perpustakaan.model;

import jakarta.persistence.*;

@Entity
@Table(name = "kategori")
public class Kategori {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_kategori")
    private Integer idKategori;

    @Column(name = "nama_kategori", nullable = false, unique = true, length = 50)
    private String namaKategori;

    public Kategori() {
    }

    public Kategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    // ==========================================
    // METODE SESUAI CLASS DIAGRAM (DPPL GAMBAR 3.2)
    // ==========================================
    public void tambah() {
        // Skeleton method: Tambah kategori baru (FR-04)
    }

    public void ubah() {
        // Skeleton method: Ubah nama kategori (FR-04)
    }

    public void hapus() {
        // Skeleton method: Hapus kategori jika belum digunakan buku (FR-04)
    }

    public Integer getIdKategori() {
        return idKategori;
    }

    public void setIdKategori(Integer idKategori) {
        this.idKategori = idKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }
}
