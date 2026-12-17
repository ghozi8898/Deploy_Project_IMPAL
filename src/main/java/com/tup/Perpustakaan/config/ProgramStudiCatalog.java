package com.tup.Perpustakaan.config;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Daftar fakultas dan program studi. Dipakai untuk dropdown dan validasi di server. */
public final class ProgramStudiCatalog {

    private static final Map<String, List<String>> DAFTAR = new LinkedHashMap<>();

    static {
        DAFTAR.put("Fakultas Ilmu Terapan (FIT)", List.of(
                "D3 Teknik Telekomunikasi"));
        DAFTAR.put("Fakultas Teknik Elektro (FTE)", List.of(
                "S1 Teknik Telekomunikasi",
                "S1 Teknik Elektro",
                "S1 Teknik Biomedis",
                "S1 Teknologi Pangan"));
        DAFTAR.put("Fakultas Rekayasa Industri (FRI)", List.of(
                "S1 Teknik Industri",
                "S1 Sistem Informasi",
                "S1 Digital Supply Chain (Teknik Logistik)"));
        DAFTAR.put("Fakultas Informatika (FIF)", List.of(
                "S1 Informatika (Teknik Informatika)",
                "S1 Rekayasa Perangkat Lunak",
                "S1 Sains Data"));
        DAFTAR.put("Fakultas Ekonomi dan Bisnis (FEB)", List.of(
                "S1 Digital Business (Bisnis Digital)"));
        DAFTAR.put("Fakultas Industri Kreatif (FIK)", List.of(
                "S1 Desain Komunikasi Visual",
                "S1 Desain Produk"));
    }

    private ProgramStudiCatalog() {
    }

    public static Map<String, List<String>> semua() {
        return Collections.unmodifiableMap(DAFTAR);
    }

    public static boolean valid(String prodi) {
        if (prodi == null) {
            return false;
        }
        for (List<String> daftar : DAFTAR.values()) {
            if (daftar.contains(prodi)) {
                return true;
            }
        }
        return false;
    }
}
