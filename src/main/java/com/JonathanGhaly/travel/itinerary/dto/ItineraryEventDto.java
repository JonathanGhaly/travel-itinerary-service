package com.JonathanGhaly.travel.itinerary.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ItineraryEventDto {
    UUID itineraryId;
    private UUID userId;
    private String status; // e.g., CREATED, UPDATED, DELETED
    private long timestamp;
}
