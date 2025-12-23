package com.project.exhibition_management.DTO.User;

import com.project.exhibition_management.Entity.User;
import com.project.exhibition_management.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.NoSuchElementException;

@Component
public class UserMapper {

    @Autowired
    private UserRepository userRepository;

    public UserResponse toResponse(User user) {
        if (user == null) return null;

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }

    public UserAdminResponse toAdminResponse(User user) {
        if (user == null) return null;

        Long moderatedCount = user.getModeratedExhibitions() != null ?
                (long) user.getModeratedExhibitions().size() : 0L;
        Long ticketsCount = user.getTickets() != null ?
                (long) user.getTickets().size() : 0L;

        return new UserAdminResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                moderatedCount,
                ticketsCount,
                user.getCreatedAt()
        );
    }

    public User toEntity(UserRequest request) {
        return User.builder()
                .username(request.username())
                .email(request.email())
                .password(request.password()) // Пароль уже должен быть хэширован
                .role(request.role())
                .build();
    }

    public void updateEntity(Long userId, UserUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found with id: " + userId));

        if (request.username() != null && !request.username().equals(user.getUsername())) {
            if (userRepository.existsByUsername(request.username())) {
                throw new IllegalArgumentException("Username already exists");
            }
            user.setUsername(request.username());
        }

        if (request.email() != null && !request.email().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.email())) {
                throw new IllegalArgumentException("Email already exists");
            }
            user.setEmail(request.email());
        }

        if (request.password() != null) {
            user.setPassword(request.password()); // В реальном проекте здесь нужно хэширование
        }

        if (request.role() != null) {
            user.setRole(request.role());
        }
    }
}