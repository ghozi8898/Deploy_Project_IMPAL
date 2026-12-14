package com.tup.Perpustakaan.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import com.tup.Perpustakaan.model.DetailPeminjaman;
@Entity
@Table(name = "detail_peminjaman")
public class DetailPeminjaman {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detail")
    private Integer idDetail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_peminjaman", nullable = false)
    private Peminjaman peminjaman;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kode_buku", nullable = false)
    private Buku buku;

    @Column(name = "tgl_kembali")
    private LocalDate tglKembali;

    @Column(name = "hari_terlambat")
    private Integer hariTerlambat = 0;

    @Column(name = "status", nullable = false, length = 20)
    private String status; // "DIPINJAM", "DIKEMBALIKAN"

    // Jumlah hari keterlambatan yang dendanya sudah dibayar. Wrapper Integer agar baris lama (NULL) tetap terbaca.
    // Dicatat per hari supaya buku yang masih dipinjam (denda terus bertambah) tidak dianggap lunas selamanya.
    @Column(name = "denda_dibayar_hari")
    private Integer dendaDibayarHari = 0;

    public DetailPeminjaman() {
    }

    public DetailPeminjaman(Peminjaman peminjaman, Buku buku, LocalDate tglKembali, Integer hariTerlambat, String status) {
        this.peminjaman = peminjaman;
        this.buku = buku;
        this.tglKembali = tglKembali;
        this.hariTerlambat = hariTerlambat != null ? hariTerlambat : 0;
        this.status = status != null ? status : "DIPINJAM";
    }

    @PrePersist
    protected void onCreate() {
        if (this.status == null) {
            this.status = "DIPINJAM";
        }
        if (this.hariTerlambat == null) {
            this.hariTerlambat = 0;
        }
    }

    // ==========================================
    // METODE SESUAI CLASS DIAGRAM (SKELETON CODE)
    // ==========================================
    public void prosesPengembalian() {
        // Skeleton method: Pengembalian buku dan penentuan status
        this.status = "DIKEMBALIKAN";
        this.tglKembali = LocalDate.now();
        hitungKeterlambatan();
    }

    public void hitungKeterlambatan() {
        // Skeleton method: Menghitung selisih hari jika kembali > jatuh tempo
        if (this.peminjaman != null && this.tglKembali != null && this.peminjaman.getTglJatuh_tempo() != null) {
            if (this.tglKembali.isAfter(this.peminjaman.getTglJatuh_tempo())) {
                this.hariTerlambat = (int) java.time.temporal.ChronoUnit.DAYS.between(this.peminjaman.getTglJatuh_tempo(), this.tglKembali);
            } else {
                this.hariTerlambat = 0;
            }
        }
    }

    // Getters and Setters
    /** Hari terlambat saat ini: yang sudah dikembalikan memakai nilai tersimpan, yang masih dipinjam dihitung sampai hari ini. */
    public int hariTerlambatEfektif() {
        if (this.peminjaman == null || this.peminjaman.getTglJatuhTempo() == null) {
            return 0;
        }
        if ("DIKEMBALIKAN".equals(this.status)) {
            return this.hariTerlambat != null ? this.hariTerlambat : 0;
        }
        LocalDate hariIni = LocalDate.now();
        if (hariIni.isAfter(this.peminjaman.getTglJatuhTempo())) {
            return (int) java.time.temporal.ChronoUnit.DAYS.between(this.peminjaman.getTglJatuhTempo(), hariIni);
        }
        return 0;
    }

    /** Hari keterlambatan yang belum dibayar dendanya. */
    public int sisaHariDenda() {
        int dibayar = this.dendaDibayarHari != null ? this.dendaDibayarHari : 0;
        return Math.max(0, hariTerlambatEfektif() - dibayar);
    }

    public Integer getDendaDibayarHari() {
        return dendaDibayarHari != null ? dendaDibayarHari : 0;
    }

    public void setDendaDibayarHari(Integer dendaDibayarHari) {
        this.dendaDibayarHari = dendaDibayarHari;
    }

    public Integer getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(Integer idDetail) {
        this.idDetail = idDetail;
    }

    public Peminjaman getPeminjaman() {
        return peminjaman;
    }

    public void setPeminjaman(Peminjaman peminjaman) {
        this.peminjaman = peminjaman;
    }

    public Buku getBuku() {
        return buku;
    }

    public void setBuku(Buku buku) {
        this.buku = buku;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public void setTglKembali(LocalDate tglKembali) {
        this.tglKembali = tglKembali;
    }

    public Integer getHariTerlambat() {
        return hariTerlambat;
    }

    public void setHariTerlambat(Integer hariTerlambat) {
        this.hariTerlambat = hariTerlambat;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
