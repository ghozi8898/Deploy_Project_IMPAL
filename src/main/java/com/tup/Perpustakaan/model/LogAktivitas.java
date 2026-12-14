package com.tup.Perpustakaan.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "log_aktivitas")
public class LogAktivitas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_log")
    private Integer idLog;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pengguna", nullable = false)
    private Pengguna pengguna;

    @Column(name = "aktivitas", nullable = false, length = 150)
    private String aktivitas;

    @Column(name = "objek", length = 50)
    private String objek;

    @Column(name = "waktu", nullable = false)
    private LocalDateTime waktu;

    public LogAktivitas() {
    }

    public LogAktivitas(Pengguna pengguna, String aktivitas, String objek) {
        this.pengguna = pengguna;
        this.aktivitas = aktivitas;
        this.objek = objek;
        this.waktu = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (this.waktu == null) {
            this.waktu = LocalDateTime.now();
        }
    }

    // ==========================================
    // METODE SESUAI CLASS DIAGRAM (DPPL GAMBAR 3.2)
    // ==========================================
    public void catat() {
        // Skeleton method: Mencatat audit log aktivitas pengguna (login, transaksi, dll)
        if (this.waktu == null) {
            this.waktu = LocalDateTime.now();
        }
    }

    // Getters and Setters
    public Integer getIdLog() {
        return idLog;
    }

    public void setIdLog(Integer idLog) {
        this.idLog = idLog;
    }

    public Pengguna getPengguna() {
        return pengguna;
    }

    public void setPengguna(Pengguna pengguna) {
        this.pengguna = pengguna;
    }

    public String getAktivitas() {
        return aktivitas;
    }

    public void setAktivitas(String aktivitas) {
        this.aktivitas = aktivitas;
    }

    public String getObjek() {
        return objek;
    }

    public void setObjek(String objek) {
        this.objek = objek;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public void setWaktu(LocalDateTime waktu) {
        this.waktu = waktu;
    }
}
