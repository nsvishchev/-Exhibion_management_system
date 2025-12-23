package com.project.exhibition_management.DTO.Exhibition;

import com.project.exhibition_management.Entity.ExhibitionStatus;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record ExhibitionRequest(
        @NotBlank(message = "Title is required")
        @Size(min = 3, max = 255, message = "Title must be between 3 and 255 characters")
        String title,

        @Size(max = 5000, message = "Description too long")
        String description,

        @NotNull(message = "Status is required")
        ExhibitionStatus status,

        @NotNull(message = "Start date is required")
        @Future(message = "Start date must be in the future")
        LocalDateTime startDate,

        @NotNull(message = "End time is required")
        @Future(message = "End time must be in the future")
        LocalDateTime endTime,

        @Size(max = 500, message = "Location too long")
        String location,

        @NotNull(message = "Moderator ID is required")
        @Positive(message = "Moderator ID must be positive")
        Long moderatorId
) {
    // Валидация бизнес-логики
    @AssertTrue(message = "End time must be after start date")
    public boolean isEndTimeAfterStartDate() {
        return endTime == null || startDate == null || endTime.isAfter(startDate);
    }
}
