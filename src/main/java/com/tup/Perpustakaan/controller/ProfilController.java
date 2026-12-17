package com.tup.Perpustakaan.controller;

import com.tup.Perpustakaan.config.ProgramStudiCatalog;
import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.service.ProfilService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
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
        String prodi = user.getProgramStudi();
        model.addAttribute("prodiDiLuarDaftar", prodi != null && !prodi.isBlank() && !ProgramStudiCatalog.valid(prodi));
        return "profil/index";
    }

    @PostMapping("/update")
    public String updateProfil(HttpSession session,
                               @RequestParam(value = "noTelepon", required = false) String noTelepon,
                               @RequestParam(value = "programStudi", required = false) String programStudi,
                               RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        // Prodi hanya boleh dari daftar. Nilai lama di luar daftar (mis. akun admin) boleh tetap dikirim ulang apa adanya.
        if (programStudi != null && !programStudi.isBlank()
                && !ProgramStudiCatalog.valid(programStudi) && !programStudi.equals(user.getProgramStudi())) {
            redirectAttributes.addFlashAttribute("error", "Pilih program studi dari daftar yang tersedia.");
            return "redirect:/profil";
        }
        Pengguna updated = profilService.updateProfil(user.getIdPengguna(), noTelepon,
                programStudi == null || programStudi.isBlank() ? null : programStudi);
        if (updated != null) {
            updated.setPassword(null);
            session.setAttribute("user", updated);
            redirectAttributes.addFlashAttribute("success", "Profil diperbarui.");
        }
        return "redirect:/profil";
    }

    @PostMapping("/email")
    public String ubahEmail(HttpSession session,
                            @RequestParam("emailBaru") String emailBaru,
                            @RequestParam("kataSandi") String kataSandi,
                            RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        try {
            Pengguna updated = profilService.ubahEmail(user.getIdPengguna(), emailBaru, kataSandi);
            updated.setPassword(null);
            session.setAttribute("user", updated);
            redirectAttributes.addFlashAttribute("success", "Email diganti ke " + updated.getEmail() + ". Pakai email ini untuk masuk berikutnya.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profil";
    }
}
