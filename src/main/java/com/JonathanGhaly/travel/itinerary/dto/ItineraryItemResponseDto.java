package com.JonathanGhaly.travel.itinerary.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record ItineraryItemResponseDto(
        UUID uuid,
        UUID poiId,
        LocalDate visitDate,
        LocalTime startTime,
        LocalTime endTime,
        Integer orderIndex,
        String notes
) {
}
