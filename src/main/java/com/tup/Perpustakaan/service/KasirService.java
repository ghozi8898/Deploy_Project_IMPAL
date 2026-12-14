package com.tup.Perpustakaan.service;

import com.tup.Perpustakaan.model.Buku;
import com.tup.Perpustakaan.model.DetailPeminjaman;
import com.tup.Perpustakaan.model.DetailPembayaran;
import com.tup.Perpustakaan.model.LayananBiaya;
import com.tup.Perpustakaan.model.Pembayaran;
import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.repository.BukuRepository;
import com.tup.Perpustakaan.repository.DetailPeminjamanRepository;
import com.tup.Perpustakaan.repository.LayananBiayaRepository;
import com.tup.Perpustakaan.repository.PembayaranRepository;
import com.tup.Perpustakaan.repository.PenggunaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Logika kasir (Point of Sale) perpustakaan: cari item berdasarkan kode, hitung total,
 * validasi uang, simpan struk, dan rekap pendapatan.
 */
@Service
public class KasirService {

    public static final String KODE_DENDA = "DENDA";
    public static final long TARIF_DENDA_DEFAULT = 1000L;
    public static final int[] DISKON_DIIZINKAN = {0, 25, 50, 100};
    public static final int JUMLAH_MAKSIMAL = 9999;

    private final LayananBiayaRepository layananBiayaRepository;
    private final BukuRepository bukuRepository;
    private final DetailPeminjamanRepository detailPeminjamanRepository;
    private final PembayaranRepository pembayaranRepository;
    private final PenggunaRepository penggunaRepository;

    @Autowired
    public KasirService(LayananBiayaRepository layananBiayaRepository,
                        BukuRepository bukuRepository,
                        DetailPeminjamanRepository detailPeminjamanRepository,
                        PembayaranRepository pembayaranRepository,
                        PenggunaRepository penggunaRepository) {
        this.layananBiayaRepository = layananBiayaRepository;
        this.bukuRepository = bukuRepository;
        this.detailPeminjamanRepository = detailPeminjamanRepository;
        this.pembayaranRepository = pembayaranRepository;
        this.penggunaRepository = penggunaRepository;
    }

    // ------------------------------------------------------------------
    // Tipe bantu
    // ------------------------------------------------------------------

    /** Hasil pencarian kode: dipakai untuk menampilkan nama dan harga satuan di kasir. */
    public static class ItemKasir {
        private final String kode;
        private final String nama;
        private final String jenis;
        private final String satuan;
        private final long harga;
        private final int jumlahSaran;
        private final Integer idDetail;
        private final String info;

        public ItemKasir(String kode, String nama, String jenis, String satuan, long harga,
                         int jumlahSaran, Integer idDetail, String info) {
            this.kode = kode;
            this.nama = nama;
            this.jenis = jenis;
            this.satuan = satuan;
            this.harga = harga;
            this.jumlahSaran = jumlahSaran;
            this.idDetail = idDetail;
            this.info = info;
        }

        public String getKode() { return kode; }
        public String getNama() { return nama; }
        public String getJenis() { return jenis; }
        public String getSatuan() { return satuan; }
        public long getHarga() { return harga; }
        public int getJumlahSaran() { return jumlahSaran; }
        public Integer getIdDetail() { return idDetail; }
        public String getInfo() { return info; }
    }

    /** Denda keterlambatan yang belum dibayar milik satu anggota. */
    public static class TagihanDenda {
        private final Integer idDetail;
        private final String kodeBuku;
        private final String judul;
        private final String kodeTransaksi;
        private final LocalDate jatuhTempo;
        private final int hari;
        private final long tarif;

        public TagihanDenda(Integer idDetail, String kodeBuku, String judul, String kodeTransaksi,
                            LocalDate jatuhTempo, int hari, long tarif) {
            this.idDetail = idDetail;
            this.kodeBuku = kodeBuku;
            this.judul = judul;
            this.kodeTransaksi = kodeTransaksi;
            this.jatuhTempo = jatuhTempo;
            this.hari = hari;
            this.tarif = tarif;
        }

        public Integer getIdDetail() { return idDetail; }
        public String getKodeBuku() { return kodeBuku; }
        public String getJudul() { return judul; }
        public String getKodeTransaksi() { return kodeTransaksi; }
        public LocalDate getJatuhTempo() { return jatuhTempo; }
        public int getHari() { return hari; }
        public long getTarif() { return tarif; }
        public long getNominal() { return tarif * hari; }
    }

    /** Satu baris keranjang yang dikirim dari halaman kasir. */
    public static class BarisBayar {
        private final String kode;
        private final int jumlah;
        private final Integer idDetail;

        public BarisBayar(String kode, int jumlah, Integer idDetail) {
            this.kode = kode;
            this.jumlah = jumlah;
            this.idDetail = idDetail;
        }

