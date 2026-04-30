package com.JonathanGhaly.travel.itinerary.dto;

import java.util.UUID;

public record UpdateItineraryRequestDto(UUID userId,
                                        String title,
                                        String description,
                                        Boolean isPublic
) {
}
