package com.JonathanGhaly.travel.itinerary.repository;

import com.JonathanGhaly.travel.itinerary.domain.Itinerary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ItineraryRepository extends JpaRepository<Itinerary, UUID> {
    List<Itinerary> findByUserId(UUID userId);

    Optional<Itinerary> findByUuidAndUserId(UUID uuid, UUID userId);
}