        public String getKode() { return kode; }
        public int getJumlah() { return jumlah; }
        public Integer getIdDetail() { return idDetail; }
    }

    /** Satu baris rekap pendapatan per hari atau per bulan. */
    public static class RingkasanPendapatan {
        private final String periode;
        private int jumlahTransaksi;
        private long bruto;
        private long diskon;
        private long neto;
        private long dendaNeto;
        private int barPersen;

        public RingkasanPendapatan(String periode) {
            this.periode = periode;
        }

        public String getPeriode() { return periode; }
        public int getJumlahTransaksi() { return jumlahTransaksi; }
        public long getBruto() { return bruto; }
        public long getDiskon() { return diskon; }
        public long getNeto() { return neto; }
        public long getDendaNeto() { return dendaNeto; }
        public int getBarPersen() { return barPersen; }
    }

    // ------------------------------------------------------------------
    // Pencarian item dan tagihan
    // ------------------------------------------------------------------

    public long tarifDenda() {
        Optional<LayananBiaya> denda = layananBiayaRepository.findById(KODE_DENDA);
        if (denda.isPresent() && "AKTIF".equals(denda.get().getStatus())) {
            return denda.get().getTarif();
        }
        return TARIF_DENDA_DEFAULT;
    }

    public List<LayananBiaya> daftarLayananAktif() {
        return layananBiayaRepository.findByStatusOrderByKodeLayananAsc("AKTIF");
    }

    /** Fitur 1: masukkan kode, keluar nama dan harga satuan. Kode bisa kode layanan atau kode buku (denda). */
    @Transactional(readOnly = true)
    public Optional<ItemKasir> cariItem(String kodeInput, Integer idAnggota) {
        if (kodeInput == null || kodeInput.isBlank()) {
            return Optional.empty();
        }
        String kode = kodeInput.trim().toUpperCase();

        Optional<LayananBiaya> layanan = layananBiayaRepository.findById(kode);
        if (layanan.isPresent() && "AKTIF".equals(layanan.get().getStatus())) {
            LayananBiaya l = layanan.get();
            String jenis = KODE_DENDA.equals(l.getKodeLayanan()) ? "DENDA" : "LAYANAN";
            return Optional.of(new ItemKasir(l.getKodeLayanan(), l.getNama(), jenis, l.getSatuan(),
                    l.getTarif(), 1, null, "DENDA".equals(jenis) ? "Denda manual, isi jumlah hari" : "Layanan perpustakaan"));
        }

        Optional<Buku> buku = bukuRepository.findById(kode);
        if (buku.isPresent()) {
            Buku b = buku.get();
            long tarif = tarifDenda();
            DetailPeminjaman tertunda = null;
            if (idAnggota != null) {
                for (DetailPeminjaman d : detailPeminjamanRepository.findByBukuKodeBuku(b.getKodeBuku())) {
                    if (cocokTagihan(d, idAnggota)) {
                        tertunda = d;
                        break;
                    }
                }
            }
            String nama = "Denda terlambat: " + b.getJudul();
            if (tertunda != null) {
                int hari = tertunda.sisaHariDenda();
                return Optional.of(new ItemKasir(b.getKodeBuku(), nama, "DENDA", "hari", tarif,
                        hari, tertunda.getIdDetail(), "Terlambat " + hari + " hari, belum dibayar"));
            }
            return Optional.of(new ItemKasir(b.getKodeBuku(), nama, "DENDA", "hari", tarif,
                    1, null, "Tidak ada tagihan tertunda untuk anggota ini, isi jumlah hari manual"));
        }
        return Optional.empty();
    }

    private boolean cocokTagihan(DetailPeminjaman d, Integer idAnggota) {
        return d.getPeminjaman() != null
                && d.getPeminjaman().getPeminjam() != null
                && idAnggota.equals(d.getPeminjaman().getPeminjam().getIdPengguna())
                && d.sisaHariDenda() > 0;
    }

    @Transactional(readOnly = true)
    public List<TagihanDenda> tagihanTertunda(Integer idAnggota) {
        List<TagihanDenda> hasil = new ArrayList<>();
        if (idAnggota == null) {
            return hasil;
        }
        long tarif = tarifDenda();
        for (DetailPeminjaman d : detailPeminjamanRepository.findByPeminjamanPeminjamIdPengguna(idAnggota)) {
            if (cocokTagihan(d, idAnggota)) {
                hasil.add(new TagihanDenda(d.getIdDetail(), d.getBuku().getKodeBuku(), d.getBuku().getJudul(),
                        d.getPeminjaman().getKodeTransaksi(), d.getPeminjaman().getTglJatuhTempo(),
                        d.sisaHariDenda(), tarif));
            }
        }
        return hasil;
    }

