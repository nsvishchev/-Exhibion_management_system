package com.project.exhibition_management.DTO.Exhibition;

import com.project.exhibition_management.Entity.ExhibitionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ExhibitionAdminResponse(
        Long id,
        String title,
        String description,
        ExhibitionStatus status,
        LocalDateTime startDate,
        LocalDateTime endTime,
        String location,

        ModeratorInfo moderator,
        List<TicketInfo> tickets,  // Подробная информация о билетах

        LocalDateTime createdAt,
        LocalDateTime updatedAt,

        // Административные поля
        boolean isActive,
        String createdBy,
        LocalDateTime lastModifiedBy
) {
    public record ModeratorInfo(
            Long id,
            String username,
            String email,
            String phone  // Только для админов
    ) {}

    public record TicketInfo(
            Long id,
            String ticketNumber,
            String buyerEmail,
            LocalDateTime purchaseDate,
            String status,
            BigDecimal price
    ) {}
}
