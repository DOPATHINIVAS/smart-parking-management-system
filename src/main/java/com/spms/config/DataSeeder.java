package com.spms.config;

import com.spms.entity.Role;
import com.spms.entity.User;
import com.spms.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * BUG FIX — "admin features always blocked"
 * ---------------------------------------------------------------------------
 * Root cause: AuthServiceImpl#signup() hard-codes every new account to
 * Role.USER (by design — vehicle owners self-register), and there was no
 * other code path, seed data, or endpoint that ever created a Role.ADMIN
 * user. SecurityConfig, the JWT claims, CustomUserDetailsService, and the
 * React app's isAdmin checks are all wired correctly — but with zero ADMIN
 * rows in the `users` table, every account that ever logged in was a USER,
 * so the Dashboard, Slot Management, Check-In/Out, Reports, and staff
 * Payments screens/endpoints were permanently inaccessible to everyone.
 *
 * Fix: on startup, if no ADMIN user exists yet, create one automatically
 * from configurable properties (see application.properties). The password
 * is BCrypt-hashed with the same PasswordEncoder bean the rest of the app
 * uses, so it works with login exactly like any other account.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${spms.admin.username:admin}")
    private String adminUsername;

    @Value("${spms.admin.password:Admin@123}")
    private String adminPassword;

    @Value("${spms.admin.fullname:Parking Administrator}")
    private String adminFullName;

    @Override
    public void run(String... args) {
        if (userRepository.existsByRole(Role.ADMIN)) {
            return; // an admin already exists, nothing to do
        }

        // Reuse the username if a USER account with that name already exists,
        // rather than failing on a unique-constraint clash.
        User admin = userRepository.findByUsername(adminUsername).orElseGet(User::new);
        admin.setUsername(adminUsername);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setFullName(adminFullName);
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);

        log.warn("=================================================================");
        log.warn(" No ADMIN account existed — a default one was created:");
        log.warn("   username: {}", adminUsername);
        log.warn("   password: {}", adminPassword);
        log.warn(" Log in with these, then change the password immediately.");
        log.warn(" Override spms.admin.username / spms.admin.password in");
        log.warn(" application.properties (or env vars) to change the defaults.");
        log.warn("=================================================================");
    }
}
