package com.tup.Perpustakaan.controller;

import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.repository.PenggunaRepository;
import com.tup.Perpustakaan.service.PenggunaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/pengguna")
public class PenggunaController {

    private final PenggunaService penggunaService;
    private final PenggunaRepository penggunaRepository;

    @Autowired
    public PenggunaController(PenggunaService penggunaService,
                              PenggunaRepository penggunaRepository) {
        this.penggunaService = penggunaService;
        this.penggunaRepository = penggunaRepository;
    }

    @GetMapping
    public String index(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        // Validasi RBAC: Hanya role ADMIN yang boleh mengakses halaman Data Pengguna
        if (!"ADMIN".equalsIgnoreCase(user.getPeran())) {
            redirectAttributes.addFlashAttribute("error", "Akses ditolak! Halaman Pengelolaan Data Pengguna hanya dapat diakses oleh Administrator.");
            return "redirect:/dashboard";
        }

        List<Pengguna> listPengguna = penggunaService.daftarSemua();

        model.addAttribute("user", user);
        model.addAttribute("penggunaList", listPengguna);
        model.addAttribute("totalPengguna", penggunaRepository.count());
        model.addAttribute("totalAdmin", penggunaRepository.countByPeran("ADMIN"));
        model.addAttribute("totalMahasiswa", penggunaRepository.countByPeran("USER"));
        model.addAttribute("totalAktif", penggunaRepository.countByStatus("AKTIF"));
        model.addAttribute("activePage", "pengguna");

        return "pengguna/index";
    }

    @PostMapping("/tambah")
    public String tambahPengguna(@ModelAttribute Pengguna pengguna,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        // Validasi RBAC
        if (!"ADMIN".equalsIgnoreCase(user.getPeran())) {
            redirectAttributes.addFlashAttribute("error", "Akses ditolak! Hanya Administrator yang dapat menambah data pengguna.");
            return "redirect:/dashboard";
        }

        try {
            penggunaService.tambahPengguna(pengguna);
            redirectAttributes.addFlashAttribute("success", "Pengguna baru '" + pengguna.getNama() + "' berhasil ditambahkan ke database!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Gagal menambahkan pengguna: " + e.getMessage());
        }
        return "redirect:/pengguna";
    }

    @PostMapping("/edit")
    public String editPengguna(@RequestParam("idPengguna") Integer idPengguna,
                               @ModelAttribute Pengguna pengguna,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        // Validasi RBAC
        if (!"ADMIN".equalsIgnoreCase(user.getPeran())) {
            redirectAttributes.addFlashAttribute("error", "Akses ditolak! Hanya Administrator yang dapat mengubah data pengguna.");
            return "redirect:/dashboard";
        }

        try {
            penggunaService.updatePengguna(idPengguna, pengguna);
            redirectAttributes.addFlashAttribute("success", "Data pengguna (" + pengguna.getNama() + ") berhasil diperbarui!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Gagal memperbarui pengguna: " + e.getMessage());
        }
        return "redirect:/pengguna";
    }

    @PostMapping("/hapus/{id}")
    public String hapusPengguna(@PathVariable Integer id,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        // Validasi RBAC
        if (!"ADMIN".equalsIgnoreCase(user.getPeran())) {
            redirectAttributes.addFlashAttribute("error", "Akses ditolak! Hanya Administrator yang dapat menghapus data pengguna.");
            return "redirect:/dashboard";
        }

        try {
            String pesan = penggunaService.hapusPengguna(id, user.getIdPengguna());
            redirectAttributes.addFlashAttribute("success", pesan);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Gagal menghapus pengguna: " + e.getMessage());
        }
        return "redirect:/pengguna";
    }

    // ==========================================
    // OPERASI RANCANGAN SESUAI DPPL HALAMAN 10 (FR-05) - Backwards Compatibility
    // ==========================================
    @PostMapping("/create")
    public String createUser(@ModelAttribute Pengguna pengguna, HttpSession session, RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getPeran())) {
            redirectAttributes.addFlashAttribute("error", "Akses ditolak! Hanya Administrator yang dapat membuat pengguna.");
            return "redirect:/dashboard";
        }
        penggunaService.save(pengguna);
        return "redirect:/pengguna";
    }

    @PostMapping("/update/{id}")
    public String updateUser(@PathVariable Integer id, @ModelAttribute Pengguna pengguna, HttpSession session, RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getPeran())) {
            redirectAttributes.addFlashAttribute("error", "Akses ditolak! Hanya Administrator yang dapat mengubah pengguna.");
            return "redirect:/dashboard";
        }
        pengguna.setIdPengguna(id);
        penggunaService.save(pengguna);
        return "redirect:/pengguna";
    }

    @PostMapping("/deactivate/{id}")
    public String deactivateUser(@PathVariable Integer id, HttpSession session, RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getPeran())) {
            redirectAttributes.addFlashAttribute("error", "Akses ditolak! Hanya Administrator yang dapat menonaktifkan pengguna.");
            return "redirect:/dashboard";
        }
        penggunaService.findById(id).ifPresent(p -> {
            p.setStatus("NONAKTIF");
            penggunaService.save(p);
        });
        return "redirect:/pengguna";
    }
}
