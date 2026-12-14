/* Kasir denda: cari kode, keranjang, diskon, uang, kembalian.
   Angka di sini hanya untuk tampilan. Server menghitung ulang semuanya saat bayar. */
(function (root) {
    'use strict';

    function formatRp(n) {
        var neg = n < 0;
        var s = String(Math.abs(Math.round(n)));
        var out = '';
        for (var i = 0; i < s.length; i++) {
            if (i > 0 && (s.length - i) % 3 === 0) out += '.';
            out += s.charAt(i);
        }
        return (neg ? '-Rp ' : 'Rp ') + out;
    }

    function hitung(cart, diskonPersen) {
        var subtotal = 0;
        for (var i = 0; i < cart.length; i++) subtotal += cart[i].harga * cart[i].jumlah;
        var diskon = Math.floor(subtotal * diskonPersen / 100);
        return { subtotal: subtotal, diskon: diskon, total: subtotal - diskon };
    }

    /* Mengembalikan pesan masalah, atau null kalau boleh dibayar. */
    function validasi(cart, diskonPersen, alasan, metode, uang) {
        if (!cart.length) return 'Keranjang masih kosong.';
        var h = hitung(cart, diskonPersen);
        if (diskonPersen > 0 && !String(alasan || '').trim()) return 'Isi alasan untuk diskon atau pembebasan denda.';
        if (metode === 'TUNAI') {
            if (uang === '' || uang === null || isNaN(uang)) return h.total === 0 ? null : 'Masukkan jumlah uang.';
            if (uang < h.total) return 'Uang kurang ' + formatRp(h.total - uang) + '.';
        }
        return null;
    }

    function tambahKeKeranjang(cart, item, jumlah) {
        jumlah = Math.max(1, parseInt(jumlah, 10) || 1);
        var i;
        if (item.idDetail > 0) {
            for (i = 0; i < cart.length; i++) {
                if (cart[i].idDetail === item.idDetail) return { cart: cart, pesan: 'Tagihan denda ini sudah ada di keranjang.' };
            }
            cart.push({ kode: item.kode, nama: item.nama, jenis: item.jenis, satuan: item.satuan, harga: item.harga, jumlah: item.jumlahSaran, idDetail: item.idDetail });
            return { cart: cart, pesan: null };
        }
        for (i = 0; i < cart.length; i++) {
            if (cart[i].kode === item.kode && !(cart[i].idDetail > 0)) {
                cart[i].jumlah = Math.min(9999, cart[i].jumlah + jumlah);
                return { cart: cart, pesan: null };
            }
        }
        cart.push({ kode: item.kode, nama: item.nama, jenis: item.jenis, satuan: item.satuan, harga: item.harga, jumlah: jumlah, idDetail: 0 });
        return { cart: cart, pesan: null };
    }

    var api = { formatRp: formatRp, hitung: hitung, validasi: validasi, tambahKeKeranjang: tambahKeKeranjang };
    if (typeof module !== 'undefined' && module.exports) module.exports = api;
    root.KasirLogic = api;

    /* ---------- Bagian halaman (hanya jalan di browser dengan halaman kasir) ---------- */
    if (typeof document === 'undefined') return;
    var layout = document.querySelector('.kasir-layout');
    if (!layout) return;

    var anggota = layout.getAttribute('data-anggota');
    var apiUrl = layout.getAttribute('data-api');
    var kunci = 'kasirCart:' + anggota;
    var cart = [];
    var ditemukan = null;

    var el = function (id) { return document.getElementById(id); };
    var isi = el('isiKeranjang'), tabel = el('tabelKeranjang'), kosong = el('keranjangKosong');
    var selDiskon = el('pilihDiskon'), inAlasan = el('inputAlasan'), inUang = el('inputUang');
    var btnBayar = el('btnBayar'), pesan = el('pesanForm');

    try { cart = JSON.parse(sessionStorage.getItem(kunci) || '[]'); } catch (e) { cart = []; }
    if (!Array.isArray(cart)) cart = [];

    function simpan() { try { sessionStorage.setItem(kunci, JSON.stringify(cart)); } catch (e) { /* abaikan */ } }
    function metode() { return document.querySelector('input[name="metode"]:checked').value; }
    function diskon() { return parseInt(selDiskon.value, 10) || 0; }

    function sel(teks, kelas) {
        var td = document.createElement('td');
        if (kelas) td.className = kelas;
        td.textContent = teks;
        return td;
    }

    function gambar() {
        isi.textContent = '';
        cart.forEach(function (c, idx) {
            var tr = document.createElement('tr');
            var tdNama = document.createElement('td');
            tdNama.textContent = c.nama;
            var kecil = document.createElement('small');
            kecil.textContent = c.kode + (c.idDetail > 0 ? ' / denda tercatat' : '');
            tdNama.appendChild(document.createElement('br'));
            tdNama.appendChild(kecil);
            tr.appendChild(tdNama);
            tr.appendChild(sel(formatRp(c.harga) + ' / ' + c.satuan, 'angka'));

            var tdQty = document.createElement('td');
            var qty = document.createElement('input');
            qty.type = 'number'; qty.min = '1'; qty.max = '9999'; qty.value = c.jumlah;
            qty.className = 'form-input kasir-qty';
            qty.setAttribute('aria-label', 'Jumlah ' + c.nama);
            if (c.idDetail > 0) { qty.readOnly = true; qty.title = 'Jumlah hari mengikuti catatan peminjaman'; }
            qty.addEventListener('change', function () {
                var v = Math.max(1, Math.min(9999, parseInt(qty.value, 10) || 1));
                cart[idx].jumlah = v; qty.value = v; simpan(); segarkan();
            });
            tdQty.appendChild(qty);
            tr.appendChild(tdQty);

            tr.appendChild(sel(formatRp(c.harga * c.jumlah), 'angka'));
            var tdHapus = document.createElement('td');
            var hapus = document.createElement('button');
            hapus.type = 'button'; hapus.className = 'btn-cancel kasir-hapus'; hapus.textContent = 'Hapus';
            hapus.setAttribute('aria-label', 'Hapus ' + c.nama);
            hapus.addEventListener('click', function () { cart.splice(idx, 1); simpan(); gambar(); segarkan(); });
            tdHapus.appendChild(hapus);
            tr.appendChild(tdHapus);
            isi.appendChild(tr);
        });
        tabel.hidden = cart.length === 0;
        kosong.hidden = cart.length !== 0;
    }

    function segarkan() {
        var d = diskon();
        var h = hitung(cart, d);
        el('outSubtotal').textContent = formatRp(h.subtotal);
        el('barisDiskon').hidden = d === 0;
        el('lblDiskon').textContent = d === 100 ? 'Bebas denda 100%' : 'Diskon ' + d + '%';
        el('outDiskon').textContent = '-' + formatRp(h.diskon);
        el('outTotal').textContent = formatRp(h.total);
        el('barisAlasan').hidden = d === 0;
        var qris = metode() === 'QRIS';
        el('barisUang').hidden = qris;
        el('infoQris').hidden = !qris;

        var uang = inUang.value === '' ? '' : Number(inUang.value);
        var kemb = el('outKembalian');
        if (qris) {
            kemb.textContent = '';
        } else if (uang === '' || isNaN(uang)) {
            kemb.textContent = h.total === 0 ? 'Tidak ada yang perlu dibayar.' : 'Masukkan jumlah uang.';
            kemb.className = 'kasir-kembalian';
        } else if (uang < h.total) {
            kemb.textContent = 'Uang kurang ' + formatRp(h.total - uang) + '.';
            kemb.className = 'kasir-kembalian kurang';
        } else {
            kemb.textContent = 'Kembalian ' + formatRp(uang - h.total);
            kemb.className = 'kasir-kembalian cukup';
        }
        var masalah = validasi(cart, d, inAlasan.value, metode(), uang);
        btnBayar.disabled = masalah !== null;
        pesan.textContent = (cart.length && d > 0 && !inAlasan.value.trim()) ? 'Isi alasan untuk diskon atau pembebasan denda.' : '';
    }

    function tampilHasil(teks, kelas) {
        var box = el('hasilItem');
        box.textContent = '';
        box.className = 'kasir-hasil ' + (kelas || '');
        var p = document.createElement('p');
        p.textContent = teks;
        box.appendChild(p);
        return box;
    }

    function tampilItem(item) {
        ditemukan = item;
        var box = el('hasilItem');
        box.textContent = '';
        box.className = 'kasir-hasil ada';
        var judul = document.createElement('strong'); judul.textContent = item.nama;
        var harga = document.createElement('div'); harga.className = 'kasir-hasil-harga';
        harga.textContent = 'Harga satuan ' + formatRp(item.harga) + ' / ' + item.satuan;
        var info = document.createElement('small'); info.textContent = item.info;
        box.appendChild(judul); box.appendChild(harga); box.appendChild(info);

        var baris = document.createElement('div'); baris.className = 'kasir-kode-input';
        var qty = document.createElement('input');
        qty.type = 'number'; qty.min = '1'; qty.max = '9999'; qty.value = item.jumlahSaran; qty.id = 'qtyBaru';
        qty.className = 'form-input';
        qty.setAttribute('aria-label', 'Jumlah ' + item.satuan);
        if (item.idDetail > 0) qty.readOnly = true;
        var tambah = document.createElement('button');
        tambah.type = 'button'; tambah.className = 'btn-primary'; tambah.textContent = 'Tambah ke keranjang';
        function lakukan() {
            var r = tambahKeKeranjang(cart, ditemukan, qty.value);
            cart = r.cart; simpan(); gambar(); segarkan();
            if (r.pesan) { tampilHasil(r.pesan, 'galat'); } else { el('hasilItem').textContent = ''; el('hasilItem').className = 'kasir-hasil'; }
            el('inputKode').value = ''; el('inputKode').focus();
        }
        tambah.addEventListener('click', lakukan);
        qty.addEventListener('keydown', function (e) { if (e.key === 'Enter') { e.preventDefault(); lakukan(); } });
        baris.appendChild(qty); baris.appendChild(tambah);
        box.appendChild(baris);
        if (!qty.readOnly) { qty.focus(); qty.select(); } else { tambah.focus(); }
    }

    el('formKode').addEventListener('submit', function (e) {
        e.preventDefault();
        var kode = el('inputKode').value.trim();
        if (!kode) { tampilHasil('Ketik kode buku atau kode layanan dulu.', 'galat'); return; }
        tampilHasil('Mencari ' + kode + '...', '');
        fetch(apiUrl + '?kode=' + encodeURIComponent(kode) + '&anggota=' + encodeURIComponent(anggota), { credentials: 'same-origin' })
            .then(function (r) { return r.json(); })
            .then(function (d) { if (d.ok) tampilItem(d); else tampilHasil(d.pesan, 'galat'); })
            .catch(function () { tampilHasil('Tidak bisa menghubungi server. Coba lagi.', 'galat'); });
    });

    Array.prototype.forEach.call(document.querySelectorAll('.btn-tambah-tagihan'), function (b) {
        b.addEventListener('click', function () {
            el('inputKode').value = b.getAttribute('data-kode');
            el('formKode').dispatchEvent(new Event('submit', { cancelable: true }));
        });
    });

    selDiskon.addEventListener('change', segarkan);
    inAlasan.addEventListener('input', segarkan);
    inUang.addEventListener('input', segarkan);
    Array.prototype.forEach.call(document.querySelectorAll('input[name="metode"]'), function (r) { r.addEventListener('change', segarkan); });
    el('btnKosongkan').addEventListener('click', function () { cart = []; simpan(); gambar(); segarkan(); });

    el('formBayar').addEventListener('submit', function (e) {
        var masalah = validasi(cart, diskon(), inAlasan.value, metode(), inUang.value === '' ? '' : Number(inUang.value));
        if (masalah) { e.preventDefault(); pesan.textContent = masalah; return; }
        var tujuan = el('isiHidden');
        tujuan.textContent = '';
        cart.forEach(function (c) {
            [['kode', c.kode], ['jumlah', c.jumlah], ['idDetail', c.idDetail || 0]].forEach(function (p) {
                var h = document.createElement('input');
                h.type = 'hidden'; h.name = p[0]; h.value = p[1];
                tujuan.appendChild(h);
            });
        });
        if (metode() === 'QRIS') inUang.value = '0';
    });

    gambar();
    segarkan();
})(typeof window !== 'undefined' ? window : this);
