package com.tup.Perpustakaan.model;

import jakarta.persistence.*;

/**
 * Katalog item yang bisa ditagihkan di kasir (denda, laminasi, kartu hilang, dst).
 * Kode layanan dipakai kasir sebagai "kode barang" pada fitur Point of Sale.
 */
@Entity
@Table(name = "layanan_biaya")
public class LayananBiaya {

    @Id
    @Column(name = "kode_layanan", length = 20)
    private String kodeLayanan;

    @Column(name = "nama", nullable = false, length = 100)
    private String nama;

    @Column(name = "tarif", nullable = false)
    private long tarif;

    @Column(name = "satuan", nullable = false, length = 20)
    private String satuan;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "AKTIF";

    public LayananBiaya() {
    }

    public LayananBiaya(String kodeLayanan, String nama, long tarif, String satuan) {
        this.kodeLayanan = kodeLayanan;
        this.nama = nama;
        this.tarif = tarif;
        this.satuan = satuan;
        this.status = "AKTIF";
    }

    public String getKodeLayanan() { return kodeLayanan; }
    public void setKodeLayanan(String kodeLayanan) { this.kodeLayanan = kodeLayanan; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public long getTarif() { return tarif; }
    public void setTarif(long tarif) { this.tarif = tarif; }
    public String getSatuan() { return satuan; }
    public void setSatuan(String satuan) { this.satuan = satuan; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
