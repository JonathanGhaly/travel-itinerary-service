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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/itineraries")
@RequiredArgsConstructor
public class ItineraryController {

    private final @Qualifier("userItineraryService") ItineraryService itineraryService;
    private final ItineraryItemService itemService;
    private final ItineraryMapper itineraryMapper;
    private final ItineraryItemMapper itemMapper;

    @PostMapping
    public ResponseEntity<ItineraryResponseDto> create(@Valid @RequestBody CreateItineraryRequestDto request) {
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

    /** Item endpoints **/
    @PostMapping("/{id}/items")
    public ResponseEntity<ItineraryItemResponseDto> addItem(
            @PathVariable UUID id,
            @RequestBody CreateItineraryItemRequestDto request
           ) {


        return ResponseEntity.ok(
                itemMapper.toItemResponse(
                        itemService.addItem(id, request)
                )
        );
    }

    @PutMapping("/{id}/items/{itemId}")
    public ResponseEntity<ItineraryItemResponseDto> updateItem(
            @PathVariable UUID id,
            @PathVariable UUID itemId,
            @RequestBody CreateItineraryItemRequestDto request) {


        return ResponseEntity.ok(
                itemMapper.toItemResponse(
                        itemService.updateItem(id, itemId, request)
                )
        );
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable UUID id,
            @PathVariable UUID itemId) {

        itemService.deleteItem(id, itemId);
        return ResponseEntity.noContent().build();
    }
}