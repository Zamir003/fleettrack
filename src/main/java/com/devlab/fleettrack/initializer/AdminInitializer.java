package com.devlab.fleettrack.initializer;

import com.devlab.fleettrack.config.properties.AdminProperties;
import com.devlab.fleettrack.entity.User;
import com.devlab.fleettrack.entity.enums.Role;
import com.devlab.fleettrack.repository.UserRepository;
import com.devlab.fleettrack.util.EmailUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminProperties adminProperties;

    public AdminInitializer(UserRepository userRepository,
                            PasswordEncoder passwordEncoder,
                            AdminProperties adminProperties) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminProperties = adminProperties;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.existsByRole(Role.ADMIN)) {
            log.debug("Admin user already exists, skipping initialization");
            return;
        }

        String email = EmailUtils.normalize(adminProperties.email());

        if (userRepository.existsByEmail(email)) {
            log.warn("No ADMIN exists, but a user with email {} already exists. Initial admin was not created", email);
            return;
        }

        User admin = new User(
                email,
                passwordEncoder.encode(adminProperties.password()),
                adminProperties.fullName().trim(),
                Role.ADMIN
        );
        userRepository.save(admin);

        log.info("Initial admin user created: {}", email);
    }
}
