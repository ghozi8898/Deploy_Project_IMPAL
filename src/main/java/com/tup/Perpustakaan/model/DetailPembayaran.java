package com.tup.Perpustakaan.model;

import jakarta.persistence.*;

/** Satu baris item pada struk. Nama dan harga disalin saat transaksi agar struk lama tidak berubah. */
@Entity
@Table(name = "detail_pembayaran")
public class DetailPembayaran {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detail_bayar")
    private Integer idDetailBayar;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pembayaran", nullable = false)
    private Pembayaran pembayaran;

    @Column(name = "kode_item", nullable = false, length = 20)
    private String kodeItem;

    @Column(name = "nama_item", nullable = false, length = 200)
    private String namaItem;

    @Column(name = "jenis", nullable = false, length = 20)
    private String jenis; // DENDA atau LAYANAN

    @Column(name = "satuan", nullable = false, length = 20)
    private String satuan;

    @Column(name = "harga_satuan", nullable = false)
    private long hargaSatuan;

    @Column(name = "jumlah", nullable = false)
    private int jumlah;

    @Column(name = "subtotal", nullable = false)
    private long subtotal;

    // Denda ini milik detail peminjaman yang mana. Dipakai untuk menandai denda lunas saat status PAID.
    @Column(name = "id_detail_peminjaman")
    private Integer idDetailPeminjaman;

    public DetailPembayaran() {
    }

    public DetailPembayaran(String kodeItem, String namaItem, String jenis, String satuan, long hargaSatuan, int jumlah) {
        this.kodeItem = kodeItem;
        this.namaItem = namaItem;
        this.jenis = jenis;
        this.satuan = satuan;
        this.hargaSatuan = hargaSatuan;
        this.jumlah = jumlah;
        this.subtotal = hargaSatuan * jumlah;
    }

    public Integer getIdDetailPeminjaman() { return idDetailPeminjaman; }
    public void setIdDetailPeminjaman(Integer idDetailPeminjaman) { this.idDetailPeminjaman = idDetailPeminjaman; }
    public Integer getIdDetailBayar() { return idDetailBayar; }
    public void setIdDetailBayar(Integer idDetailBayar) { this.idDetailBayar = idDetailBayar; }
    public Pembayaran getPembayaran() { return pembayaran; }
    public void setPembayaran(Pembayaran pembayaran) { this.pembayaran = pembayaran; }
    public String getKodeItem() { return kodeItem; }
    public void setKodeItem(String kodeItem) { this.kodeItem = kodeItem; }
    public String getNamaItem() { return namaItem; }
    public void setNamaItem(String namaItem) { this.namaItem = namaItem; }
    public String getJenis() { return jenis; }
    public void setJenis(String jenis) { this.jenis = jenis; }
    public String getSatuan() { return satuan; }
    public void setSatuan(String satuan) { this.satuan = satuan; }
    public long getHargaSatuan() { return hargaSatuan; }
    public void setHargaSatuan(long hargaSatuan) { this.hargaSatuan = hargaSatuan; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }
    public long getSubtotal() { return subtotal; }
    public void setSubtotal(long subtotal) { this.subtotal = subtotal; }
}
