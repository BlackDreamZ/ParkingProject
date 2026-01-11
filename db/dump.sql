--
-- PostgreSQL database dump
--

\restrict HuOyzayW3KhiNo7P7V5XHXmerdZe5UFtOLlSyxYMy5ja6wEMadTVkaq7bp3fIdo

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

CREATE TABLE public.booking (
    id bigint NOT NULL,
    spot_id bigint NOT NULL,
    car_id bigint NOT NULL,
    start_ts timestamp with time zone DEFAULT now() NOT NULL,
    end_ts timestamp with time zone,
    active boolean DEFAULT true NOT NULL,
    paid boolean DEFAULT false NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT chk_booking_active_endts CHECK ((((active = true) AND (end_ts IS NULL)) OR ((active = false) AND (end_ts IS NOT NULL)))),
    CONSTRAINT chk_booking_end_after_start CHECK (((end_ts IS NULL) OR (end_ts >= start_ts)))
);

CREATE SEQUENCE public.booking_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.booking_id_seq OWNED BY public.booking.id;

CREATE TABLE public.car (
    id bigint NOT NULL,
    plate character varying(20) NOT NULL,
    model character varying(120),
    owner_id bigint NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

CREATE SEQUENCE public.car_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.car_id_seq OWNED BY public.car.id;


CREATE TABLE public.flyway_schema_history (
    installed_rank integer NOT NULL,
    version character varying(50),
    description character varying(200) NOT NULL,
    type character varying(20) NOT NULL,
    script character varying(1000) NOT NULL,
    checksum integer,
    installed_by character varying(100) NOT NULL,
    installed_on timestamp without time zone DEFAULT now() NOT NULL,
    execution_time integer NOT NULL,
    success boolean NOT NULL
);


CREATE TABLE public.owner (
    id bigint NOT NULL,
    full_name character varying(200) NOT NULL,
    phone character varying(50),
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


CREATE SEQUENCE public.owner_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;



ALTER SEQUENCE public.owner_id_seq OWNED BY public.owner.id;


CREATE TABLE public.parking_spot (
    id bigint NOT NULL,
    code character varying(50) NOT NULL,
    address character varying(255) NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    note text,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

CREATE SEQUENCE public.parking_spot_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.parking_spot_id_seq OWNED BY public.parking_spot.id;


ALTER TABLE ONLY public.booking ALTER COLUMN id SET DEFAULT nextval('public.booking_id_seq'::regclass);


ALTER TABLE ONLY public.car ALTER COLUMN id SET DEFAULT nextval('public.car_id_seq'::regclass);


ALTER TABLE ONLY public.owner ALTER COLUMN id SET DEFAULT nextval('public.owner_id_seq'::regclass);


ALTER TABLE ONLY public.parking_spot ALTER COLUMN id SET DEFAULT nextval('public.parking_spot_id_seq'::regclass);


ALTER TABLE ONLY public.booking
    ADD CONSTRAINT booking_pkey PRIMARY KEY (id);


ALTER TABLE ONLY public.car
    ADD CONSTRAINT car_pkey PRIMARY KEY (id);


ALTER TABLE ONLY public.flyway_schema_history
    ADD CONSTRAINT flyway_schema_history_pk PRIMARY KEY (installed_rank);


ALTER TABLE ONLY public.owner
    ADD CONSTRAINT owner_pkey PRIMARY KEY (id);


ALTER TABLE ONLY public.parking_spot
    ADD CONSTRAINT parking_spot_pkey PRIMARY KEY (id);


ALTER TABLE ONLY public.car
    ADD CONSTRAINT uq_car_plate UNIQUE (plate);


ALTER TABLE ONLY public.parking_spot
    ADD CONSTRAINT uq_parking_spot_code UNIQUE (code);


CREATE INDEX flyway_schema_history_s_idx ON public.flyway_schema_history USING btree (success);


CREATE INDEX idx_booking_car_id ON public.booking USING btree (car_id);


CREATE INDEX idx_booking_start_ts ON public.booking USING btree (start_ts DESC);


CREATE INDEX idx_car_owner_id ON public.car USING btree (owner_id);


CREATE INDEX idx_owner_full_name ON public.owner USING btree (full_name);


CREATE INDEX idx_parking_spot_address ON public.parking_spot USING btree (address);


CREATE UNIQUE INDEX uq_booking_car_active ON public.booking USING btree (car_id) WHERE (active = true);


CREATE UNIQUE INDEX uq_booking_spot_active ON public.booking USING btree (spot_id) WHERE (active = true);


ALTER TABLE ONLY public.booking
    ADD CONSTRAINT booking_car_id_fkey FOREIGN KEY (car_id) REFERENCES public.car(id);


ALTER TABLE ONLY public.booking
    ADD CONSTRAINT booking_spot_id_fkey FOREIGN KEY (spot_id) REFERENCES public.parking_spot(id);


ALTER TABLE ONLY public.car
    ADD CONSTRAINT car_owner_id_fkey FOREIGN KEY (owner_id) REFERENCES public.owner(id);


\unrestrict HuOyzayW3KhiNo7P7V5XHXmerdZe5UFtOLlSyxYMy5ja6wEMadTVkaq7bp3fIdo

