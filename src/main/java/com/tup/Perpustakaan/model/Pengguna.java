package com.tup.Perpustakaan.model;

import jakarta.persistence.*;
import java.io.Serializable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.time.LocalDateTime;

@Entity
@Table(name = "pengguna")
public class Pengguna implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pengguna")
    private Integer idPengguna;

    @Column(name = "nim", length = 20, unique = true)
    private String nim;

    @Column(name = "nama", nullable = false, length = 100)
    private String nama;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "no_telepon", length = 20)
    private String noTelepon;

    @Column(name = "program_studi", length = 100)
    private String programStudi;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "peran", nullable = false, length = 20)
    private String peran; // "ADMIN" atau "USER"

    @Column(name = "status", nullable = false, length = 20)
    private String status; // "AKTIF" atau "NONAKTIF"

    @Column(name = "tgl_dibuat", updatable = false)
    private LocalDateTime tglDibuat;

    public Pengguna() {
    }

    public Pengguna(String nim, String nama, String email, String noTelepon, String programStudi, String password, String peran, String status) {
        this.nim = nim;
        this.nama = nama;
        this.email = email;
        this.noTelepon = noTelepon;
        this.programStudi = programStudi;
        this.password = password;
        this.peran = peran;
        this.status = status;
        this.tglDibuat = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (this.tglDibuat == null) {
            this.tglDibuat = LocalDateTime.now();
        }
        if (this.status == null) {
            this.status = "AKTIF";
        }
        if (this.peran == null) {
            this.peran = "USER";
        }
    }

    // ==========================================
    // METODE SESUAI CLASS DIAGRAM (DPPL GAMBAR 3.2)
    // ==========================================
    public boolean login(String email, String rawPassword) {
        return this.email != null
                && this.email.equalsIgnoreCase(email)
                && this.password != null
                && rawPassword != null
                && new BCryptPasswordEncoder(10).matches(rawPassword, this.password);
    }

    public void logout() {
        // Skeleton method - penanganan sesi dilakukan di Controller/Service
    }

    public void cariBuku(String keyword) {
        // Skeleton method: User mencari katalog buku (FR-06)
    }

    public void lihatStatusPeminjaman() {
        // Skeleton method: User melihat status & riwayat pinjaman aktif (FR-09)
    }

    public void perbaruiProfil() {
        // Skeleton method: User memperbarui data kontak/prodi yang diizinkan (FR-13)
    }

    // Getters and Setters
    public Integer getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(Integer idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public String getProgramStudi() {
        return programStudi;
    }

    public void setProgramStudi(String programStudi) {
        this.programStudi = programStudi;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPeran() {
        return peran;
    }

    public void setPeran(String peran) {
        this.peran = peran;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getTglDibuat() {
        return tglDibuat;
    }

    public void setTglDibuat(LocalDateTime tglDibuat) {
        this.tglDibuat = tglDibuat;
    }
}
