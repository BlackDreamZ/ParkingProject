-- V1__init.sql
-- Initial schema for Parking App
-- Postgres 16+

CREATE TABLE owner (
  id          BIGSERIAL PRIMARY KEY,
  full_name   VARCHAR(200) NOT NULL,
  phone       VARCHAR(50),
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_owner_full_name ON owner (full_name);

CREATE TABLE car (
  id          BIGSERIAL PRIMARY KEY,
  plate       VARCHAR(20) NOT NULL,
  model       VARCHAR(120),
  owner_id    BIGINT NOT NULL REFERENCES owner(id),
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT uq_car_plate UNIQUE (plate)
);

CREATE INDEX idx_car_owner_id ON car (owner_id);

CREATE TABLE parking_spot (
  id          BIGSERIAL PRIMARY KEY,
  code        VARCHAR(50) NOT NULL,
  address     VARCHAR(255) NOT NULL,
  is_active   BOOLEAN NOT NULL DEFAULT true,
  note        TEXT,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT uq_parking_spot_code UNIQUE (code)
);

CREATE INDEX idx_parking_spot_address ON parking_spot (address);

CREATE TABLE booking (
  id          BIGSERIAL PRIMARY KEY,
  spot_id     BIGINT NOT NULL REFERENCES parking_spot(id),
  car_id      BIGINT NOT NULL REFERENCES car(id),
  start_ts    TIMESTAMPTZ NOT NULL DEFAULT now(),
  end_ts      TIMESTAMPTZ,
  active      BOOLEAN NOT NULL DEFAULT true,
  paid        BOOLEAN NOT NULL DEFAULT false,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT chk_booking_end_after_start CHECK (end_ts IS NULL OR end_ts >= start_ts),
  CONSTRAINT chk_booking_active_endts CHECK (
    (active = true AND end_ts IS NULL) OR
    (active = false AND end_ts IS NOT NULL)
  )
);

-- A parking spot cannot have more than one active booking at the same time
CREATE UNIQUE INDEX uq_booking_spot_active ON booking (spot_id) WHERE active = true;

-- A car cannot occupy more than one spot at the same time
CREATE UNIQUE INDEX uq_booking_car_active ON booking (car_id) WHERE active = true;

CREATE INDEX idx_booking_start_ts ON booking (start_ts DESC);
CREATE INDEX idx_booking_car_id ON booking (car_id);
