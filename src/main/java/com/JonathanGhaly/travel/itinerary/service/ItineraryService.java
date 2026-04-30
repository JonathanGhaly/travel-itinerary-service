package com.JonathanGhaly.travel.itinerary.service;


import com.JonathanGhaly.travel.itinerary.domain.Itinerary;
import com.JonathanGhaly.travel.itinerary.dto.CreateItineraryItemRequestDto;
import com.JonathanGhaly.travel.itinerary.dto.CreateItineraryRequestDto;
import com.JonathanGhaly.travel.itinerary.dto.UpdateItineraryRequestDto;

import java.util.List;
import java.util.UUID;

public interface ItineraryService {
    List<Itinerary> getAll();

    Itinerary create(CreateItineraryRequestDto request);

    List<Itinerary> getUserItineraries(UUID userId);

    Itinerary getById(UUID itineraryId, UUID userId);

    Itinerary update(UUID itineraryId, UpdateItineraryRequestDto request);

    void softDelete(UUID itineraryId);
}