    // ------------------------------------------------------------------
    // Pembayaran
    // ------------------------------------------------------------------

    /**
     * Fitur 2, 3, 5, 6: hitung total dari keranjang, terapkan diskon, validasi uang, lalu simpan struk.
     * Semua harga dibaca ulang dari database, angka dari browser tidak dipercaya.
     */
    @Transactional
    public Pembayaran proses(Integer idAnggota, Pengguna kasir, List<BarisBayar> baris, String metode,
                             int diskonPersen, String alasan, long uangDibayar) {
        if (idAnggota == null) {
            throw new IllegalArgumentException("Pilih anggota terlebih dahulu.");
        }
        Pengguna anggota = penggunaRepository.findById(idAnggota)
                .orElseThrow(() -> new IllegalArgumentException("Anggota tidak ditemukan."));
        if (baris == null || baris.isEmpty()) {
            throw new IllegalArgumentException("Keranjang masih kosong.");
        }

        String metodeBersih = metode == null ? "TUNAI" : metode.trim().toUpperCase();
        if (!"TUNAI".equals(metodeBersih) && !"QRIS".equals(metodeBersih)) {
            throw new IllegalArgumentException("Metode pembayaran tidak dikenal.");
        }

        boolean diskonSah = false;
        for (int d : DISKON_DIIZINKAN) {
            if (d == diskonPersen) {
                diskonSah = true;
            }
        }
        if (!diskonSah) {
            throw new IllegalArgumentException("Pilihan diskon tidak valid.");
        }
        String alasanBersih = alasan == null ? "" : alasan.trim();
        if (diskonPersen > 0 && alasanBersih.isEmpty()) {
            throw new IllegalArgumentException("Alasan wajib diisi untuk diskon atau pembebasan denda.");
        }
        if (alasanBersih.length() > 200) {
            alasanBersih = alasanBersih.substring(0, 200);
        }

        Pembayaran p = new Pembayaran();
        List<DetailPeminjaman> dilunasi = new ArrayList<>();
        long subtotal = 0L;

        for (BarisBayar b : baris) {
            ItemKasir item = cariItem(b.getKode(), idAnggota)
                    .orElseThrow(() -> new IllegalArgumentException("Kode item '" + b.getKode() + "' tidak ditemukan."));
            int jumlah = b.getJumlah();
            Integer idDetailBaris = null;

            if (b.getIdDetail() != null && b.getIdDetail() > 0) {
                DetailPeminjaman d = detailPeminjamanRepository.findById(b.getIdDetail())
                        .orElseThrow(() -> new IllegalArgumentException("Data peminjaman untuk denda tidak ditemukan."));
                if (!"DENDA".equals(item.getJenis()) || !cocokTagihan(d, idAnggota)
                        || !d.getBuku().getKodeBuku().equals(item.getKode())) {
                    throw new IllegalArgumentException("Tagihan denda untuk " + item.getKode() + " tidak valid atau sudah dibayar.");
                }
                if (dilunasi.contains(d)) {
                    throw new IllegalArgumentException("Tagihan denda " + item.getKode() + " dimasukkan dua kali.");
                }
                jumlah = d.sisaHariDenda();
                dilunasi.add(d);
                idDetailBaris = d.getIdDetail();
            }

            if (jumlah < 1 || jumlah > JUMLAH_MAKSIMAL) {
                throw new IllegalArgumentException("Jumlah untuk " + item.getKode() + " harus antara 1 dan " + JUMLAH_MAKSIMAL + ".");
            }

            DetailPembayaran dp = new DetailPembayaran(item.getKode(), item.getNama(), item.getJenis(),
                    item.getSatuan(), item.getHarga(), jumlah);
            dp.setIdDetailPeminjaman(idDetailBaris);
            p.tambahDetail(dp);
            subtotal += dp.getSubtotal();
        }

        long diskonNominal = subtotal * diskonPersen / 100L;
        long total = subtotal - diskonNominal;

        long dibayar;
        long kembalian;
        String refQris = null;
        if ("QRIS".equals(metodeBersih)) {
            dibayar = total;
            kembalian = 0L;
            refQris = "QRIS-SIM-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmmss"));
        } else {
            if (uangDibayar < total) {
                throw new IllegalArgumentException("Uang kurang Rp " + rupiah(total - uangDibayar) + ". Total tagihan Rp " + rupiah(total) + ".");
            }
            dibayar = uangDibayar;
            kembalian = uangDibayar - total;
        }

        p.setNoStruk(buatNoStruk());
        p.setStatus("PAID");
        p.setAnggota(anggota);
        p.setKasir(kasir);
        p.setWaktuBayar(LocalDateTime.now());
        p.setMetode(metodeBersih);
        p.setSubtotal(subtotal);
        p.setDiskonPersen(diskonPersen);
        p.setDiskonNominal(diskonNominal);
        p.setAlasanDiskon(diskonPersen > 0 ? alasanBersih : null);
        p.setTotal(total);
        p.setDibayar(dibayar);
        p.setKembalian(kembalian);
        p.setRefQris(refQris);

        Pembayaran tersimpan = pembayaranRepository.save(p);
        for (DetailPembayaran dp : tersimpan.getDetailList()) {
            if (dp.getIdDetailPeminjaman() == null) continue;
            for (DetailPeminjaman d : dilunasi) {
                if (d.getIdDetail().equals(dp.getIdDetailPeminjaman())) {
                    d.setDendaDibayarHari(d.getDendaDibayarHari() + dp.getJumlah());
                    detailPeminjamanRepository.save(d);
                }
            }
        }
        return tersimpan;
    }

    /** Nomor struk/kode transaksi berikutnya, dipakai juga oleh pembayaran QRIS mahasiswa. */
    public String buatNoStruk() {
        LocalDate hariIni = LocalDate.now();
        long urutan = pembayaranRepository.countByWaktuBayarBetween(
                hariIni.atStartOfDay(), hariIni.plusDays(1).atStartOfDay().minusNanos(1)) + 1;
        String awalan = "STR-" + hariIni.format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        String nomor = awalan + String.format("%04d", urutan);
        while (pembayaranRepository.existsByNoStruk(nomor)) {
            urutan++;
            nomor = awalan + String.format("%04d", urutan);
        }
        return nomor;
    }

    /** Format 12500 menjadi "12.500". */
    public static String rupiah(long nilai) {
        String s = Long.toString(Math.abs(nilai));
        StringBuilder sb = new StringBuilder();
        int hitung = 0;
        for (int i = s.length() - 1; i >= 0; i--) {
            sb.append(s.charAt(i));
            hitung++;
            if (hitung % 3 == 0 && i > 0) {
                sb.append('.');
            }
        }
        if (nilai < 0) {
            sb.append('-');
        }
        return sb.reverse().toString();
    }

    // ------------------------------------------------------------------
    // Riwayat dan laporan
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public Optional<Pembayaran> cariPembayaran(Integer id) {
        return pembayaranRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Pembayaran> riwayatSemua() {
        return pembayaranRepository.findAllByOrderByWaktuBayarDescIdPembayaranDesc();
    }

    @Transactional(readOnly = true)
    public List<Pembayaran> riwayatAnggota(Integer idPengguna) {
        return pembayaranRepository.findByAnggotaIdPenggunaOrderByWaktuBayarDescIdPembayaranDesc(idPengguna);
    }

    /** Fitur 8: rekap pendapatan denda dan layanan per hari atau per bulan. */
    @Transactional(readOnly = true)
    public List<RingkasanPendapatan> laporanPendapatan(LocalDate awal, LocalDate akhir, boolean bulanan) {
        List<Pembayaran> data = pembayaranRepository.findByWaktuBayarBetweenOrderByWaktuBayarAsc(
                awal.atStartOfDay(), akhir.plusDays(1).atStartOfDay().minusNanos(1));
        DateTimeFormatter format = DateTimeFormatter.ofPattern(bulanan ? "yyyy-MM" : "yyyy-MM-dd");
        Map<String, RingkasanPendapatan> peta = new LinkedHashMap<>();
        for (Pembayaran p : data) {
            if (!p.isPaid()) continue; // hanya transaksi lunas yang dihitung sebagai pendapatan
            String kunci = p.getWaktuBayar().format(format);
            RingkasanPendapatan r = peta.get(kunci);
            if (r == null) {
                r = new RingkasanPendapatan(kunci);
                peta.put(kunci, r);
            }
            r.jumlahTransaksi++;
            r.bruto += p.getSubtotal();
            r.diskon += p.getDiskonNominal();
            r.neto += p.getTotal();
            long subDenda = 0L;
            for (DetailPembayaran d : p.getDetailList()) {
                if ("DENDA".equals(d.getJenis())) {
                    subDenda += d.getSubtotal();
                }
            }
            // Diskon dibagi rata proporsional supaya pendapatan denda tetap bersih.
            r.dendaNeto += p.getSubtotal() == 0 ? 0 : subDenda * p.getTotal() / p.getSubtotal();
        }
        long tertinggi = 0L;
        for (RingkasanPendapatan r : peta.values()) {
            if (r.neto > tertinggi) {
                tertinggi = r.neto;
            }
        }
        for (RingkasanPendapatan r : peta.values()) {
            r.barPersen = tertinggi == 0 ? 0 : (int) Math.max(r.neto > 0 ? 2 : 0, r.neto * 100 / tertinggi);
        }
        return new ArrayList<>(peta.values());
    }
}
