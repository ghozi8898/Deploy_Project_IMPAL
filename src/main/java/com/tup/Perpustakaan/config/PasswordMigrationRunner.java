package com.tup.Perpustakaan.config;

import com.tup.Perpustakaan.model.Pengguna;
import com.tup.Perpustakaan.repository.PenggunaRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Migrates legacy plaintext passwords to BCrypt once, without changing the
 * users' actual login passwords. Already-BCrypt values are left untouched.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class PasswordMigrationRunner implements ApplicationRunner {

    private final PenggunaRepository penggunaRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordMigrationRunner(PenggunaRepository penggunaRepository,
                                   PasswordEncoder passwordEncoder) {
        this.penggunaRepository = penggunaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<Pengguna> users = penggunaRepository.findAll();
        int migrated = 0;

        for (Pengguna user : users) {
            String storedPassword = user.getPassword();
            if (storedPassword == null || storedPassword.isBlank() || isBcryptHash(storedPassword)) {
                continue;
            }

            user.setPassword(passwordEncoder.encode(storedPassword));
            migrated++;
        }

        if (migrated > 0) {
            penggunaRepository.saveAll(users);
            System.out.println("[PasswordMigration] BCrypt migration completed for " + migrated + " account(s).");
        } else {
            System.out.println("[PasswordMigration] No plaintext passwords found.");
        }
    }

    private boolean isBcryptHash(String value) {
        return value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$");
    }
}
