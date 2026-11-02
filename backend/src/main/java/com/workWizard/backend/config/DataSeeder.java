package com.workWizard.backend.config;

import com.workWizard.backend.domain.Role;
import com.workWizard.backend.domain.User;
import com.workWizard.backend.repo.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Seeds an ADMIN on first startup so the system is usable (SRS FR-1 needs an admin to exist).
@Component
public class DataSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String adminUser, adminPass, adminEmail;

    public DataSeeder(UserRepository users, PasswordEncoder encoder,
                      @Value("${app.seed.admin-username}") String adminUser,
                      @Value("${app.seed.admin-password}") String adminPass,
                      @Value("${app.seed.admin-email}") String adminEmail) {
        this.users = users;
        this.encoder = encoder;
        this.adminUser = adminUser;
        this.adminPass = adminPass;
        this.adminEmail = adminEmail;
    }

    @Override
    public void run(String... args) {
        if (users.existsByRole(Role.ADMIN)) return;
        User admin = new User();
        admin.setUsername(adminUser);
        admin.setEmail(adminEmail);
        admin.setPasswordHash(encoder.encode(adminPass));
        admin.setRole(Role.ADMIN);
        admin.setActive(true);
        users.save(admin);
        log.info("Seeded ADMIN user '{}'", adminUser);
    }
}
