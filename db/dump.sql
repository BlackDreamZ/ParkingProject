--
-- PostgreSQL database dump
--

\restrict HuOyzayW3KhiNo7P7V5XHXmerdZe5UFtOLlSyxYMy5ja6wEMadTVkaq7bp3fIdo

-- Dumped from database version 16.11 (Debian 16.11-1.pgdg13+1)
-- Dumped by pg_dump version 16.11 (Debian 16.11-1.pgdg13+1)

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

--
-- Name: booking; Type: TABLE; Schema: public; Owner: -
--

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


--
-- Name: booking_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.booking_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: booking_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.booking_id_seq OWNED BY public.booking.id;


--
-- Name: car; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.car (
    id bigint NOT NULL,
    plate character varying(20) NOT NULL,
    model character varying(120),
    owner_id bigint NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: car_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.car_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: car_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.car_id_seq OWNED BY public.car.id;


--
-- Name: flyway_schema_history; Type: TABLE; Schema: public; Owner: -
--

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


--
-- Name: owner; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.owner (
    id bigint NOT NULL,
    full_name character varying(200) NOT NULL,
    phone character varying(50),
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: owner_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.owner_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: owner_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.owner_id_seq OWNED BY public.owner.id;


--
-- Name: parking_spot; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.parking_spot (
    id bigint NOT NULL,
    code character varying(50) NOT NULL,
    address character varying(255) NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    note text,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: parking_spot_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.parking_spot_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: parking_spot_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.parking_spot_id_seq OWNED BY public.parking_spot.id;


--
-- Name: booking id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.booking ALTER COLUMN id SET DEFAULT nextval('public.booking_id_seq'::regclass);


--
-- Name: car id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.car ALTER COLUMN id SET DEFAULT nextval('public.car_id_seq'::regclass);


--
-- Name: owner id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.owner ALTER COLUMN id SET DEFAULT nextval('public.owner_id_seq'::regclass);


--
-- Name: parking_spot id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.parking_spot ALTER COLUMN id SET DEFAULT nextval('public.parking_spot_id_seq'::regclass);


--
-- Name: booking booking_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.booking
    ADD CONSTRAINT booking_pkey PRIMARY KEY (id);


--
-- Name: car car_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.car
    ADD CONSTRAINT car_pkey PRIMARY KEY (id);


--
-- Name: flyway_schema_history flyway_schema_history_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.flyway_schema_history
    ADD CONSTRAINT flyway_schema_history_pk PRIMARY KEY (installed_rank);


--
-- Name: owner owner_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.owner
    ADD CONSTRAINT owner_pkey PRIMARY KEY (id);


--
-- Name: parking_spot parking_spot_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.parking_spot
    ADD CONSTRAINT parking_spot_pkey PRIMARY KEY (id);


--
-- Name: car uq_car_plate; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.car
    ADD CONSTRAINT uq_car_plate UNIQUE (plate);


--
-- Name: parking_spot uq_parking_spot_code; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.parking_spot
    ADD CONSTRAINT uq_parking_spot_code UNIQUE (code);


--
-- Name: flyway_schema_history_s_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX flyway_schema_history_s_idx ON public.flyway_schema_history USING btree (success);


--
-- Name: idx_booking_car_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_booking_car_id ON public.booking USING btree (car_id);


--
-- Name: idx_booking_start_ts; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_booking_start_ts ON public.booking USING btree (start_ts DESC);


--
-- Name: idx_car_owner_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_car_owner_id ON public.car USING btree (owner_id);


--
-- Name: idx_owner_full_name; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_owner_full_name ON public.owner USING btree (full_name);


--
-- Name: idx_parking_spot_address; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_parking_spot_address ON public.parking_spot USING btree (address);


--
-- Name: uq_booking_car_active; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uq_booking_car_active ON public.booking USING btree (car_id) WHERE (active = true);


--
-- Name: uq_booking_spot_active; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uq_booking_spot_active ON public.booking USING btree (spot_id) WHERE (active = true);


--
-- Name: booking booking_car_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.booking
    ADD CONSTRAINT booking_car_id_fkey FOREIGN KEY (car_id) REFERENCES public.car(id);


--
-- Name: booking booking_spot_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.booking
    ADD CONSTRAINT booking_spot_id_fkey FOREIGN KEY (spot_id) REFERENCES public.parking_spot(id);


--
-- Name: car car_owner_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.car
    ADD CONSTRAINT car_owner_id_fkey FOREIGN KEY (owner_id) REFERENCES public.owner(id);


--
-- PostgreSQL database dump complete
--

\unrestrict HuOyzayW3KhiNo7P7V5XHXmerdZe5UFtOLlSyxYMy5ja6wEMadTVkaq7bp3fIdo

