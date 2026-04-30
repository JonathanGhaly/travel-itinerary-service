package com.JonathanGhaly.travel.itinerary.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record ItineraryResponseDto(
        UUID uuid,
        String title,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        String timezone,
        Boolean isPublic,
        OffsetDateTime createdAt,
        List<ItineraryItemResponseDto> items
) {
}
