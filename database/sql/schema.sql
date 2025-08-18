DROP TABLE IF EXISTS transportations;
DROP TABLE IF EXISTS locations;
DROP TYPE IF EXISTS transportation_type;

CREATE TABLE locations (
    location_code VARCHAR(10) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    country VARCHAR(100) NOT NULL,
    city VARCHAR(100) NOT NULL,
    PRIMARY KEY (location_code)
);

CREATE TYPE transportation_type AS ENUM ('FLIGHT', 'BUS', 'SUBWAY', 'UBER');

CREATE TABLE transportations (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    origin_location_code VARCHAR(10) NOT NULL,
    destination_location_code VARCHAR(10) NOT NULL,
    transportation_type transportation_type NOT NULL,
    operating_days INTEGER[] NOT NULL,
    
    CONSTRAINT fk_origin_location FOREIGN KEY (origin_location_code) REFERENCES locations(location_code) ON DELETE CASCADE,
    CONSTRAINT fk_destination_location FOREIGN KEY (destination_location_code) REFERENCES locations(location_code) ON DELETE CASCADE,
    
    CONSTRAINT chk_different_locations CHECK (origin_location_code != destination_location_code),
    
    CONSTRAINT chk_operating_days_valid CHECK (
        array_length(operating_days, 1) > 0 AND
        operating_days <@ ARRAY[1,2,3,4,5,6,7]
    )
);

CREATE INDEX idx_transportations_origin ON transportations(origin_location_code);
CREATE INDEX idx_transportations_destination ON transportations(destination_location_code);

