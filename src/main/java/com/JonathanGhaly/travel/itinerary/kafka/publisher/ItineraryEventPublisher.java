package com.JonathanGhaly.travel.itinerary.kafka.publisher;

import com.JonathanGhaly.travel.itinerary.dto.ItineraryEventDto;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ItineraryEventPublisher {
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic = "itinerary-events"; // your Kafka topic

    public void publish(ItineraryEventDto event) {
        kafkaTemplate.send(topic, event.getItineraryId().toString(), event);
    }
}
