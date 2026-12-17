package com.tup.Perpustakaan.service;

import com.tup.Perpustakaan.model.DetailPembayaran;
import com.tup.Perpustakaan.model.Pembayaran;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/** Menyusun isi struk (fitur 4) menjadi PDF. Halaman struk HTML memakai data yang sama. */
@Service
public class StrukPdfService {

    private static final int W = PdfStrukWriter.LEBAR_KARAKTER;
    private static final String[] BULAN = {"Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des"};

    public byte[] buatPdf(Pembayaran p) {
        return PdfStrukWriter.render(susunBaris(p));
    }

    List<String> susunBaris(Pembayaran p) {
        List<String> b = new ArrayList<>();
        String garis = "-".repeat(W);

        b.add(tengah("TEL-U BOOOOOK"));
        b.add(tengah("Perpustakaan Universitas Telkom"));
        b.add(garis);
        b.add("No     : " + p.getNoStruk());
        b.add("Waktu  : " + tanggal(p));
        if (p.getKasir() != null) {
            tambahBungkus(b, "Kasir  : ", p.getKasir().getNama());
        }
        String anggota = p.getAnggota().getNama();
        if (p.getAnggota().getNim() != null && !p.getAnggota().getNim().isBlank()) {
            anggota += " (" + p.getAnggota().getNim() + ")";
        }
        tambahBungkus(b, "Anggota: ", anggota);
        b.add(garis);

        for (DetailPembayaran d : p.getDetailList()) {
            tambahBungkus(b, "", d.getNamaItem());
            String rumus = "  " + d.getJumlah() + " " + d.getSatuan() + " x " + KasirService.rupiah(d.getHargaSatuan());
            b.add(kiriKanan(rumus, KasirService.rupiah(d.getSubtotal())));
        }
        b.add(garis);

        b.add(kiriKanan("Subtotal", "Rp " + KasirService.rupiah(p.getSubtotal())));
        if (p.getDiskonPersen() > 0) {
            b.add(kiriKanan("Diskon " + p.getDiskonPersen() + "%", "-Rp " + KasirService.rupiah(p.getDiskonNominal())));
            if (p.getAlasanDiskon() != null && !p.getAlasanDiskon().isBlank()) {
                tambahBungkus(b, "  Alasan: ", p.getAlasanDiskon());
            }
        }
        b.add(kiriKanan("TOTAL", "Rp " + KasirService.rupiah(p.getTotal())));
        b.add(kiriKanan("Bayar (" + p.getMetode() + ")", "Rp " + KasirService.rupiah(p.getDibayar())));
        if (p.getKembalian() > 0) {
            b.add(kiriKanan("Kembalian", "Rp " + KasirService.rupiah(p.getKembalian())));
        }
        b.add(garis);
        b.add(kiriKanan("Status", p.isPaid() ? "LUNAS (PAID)" : p.getStatus()));
        if (p.getRefQris() != null) {
            b.add("Ref: " + p.getRefQris());
            b.add(tengah("(simulasi, bukan pembayaran nyata)"));
        }
        b.add(tengah("Terima kasih"));
        b.add(tengah("Simpan struk sebagai bukti bayar"));
        return b;
    }

    private String tanggal(Pembayaran p) {
        java.time.LocalDateTime t = p.getWaktuBayar();
        return String.format("%02d %s %d %02d:%02d", t.getDayOfMonth(), BULAN[t.getMonthValue() - 1],
                t.getYear(), t.getHour(), t.getMinute());
    }

    private String tengah(String teks) {
        if (teks.length() >= W) {
            return teks.substring(0, W);
        }
        return " ".repeat((W - teks.length()) / 2) + teks;
    }

    private String kiriKanan(String kiri, String kanan) {
        int sisa = W - kiri.length() - kanan.length();
        if (sisa < 1) {
            sisa = 1;
        }
        return kiri + " ".repeat(sisa) + kanan;
    }

    /** Memecah teks panjang menjadi beberapa baris dengan indentasi sejajar awalan. */
    private void tambahBungkus(List<String> hasil, String awalan, String teks) {
        String indent = " ".repeat(awalan.length());
        int lebar = Math.max(10, W - awalan.length());
        String sisa = teks == null ? "" : teks.trim();
        boolean pertama = true;
        while (true) {
            String kepala = pertama ? awalan : indent;
            if (sisa.length() <= lebar) {
                hasil.add(kepala + sisa);
                return;
            }
            int potong = sisa.lastIndexOf(' ', lebar);
            if (potong <= 0) {
                potong = lebar;
            }
            hasil.add(kepala + sisa.substring(0, potong).trim());
            sisa = sisa.substring(potong).trim();
            pertama = false;
        }
    }
}
