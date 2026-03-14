package com.clinic.config;

import com.clinic.model.User;
import com.clinic.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        createIfNotFound("admin", "admin123", Set.of("ADMIN"));
        createIfNotFound("reception", "password", Set.of("RECEPTION"));
        createIfNotFound("doctor", "password", Set.of("DOCTOR"));
        createIfNotFound("cashier", "password", Set.of("CASHIER"));
        createIfNotFound("lab", "password", Set.of("LAB_TECH"));
        createIfNotFound("pharmacy", "password", Set.of("PHARMACIST"));
    }

    private void createIfNotFound(String username, String password, Set<String> roles) {
        if (userRepository.findByUsername(username).isEmpty()) {
            User user = new User(username, passwordEncoder.encode(password), roles);
            userRepository.save(user);
            System.out.println("Created user: " + username);
        }
    }
}
