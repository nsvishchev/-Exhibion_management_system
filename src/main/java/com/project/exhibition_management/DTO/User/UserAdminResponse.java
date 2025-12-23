package com.project.exhibition_management.DTO.User;

import com.project.exhibition_management.Entity.Role;
import java.time.LocalDateTime;

public record UserAdminResponse(
        Long id,
        String username,
        String email,
        Role role,
        Long moderatedExhibitionsCount,
        Long ticketsCount,
        LocalDateTime createdAt
) {}