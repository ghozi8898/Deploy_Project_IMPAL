package com.tup.Perpustakaan.service;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Penulis PDF minimal tanpa library tambahan: satu halaman selebar kertas struk 80 mm,
 * teks monospasi (font Courier bawaan PDF). Cukup untuk struk teks, dan tidak menambah dependensi Maven.
 */
public final class PdfStrukWriter {

    public static final int LEBAR_KARAKTER = 36;

    private static final float LEBAR_HALAMAN = 226f;   // sekitar 80 mm
    private static final float MARGIN = 16f;
    private static final float UKURAN_FONT = 8.5f;
    private static final float JARAK_BARIS = 11.5f;

    private PdfStrukWriter() {
    }

    public static byte[] render(List<String> baris) {
        float tinggi = Math.max(120f, baris.size() * JARAK_BARIS + MARGIN * 2 + 6f);

        StringBuilder isi = new StringBuilder();
        isi.append("BT\n/F1 ").append(UKURAN_FONT).append(" Tf\n");
        isi.append(JARAK_BARIS).append(" TL\n");
        isi.append(MARGIN).append(' ').append(tinggi - MARGIN - UKURAN_FONT).append(" Td\n");
        for (String b : baris) {
            isi.append('(').append(escape(b)).append(") Tj\nT*\n");
        }
        isi.append("ET\n");
        byte[] aliran = isi.toString().getBytes(StandardCharsets.ISO_8859_1);

        List<byte[]> objek = new ArrayList<>();
        objek.add(bytes("<< /Type /Catalog /Pages 2 0 R >>"));
        objek.add(bytes("<< /Type /Pages /Kids [3 0 R] /Count 1 >>"));
        objek.add(bytes("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + LEBAR_HALAMAN + " " + tinggi
                + "] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>"));
        objek.add(bytes("<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>"));

        ByteArrayOutputStream keluar = new ByteArrayOutputStream();
        tulis(keluar, "%PDF-1.4\n");
        int[] posisi = new int[6];
        for (int i = 0; i < objek.size(); i++) {
            posisi[i + 1] = keluar.size();
            tulis(keluar, (i + 1) + " 0 obj\n");
            keluar.writeBytes(objek.get(i));
            tulis(keluar, "\nendobj\n");
        }
        posisi[5] = keluar.size();
        tulis(keluar, "5 0 obj\n<< /Length " + aliran.length + " >>\nstream\n");
        keluar.writeBytes(aliran);
        tulis(keluar, "endstream\nendobj\n");

        int mulaiXref = keluar.size();
        tulis(keluar, "xref\n0 6\n0000000000 65535 f \n");
        for (int i = 1; i <= 5; i++) {
            tulis(keluar, String.format("%010d 00000 n \n", posisi[i]));
        }
        tulis(keluar, "trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n" + mulaiXref + "\n%%EOF\n");
        return keluar.toByteArray();
    }

    private static byte[] bytes(String s) {
        return s.getBytes(StandardCharsets.ISO_8859_1);
    }

    private static void tulis(ByteArrayOutputStream out, String s) {
        out.writeBytes(bytes(s));
    }

    /** Escape karakter khusus PDF dan ganti karakter di luar Latin-1 dengan tanda tanya. */
    static String escape(String teks) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < teks.length(); i++) {
            char c = teks.charAt(i);
            if (c == '(' || c == ')' || c == '\\') {
                sb.append('\\').append(c);
            } else if (c < 32 || c > 255) {
                sb.append('?');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
