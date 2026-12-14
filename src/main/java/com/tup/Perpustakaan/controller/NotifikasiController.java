package com.tup.Perpustakaan.controller;

import com.tup.Perpustakaan.model.Notifikasi;
import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.service.NotifikasiService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/notifikasi")
public class NotifikasiController {

    private final NotifikasiService notifikasiService;

    @Autowired
    public NotifikasiController(NotifikasiService notifikasiService) {
        this.notifikasiService = notifikasiService;
    }

    // ==========================================
    // OPERASI RANCANGAN SESUAI DPPL HALAMAN 11 (FR-10)
    // ==========================================
    @GetMapping
    public String getNotifikasiUser(HttpSession session, Model model) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        List<Notifikasi> list = notifikasiService.getNotifikasiPengguna(user.getIdPengguna());
        model.addAttribute("notifikasiList", list);
        return "notifikasi/index";
    }

    @PostMapping("/periksa")
    public String periksaTerlambat() {
        notifikasiService.periksaKeterlambatan();
        return "redirect:/notifikasi";
    }

    @PostMapping("/buat")
    public String buatNotifikasi(@ModelAttribute Notifikasi notifikasi) {
        notifikasiService.upsertNotifikasi(notifikasi);
        return "redirect:/notifikasi";
    }

    @PostMapping("/tandai-dibaca/{id}")
    public String tandaiDibaca(@PathVariable Integer id, HttpSession session) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        notifikasiService.tandaiDibaca(id, user.getIdPengguna());
        return "redirect:/notifikasi";
    }
}
