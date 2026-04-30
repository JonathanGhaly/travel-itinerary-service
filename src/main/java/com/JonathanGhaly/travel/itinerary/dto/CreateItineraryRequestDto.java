package com.JonathanGhaly.travel.itinerary.dto;

import java.time.LocalDate;
import java.util.UUID;

public record CreateItineraryRequestDto (UUID userId,
                                         String title,
                                         String description,
                                         LocalDate startDate,
                                         LocalDate endDate,
                                         String timezone
){}