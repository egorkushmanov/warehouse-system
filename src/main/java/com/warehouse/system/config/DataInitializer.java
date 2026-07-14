package com.warehouse.system.config;

import com.warehouse.system.entity.Role;
import com.warehouse.system.entity.User;
import com.warehouse.system.repository.RoleRepository;
import com.warehouse.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        createUserIfNotExists("admin@shop.com", "admin123", "Admin User", "ADMIN");
        createUserIfNotExists("manager@shop.com", "manager123", "Manager User", "MANAGER");
        createUserIfNotExists("user@shop.com", "user123", "Default User", "USER");
    }

    private void createUserIfNotExists(String email, String rawPassword, String fullName, String roleName) {
        if (userRepository.findByEmail(email).isEmpty()) {
            Role role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new RuntimeException("Role not found: " + roleName));
            User user = User.builder()
                    .email(email)
                    .password(passwordEncoder.encode(rawPassword))
                    .fullName(fullName)
                    .role(role)
                    .enabled(true)
                    .build();
            userRepository.save(user);
            log.info("Created {} user: {} / {}", roleName, email, rawPassword);
        }
    }
}
