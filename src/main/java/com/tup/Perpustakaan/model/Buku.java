package com.tup.Perpustakaan.model;

import jakarta.persistence.*;

@Entity
@Table(name = "buku")
public class Buku {

    @Id
    @Column(name = "kode_buku", length = 20)
    private String kodeBuku;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_kategori")
    private Kategori kategori;

    @Column(name = "judul", nullable = false, length = 150)
    private String judul;

    @Column(name = "pengarang", nullable = false, length = 100)
    private String pengarang;

    @Column(name = "penerbit", length = 100)
    private String penerbit;

    @Column(name = "tahun_terbit")
    private Integer tahunTerbit;

    @Column(name = "status_ketersediaan", length = 20)
    private String statusKetersediaan; // "TERSEDIA", "DIPINJAM"

    @Column(name = "status_data", length = 20)
    private String statusData; // "AKTIF", "NONAKTIF"


    @Column(name = "tampil_terpopuler", nullable = false, columnDefinition = "BOOLEAN NOT NULL DEFAULT FALSE")
    private boolean tampilTerpopuler = false;

    @Column(name = "tampil_terbaru", nullable = false, columnDefinition = "BOOLEAN NOT NULL DEFAULT FALSE")
    private boolean tampilTerbaru = false;

    public Buku() {
    }

    public Buku(String kodeBuku, Kategori kategori, String judul, String pengarang, String penerbit, Integer tahunTerbit, String statusKetersediaan, String statusData) {
        this.kodeBuku = kodeBuku;
        this.kategori = kategori;
        this.judul = judul;
        this.pengarang = pengarang;
        this.penerbit = penerbit;
        this.tahunTerbit = tahunTerbit;
        this.statusKetersediaan = statusKetersediaan;
        this.statusData = statusData;
    }

    @PrePersist
    protected void onCreate() {
        if (this.statusKetersediaan == null) {
            this.statusKetersediaan = "TERSEDIA";
        }
        if (this.statusData == null) {
            this.statusData = "AKTIF";
        }
    }

    // ==========================================
    // METODE SESUAI CLASS DIAGRAM (DPPL GAMBAR 3.2)
    // ==========================================
    public void tambah() {
        // Skeleton method: Tambah data buku baru (FR-03)
    }

    public void ubah() {
        // Skeleton method: Ubah informasi buku (FR-03)
    }

    public void nonaktifkan() {
        // Skeleton method: Mengubah statusData menjadi NONAKTIF (BR-07)
        this.statusData = "NONAKTIF";
    }

    public void cari(String keyword) {
        // Skeleton method: Pencarian buku berdasarkan judul/pengarang (FR-06)
    }

    public void ubahStatusKetersediaan() {
        // Skeleton method: Mengubah status ketersediaan (TERSEDIA / DIPINJAM)
        if ("TERSEDIA".equalsIgnoreCase(this.statusKetersediaan)) {
            this.statusKetersediaan = "DIPINJAM";
        } else {
            this.statusKetersediaan = "TERSEDIA";
        }
    }

    // Getters and Setters
    public String getKodeBuku() {
        return kodeBuku;
    }

    public void setKodeBuku(String kodeBuku) {
        this.kodeBuku = kodeBuku;
    }

    public Kategori getKategori() {
        return kategori;
    }

    public void setKategori(Kategori kategori) {
        this.kategori = kategori;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getPengarang() {
        return pengarang;
    }

    public void setPengarang(String pengarang) {
        this.pengarang = pengarang;
    }

    public String getPenerbit() {
        return penerbit;
    }

    public void setPenerbit(String penerbit) {
        this.penerbit = penerbit;
    }

    public Integer getTahunTerbit() {
        return tahunTerbit;
    }

    public void setTahunTerbit(Integer tahunTerbit) {
        this.tahunTerbit = tahunTerbit;
    }

    public String getStatusKetersediaan() {
        return statusKetersediaan;
    }

    public void setStatusKetersediaan(String statusKetersediaan) {
        this.statusKetersediaan = statusKetersediaan;
    }

    public String getStatusData() {
        return statusData;
    }

    public void setStatusData(String statusData) {
        this.statusData = statusData;
    }

    public boolean isTampilTerpopuler() { return tampilTerpopuler; }
    public void setTampilTerpopuler(boolean tampilTerpopuler) { this.tampilTerpopuler = tampilTerpopuler; }
    public boolean isTampilTerbaru() { return tampilTerbaru; }
    public void setTampilTerbaru(boolean tampilTerbaru) { this.tampilTerbaru = tampilTerbaru; }
}
