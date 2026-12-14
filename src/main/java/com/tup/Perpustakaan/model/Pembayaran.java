package com.tup.Perpustakaan.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Satu transaksi kasir (struk). Nominal disimpan dalam rupiah bulat. */
@Entity
@Table(name = "pembayaran")
public class Pembayaran {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pembayaran")
    private Integer idPembayaran;

    @Column(name = "no_struk", nullable = false, unique = true, length = 30)
    private String noStruk;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_anggota", nullable = false)
    private Pengguna anggota;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_kasir")
    private Pengguna kasir;

    @Column(name = "waktu_bayar", nullable = false)
    private LocalDateTime waktuBayar;

    @Column(name = "metode", nullable = false, length = 20)
    private String metode; // TUNAI atau QRIS

    @Column(name = "subtotal", nullable = false)
    private long subtotal;

    @Column(name = "diskon_persen", nullable = false)
    private int diskonPersen;

    @Column(name = "diskon_nominal", nullable = false)
    private long diskonNominal;

    @Column(name = "alasan_diskon", length = 200)
    private String alasanDiskon;

    @Column(name = "total", nullable = false)
    private long total;

    @Column(name = "dibayar", nullable = false)
    private long dibayar;

    @Column(name = "kembalian", nullable = false)
    private long kembalian;

    @Column(name = "ref_qris", length = 40)
    private String refQris;

    // PENDING, PAID, EXPIRED, CANCELLED. Baris lama (NULL) dianggap PAID.
    @Column(name = "status", length = 20)
    private String status = "PAID";

    @Column(name = "waktu_kadaluarsa")
    private LocalDateTime waktuKadaluarsa;

    @OneToMany(mappedBy = "pembayaran", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetailPembayaran> detailList = new ArrayList<>();

    public Pembayaran() {
    }

    @PrePersist
    protected void onCreate() {
        if (this.waktuBayar == null) {
            this.waktuBayar = LocalDateTime.now();
        }
    }

    public void tambahDetail(DetailPembayaran detail) {
        detail.setPembayaran(this);
        this.detailList.add(detail);
    }

    public Integer getIdPembayaran() { return idPembayaran; }
    public void setIdPembayaran(Integer idPembayaran) { this.idPembayaran = idPembayaran; }
    public String getNoStruk() { return noStruk; }
    public void setNoStruk(String noStruk) { this.noStruk = noStruk; }
    public Pengguna getAnggota() { return anggota; }
    public void setAnggota(Pengguna anggota) { this.anggota = anggota; }
    public Pengguna getKasir() { return kasir; }
    public void setKasir(Pengguna kasir) { this.kasir = kasir; }
    public LocalDateTime getWaktuBayar() { return waktuBayar; }
    public void setWaktuBayar(LocalDateTime waktuBayar) { this.waktuBayar = waktuBayar; }
    public String getMetode() { return metode; }
    public void setMetode(String metode) { this.metode = metode; }
    public long getSubtotal() { return subtotal; }
    public void setSubtotal(long subtotal) { this.subtotal = subtotal; }
    public int getDiskonPersen() { return diskonPersen; }
    public void setDiskonPersen(int diskonPersen) { this.diskonPersen = diskonPersen; }
    public long getDiskonNominal() { return diskonNominal; }
    public void setDiskonNominal(long diskonNominal) { this.diskonNominal = diskonNominal; }
    public String getAlasanDiskon() { return alasanDiskon; }
    public void setAlasanDiskon(String alasanDiskon) { this.alasanDiskon = alasanDiskon; }
    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public long getDibayar() { return dibayar; }
    public void setDibayar(long dibayar) { this.dibayar = dibayar; }
    public long getKembalian() { return kembalian; }
    public void setKembalian(long kembalian) { this.kembalian = kembalian; }
    public String getRefQris() { return refQris; }
    public void setRefQris(String refQris) { this.refQris = refQris; }
    public String getStatus() { return status == null ? "PAID" : status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isPaid() { return "PAID".equals(getStatus()); }
    public boolean isPending() { return "PENDING".equals(getStatus()); }
    public LocalDateTime getWaktuKadaluarsa() { return waktuKadaluarsa; }
    public void setWaktuKadaluarsa(LocalDateTime waktuKadaluarsa) { this.waktuKadaluarsa = waktuKadaluarsa; }
    public List<DetailPembayaran> getDetailList() { return detailList; }
    public void setDetailList(List<DetailPembayaran> detailList) { this.detailList = detailList; }
}
