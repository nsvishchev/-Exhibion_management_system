package com.project.exhibition_management.service;

import com.project.exhibition_management.DTO.User.UserAdminResponse;
import com.project.exhibition_management.DTO.User.UserMapper;
import com.project.exhibition_management.DTO.User.UserRequest;
import com.project.exhibition_management.DTO.User.UserResponse;
import com.project.exhibition_management.DTO.User.UserUpdateRequest;
import com.project.exhibition_management.Entity.Role;
import com.project.exhibition_management.Entity.User;
import com.project.exhibition_management.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder; // Добавляем

    public UserResponse createUser(UserRequest request) {
        // Проверка уникальности
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists");
        }

        // Хэшируем пароль перед сохранением
        String encodedPassword = passwordEncoder.encode(request.password());

        UserRequest userRequestWithEncodedPassword = new UserRequest(
                request.username(),
                request.email(),
                encodedPassword,
                request.role()
        );

        User user = userMapper.toEntity(userRequestWithEncodedPassword);
        userRepository.save(user);
        return userMapper.toResponse(user);
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<UserAdminResponse> getAllUsersAdmin() {
        return userRepository.findAll().stream()
                .map(userMapper::toAdminResponse)
                .collect(Collectors.toList());
    }

    public Optional<UserResponse> getUserById(Long id) {
        return userRepository.findById(id)
                .map(userMapper::toResponse);
    }

    public Optional<UserAdminResponse> getUserByIdAdmin(Long id) {
        return userRepository.findById(id)
                .map(userMapper::toAdminResponse);
    }

    public List<UserResponse> getUsersByRole(Role role) {
        return userRepository.findAll().stream()
                .filter(user -> user.getRole() == role)
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        userMapper.updateEntity(id, request);
        User updatedUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return userMapper.toResponse(updatedUser);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public Optional<UserResponse> getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(userMapper::toResponse);
    }

    public Optional<UserResponse> getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(userMapper::toResponse);
    }
}