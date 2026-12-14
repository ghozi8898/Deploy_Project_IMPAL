package com.tup.Perpustakaan.controller;

import com.tup.Perpustakaan.model.Buku;
import com.tup.Perpustakaan.model.DetailPeminjaman;
import com.tup.Perpustakaan.model.Peminjaman;
import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.repository.PeminjamanRepository;
import com.tup.Perpustakaan.service.BukuService;
import com.tup.Perpustakaan.service.PeminjamanService;
import com.tup.Perpustakaan.service.KasirService;
import com.tup.Perpustakaan.service.PenggunaService;
import com.tup.Perpustakaan.service.QrisPaymentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/peminjaman")
public class PeminjamanController {

    private final PeminjamanService peminjamanService;
    private final PenggunaService penggunaService;
    private final BukuService bukuService;
    private final PeminjamanRepository peminjamanRepository;
    private final KasirService kasirService;
    private final QrisPaymentService qrisPaymentService;

    @Autowired
    public PeminjamanController(PeminjamanService peminjamanService,
                                PenggunaService penggunaService,
                                BukuService bukuService,
                                PeminjamanRepository peminjamanRepository,
                                KasirService kasirService,
                                QrisPaymentService qrisPaymentService) {
        this.peminjamanService = peminjamanService;
        this.penggunaService = penggunaService;
        this.bukuService = bukuService;
        this.peminjamanRepository = peminjamanRepository;
        this.kasirService = kasirService;
        this.qrisPaymentService = qrisPaymentService;
    }

