package com.project.exhibition_management.DTO.Exhibition;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.project.exhibition_management.Entity.ExhibitionStatus;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ExhibitionUpdateRequest(
        @Size(min = 3, max = 255)
        String title,

        @Size(max = 5000)
        String description,

        ExhibitionStatus status,

        @Future
        LocalDateTime startDate,

        @Future
        LocalDateTime endTime,

        @Size(max = 500)
        String location,

        @Positive
        Long moderatorId
) {
    @AssertTrue(message = "End time must be after start date")
    public boolean isValidDates() {
        if (endTime == null || startDate == null) return true;
        return endTime.isAfter(startDate);
    }
}
