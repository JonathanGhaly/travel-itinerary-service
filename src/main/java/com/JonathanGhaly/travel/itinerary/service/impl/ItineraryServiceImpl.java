package com.JonathanGhaly.travel.itinerary.service.impl;


import com.JonathanGhaly.travel.itinerary.domain.Itinerary;
import com.JonathanGhaly.travel.itinerary.dto.CreateItineraryItemRequestDto;
import com.JonathanGhaly.travel.itinerary.dto.CreateItineraryRequestDto;
import com.JonathanGhaly.travel.itinerary.dto.ItineraryEventDto;
import com.JonathanGhaly.travel.itinerary.dto.UpdateItineraryRequestDto;
import com.JonathanGhaly.travel.itinerary.kafka.publisher.ItineraryEventPublisher;
import com.JonathanGhaly.travel.itinerary.repository.ItineraryRepository;
import com.JonathanGhaly.travel.itinerary.service.ItineraryService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Qualifier("userItineraryService")
public class ItineraryServiceImpl implements ItineraryService {

    private final ItineraryRepository repository;
    private final ItineraryEventPublisher eventPublisher;
    @Override
    public List<Itinerary> getAll() {
        String userId = getCurrentUserId();
        return repository.findByUserId(UUID.fromString(userId));
    }

    @Override
    @CacheEvict(value = "userItineraries", key = "#result.userId")
    public Itinerary create(CreateItineraryRequestDto request) {
        String currentUserId = getCurrentUserId();
        Itinerary itinerary = Itinerary.builder()
                .uuid(UUID.randomUUID())
                .userId(UUID.fromString(currentUserId))
                .title(request.title())
                .description(request.description())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .timezone(request.timezone())
                .isPublic(false)
                .build();
        Itinerary saved = repository.save(itinerary);
        eventPublisher.publish(
                new ItineraryEventDto(
                        saved.getUuid(),
                        saved.getUserId(),
                       "CREATED",
                        System.currentTimeMillis()
                ));
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "userItineraries", key = "#userId")
    public List<Itinerary> getUserItineraries(UUID userId) {
        String currentUserId = getCurrentUserId();
        return repository.findByUserId(UUID.fromString(currentUserId));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "itinerary", key = "#userId.toString() + '-' + #itineraryId.toString()")
    public Itinerary getById(UUID itineraryId, UUID userId) {
        String currentUserId = getCurrentUserId();
        return repository.findByUuidAndUserId(itineraryId, UUID.fromString(currentUserId))
                .orElseThrow(() -> new EntityNotFoundException("Itinerary not found"));
    }

    @Override
    @CacheEvict(value = {"userItineraries", "itinerary"}, allEntries = true)
    public Itinerary update(UUID itineraryId,
                            UpdateItineraryRequestDto request) {
        String currentUserId = getCurrentUserId();
        Itinerary itinerary = getById(itineraryId, UUID.fromString(currentUserId));

        itinerary.setTitle(request.title());
        itinerary.setDescription(request.description());
        itinerary.setIsPublic(request.isPublic());
        Itinerary saved = repository.save(itinerary);
        eventPublisher.publish(
                new ItineraryEventDto(
                        saved.getUuid(),
                        saved.getUserId(),
                        "UPDATED",
                        System.currentTimeMillis()
                ));
        return saved;
    }

    @Override
    @CacheEvict(value = {"userItineraries", "itinerary"}, allEntries = true)
    public void softDelete(UUID itineraryId) {

        String currentUserId = getCurrentUserId();
        Itinerary itinerary = getById(itineraryId, UUID.fromString(currentUserId));

        itinerary.setDeletedAt(OffsetDateTime.now());
        repository.save(itinerary);
        eventPublisher.publish(
                new ItineraryEventDto(
                        itinerary.getUuid(),
                        itinerary.getUserId(),
                        "DELETED",
                        System.currentTimeMillis()
                ));
    }

    private String getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            return jwtAuth.getToken().getSubject(); // subject = userId
        }
        throw new IllegalStateException("Cannot get current user");
    }
}