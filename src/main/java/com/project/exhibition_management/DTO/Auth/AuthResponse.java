package com.project.exhibition_management.DTO.Auth;

import com.project.exhibition_management.Entity.Role;

public record AuthResponse(
        String token,
        String username,
        String email,
        Role role,
        String tokenType
) {
    public AuthResponse(String token, String username, String email, Role role) {
        this(token, username, email, role, "Bearer");
    }
}