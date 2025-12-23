package com.project.exhibition_management;

import com.project.exhibition_management.Entity.Role;
import com.project.exhibition_management.Entity.User;
import com.project.exhibition_management.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {


    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Удаляем старых пользователей (опционально)
        userRepository.deleteAll();

        // Создаем администратора
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@exhibition.com")
                    .password(passwordEncoder.encode("admin")) // Используем пароль "admin"
                    .role(Role.ROLE_ADMIN)
                    .createdAt(LocalDateTime.now())
                    .build();

            userRepository.save(admin);
            System.out.println("Admin user created: admin / admin");
        }

        // Создаем тестового модератора
        if (userRepository.findByUsername("moderator").isEmpty()) {
            User moderator = User.builder()
                    .username("moderator")
                    .email("moderator@exhibition.com")
                    .password(passwordEncoder.encode("moderator123"))
                    .role(Role.ROLE_MODERATOR)
                    .createdAt(LocalDateTime.now())
                    .build();

            userRepository.save(moderator);
            System.out.println("Moderator user created: moderator / moderator123");
        }

        // Создаем тестового пользователя
        if (userRepository.findByUsername("user").isEmpty()) {
            User user = User.builder()
                    .username("user")
                    .email("user@exhibition.com")
                    .password(passwordEncoder.encode("user123"))
                    .role(Role.ROLE_USER)
                    .createdAt(LocalDateTime.now())
                    .build();

            userRepository.save(user);
            System.out.println("Regular user created: user / user123");
        }
    }
}