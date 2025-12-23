package com.project.exhibition_management.DTO.Ticket;

import com.project.exhibition_management.DTO.User.UserResponse;
import com.project.exhibition_management.DTO.Exhibition.ExhibitionResponse;
import com.project.exhibition_management.Entity.TicketStatus;
import java.time.LocalDateTime;

public record TicketAdminResponse(
        Long id,
        UserResponse user,
        ExhibitionResponse exhibition,
        LocalDateTime purchaseDate,
        TicketStatus status,
        LocalDateTime createdAt
) {}