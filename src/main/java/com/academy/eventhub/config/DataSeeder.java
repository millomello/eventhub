package com.academy.eventhub.config;

import com.academy.eventhub.model.Role;
import com.academy.eventhub.model.RoleName;
import com.academy.eventhub.model.User;
import com.academy.eventhub.repository.RoleRepository;
import com.academy.eventhub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedData() {
        return args -> {
            for (RoleName roleName : RoleName.values()) {
                roleRepository.findByName(roleName).orElseGet(() -> {
                    Role role = new Role();
                    role.setName(roleName);
                    return roleRepository.save(role);
                });
            }

            if (!userRepository.existsByEmail("admin@eventhub.local")) {
                Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                        .orElseThrow(() -> new IllegalStateException("Role ADMIN not found"));

                User admin = new User();
                admin.setEmail("admin@eventhub.local");
                admin.setPassword(passwordEncoder.encode("password"));
                admin.setRole(adminRole);
                admin.setBanned(false);

                userRepository.save(admin);
            }
        };
    }
}
