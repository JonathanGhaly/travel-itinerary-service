CREATE INDEX idx_itinerary_user ON itineraries (user_id);

CREATE INDEX idx_items_itinerary ON itinerary_items (itinerary_id);

CREATE INDEX idx_items_visit_date ON itinerary_items (visit_date);

CREATE INDEX idx_itinerary_not_deleted
    ON itineraries (uuid)
    WHERE deleted_at IS NULL;