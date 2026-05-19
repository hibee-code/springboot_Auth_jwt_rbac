package com.auth.jwt.config;

import com.auth.jwt.entity.Permission;
import com.auth.jwt.entity.Role;
import com.auth.jwt.entity.RoleName;
import com.auth.jwt.entity.User;
import com.auth.jwt.repository.RoleRepository;
import com.auth.jwt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Initializes essential roles and a default admin user on startup.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:admin@example.com}")
    private String adminEmail;

    @Value("${app.admin.password:Admin@123}")
    private String adminPassword;

    @EventListener(ApplicationReadyEvent.class)
    public void initializeRolesAndAdmin() {
        Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                .orElseGet(() -> roleRepository.save(Role.builder()
                        .name(RoleName.ROLE_ADMIN)
                        .permissions(Set.of(Permission.USER_READ, Permission.USER_WRITE, Permission.USER_DELETE, Permission.USER_MANAGE, Permission.ROLE_MANAGE))
                        .build()));

        roleRepository.findByName(RoleName.ROLE_USER)
                .orElseGet(() -> roleRepository.save(Role.builder()
                        .name(RoleName.ROLE_USER)
                        .permissions(Set.of(Permission.USER_READ, Permission.USER_WRITE))
                        .build()));

        if (!userRepository.existsByEmail(adminEmail)) {
            userRepository.save(User.builder()
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .fullName("System Administrator")
                    .roles(Set.of(adminRole))
                    .build());
        }
    }
}
