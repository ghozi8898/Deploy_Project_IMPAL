package com.tup.Perpustakaan.controller;

import com.tup.Perpustakaan.model.Pembayaran;
import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.service.KasirService;
import com.tup.Perpustakaan.service.LogAktivitasService;
import com.tup.Perpustakaan.service.PenggunaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Kasir denda dan biaya layanan, khusus Admin. */
@Controller
@RequestMapping("/kasir")
public class KasirController {

    private final KasirService kasirService;
    private final PenggunaService penggunaService;
    private final LogAktivitasService logAktivitasService;

    @Autowired
    public KasirController(KasirService kasirService,
                           PenggunaService penggunaService,
                           LogAktivitasService logAktivitasService) {
        this.kasirService = kasirService;
        this.penggunaService = penggunaService;
        this.logAktivitasService = logAktivitasService;
    }

    @GetMapping
    public String index(@RequestParam(value = "anggota", required = false) Integer idAnggota,
                        HttpSession session, Model model) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";
        if (!"ADMIN".equalsIgnoreCase(user.getPeran())) return "redirect:/dashboard";

        List<Pengguna> anggotaList = new ArrayList<>();
        for (Pengguna p : penggunaService.daftarPenggunaAktif()) {
            if (!"ADMIN".equalsIgnoreCase(p.getPeran())) {
                anggotaList.add(p);
            }
        }

        Pengguna anggotaDipilih = null;
        if (idAnggota != null) {
            for (Pengguna p : anggotaList) {
                if (idAnggota.equals(p.getIdPengguna())) {
                    anggotaDipilih = p;
                }
            }
        }

        model.addAttribute("user", user);
        model.addAttribute("anggotaList", anggotaList);
        model.addAttribute("anggotaDipilih", anggotaDipilih);
        model.addAttribute("tagihanList", anggotaDipilih == null
                ? new ArrayList<KasirService.TagihanDenda>()
                : kasirService.tagihanTertunda(anggotaDipilih.getIdPengguna()));
        model.addAttribute("layananList", kasirService.daftarLayananAktif());
        model.addAttribute("tarifDenda", kasirService.tarifDenda());
        model.addAttribute("activePage", "kasir");
        return "kasir/index";
    }

    /** Dipanggil dari browser saat kasir mengetik kode item. Mengembalikan JSON tanpa library tambahan. */
    @GetMapping(value = "/api/item", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String cariItem(@RequestParam("kode") String kode,
                           @RequestParam(value = "anggota", required = false) Integer idAnggota,
                           HttpSession session) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getPeran())) {
            return "{\"ok\":false,\"pesan\":\"Sesi berakhir, silakan login ulang.\"}";
        }
        Optional<KasirService.ItemKasir> hasil = kasirService.cariItem(kode, idAnggota);
        if (hasil.isEmpty()) {
            return "{\"ok\":false,\"pesan\":\"Kode tidak ditemukan. Coba kode buku atau kode layanan.\"}";
        }
        KasirService.ItemKasir i = hasil.get();
        return "{\"ok\":true"
                + ",\"kode\":" + json(i.getKode())
                + ",\"nama\":" + json(i.getNama())
                + ",\"jenis\":" + json(i.getJenis())
                + ",\"satuan\":" + json(i.getSatuan())
                + ",\"harga\":" + i.getHarga()
                + ",\"jumlahSaran\":" + i.getJumlahSaran()
                + ",\"idDetail\":" + (i.getIdDetail() == null ? 0 : i.getIdDetail())
                + ",\"info\":" + json(i.getInfo())
                + "}";
    }

    @PostMapping("/bayar")
    public String bayar(@RequestParam("idAnggota") Integer idAnggota,
                        @RequestParam(value = "kode", required = false) List<String> kode,
                        @RequestParam(value = "jumlah", required = false) List<Integer> jumlah,
                        @RequestParam(value = "idDetail", required = false) List<Integer> idDetail,
                        @RequestParam(value = "metode", defaultValue = "TUNAI") String metode,
                        @RequestParam(value = "diskon", defaultValue = "0") Integer diskon,
                        @RequestParam(value = "alasan", required = false) String alasan,
                        @RequestParam(value = "uang", defaultValue = "0") Long uang,
                        HttpSession session, RedirectAttributes redirectAttributes) {
        Pengguna user = (Pengguna) session.getAttribute("user");
        if (user == null) return "redirect:/login";
        if (!"ADMIN".equalsIgnoreCase(user.getPeran())) return "redirect:/dashboard";

        try {
            List<KasirService.BarisBayar> baris = new ArrayList<>();
            if (kode != null) {
                for (int i = 0; i < kode.size(); i++) {
                    int qty = (jumlah != null && i < jumlah.size() && jumlah.get(i) != null) ? jumlah.get(i) : 0;
                    Integer det = (idDetail != null && i < idDetail.size()) ? idDetail.get(i) : null;
                    baris.add(new KasirService.BarisBayar(kode.get(i), qty, det));
                }
            }
            Pembayaran p = kasirService.proses(idAnggota, user, baris, metode, diskon, alasan, uang);
            logAktivitasService.catat(user, "PEMBAYARAN", p.getNoStruk());
            return "redirect:/pembayaran/" + p.getIdPembayaran() + "/struk?baru=1";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/kasir?anggota=" + idAnggota;
        }
    }

    private static String json(String s) {
        if (s == null) return "\"\"";
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 32) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.append('"').toString();
    }
}