    @GetMapping
    public String index(HttpSession session, Model model) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getPeran());

        List<Peminjaman> peminjamanList;
        List<Pengguna> penggunaAktifList;
        long totalPeminjaman;
        long transaksiBerjalan;
        long transaksiSelesai;

        if (isAdmin) {
            // ADMIN: Melihat seluruh data transaksi dan seluruh peminjam
            peminjamanList = peminjamanService.daftarSemua();
            penggunaAktifList = penggunaService.daftarPenggunaAktif();
            totalPeminjaman = peminjamanRepository.count();
            transaksiBerjalan = peminjamanRepository.countByStatus("BERJALAN");
            transaksiSelesai = peminjamanRepository.countByStatus("SELESAI");
        } else {
            // USER: Hanya melihat riwayat transaksi miliknya sendiri
            peminjamanList = peminjamanService.daftarBerdasarkanPeminjam(user.getIdPengguna());
            penggunaAktifList = Collections.singletonList(user);
            totalPeminjaman = peminjamanRepository.countByPeminjamIdPengguna(user.getIdPengguna());
            transaksiBerjalan = peminjamanRepository.countByPeminjamIdPenggunaAndStatus(user.getIdPengguna(), "BERJALAN");
            transaksiSelesai = peminjamanRepository.countByPeminjamIdPenggunaAndStatus(user.getIdPengguna(), "SELESAI");
        }

        List<Buku> bukuTersediaList = bukuService.daftarBukuTersedia();

        model.addAttribute("user", user);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("peminjamanList", peminjamanList);
        model.addAttribute("penggunaList", penggunaAktifList);
        model.addAttribute("bukuList", bukuTersediaList);
        model.addAttribute("totalPeminjaman", totalPeminjaman);
        model.addAttribute("transaksiBerjalan", transaksiBerjalan);
        model.addAttribute("transaksiSelesai", transaksiSelesai);
        model.addAttribute("todayDate", LocalDate.now());
        model.addAttribute("defaultDueDate", LocalDate.now().plusDays(7));
        model.addAttribute("activePage", "peminjaman");

        if (!isAdmin) {
            // Tagihan denda dan pembayaran QRIS yang sedang menunggu (hanya untuk mahasiswa)
            List<KasirService.TagihanDenda> tagihan = kasirService.tagihanTertunda(user.getIdPengguna());
            long totalTagihan = 0L;
            for (KasirService.TagihanDenda t : tagihan) {
                totalTagihan += t.getNominal();
            }
            model.addAttribute("tagihanList", tagihan);
            model.addAttribute("totalTagihan", totalTagihan);
            model.addAttribute("tarifDenda", kasirService.tarifDenda());
            model.addAttribute("pembayaranTertunda", qrisPaymentService.pendingAktif(user.getIdPengguna()).orElse(null));
        }

        return "peminjaman/index";
    }

    @PostMapping("/tambah")
    public String prosesTambah(@RequestParam(value = "idPeminjam", required = false) Integer idPeminjam,
                            @RequestParam("kodeBuku") List<String> kodeBukuList,
                            @RequestParam(value = "tglPinjam", required = false) String tglPinjamStr,
                            @RequestParam(value = "tglJatuhTempo", required = false) String tglJatuhTempoStr,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getPeran());
        Integer targetIdPeminjam;
        Integer idAdmin;

        if (isAdmin) {
            targetIdPeminjam = idPeminjam;
            idAdmin = user.getIdPengguna();
        } else {
            // Role USER: Hanya bisa meminjam untuk dirinya sendiri
            targetIdPeminjam = user.getIdPengguna();
            idAdmin = null; // Diserahkan ke sistem untuk menetapkan admin pencatat
        }

        try {
            LocalDate tglPinjam = (tglPinjamStr != null && !tglPinjamStr.isBlank())
                    ? LocalDate.parse(tglPinjamStr)
                    : LocalDate.now();

            LocalDate tglJatuhTempo = (tglJatuhTempoStr != null && !tglJatuhTempoStr.isBlank())
                    ? LocalDate.parse(tglJatuhTempoStr)
                    : tglPinjam.plusDays(7);

            Peminjaman p = peminjamanService.prosesTambahPeminjaman(
                    targetIdPeminjam,
                    idAdmin,
                    kodeBukuList,
                    tglPinjam,
                    tglJatuhTempo
            );

            redirectAttributes.addFlashAttribute("success", "Transaksi peminjaman baru (" + p.getKodeTransaksi() + ") berhasil disimpan ke database!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Gagal memproses peminjaman: " + e.getMessage());
        }

        return "redirect:/peminjaman";
    }

    @PostMapping("/kembalikan/{idDetail}")
    public String prosesKembalikanBuku(@PathVariable Integer idDetail,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getPeran());

        // Validasi kepemilikan jika USER
        if (!isAdmin) {
            Optional<DetailPeminjaman> optDetail = peminjamanService.findDetailById(idDetail);
            if (optDetail.isEmpty() || optDetail.get().getPeminjaman() == null ||
                optDetail.get().getPeminjaman().getPeminjam() == null ||
                !user.getIdPengguna().equals(optDetail.get().getPeminjaman().getPeminjam().getIdPengguna())) {
                redirectAttributes.addFlashAttribute("error", "Akses ditolak! Anda hanya dapat mengembalikan buku pinjaman Anda sendiri.");
                return "redirect:/peminjaman";
            }
        }

        try {
            peminjamanService.kembalikanBuku(idDetail);
            redirectAttributes.addFlashAttribute("success", "Buku berhasil dikembalikan dan status ketersediaan diperbarui!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Gagal mengembalikan buku: " + e.getMessage());
        }

        return "redirect:/peminjaman";
    }

    @PostMapping("/kembalikan-semua/{idPeminjaman}")
    public String prosesKembalikanSemua(@PathVariable Integer idPeminjaman,
                                        HttpSession session,
                                        RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getPeran());

        // Validasi kepemilikan jika USER
        if (!isAdmin) {
            Optional<Peminjaman> optP = peminjamanService.findById(idPeminjaman);
            if (optP.isEmpty() || optP.get().getPeminjam() == null ||
                !user.getIdPengguna().equals(optP.get().getPeminjam().getIdPengguna())) {
                redirectAttributes.addFlashAttribute("error", "Akses ditolak! Anda hanya dapat menyelesaikan transaksi peminjaman Anda sendiri.");
                return "redirect:/peminjaman";
            }
        }

        try {
            peminjamanService.kembalikanSemuaBuku(idPeminjaman);
            redirectAttributes.addFlashAttribute("success", "Semua buku pada transaksi peminjaman berhasil dikembalikan!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Gagal mengembalikan buku: " + e.getMessage());
        }

        return "redirect:/peminjaman";
    }

    @PostMapping("/edit")
    public String prosesEdit(@RequestParam("idPeminjaman") Integer idPeminjaman,
                            @RequestParam(value = "tglJatuhTempo", required = false) String tglJatuhTempoStr,
                            @RequestParam(value = "status", required = false) String status,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        // Validasi RBAC: Hanya ADMIN yang dapat mengedit jatuh tempo atau status peminjaman
        if (!"ADMIN".equalsIgnoreCase(user.getPeran())) {
            redirectAttributes.addFlashAttribute("error", "Akses ditolak! Hanya Administrator yang dapat mengubah data transaksi peminjaman.");
            return "redirect:/peminjaman";
        }

        try {
            LocalDate tglJatuhTempo = (tglJatuhTempoStr != null && !tglJatuhTempoStr.isBlank())
                    ? LocalDate.parse(tglJatuhTempoStr)
                    : null;

            peminjamanService.updatePeminjaman(idPeminjaman, tglJatuhTempo, status);
            redirectAttributes.addFlashAttribute("success", "Data transaksi peminjaman berhasil diperbarui!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Gagal memperbarui peminjaman: " + e.getMessage());
        }

        return "redirect:/peminjaman";
    }

    @PostMapping("/hapus/{idPeminjaman}")
    public String prosesHapus(@PathVariable Integer idPeminjaman,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        // Validasi RBAC: Hanya ADMIN yang dapat menghapus transaksi peminjaman
        if (!"ADMIN".equalsIgnoreCase(user.getPeran())) {
            redirectAttributes.addFlashAttribute("error", "Akses ditolak! Hanya Administrator yang dapat menghapus transaksi peminjaman.");
            return "redirect:/peminjaman";
        }

        try {
            peminjamanService.hapusPeminjaman(idPeminjaman);
            redirectAttributes.addFlashAttribute("success", "Transaksi peminjaman berhasil dihapus dari database!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Gagal menghapus peminjaman: " + e.getMessage());
        }

        return "redirect:/peminjaman";
    }

    @PostMapping("/buat")
    public String buatPeminjaman(@ModelAttribute Peminjaman peminjaman, HttpSession session, RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getPeran())) {
            redirectAttributes.addFlashAttribute("error", "Akses ditolak!");
            return "redirect:/peminjaman";
        }
        peminjamanService.buatPeminjaman(peminjaman);
        return "redirect:/peminjaman";
    }
}
