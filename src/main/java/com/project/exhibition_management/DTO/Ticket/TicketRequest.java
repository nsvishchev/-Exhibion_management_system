package com.project.exhibition_management.DTO.Ticket;

import com.project.exhibition_management.Entity.TicketStatus;
import jakarta.validation.constraints.NotNull;

public record TicketRequest(
        @NotNull(message = "User ID is required")
        Long userId,

        @NotNull(message = "Exhibition ID is required")
        Long exhibitionId,

        TicketStatus status
) {}