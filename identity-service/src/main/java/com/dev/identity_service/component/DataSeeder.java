package com.dev.identity_service.component;

import com.dev.identity_service.constant.PredefinedRole;
import com.dev.identity_service.entity.Role;
import com.dev.identity_service.entity.User;
import com.dev.identity_service.repository.RoleRepository;
import com.dev.identity_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Set;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        clearRolesIfNeeded();   // ❗ Xóa role cũ (chỉ dùng ở dev/test nếu cần)
        seedRoles();
        seedUsers();
    }

    // ❌ XÓA TOÀN BỘ ROLE CŨ nếu có (để tránh tồn tại ROLE_ADMIN cũ)
    private void clearRolesIfNeeded() {
        if (roleRepository.count() > 2) {
            log.warn("Clearing old roles...");
            roleRepository.deleteAll();
        }
    }

    private void seedRoles() {
        if (!roleRepository.existsById(PredefinedRole.ADMIN_ROLE)) {
            roleRepository.save(Role.builder()
                    .name(PredefinedRole.ADMIN_ROLE)
                    .description("Administrator role")
                    .build());
        }

        if (!roleRepository.existsById(PredefinedRole.USER_ROLE)) {
            roleRepository.save(Role.builder()
                    .name(PredefinedRole.USER_ROLE)
                    .description("Standard user role")
                    .build());
        }
    }

    private void seedUsers() {
        createUserIfNotExists("admin", "admin@admin.com", Set.of(PredefinedRole.ADMIN_ROLE, PredefinedRole.USER_ROLE));
        createUserIfNotExists("user01", "user01@gmail.com", Set.of(PredefinedRole.USER_ROLE));
        createUserIfNotExists("user02", "user02@gmail.com", Set.of(PredefinedRole.USER_ROLE));
        createUserIfNotExists("user03", "user03@gmail.com", Set.of(PredefinedRole.USER_ROLE));
    }

    private void createUserIfNotExists(String username, String email, Set<String> roleNames) {
        if (userRepository.findByUsername(username).isPresent()) return;

        Set<Role> roles = new HashSet<>(roleRepository.findAllById(roleNames));

        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode("password"))
                .email(email)
                .roles(roles)
                .build();

        userRepository.save(user);
        log.info("Seeded user: {}", username);
    }
}
