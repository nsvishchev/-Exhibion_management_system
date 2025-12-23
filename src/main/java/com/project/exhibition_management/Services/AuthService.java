package com.project.exhibition_management.Services;

import com.project.exhibition_management.DTO.Auth.AuthRequest;
import com.project.exhibition_management.DTO.Auth.AuthResponse;
import com.project.exhibition_management.DTO.Auth.RegisterRequest;
import com.project.exhibition_management.DTO.User.UserRequest;
import com.project.exhibition_management.DTO.User.UserResponse;
import com.project.exhibition_management.Entity.Role;
import com.project.exhibition_management.Entity.User;
import com.project.exhibition_management.Repository.UserRepository;
import com.project.exhibition_management.Security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private com.project.exhibition_management.service.UserService userService;

    public AuthResponse authenticate(AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String jwt = jwtUtils.generateToken(
                org.springframework.security.core.userdetails.User
                        .withUsername(user.getUsername())
                        .password(user.getPassword())
                        .authorities(user.getAuthorities())
                        .build()
        );

        return new AuthResponse(
                jwt,
                user.getUsername(),
                user.getEmail(),
                user.getRole()
        );
    }

    public UserResponse register(RegisterRequest request) {
        // Проверка на существование пользователя
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists");
        }

        // Создание пользователя с ролью USER по умолчанию
        UserRequest userRequest = new UserRequest(
                request.username(),
                request.email(),
                passwordEncoder.encode(request.password()), // Хэшируем пароль
                Role.ROLE_USER
        );

        return userService.createUser(userRequest);
    }

    public AuthResponse registerAndLogin(RegisterRequest request) {
        // Регистрация
        UserResponse userResponse = register(request);

        // Автоматическая аутентификация после регистрации
        return authenticate(new AuthRequest(
                request.username(),
                request.password()
        ));
    }

    public UserResponse getCurrentUserResponse() {
        User user = getCurrentUser();
        if (user == null) {
            throw new RuntimeException("User not authenticated");
        }

        // Используем существующий UserMapper через UserService
        return userService.getUserById(user.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public Long getCurrentUserId() {
        User user = getCurrentUser();
        return user != null ? user.getId() : null;
    }

    public String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return null;
    }

    public User getCurrentUser() {
        String username = getCurrentUsername();
        if (username != null) {
            return userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
        }
        return null;
    }
}