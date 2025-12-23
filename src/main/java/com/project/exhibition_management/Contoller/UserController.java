package com.project.exhibition_management.Contoller;

import com.project.exhibition_management.DTO.User.UserRequest;
import com.project.exhibition_management.DTO.User.UserResponse;
import com.project.exhibition_management.DTO.User.UserUpdateRequest;
import com.project.exhibition_management.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@Validated
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    // Регистрация нового пользователя (доступно всем)
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse registerUser(@Valid @RequestBody UserRequest request) {
        // При регистрации по умолчанию ставим роль USER
        UserRequest userRequest = new UserRequest(
                request.username(),
                request.email(),
                request.password(),
                request.role() != null ? request.role() : com.project.exhibition_management.Entity.Role.ROLE_USER
        );
        return userService.createUser(userRequest);
    }

    // Получить информацию о своем профиле (только авторизованный пользователь)
    @GetMapping("/profile")
    @ResponseStatus(HttpStatus.OK)
    public UserResponse getMyProfile(@AuthenticationPrincipal org.springframework.security.core.userdetails.User userDetails) {
        String username = userDetails.getUsername();
        return userService.getUserByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Обновить свой профиль (только авторизованный пользователь)
    @PutMapping("/profile")
    @ResponseStatus(HttpStatus.OK)
    public UserResponse updateMyProfile(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User userDetails,
            @Valid @RequestBody UserUpdateRequest request
    ) {
        String username = userDetails.getUsername();
        UserResponse currentUser = userService.getUserByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Пользователь может обновлять только свои данные
        return userService.updateUser(currentUser.id(), request);
    }

    // Получить пользователя по ID (только для просмотра, без sensitive данных)
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Optional<UserResponse> getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    // Поиск по username (публичный доступ)
    @GetMapping("/username/{username}")
    @ResponseStatus(HttpStatus.OK)
    public Optional<UserResponse> getUserByUsername(@PathVariable String username) {
        return userService.getUserByUsername(username);
    }

}