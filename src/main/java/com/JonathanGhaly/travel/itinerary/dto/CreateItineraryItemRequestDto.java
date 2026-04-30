package com.JonathanGhaly.travel.itinerary.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record CreateItineraryItemRequestDto(
        UUID userId,
        UUID poiId,
        LocalDate visitDate,
        LocalTime startTime,
        LocalTime endTime,
        Integer orderIndex,
        String notes
) {
}
