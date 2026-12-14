package com.tup.Perpustakaan.controller;

import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.service.KategoriService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/kategori")
public class KategoriController {

    private final KategoriService kategoriService;

    @Autowired
    public KategoriController(KategoriService kategoriService) {
        this.kategoriService = kategoriService;
    }

    private String cekAdmin(HttpSession session) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";
        if (!"ADMIN".equals(user.getPeran())) return "redirect:/dashboard";
        return null;
    }

    @GetMapping
    public String daftarKategori(HttpSession session, Model model) {
        String redirect = cekAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("kategoriList", kategoriService.daftar());
        return "kategori/index";
    }

    @PostMapping("/simpan")
    public String simpanKategori(@RequestParam("namaKategori") String namaKategori,
                                 HttpSession session, RedirectAttributes ra) {
        String redirect = cekAdmin(session);
        if (redirect != null) return redirect;
        try {
            kategoriService.tambah(namaKategori);
            ra.addFlashAttribute("success", "Kategori berhasil ditambahkan.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/kategori";
    }

    @PostMapping("/ubah/{id}")
    public String ubahKategori(@PathVariable Integer id,
                               @RequestParam("namaKategori") String namaKategori,
                               HttpSession session, RedirectAttributes ra) {
        String redirect = cekAdmin(session);
        if (redirect != null) return redirect;
        try {
            kategoriService.ubah(id, namaKategori);
            ra.addFlashAttribute("success", "Kategori berhasil diperbarui.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/kategori";
    }

    @PostMapping("/hapus/{id}")
    public String hapusKategori(@PathVariable Integer id, HttpSession session, RedirectAttributes ra) {
        String redirect = cekAdmin(session);
        if (redirect != null) return redirect;
        try {
            kategoriService.hapus(id);
            ra.addFlashAttribute("success", "Kategori berhasil dihapus.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/kategori";
    }
}
