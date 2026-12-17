package com.tup.Perpustakaan.controller;

import com.tup.Perpustakaan.config.ProgramStudiCatalog;
import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.repository.PenggunaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegisterController {

    private final PenggunaRepository penggunaRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public RegisterController(PenggunaRepository penggunaRepository, PasswordEncoder passwordEncoder) {
        this.penggunaRepository = penggunaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String showRegister() {
        return "register";
    }

    @PostMapping("/register")
    public String processRegister(@RequestParam("nim") String nim,
                                  @RequestParam("nama") String nama,
                                  @RequestParam("email") String email,
                                  @RequestParam(value = "programStudi", required = false) String programStudi,
                                  @RequestParam("password") String password,
                                  Model model) {
        model.addAttribute("nim", nim == null ? "" : nim.trim());
        model.addAttribute("nama", nama);
        model.addAttribute("email", email);
        model.addAttribute("programStudi", programStudi);

        nim = nim == null ? "" : nim.trim();
        if (!nim.matches("\\d{1,20}")) {
            model.addAttribute("error", "NIM hanya boleh berisi angka.");
            return "register";
        }
        if (!ProgramStudiCatalog.valid(programStudi)) {
            model.addAttribute("error", "Pilih program studi dari daftar yang tersedia.");
            return "register";
        }
        if (penggunaRepository.existsByEmail(email)) {
            model.addAttribute("error", "Email sudah terdaftar.");
            return "register";
        }
        if (penggunaRepository.existsByNim(nim)) {
            model.addAttribute("error", "NIM sudah terdaftar.");
            return "register";
        }

        if (password == null || password.trim().length() < 4) {
            model.addAttribute("error", "Kata sandi minimal 4 karakter.");
            return "register";
        }

        Pengguna baru = new Pengguna(nim, nama, email, null, programStudi,
                passwordEncoder.encode(password.trim()), "USER", "AKTIF");
        penggunaRepository.save(baru);

        model.addAttribute("success", "Akun berhasil dibuat. Silakan masuk.");
        return "login";
    }
}
