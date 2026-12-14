package com.tup.Perpustakaan.controller;

import com.tup.Perpustakaan.service.PengembalianService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/pengembalian")
public class PengembalianController {

    private final PengembalianService pengembalianService;

    @Autowired
    public PengembalianController(PengembalianService pengembalianService) {
        this.pengembalianService = pengembalianService;
    }

    // ==========================================
    // OPERASI RANCANGAN SESUAI DPPL HALAMAN 11 (FR-08)
    // ==========================================
    @PostMapping("/proses/{idDetail}")
    public String kembalikanBuku(@PathVariable Integer idDetail) {
        pengembalianService.kembalikanBuku(idDetail);
        return "redirect:/pengembalian";
    }
}
