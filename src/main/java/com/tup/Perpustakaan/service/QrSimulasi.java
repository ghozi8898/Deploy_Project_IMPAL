package com.tup.Perpustakaan.service;

/**
 * Membuat gambar mirip kode QR (SVG) untuk tampilan pembayaran. Ini rekayasa visual:
 * tiga penanda sudut, garis timing, dan modul acak dari kode transaksi. Tidak dapat dipindai.
 */
public final class QrSimulasi {

    private static final int N = 29;      // setara QR versi 3
    private static final int QUIET = 4;   // zona kosong di tepi

    private QrSimulasi() {
    }

    /** Hasil SVG memakai currentColor, jadi warnanya diatur dari CSS (.qris-kode). */
    public static String svg(String seed) {
        boolean[][] m = new boolean[N][N];
        boolean[][] kunci = new boolean[N][N];

        penanda(m, kunci, 0, 0);
        penanda(m, kunci, N - 7, 0);
        penanda(m, kunci, 0, N - 7);
        for (int i = 8; i < N - 8; i++) {
            m[6][i] = i % 2 == 0; kunci[6][i] = true;
            m[i][6] = i % 2 == 0; kunci[i][6] = true;
        }
        // pola penyelaras kecil di kanan bawah
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                int y = N - 7 + dy, x = N - 7 + dx;
                boolean tepi = Math.abs(dx) == 2 || Math.abs(dy) == 2;
                m[y][x] = tepi || (dx == 0 && dy == 0);
                kunci[y][x] = true;
            }
        }

        long s = (seed == null ? 1 : seed.hashCode()) * 2654435761L + 0x9E3779B9L;
        if (s == 0) s = 1;
        for (int y = 0; y < N; y++) {
            for (int x = 0; x < N; x++) {
                if (kunci[y][x]) continue;
                s ^= s << 13; s ^= s >>> 7; s ^= s << 17;
                m[y][x] = ((s >>> 11) & 3) != 0 ? ((s >>> 20) & 1) == 1 : false;
            }
        }

        int ukuran = N + QUIET * 2;
        StringBuilder d = new StringBuilder();
        for (int y = 0; y < N; y++) {
            int x = 0;
            while (x < N) {
                if (!m[y][x]) { x++; continue; }
                int mulai = x;
                while (x < N && m[y][x]) x++;
                d.append('M').append(mulai + QUIET).append(' ').append(y + QUIET)
                 .append('h').append(x - mulai).append("v1h-").append(x - mulai).append("z");
            }
        }
        return "<svg class=\"qris-kode\" xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 " + ukuran + " " + ukuran
                + "\" role=\"img\" aria-label=\"Kode QRIS simulasi\" shape-rendering=\"crispEdges\">"
                + "<path fill=\"currentColor\" d=\"" + d + "\"/></svg>";
    }

    private static void penanda(boolean[][] m, boolean[][] kunci, int x0, int y0) {
        for (int dy = -1; dy <= 7; dy++) {
            for (int dx = -1; dx <= 7; dx++) {
                int y = y0 + dy, x = x0 + dx;
                if (y < 0 || x < 0 || y >= N || x >= N) continue;
                boolean dalam = dx >= 0 && dx <= 6 && dy >= 0 && dy <= 6;
                boolean tepi = dx == 0 || dx == 6 || dy == 0 || dy == 6;
                boolean inti = dx >= 2 && dx <= 4 && dy >= 2 && dy <= 4;
                m[y][x] = dalam && (tepi || inti);
                kunci[y][x] = true;
            }
        }
    }
}
