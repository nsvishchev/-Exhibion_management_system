package com.project.exhibition_management.Controller.Admin;

import com.project.exhibition_management.DTO.User.UserAdminResponse;
import com.project.exhibition_management.DTO.User.UserRequest;
import com.project.exhibition_management.DTO.User.UserResponse;
import com.project.exhibition_management.DTO.User.UserUpdateRequest;
import com.project.exhibition_management.Entity.Role;
import com.project.exhibition_management.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Validated
@RequestMapping("/api/admin/users")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")  // Используйте hasAuthority
public class AdminController {

    @Autowired
    private UserService userService;

    // Получить всех пользователей с полной информацией (для админа)
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<UserAdminResponse> getAllUsers() {
        return userService.getAllUsersAdmin();
    }

    // Создать нового пользователя (админ может задать любую роль)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserAdminResponse createUser(@Valid @RequestBody UserRequest request) {
        UserResponse createdUser = userService.createUser(request);
        return userService.getUserByIdAdmin(createdUser.id())
                .orElseThrow(() -> new RuntimeException("User not found after creation"));
    }

    // Получить пользователя по ID с полной информацией
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Optional<UserAdminResponse> getUserById(@PathVariable Long id) {
        return userService.getUserByIdAdmin(id);
    }

    // Получить пользователей по роли
    @GetMapping("/role/{role}")
    @ResponseStatus(HttpStatus.OK)
    public List<UserResponse> getUsersByRole(@PathVariable Role role) {
        return userService.getUsersByRole(role);
    }

    // Получить пользователя по email
    @GetMapping("/email/{email}")
    @ResponseStatus(HttpStatus.OK)
    public Optional<UserResponse> getUserByEmail(@PathVariable String email) {
        return userService.getUserByEmail(email);
    }

    // Обновить любого пользователя (админ может менять все поля)
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UserAdminResponse updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request
    ) {
        userService.updateUser(id, request);
        return userService.getUserByIdAdmin(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Изменить роль пользователя
    @PatchMapping("/{id}/role")
    @ResponseStatus(HttpStatus.OK)
    public UserAdminResponse updateUserRole(
            @PathVariable Long id,
            @RequestParam Role newRole
    ) {
        UserUpdateRequest updateRequest = new UserUpdateRequest(
                null,  // username не меняем
                null,  // email не меняем
                null,  // password не меняем
                newRole
        );
        userService.updateUser(id, updateRequest);
        return userService.getUserByIdAdmin(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Блокировка/разблокировка пользователя (добавить если есть статус)
    @PatchMapping("/{id}/toggle-active")
    @ResponseStatus(HttpStatus.OK)
    public UserAdminResponse toggleUserActive(@PathVariable Long id) {
        // Здесь можно добавить логику блокировки пользователя
        // если в User entity добавить поле isActive
        return userService.getUserByIdAdmin(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Удалить пользователя
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }

    // Получить статистику по пользователям
    @GetMapping("/statistics")
    @ResponseStatus(HttpStatus.OK)
    public UserStatistics getStatistics() {
        List<UserAdminResponse> allUsers = userService.getAllUsersAdmin();

        long totalUsers = allUsers.size();
        long adminCount = allUsers.stream()
                .filter(u -> u.role() == Role.ROLE_ADMIN)
                .count();
        long moderatorCount = allUsers.stream()
                .filter(u -> u.role() == Role.ROLE_MODERATOR)
                .count();
        long userCount = allUsers.stream()
                .filter(u -> u.role() == Role.ROLE_USER)
                .count();

        return new UserStatistics(totalUsers, adminCount, moderatorCount, userCount);
    }

    // DTO для статистики
    public record UserStatistics(
            long totalUsers,
            long adminCount,
            long moderatorCount,
            long userCount
    ) {}
}