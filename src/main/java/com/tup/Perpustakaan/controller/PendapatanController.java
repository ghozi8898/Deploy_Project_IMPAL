package com.tup.Perpustakaan.controller;

import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.service.KasirService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/** Fitur 8: laporan pendapatan denda dan layanan, harian atau bulanan, khusus Admin. */
@Controller
@RequestMapping("/laporan/pendapatan")
public class PendapatanController {

    private final KasirService kasirService;

    @Autowired
    public PendapatanController(KasirService kasirService) {
        this.kasirService = kasirService;
    }

    @GetMapping
    public String pendapatan(@RequestParam(value = "mode", defaultValue = "harian") String mode,
                             @RequestParam(value = "start", required = false) String start,
                             @RequestParam(value = "end", required = false) String end,
                             HttpSession session, Model model) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";
        if (!"ADMIN".equalsIgnoreCase(user.getPeran())) return "redirect:/dashboard";

        boolean bulanan = "bulanan".equalsIgnoreCase(mode);
        LocalDate akhir = LocalDate.now();
        LocalDate awal = bulanan ? akhir.minusMonths(5).withDayOfMonth(1) : akhir.minusDays(29);
        try {
            if (start != null && !start.isBlank()) awal = LocalDate.parse(start);
            if (end != null && !end.isBlank()) akhir = LocalDate.parse(end);
        } catch (Exception e) {
            model.addAttribute("error", "Format tanggal tidak valid.");
        }

        List<KasirService.RingkasanPendapatan> baris;
        if (awal.isAfter(akhir)) {
            model.addAttribute("error", "Tanggal awal tidak boleh setelah tanggal akhir.");
            baris = Collections.emptyList();
        } else {
            baris = kasirService.laporanPendapatan(awal, akhir, bulanan);
        }

        int totalTransaksi = 0;
        long totalBruto = 0L;
        long totalDiskon = 0L;
        long totalNeto = 0L;
        long totalDenda = 0L;
        for (KasirService.RingkasanPendapatan r : baris) {
            totalTransaksi += r.getJumlahTransaksi();
            totalBruto += r.getBruto();
            totalDiskon += r.getDiskon();
            totalNeto += r.getNeto();
            totalDenda += r.getDendaNeto();
        }

        model.addAttribute("user", user);
        model.addAttribute("mode", bulanan ? "bulanan" : "harian");
        model.addAttribute("start", awal.toString());
        model.addAttribute("end", akhir.toString());
        model.addAttribute("barisList", baris);
        model.addAttribute("totalTransaksi", totalTransaksi);
        model.addAttribute("totalBruto", totalBruto);
        model.addAttribute("totalDiskon", totalDiskon);
        model.addAttribute("totalNeto", totalNeto);
        model.addAttribute("totalDenda", totalDenda);
        model.addAttribute("activePage", "laporan");
        return "laporan/pendapatan";
    }
}
