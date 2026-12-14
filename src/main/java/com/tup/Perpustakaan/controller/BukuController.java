package com.tup.Perpustakaan.controller;

import com.tup.Perpustakaan.model.Buku;
import com.tup.Perpustakaan.model.Kategori;
import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.repository.BukuRepository;
import com.tup.Perpustakaan.repository.KategoriRepository;
import com.tup.Perpustakaan.service.BukuService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/buku")
public class BukuController {

    private final BukuService bukuService;
    private final KategoriRepository kategoriRepository;
    private final BukuRepository bukuRepository;

    @Autowired
    public BukuController(BukuService bukuService,
                          KategoriRepository kategoriRepository,
                          BukuRepository bukuRepository) {
        this.bukuService = bukuService;
        this.kategoriRepository = kategoriRepository;
        this.bukuRepository = bukuRepository;
    }

    @GetMapping
    public String daftarBuku(@RequestParam(value = "keyword", required = false) String keyword,
                             HttpSession session,
                             Model model) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        List<Buku> listBuku = (keyword != null && !keyword.trim().isEmpty())
                ? bukuService.cari(keyword)
                : bukuService.daftar();

        List<Kategori> kategoriList = kategoriRepository.findAll();

        model.addAttribute("user", user);
        model.addAttribute("bukuList", listBuku);
        model.addAttribute("kategoriList", kategoriList);
        model.addAttribute("keyword", keyword);
        model.addAttribute("totalBuku", bukuRepository.count());
        model.addAttribute("bukuTersedia", bukuRepository.countByStatusKetersediaan("TERSEDIA"));
        model.addAttribute("bukuDipinjam", bukuRepository.countByStatusKetersediaan("DIPINJAM"));
        model.addAttribute("activePage", "buku");

        return "buku/index";
    }

    @PostMapping("/tambah")
    public String tambahBuku(@ModelAttribute Buku buku,
                             @RequestParam("idKategori") Integer idKategori,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        // Validasi RBAC: Hanya role ADMIN yang boleh menambah buku
        if (!"ADMIN".equalsIgnoreCase(user.getPeran())) {
            redirectAttributes.addFlashAttribute("error", "Akses ditolak! Hanya Administrator yang memiliki hak untuk menambah data buku.");
            return "redirect:/buku";
        }

        try {
            bukuService.tambahBuku(buku, idKategori);
            redirectAttributes.addFlashAttribute("success", "Buku '" + buku.getJudul() + "' (" + buku.getKodeBuku() + ") berhasil ditambahkan ke database!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Gagal menambahkan buku: " + e.getMessage());
        }
        return "redirect:/buku";
    }

    @PostMapping("/edit")
    public String editBuku(@RequestParam("kodeBuku") String kodeBuku,
                           @ModelAttribute Buku buku,
                           @RequestParam("idKategori") Integer idKategori,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        // Validasi RBAC: Hanya role ADMIN yang boleh mengedit buku
        if (!"ADMIN".equalsIgnoreCase(user.getPeran())) {
            redirectAttributes.addFlashAttribute("error", "Akses ditolak! Hanya Administrator yang memiliki hak untuk mengubah data buku.");
            return "redirect:/buku";
        }

        try {
            bukuService.updateBuku(kodeBuku, buku, idKategori);
            redirectAttributes.addFlashAttribute("success", "Data buku (" + kodeBuku + ") berhasil diperbarui!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Gagal memperbarui buku: " + e.getMessage());
        }
        return "redirect:/buku";
    }

    @PostMapping("/hapus/{kodeBuku}")
    public String hapusBuku(@PathVariable String kodeBuku,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        // Validasi RBAC: Hanya role ADMIN yang boleh menghapus buku
        if (!"ADMIN".equalsIgnoreCase(user.getPeran())) {
            redirectAttributes.addFlashAttribute("error", "Akses ditolak! Hanya Administrator yang memiliki hak untuk menghapus data buku.");
            return "redirect:/buku";
        }

        try {
            String pesan = bukuService.hapusBuku(kodeBuku);
            redirectAttributes.addFlashAttribute("success", pesan);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Gagal menghapus buku: " + e.getMessage());
        }
        return "redirect:/buku";
    }

    // Keep backwards compatibility for skeleton method
    @PostMapping("/simpan")
    public String simpanBuku(@ModelAttribute Buku buku, HttpSession session, RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getPeran())) {
            redirectAttributes.addFlashAttribute("error", "Akses ditolak!");
            return "redirect:/buku";
        }
        bukuService.simpan(buku);
        return "redirect:/buku";
    }

    @PostMapping("/nonaktifkan/{kodeBuku}")
    public String nonaktifkanBuku(@PathVariable String kodeBuku, HttpSession session, RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getPeran())) {
            redirectAttributes.addFlashAttribute("error", "Akses ditolak!");
            return "redirect:/buku";
        }
        bukuService.nonaktifkan(kodeBuku);
        return "redirect:/buku";
    }
}
