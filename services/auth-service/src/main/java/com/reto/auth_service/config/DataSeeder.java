package com.reto.auth_service.config;

import com.reto.auth_service.model.User;
import com.reto.auth_service.model.Role;
import com.reto.auth_service.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        // ADMIN
        if (userRepository.findByEmail("admin@prueba.com").isEmpty()) {
            User admin = new User();
            admin.setEmail("admin@prueba.com");
            admin.setPassword(passwordEncoder.encode("1234"));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }

        // USER
        if (userRepository.findByEmail("user@prueba.com").isEmpty()) {
            User user = new User();
            user.setEmail("user@prueba.com");
            user.setPassword(passwordEncoder.encode("1234"));
            user.setRole(Role.USER);
            userRepository.save(user);
        }
    }
}