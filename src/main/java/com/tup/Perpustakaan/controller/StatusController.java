package com.tup.Perpustakaan.controller;

import com.tup.Perpustakaan.model.Peminjaman;
import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.service.RiwayatService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/status-riwayat")
public class StatusController {

    private final RiwayatService riwayatService;

    @Autowired
    public StatusController(RiwayatService riwayatService) {
        this.riwayatService = riwayatService;
    }

    // ==========================================
    // OPERASI RANCANGAN SESUAI DPPL HALAMAN 11 & UI-10 (FR-09)
    // ==========================================
    @GetMapping
    public String getRiwayatUser(HttpSession session, Model model) {
        com.tup.Perpustakaan.model.Pengguna user = (com.tup.Perpustakaan.model.Pengguna) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        List<Peminjaman> riwayat = riwayatService.getRiwayatUser(user.getIdPengguna());
        model.addAttribute("riwayatList", riwayat);
        return "status/index"; // Skeleton view mapping
    }
}
