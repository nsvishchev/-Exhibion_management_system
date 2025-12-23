package com.project.exhibition_management.DTO.Exhibition;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.project.exhibition_management.Entity.ExhibitionStatus;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ExhibitionResponse(
        Long id,
        String title,
        String description,
        ExhibitionStatus status,
        LocalDateTime startDate,
        LocalDateTime endTime,
        String location,

        // Вложенный DTO для модератора
        ModeratorInfo moderator,

        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    // Вложенный DTO для информации о модераторе
    public record ModeratorInfo(
            Long id,
            String username,
            String email
    ) {}

    // Вложенный DTO для статистики билетов
    public record TicketStats(
            int totalTickets,
            int soldTickets,
            int availableTickets
    ) {}
}
