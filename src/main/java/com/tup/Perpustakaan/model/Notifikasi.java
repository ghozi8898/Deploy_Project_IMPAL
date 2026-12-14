package com.tup.Perpustakaan.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifikasi")
public class Notifikasi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_notifikasi")
    private Integer idNotifikasi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pengguna", nullable = false)
    private Pengguna pengguna;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_detail")
    private DetailPeminjaman detailPeminjaman;

    @Column(name = "pesan", nullable = false, length = 255)
    private String pesan;

    @Column(name = "tgl_kirim", nullable = false)
    private LocalDateTime tglKirim;

    @Column(name = "status_baca", nullable = false)
    private Boolean statusBaca = false;

    public Notifikasi() {
    }

    public Notifikasi(Pengguna pengguna, DetailPeminjaman detailPeminjaman, String pesan) {
        this.pengguna = pengguna;
        this.detailPeminjaman = detailPeminjaman;
        this.pesan = pesan;
        this.tglKirim = LocalDateTime.now();
        this.statusBaca = false;
    }

    @PrePersist
    protected void onCreate() {
        if (this.tglKirim == null) {
            this.tglKirim = LocalDateTime.now();
        }
        if (this.statusBaca == null) {
            this.statusBaca = false;
        }
    }

    // ==========================================
    // METODE SESUAI CLASS DIAGRAM (SKELETON CODE)
    // ==========================================
    public void buatNotifikasi() {
        // Skeleton method: Membuat pesan notifikasi keterlambatan pengembalian
    }

    public void tandaiDibaca() {
        // Skeleton method: Menandai status_baca menjadi true
        this.statusBaca = true;
    }

    // Getters and Setters
    public Integer getIdNotifikasi() {
        return idNotifikasi;
    }

    public void setIdNotifikasi(Integer idNotifikasi) {
        this.idNotifikasi = idNotifikasi;
    }

    public Pengguna getPengguna() {
        return pengguna;
    }

    public void setPengguna(Pengguna pengguna) {
        this.pengguna = pengguna;
    }

    public DetailPeminjaman getDetailPeminjaman() {
        return detailPeminjaman;
    }

    public void setDetailPeminjaman(DetailPeminjaman detailPeminjaman) {
        this.detailPeminjaman = detailPeminjaman;
    }

    public String getPesan() {
        return pesan;
    }

    public void setPesan(String pesan) {
        this.pesan = pesan;
    }

    public LocalDateTime getTglKirim() {
        return tglKirim;
    }

    public void setTglKirim(LocalDateTime tglKirim) {
        this.tglKirim = tglKirim;
    }

    public Boolean getStatusBaca() {
        return statusBaca;
    }

    public void setStatusBaca(Boolean statusBaca) {
        this.statusBaca = statusBaca;
    }
}
