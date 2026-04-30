package com.JonathanGhaly.travel.itinerary.controller;

import com.JonathanGhaly.travel.itinerary.domain.Itinerary;
import com.JonathanGhaly.travel.itinerary.dto.*;
import com.JonathanGhaly.travel.itinerary.mapper.ItineraryItemMapper;
import com.JonathanGhaly.travel.itinerary.mapper.ItineraryMapper;
import com.JonathanGhaly.travel.itinerary.service.ItineraryItemService;
import com.JonathanGhaly.travel.itinerary.service.ItineraryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/v1/admin-itineraries")
@RequiredArgsConstructor
public class AdminItineraryController {

    private final @Qualifier("adminItineraryService") ItineraryService itineraryService;
    private final ItineraryItemService itemService;
    private final ItineraryMapper itineraryMapper;
    private final ItineraryItemMapper itemMapper;
    @PostMapping
    public ResponseEntity<ItineraryResponseDto> create(@Valid  @RequestBody CreateItineraryRequestDto request) {
        Itinerary itinerary = itineraryService.create(request);
        return ResponseEntity.ok(itineraryMapper.toResponse(itinerary));
    }
    @GetMapping("/user/{id}")
    public ResponseEntity<List<ItineraryResponseDto>> getMy(
            @PathVariable UUID id) {


        return ResponseEntity.ok(
                itineraryService.getUserItineraries(id)
                        .stream()
                        .map(itineraryMapper::toResponse)
                        .toList()
        );
    }
    @PutMapping("/{id}")
    public ResponseEntity<ItineraryResponseDto> update(
            @PathVariable UUID id,
            @RequestBody @Valid UpdateItineraryRequestDto request)
             {

        return ResponseEntity.ok(
                itineraryMapper.toResponse(
                        itineraryService.update(id, request)
                )
        );
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id ) {

        itineraryService.softDelete(id);
        return ResponseEntity.noContent().build();
    }

}