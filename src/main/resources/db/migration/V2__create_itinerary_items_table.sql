CREATE TABLE itinerary_items
(
    uuid         UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    itinerary_id UUID    NOT NULL,
    poi_id       UUID    NOT NULL,
    visit_date   DATE    NOT NULL,
    start_time   TIME    NOT NULL,
    end_time     TIME    NOT NULL,
    order_index  INTEGER NOT NULL,
    notes        TEXT,
    CHECK (end_time > start_time),
    UNIQUE (itinerary_id, visit_date, order_index)
);
ALTER TABLE itinerary_items
    ADD CONSTRAINT check_time_valid
        CHECK (end_time > start_time);
ALTER TABLE itinerary_items
    ADD CONSTRAINT fk_itinerary
        FOREIGN KEY (itinerary_id)
            REFERENCES itineraries(uuid)
            ON DELETE CASCADE;