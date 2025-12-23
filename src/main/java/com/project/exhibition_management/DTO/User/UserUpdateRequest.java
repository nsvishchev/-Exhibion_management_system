package com.project.exhibition_management.DTO.User;

import com.project.exhibition_management.Entity.Role;
import jakarta.validation.constraints.Email;

public record UserUpdateRequest(
        String username,
        @Email(message = "Email should be valid")
        String email,
        String password,
        Role role
) {}