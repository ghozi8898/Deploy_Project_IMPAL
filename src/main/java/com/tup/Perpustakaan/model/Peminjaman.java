package com.tup.Perpustakaan.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "peminjaman")
public class Peminjaman {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_peminjaman")
    private Integer idPeminjaman;

    @Column(name = "kode_transaksi", nullable = false, unique = true, length = 20)
    private String kodeTransaksi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pengguna", nullable = false)
    private Pengguna peminjam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_admin")
    private Pengguna admin;

    @Column(name = "tgl_pinjam", nullable = false)
    private LocalDate tglPinjam;

    @Column(name = "tgl_jatuh_tempo", nullable = false)
    private LocalDate tglJatuhTempo;

    @Column(name = "status", nullable = false, length = 20)
    private String status; // "BERJALAN", "SELESAI"

    @OneToMany(mappedBy = "peminjaman", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetailPeminjaman> detailList = new ArrayList<>();

    public Peminjaman() {
    }

    public Peminjaman(String kodeTransaksi, Pengguna peminjam, Pengguna admin, LocalDate tglPinjam, LocalDate tglJatuhTempo, String status) {
        this.kodeTransaksi = kodeTransaksi;
        this.peminjam = peminjam;
        this.admin = admin;
        this.tglPinjam = tglPinjam;
        this.tglJatuhTempo = tglJatuhTempo;
        this.status = status;
    }

    @PrePersist
    protected void onCreate() {
        if (this.tglPinjam == null) {
            this.tglPinjam = LocalDate.now();
        }
        if (this.tglJatuhTempo == null) {
            this.tglJatuhTempo = this.tglPinjam.plusDays(7);
        }
        if (this.status == null) {
            this.status = "BERJALAN";
        }
    }

    // ==========================================
    // METODE SESUAI CLASS DIAGRAM (DPPL GAMBAR 3.2)
    // ==========================================
    public void buatTransaksi() {
        // Skeleton method: Menginisialisasi transaksi peminjaman baru (FR-07)
        this.tglPinjam = LocalDate.now();
        this.tglJatuhTempo = this.tglPinjam.plusDays(7);
        this.status = "BERJALAN";
    }

    public int hitungJumlahBuku() {
        // Skeleton method: Menghitung jumlah detail buku pada transaksi (1-3 buku, BR-01)
        return this.detailList != null ? this.detailList.size() : 0;
    }

    public void perbaruiStatus() {
        // Skeleton method: Perbarui status transaksi menjadi SELESAI jika semua buku kembali (BR-06)
        boolean semuaKembali = this.detailList != null && !this.detailList.isEmpty() &&
                this.detailList.stream().allMatch(d -> "DIKEMBALIKAN".equalsIgnoreCase(d.getStatus()));
        if (semuaKembali) {
            this.status = "SELESAI";
        }
    }

    public void tambahDetail(DetailPeminjaman detail) {
        // Skeleton helper: Maksimal 1-3 buku per transaksi (BR-01)
        if (detail != null && this.detailList.size() < 3) {
            this.detailList.add(detail);
            detail.setPeminjaman(this);
        }
    }

    // Getters and Setters
    public Integer getIdPeminjaman() {
        return idPeminjaman;
    }

    public void setIdPeminjaman(Integer idPeminjaman) {
        this.idPeminjaman = idPeminjaman;
    }

    public String getKodeTransaksi() {
        return kodeTransaksi;
    }

    public void setKodeTransaksi(String kodeTransaksi) {
        this.kodeTransaksi = kodeTransaksi;
    }

    public Pengguna getPeminjam() {
        return peminjam;
    }

    public void setPeminjam(Pengguna peminjam) {
        this.peminjam = peminjam;
    }

    public Pengguna getAdmin() {
        return admin;
    }

    public void setAdmin(Pengguna admin) {
        this.admin = admin;
    }

    public LocalDate getTglPinjam() {
        return tglPinjam;
    }

    public void setTglPinjam(LocalDate tglPinjam) {
        this.tglPinjam = tglPinjam;
    }

    public LocalDate getTglJatuhTempo() {
        return tglJatuhTempo;
    }

    public LocalDate getTglJatuh_tempo() {
        return tglJatuhTempo;
    }

    public void setTglJatuhTempo(LocalDate tglJatuhTempo) {
        this.tglJatuhTempo = tglJatuhTempo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<DetailPeminjaman> getDetailList() {
        return detailList;
    }

    public void setDetailList(List<DetailPeminjaman> detailList) {
        this.detailList = detailList;
    }
}
