CREATE TABLE itineraries
(
    uuid        UUID        DEFAULT gen_random_uuid() PRIMARY KEY,
    user_id     UUID         NOT NULL,
    title        VARCHAR(255) NOT NULL,
    description TEXT,
    start_date  DATE         NOT NULL,
    end_date    DATE         NOT NULL,
    timezone    VARCHAR(50),
    is_public   BOOLEAN     DEFAULT FALSE,
    created_at  TIMESTAMPTZ DEFAULT NOW(),
    updated_at  TIMESTAMPTZ DEFAULT NOW(),
    deleted_at  TIMESTAMPTZ
);
CREATE
OR REPLACE FUNCTION update_timestamp()
RETURNS TRIGGER AS $$
BEGIN
   NEW.updated_at
= NOW();
RETURN NEW;
END;
$$
LANGUAGE plpgsql;

CREATE TRIGGER update_itinerary_timestamp
    BEFORE UPDATE
    ON itineraries
    FOR EACH ROW
    EXECUTE FUNCTION update_timestamp();
