package com.JonathanGhaly.travel.itinerary.service.impl;

import com.JonathanGhaly.travel.itinerary.domain.Itinerary;
import com.JonathanGhaly.travel.itinerary.domain.ItineraryItem;
import com.JonathanGhaly.travel.itinerary.dto.CreateItineraryItemRequestDto;
import com.JonathanGhaly.travel.itinerary.repository.ItineraryRepository;
import com.JonathanGhaly.travel.itinerary.service.ItineraryItemService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ItineraryItemServiceImpl implements ItineraryItemService {

    private final ItineraryRepository itineraryRepository;

    @Override
    public ItineraryItem addItem(UUID itineraryId,
                                   CreateItineraryItemRequestDto request) {
        String userId = getCurrentUserId();
        Itinerary itinerary = itineraryRepository
                .findByUuidAndUserId(itineraryId, UUID.fromString(userId))
                .orElseThrow(() -> new EntityNotFoundException("Itinerary not found"));

        validateTimeConflict(itinerary, request);

        ItineraryItem item = ItineraryItem.builder()
                .uuid(UUID.randomUUID())
                .itinerary(itinerary)
                .poiId(request.poiId())
                .visitDate(request.visitDate())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .orderIndex(request.orderIndex())
                .notes(request.notes())
                .build();

        itinerary.getItems().add(item);

        return item;
    }

    @Override
    public ItineraryItem updateItem(UUID itineraryId,
                                    UUID itemId,
                                    CreateItineraryItemRequestDto request) {
        String userId = getCurrentUserId();

        Itinerary itinerary = itineraryRepository
                .findByUuidAndUserId(itineraryId, UUID.fromString(userId))
                .orElseThrow(() -> new EntityNotFoundException("Itinerary not found"));

        ItineraryItem item = itinerary.getItems()
                .stream()
                .filter(i -> i.getUuid().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Item not found"));

        validateTimeConflictExcluding(itinerary, request, itemId);

        item.setPoiId(request.poiId());
        item.setVisitDate(request.visitDate());
        item.setStartTime(request.startTime());
        item.setEndTime(request.endTime());
        item.setOrderIndex(request.orderIndex());
        item.setNotes(request.notes());

        return item;
    }

    @Override
    public void deleteItem(UUID itineraryId,
                           UUID itemId) {

        String userId = getCurrentUserId();
        Itinerary itinerary = itineraryRepository
                .findByUuidAndUserId(itineraryId, UUID.fromString(userId))
                .orElseThrow(() -> new EntityNotFoundException("Itinerary not found"));

        itinerary.getItems().removeIf(i -> i.getUuid().equals(itemId));
    }

    private void validateTimeConflict(Itinerary itinerary,
                                      CreateItineraryItemRequestDto request) {

        boolean conflict = itinerary.getItems().stream()
                .filter(i -> i.getVisitDate().equals(request.visitDate()))
                .anyMatch(i ->
                        request.startTime().isBefore(i.getEndTime()) &&
                                request.endTime().isAfter(i.getStartTime())
                );

        if (conflict) {
            throw new IllegalStateException("Time conflict detected");
        }
    }

    private void validateTimeConflictExcluding(Itinerary  itinerary,
                                               CreateItineraryItemRequestDto request,
                                               UUID excludeId) {

        boolean conflict = itinerary.getItems().stream()
                .filter(i -> !i.getUuid().equals(excludeId))
                .filter(i -> i.getVisitDate().equals(request.visitDate()))
                .anyMatch(i ->
                        request.startTime().isBefore(i.getEndTime()) &&
                                request.endTime().isAfter(i.getStartTime())
                );

        if (conflict) {
            throw new IllegalStateException("Time conflict detected");
        }
    }
    private String getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            return jwtAuth.getToken().getSubject(); // subject = userId
        }
        throw new IllegalStateException("Cannot get current user");
    }
}