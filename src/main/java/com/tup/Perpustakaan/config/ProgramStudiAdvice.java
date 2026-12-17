package com.tup.Perpustakaan.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;
import java.util.Map;

/** Menyediakan daftar fakultas dan prodi ke semua halaman yang memakai dropdown prodi. */
@ControllerAdvice
public class ProgramStudiAdvice {

    @ModelAttribute("fakultasProdi")
    public Map<String, List<String>> fakultasProdi() {
        return ProgramStudiCatalog.semua();
    }
}
