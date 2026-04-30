package com.JonathanGhaly.travel.itinerary.service.impl;


import com.JonathanGhaly.travel.itinerary.domain.Itinerary;
import com.JonathanGhaly.travel.itinerary.dto.CreateItineraryRequestDto;
import com.JonathanGhaly.travel.itinerary.dto.ItineraryEventDto;
import com.JonathanGhaly.travel.itinerary.dto.UpdateItineraryRequestDto;
import com.JonathanGhaly.travel.itinerary.kafka.publisher.ItineraryEventPublisher;
import com.JonathanGhaly.travel.itinerary.repository.ItineraryRepository;
import com.JonathanGhaly.travel.itinerary.service.ItineraryService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Qualifier("adminItineraryService")
public class AdminItineraryServiceImpl implements ItineraryService {

    private final ItineraryRepository repository;
    private final ItineraryEventPublisher eventPublisher;

    @Override
    public List<Itinerary> getAll() {
        return repository.findAll();
    }

    @Override
    public Itinerary create(CreateItineraryRequestDto request) {

        Itinerary itinerary = Itinerary.builder()
                .uuid(UUID.randomUUID())
                .userId(request.userId())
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
    public List<Itinerary> getUserItineraries(UUID userId) {
        return repository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Itinerary getById(UUID itineraryId, UUID userId) {
        return repository.findByUuidAndUserId(itineraryId, userId)
                .orElseThrow(() -> new EntityNotFoundException("Itinerary not found"));
    }

    @Override
    public Itinerary update(UUID itineraryId,
                            UpdateItineraryRequestDto request) {

        Itinerary itinerary = getById(itineraryId, request.userId());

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
                )
        );

        return itinerary;
    }

    @Override
    public void softDelete(UUID itineraryId) {
        throw  new UnsupportedOperationException("Not supported yet.");
    }

}