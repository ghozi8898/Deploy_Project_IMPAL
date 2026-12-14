package com.tup.Perpustakaan.controller;

import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.service.ProfilService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/profil")
public class ProfilController {

    private final ProfilService profilService;

    @Autowired
    public ProfilController(ProfilService profilService) {
        this.profilService = profilService;
    }

    // ==========================================
    // OPERASI RANCANGAN SESUAI DPPL HALAMAN 11 & UI-12 (FR-13)
    // ==========================================
    @GetMapping
    public String getProfil(HttpSession session, Model model) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        profilService.getProfil(user.getIdPengguna()).ifPresent(p -> model.addAttribute("profil", p));
        return "profil/index";
    }

    @PostMapping("/update")
    public String updateProfil(HttpSession session,
                               @RequestParam(value = "noTelepon", required = false) String noTelepon,
                               @RequestParam(value = "programStudi", required = false) String programStudi) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user != null) {
            Pengguna updated = profilService.updateProfil(user.getIdPengguna(), noTelepon, programStudi);
            if (updated != null) {
                updated.setPassword(null);
                session.setAttribute("user", updated);
            }
        }
        return "redirect:/profil";
    }
}
