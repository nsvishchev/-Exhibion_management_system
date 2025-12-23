package com.project.exhibition_management.DTO.Ticket;

import com.project.exhibition_management.Entity.TicketStatus;
import java.time.LocalDateTime;

public record TicketResponse(
        Long id,
        Long userId,
        String userName,
        Long exhibitionId,
        String exhibitionTitle,
        LocalDateTime purchaseDate,
        TicketStatus status,
        LocalDateTime createdAt
) {}