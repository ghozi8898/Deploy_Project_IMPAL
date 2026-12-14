package com.tup.Perpustakaan.controller;

import com.tup.Perpustakaan.service.NotifikasiService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;

/** Secured endpoint invoked by Vercel Cron; do not expose without CRON_SECRET. */
@RestController
public class VercelCronController {

    private final NotifikasiService notifikasiService;
    private final String cronSecret;

    public VercelCronController(NotifikasiService notifikasiService,
                                @Value("${CRON_SECRET:}") String cronSecret) {
        this.notifikasiService = notifikasiService;
        this.cronSecret = cronSecret;
    }

    @GetMapping("/api/cron/notifikasi")
    public ResponseEntity<Map<String, String>> runNotificationJob(
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        if (cronSecret == null || cronSecret.isBlank() || !isAuthorized(authorization)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("status", "unauthorized"));
        }

        notifikasiService.periksaKeterlambatanPada(LocalDate.now(ZoneId.of("Asia/Jakarta")));
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    private boolean isAuthorized(String authorization) {
        if (authorization == null) {
            return false;
        }
        byte[] expected = ("Bearer " + cronSecret).getBytes(StandardCharsets.UTF_8);
        byte[] actual = authorization.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expected, actual);
    }
}
