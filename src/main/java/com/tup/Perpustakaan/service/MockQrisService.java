package com.tup.Perpustakaan.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Pengganti payment gateway QRIS. Tidak ada koneksi keluar: service ini hanya meniru respons
 * "pembayaran berhasil" supaya alur PENDING, PAID bisa didemokan tanpa merchant sungguhan.
 * Saat nanti memakai gateway asli, cukup ganti isi {@link #konfirmasi}.
 */
@Service
public class MockQrisService {

    public static final String KODE_BERHASIL = "00";
    public static final String KODE_GAGAL = "05";

    /** Bentuk respons dibuat mirip callback gateway: kode respons, pesan, dan referensi. */
    public static class Respons {
        private final boolean berhasil;
        private final String kodeRespons;
        private final String pesan;
        private final String referensi;
        private final LocalDateTime waktu;

        public Respons(boolean berhasil, String kodeRespons, String pesan, String referensi, LocalDateTime waktu) {
            this.berhasil = berhasil;
            this.kodeRespons = kodeRespons;
            this.pesan = pesan;
            this.referensi = referensi;
            this.waktu = waktu;
        }

        public boolean isBerhasil() { return berhasil; }
        public String getKodeRespons() { return kodeRespons; }
        public String getPesan() { return pesan; }
        public String getReferensi() { return referensi; }
        public LocalDateTime getWaktu() { return waktu; }
    }

    /** Meniru gateway yang menerima konfirmasi pembayaran untuk satu kode transaksi. */
    public Respons konfirmasi(String kodeTransaksi, long nominal) {
        LocalDateTime sekarang = LocalDateTime.now();
        if (kodeTransaksi == null || kodeTransaksi.isBlank() || nominal <= 0) {
            return new Respons(false, KODE_GAGAL, "Transaksi tidak valid", null, sekarang);
        }
        String ref = "MOCK-QRIS-" + sekarang.format(DateTimeFormatter.ofPattern("yyMMddHHmmss"))
                + "-" + String.format("%04d", Math.abs(kodeTransaksi.hashCode()) % 10000);
        return new Respons(true, KODE_BERHASIL, "Pembayaran berhasil (simulasi)", ref, sekarang);
    }
}
