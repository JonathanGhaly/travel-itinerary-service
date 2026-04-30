package com.JonathanGhaly.travel.itinerary.service;

import com.JonathanGhaly.travel.itinerary.domain.ItineraryItem;
import com.JonathanGhaly.travel.itinerary.dto.CreateItineraryItemRequestDto;

import java.util.UUID;

public interface ItineraryItemService {

    ItineraryItem addItem(UUID itineraryId,
                          CreateItineraryItemRequestDto request);

    ItineraryItem updateItem(UUID itineraryId,
                             UUID itemId,
                             CreateItineraryItemRequestDto request);

    void deleteItem(UUID itineraryId,
                    UUID itemId);
}