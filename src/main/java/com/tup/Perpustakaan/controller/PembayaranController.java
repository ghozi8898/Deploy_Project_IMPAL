package com.tup.Perpustakaan.controller;

import com.tup.Perpustakaan.model.Pembayaran;
import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.service.KasirService;
import com.tup.Perpustakaan.service.PenggunaService;
import com.tup.Perpustakaan.service.QrSimulasi;
import com.tup.Perpustakaan.service.QrisPaymentService;
import com.tup.Perpustakaan.service.StrukPdfService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Riwayat pembayaran per anggota dan struk (halaman cetak serta PDF). */
@Controller
@RequestMapping("/pembayaran")
public class PembayaranController {

    private final KasirService kasirService;
    private final PenggunaService penggunaService;
    private final StrukPdfService strukPdfService;
    private final QrisPaymentService qrisPaymentService;

    @Autowired
    public PembayaranController(KasirService kasirService,
                                PenggunaService penggunaService,
                                StrukPdfService strukPdfService,
                                QrisPaymentService qrisPaymentService) {
        this.kasirService = kasirService;
        this.penggunaService = penggunaService;
        this.strukPdfService = strukPdfService;
        this.qrisPaymentService = qrisPaymentService;
    }

    /** Fitur 7: Admin melihat semua atau memfilter per anggota, anggota hanya melihat miliknya. */
    @GetMapping
    public String riwayat(@RequestParam(value = "anggota", required = false) Integer idAnggota,
                          HttpSession session, Model model) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getPeran());
        List<Pembayaran> daftar;
        List<Pengguna> anggotaList = new ArrayList<>();

        if (isAdmin) {
            for (Pengguna p : penggunaService.daftarSemua()) {
                if (!"ADMIN".equalsIgnoreCase(p.getPeran())) {
                    anggotaList.add(p);
                }
            }
            daftar = idAnggota == null ? kasirService.riwayatSemua() : kasirService.riwayatAnggota(idAnggota);
        } else {
            daftar = kasirService.riwayatAnggota(user.getIdPengguna());
            idAnggota = user.getIdPengguna();
        }

        long totalBayar = 0L;
        for (Pembayaran p : daftar) {
            if (p.isPaid()) {
                totalBayar += p.getTotal();
            }
        }

        model.addAttribute("user", user);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("pembayaranList", daftar);
        model.addAttribute("anggotaList", anggotaList);
        model.addAttribute("anggotaTerpilih", idAnggota);
        model.addAttribute("totalBayar", totalBayar);
        model.addAttribute("activePage", "pembayaran");
        return "pembayaran/riwayat";
    }

    /** Fitur 4: halaman struk siap cetak kertas (atau Simpan sebagai PDF dari dialog cetak browser). */
    @GetMapping("/{id}/struk")
    public String struk(@PathVariable Integer id,
                        @RequestParam(value = "baru", required = false) String baru,
                        HttpSession session, Model model) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        Optional<Pembayaran> opt = kasirService.cariPembayaran(id);
        if (opt.isEmpty() || !boleh(user, opt.get())) {
            return "redirect:/pembayaran";
        }
        if (opt.get().isPending()) {
            return "redirect:/pembayaran/" + id + "/qris";
        }
        model.addAttribute("user", user);
        model.addAttribute("p", opt.get());
        model.addAttribute("baru", baru != null);
        model.addAttribute("activePage", "pembayaran");
        return "pembayaran/struk";
    }

    /** Fitur 4: unduh struk sebagai berkas PDF. */
    @GetMapping("/{id}/struk.pdf")
    public ResponseEntity<byte[]> strukPdf(@PathVariable Integer id, HttpSession session) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(302).header(HttpHeaders.LOCATION, "/login").build();
        }
        Optional<Pembayaran> opt = kasirService.cariPembayaran(id);
        if (opt.isEmpty() || !boleh(user, opt.get())) {
            return ResponseEntity.status(404).build();
        }
        if (opt.get().isPending()) {
            return ResponseEntity.status(409).build();
        }
        byte[] pdf = strukPdfService.buatPdf(opt.get());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + opt.get().getNoStruk() + ".pdf\"")
                .body(pdf);
    }

    // ------------------------------------------------------------------
    // Pembayaran QRIS (simulasi) oleh mahasiswa
    // ------------------------------------------------------------------

    /** Langkah 1: checkout dari halaman Peminjaman. Membuat transaksi PENDING lalu menampilkan QRIS. */
    @PostMapping("/checkout")
    public String checkout(@RequestParam(value = "detail", required = false) List<Integer> detail,
                           HttpSession session, RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";
        if ("ADMIN".equalsIgnoreCase(user.getPeran())) return "redirect:/pembayaran";

        try {
            Optional<Pembayaran> aktif = qrisPaymentService.pendingAktif(user.getIdPengguna());
            if (aktif.isPresent()) {
                redirectAttributes.addFlashAttribute("info", "Masih ada pembayaran yang menunggu. Selesaikan yang ini dulu.");
                return "redirect:/pembayaran/" + aktif.get().getIdPembayaran() + "/qris";
            }
            Pembayaran p = qrisPaymentService.checkout(user.getIdPengguna(), detail);
            return "redirect:/pembayaran/" + p.getIdPembayaran() + "/qris";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/peminjaman";
        }
    }

    /** Langkah 2: halaman QRIS simulasi dengan nominal dan kode transaksi. */
    @GetMapping("/{id}/qris")
    public String qris(@PathVariable Integer id, HttpSession session, Model model) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        Optional<Pembayaran> opt = kasirService.cariPembayaran(id);
        if (opt.isEmpty() || !boleh(user, opt.get())) {
            return "redirect:/pembayaran";
        }
        Pembayaran p = opt.get();
        if (p.isPaid()) {
            return "redirect:/pembayaran/" + id + "/struk";
        }
        if (p.isPending()) {
            // Menyegarkan status kalau waktunya sudah habis.
            qrisPaymentService.pendingAktif(p.getAnggota().getIdPengguna());
            p = kasirService.cariPembayaran(id).orElse(p);
        }
        model.addAttribute("user", user);
        model.addAttribute("p", p);
        model.addAttribute("qrSvg", QrSimulasi.svg(p.getNoStruk()));
        model.addAttribute("sisaDetik", qrisPaymentService.sisaDetik(p));
        model.addAttribute("pemilik", p.getAnggota().getIdPengguna().equals(user.getIdPengguna()));
        model.addAttribute("activePage", "pembayaran");
        return "pembayaran/qris";
    }

    /** Langkah 3 sampai 6: tombol Simulasikan Pembayaran. Backend memanggil MockQrisService. */
    @PostMapping("/{id}/simulasi")
    public String simulasi(@PathVariable Integer id, HttpSession session, RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";
        try {
            qrisPaymentService.simulasiBayar(id, user.getIdPengguna());
            return "redirect:/pembayaran/" + id + "/struk?baru=1";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/pembayaran/" + id + "/qris";
        }
    }

    @PostMapping("/{id}/batal")
    public String batal(@PathVariable Integer id, HttpSession session, RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";
        try {
            qrisPaymentService.batalkan(id, user.getIdPengguna());
            redirectAttributes.addFlashAttribute("success", "Pembayaran dibatalkan. Dendamu masih tercatat dan bisa dibayar kapan saja.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/peminjaman";
    }

    private boolean boleh(Pengguna user, Pembayaran p) {
        if ("ADMIN".equalsIgnoreCase(user.getPeran())) return true;
        return p.getAnggota() != null && user.getIdPengguna().equals(p.getAnggota().getIdPengguna());
    }
}
