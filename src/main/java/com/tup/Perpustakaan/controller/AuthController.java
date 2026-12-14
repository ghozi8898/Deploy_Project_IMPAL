package com.tup.Perpustakaan.controller;

import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.service.PenggunaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final PenggunaService penggunaService;
    private final com.tup.Perpustakaan.service.LogAktivitasService logAktivitasService;

    @Autowired
    public AuthController(PenggunaService penggunaService, com.tup.Perpustakaan.service.LogAktivitasService logAktivitasService) {
        this.penggunaService = penggunaService;
        this.logAktivitasService = logAktivitasService;
    }

    /**
     * Halaman Login utama
     */
    @GetMapping({"/", "/login"})
    public String showLoginPage(HttpSession session,
                                @RequestParam(value = "logout", required = false) String logout,
                                Model model) {
        // Jika sudah login, langsung alihkan ke dashboard
        if (session.getAttribute("user") != null) {
            return "redirect:/dashboard";
        }

        if (logout != null) {
            model.addAttribute("success", "Anda telah berhasil logout dari sistem.");
        }

        return "login";
    }

    /**
     * Proses submit form login
     */
    @PostMapping("/login")
    public String processLogin(@RequestParam("email") String email,
                               @RequestParam("password") String password,
                               HttpSession session,
                               Model model) {
        try {
            Pengguna pengguna = penggunaService.authenticate(email, password);

            // Catat log sebelum menghilangkan hash password dari objek session.
            try {
                logAktivitasService.catat(pengguna, "LOGIN", "Portal Web");
            } catch (Exception ignored) {}

            // Session hanya memerlukan profil/role, bukan hash password.
            pengguna.setPassword(null);
            session.setAttribute("user", pengguna);
            session.setAttribute("userRole", pengguna.getPeran());
            session.setAttribute("userName", pengguna.getNama());

            return "redirect:/dashboard";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("emailInput", email);
            return "login";
        }
    }

    /**
     * Logout pengguna dan bersihkan session
     */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user != null) {
            try {
                logAktivitasService.catat(user, "LOGOUT", "Portal Web");
            } catch (Exception ignored) {}
        }
        session.invalidate();
        return "redirect:/login?logout=true";
    }
}
