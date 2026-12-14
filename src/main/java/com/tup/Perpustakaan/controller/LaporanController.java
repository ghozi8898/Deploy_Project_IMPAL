package com.tup.Perpustakaan.controller;

import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.service.LaporanService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequestMapping("/laporan")
public class LaporanController {

    private final LaporanService laporanService;

    @Autowired
    public LaporanController(LaporanService laporanService) {
        this.laporanService = laporanService;
    }

    /** Laporan peminjaman per periode, khusus Admin (SKPL FR-12). */
    @GetMapping
    public String buatLaporan(@RequestParam(value = "start", required = false) String start,
                              @RequestParam(value = "end", required = false) String end,
                              HttpSession session, Model model) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";
        if (!"ADMIN".equals(user.getPeran())) return "redirect:/dashboard";

        LocalDate startDate = (start != null && !start.isBlank()) ? LocalDate.parse(start) : LocalDate.now().minusMonths(1);
        LocalDate endDate = (end != null && !end.isBlank()) ? LocalDate.parse(end) : LocalDate.now();

        if (startDate.isAfter(endDate)) {
            model.addAttribute("error", "Tanggal awal tidak boleh setelah tanggal akhir.");
            model.addAttribute("laporanList", java.util.Collections.emptyList());
        } else {
            model.addAttribute("laporanList", laporanService.buatLaporan(startDate, endDate));
        }
        model.addAttribute("start", startDate.toString());
        model.addAttribute("end", endDate.toString());
        return "laporan/index";
    }
}
