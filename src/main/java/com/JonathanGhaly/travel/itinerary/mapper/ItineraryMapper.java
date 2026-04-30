package com.JonathanGhaly.travel.itinerary.mapper;


import com.JonathanGhaly.travel.itinerary.domain.Itinerary;
import com.JonathanGhaly.travel.itinerary.domain.ItineraryItem;
import com.JonathanGhaly.travel.itinerary.dto.ItineraryItemResponseDto;
import com.JonathanGhaly.travel.itinerary.dto.ItineraryResponseDto;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface ItineraryMapper {
    ItineraryResponseDto toResponse(Itinerary entity);
    ItineraryItemResponseDto toItemResponse(ItineraryItem item);
}