package com.project.exhibition_management.DTO.Ticket;

import com.project.exhibition_management.Entity.TicketStatus;

public record TicketUpdateRequest(
        Long userId,
        Long exhibitionId,
        TicketStatus status
) {}