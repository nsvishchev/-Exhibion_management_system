package com.project.exhibition_management.DTO.User;

import com.project.exhibition_management.Entity.Role;
import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String email,
        Role role,
        LocalDateTime createdAt
) {}