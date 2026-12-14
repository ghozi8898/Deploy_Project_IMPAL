package com.tup.Perpustakaan.controller;

import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.repository.BukuRepository;
import com.tup.Perpustakaan.repository.PeminjamanRepository;
import com.tup.Perpustakaan.service.DashboardService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;
    private final BukuRepository bukuRepository;
    private final PeminjamanRepository peminjamanRepository;

    @Autowired
    public DashboardController(DashboardService dashboardService,
                               BukuRepository bukuRepository,
                               PeminjamanRepository peminjamanRepository) {
        this.dashboardService = dashboardService;
        this.bukuRepository = bukuRepository;
        this.peminjamanRepository = peminjamanRepository;
    }

    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getPeran());

        model.addAttribute("user", user);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("ringkasan", dashboardService.getRingkasan());
        model.addAttribute("bukuList", bukuRepository.findAll());
        model.addAttribute("bukuPopuler", dashboardService.getBukuTerpopuler());
        model.addAttribute("bukuTerbaru", dashboardService.getBukuTerbaru());
        model.addAttribute("semuaBuku", bukuRepository.findAll());
        model.addAttribute("jumlahPinjam", dashboardService.jumlahPinjamPerBuku());

        if (isAdmin) {
            model.addAttribute("peminjamanList", peminjamanRepository.findAllByOrderByTglPinjamDescIdPeminjamanDesc());
        } else {
            // USER: Hanya melihat transaksi miliknya
            model.addAttribute("peminjamanList", peminjamanRepository.findByPeminjamIdPenggunaOrderByTglPinjamDescIdPeminjamanDesc(user.getIdPengguna()));
            model.addAttribute("userTotalPinjam", peminjamanRepository.countByPeminjamIdPengguna(user.getIdPengguna()));
            model.addAttribute("userPinjamAktif", peminjamanRepository.countByPeminjamIdPenggunaAndStatus(user.getIdPengguna(), "BERJALAN"));
            model.addAttribute("userPinjamSelesai", peminjamanRepository.countByPeminjamIdPenggunaAndStatus(user.getIdPengguna(), "SELESAI"));
        }

        model.addAttribute("activePage", "dashboard");
        return "dashboard";
    }

    /** Admin mengatur buku yang tampil di Terpopuler dan Koleksi Terbaru pada dashboard. */
    @PostMapping("/dashboard/koleksi")
    public String simpanKoleksi(@RequestParam(value = "terpopuler", required = false) List<String> terpopuler,
                                @RequestParam(value = "terbaru", required = false) List<String> terbaru,
                                HttpSession session, RedirectAttributes ra) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";
        if (!"ADMIN".equalsIgnoreCase(user.getPeran())) return "redirect:/dashboard";
        dashboardService.simpanKoleksi(terpopuler, terbaru);
        ra.addFlashAttribute("success", "Koleksi dashboard berhasil diperbarui.");
        return "redirect:/dashboard";
    }
}
