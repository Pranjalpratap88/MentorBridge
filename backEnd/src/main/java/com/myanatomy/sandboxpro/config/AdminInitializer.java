package com.myanatomy.sandboxpro.config;

import com.myanatomy.sandboxpro.model.Role;
import com.myanatomy.sandboxpro.model.User;
import com.myanatomy.sandboxpro.model.UserRole;
import com.myanatomy.sandboxpro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByUsername("admin").isEmpty()) {
            // Create fresh admin
            User admin = User.builder()
                    .username("admin")
                    .email("admin@mentorbridge.com")
                    .fullName("System Administrator")
                    .password(passwordEncoder.encode("Admin@123"))
                    .userRole(UserRole.ADMIN)
                    .roles(Set.of(Role.ADMIN))
                    .emailVerified(true)
                    .accountEnabled(true)
                    .accountLocked(false)
                    .bio("System Administrator with full access")
                    .reputationPoints(0)
                    .build();
            userRepository.save(admin);
            log.info("==============================================");
            log.info("✅ Admin user created successfully!");
            log.info("Username: admin");
            log.info("Password: Admin@123");
            log.info("Email: admin@mentorbridge.com");
            log.info("==============================================");
        } else {
            // Update existing admin to ensure correct credentials
            userRepository.findByUsername("admin").ifPresent(admin -> {
                boolean updated = false;
                
                // Update password to Admin@123
                String newPassword = passwordEncoder.encode("Admin@123");
                if (!passwordEncoder.matches("Admin@123", admin.getPassword())) {
                    admin.setPassword(newPassword);
                    updated = true;
                    log.info("Admin password updated to: Admin@123");
                }
                
                // Ensure correct role and status
                if (admin.getUserRole() != UserRole.ADMIN) {
                    admin.setUserRole(UserRole.ADMIN);
                    updated = true;
                }
                if (!admin.getRoles().contains(Role.ADMIN)) {
                    admin.setRoles(Set.of(Role.ADMIN));
                    updated = true;
                }
                if (admin.getReputationPoints() != null && admin.getReputationPoints() != 0) {
                    admin.setReputationPoints(0);
                    updated = true;
                }
                if (!Boolean.TRUE.equals(admin.getEmailVerified())) {
                    admin.setEmailVerified(true);
                    updated = true;
                }
                if (!Boolean.TRUE.equals(admin.getAccountEnabled())) {
                    admin.setAccountEnabled(true);
                    updated = true;
                }
                
                if (updated) {
                    userRepository.save(admin);
                    log.info("✅ Admin account updated successfully");
                }
                
                log.info("==============================================");
                log.info("Admin Credentials:");
                log.info("Username: admin");
                log.info("Password: Admin@123");
                log.info("==============================================");
            });
        }
    }
}
