package com.polling.config;

import com.polling.model.Role;
import com.polling.model.User;
import com.polling.repository.UserRepository;
import com.polling.util.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Seeds an initial ADMIN account when configured via environment variables.
 * Never hardcodes credentials or exposes public admin registration.
 */
@Component
@Order(2)
public class AdminBootstrapConfig implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapConfig.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminEmail;
    private final String adminPassword;

    public AdminBootstrapConfig(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.username:}") String adminUsername,
            @Value("${app.admin.email:}") String adminEmail,
            @Value("${app.admin.password:}") String adminPassword
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = ValidationUtils.normalizeText(adminUsername);
        this.adminEmail = ValidationUtils.normalizeEmail(adminEmail);
        this.adminPassword = adminPassword == null ? "" : adminPassword;
    }

    @Override
    public void run(String... args) {
        if (adminUsername.isEmpty() || adminEmail.isEmpty() || adminPassword.isEmpty()) {
            return;
        }

        if (userRepository.existsByEmailIgnoreCase(adminEmail) || userRepository.existsByUsernameIgnoreCase(adminUsername)) {
            return;
        }

        User admin = new User(
                adminUsername,
                adminEmail,
                passwordEncoder.encode(adminPassword),
                Role.ADMIN,
                Instant.now()
        );
        userRepository.save(admin);
        log.info("Bootstrapped initial ADMIN account for username '{}'", adminUsername);
    }
}
