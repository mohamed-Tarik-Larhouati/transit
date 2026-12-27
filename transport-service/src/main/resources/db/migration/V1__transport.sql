CREATE EXTENSION IF NOT EXISTS btree_gist;
CREATE TABLE stations (id uuid PRIMARY KEY, code varchar(20) NOT NULL UNIQUE, name varchar(150) NOT NULL,
 address varchar(255), latitude numeric(9,6), longitude numeric(9,6), status varchar(20) NOT NULL, created_at timestamptz NOT NULL, updated_at timestamptz NOT NULL);
CREATE TABLE lines (id uuid PRIMARY KEY, code varchar(20) NOT NULL UNIQUE, name varchar(150) NOT NULL,
 description text, status varchar(20) NOT NULL, created_at timestamptz NOT NULL, updated_at timestamptz NOT NULL);
CREATE TABLE line_stations (line_id uuid REFERENCES lines(id), station_id uuid REFERENCES stations(id), sequence_order integer NOT NULL CHECK(sequence_order>0), created_at timestamptz NOT NULL, PRIMARY KEY(line_id,station_id), UNIQUE(line_id,sequence_order));
CREATE TABLE schedules (id uuid PRIMARY KEY, line_id uuid NOT NULL REFERENCES lines(id), name varchar(100) NOT NULL,
 valid_from date NOT NULL, valid_until date NOT NULL, first_departure_time time NOT NULL, last_departure_time time NOT NULL,
 frequency_minutes integer NOT NULL CHECK(frequency_minutes>0), status varchar(20) NOT NULL, created_at timestamp NOT NULL, updated_at timestamp NOT NULL);
CREATE TABLE schedule_operating_days (schedule_id uuid NOT NULL REFERENCES schedules(id), day_of_week varchar(15) NOT NULL, UNIQUE(schedule_id,day_of_week));
CREATE TABLE trips (id uuid PRIMARY KEY, schedule_id uuid NOT NULL REFERENCES schedules(id), trip_date date NOT NULL, departure_time time NOT NULL, status varchar(20) NOT NULL,
 created_at timestamp NOT NULL, updated_at timestamp NOT NULL, UNIQUE(schedule_id,trip_date,departure_time));
CREATE INDEX idx_trip_date ON trips(trip_date);
CREATE INDEX idx_trip_status ON trips(status);
CREATE INDEX idx_trip_schedule ON trips(schedule_id);
CREATE TABLE trip_stops (id uuid PRIMARY KEY, trip_id uuid NOT NULL REFERENCES trips(id), station_id uuid NOT NULL REFERENCES stations(id), stop_order integer NOT NULL CHECK(stop_order>0),
 arrival_time time, departure_time time, notes varchar(255), created_at timestamp NOT NULL, updated_at timestamp NOT NULL, UNIQUE(trip_id,stop_order), UNIQUE(trip_id,station_id));
CREATE TABLE vehicles (id uuid PRIMARY KEY, registration_number varchar(30) NOT NULL UNIQUE, brand varchar(100) NOT NULL, model varchar(100) NOT NULL,
 capacity integer NOT NULL CHECK(capacity>0), type varchar(30) NOT NULL, status varchar(30) NOT NULL, created_at timestamp NOT NULL, updated_at timestamp NOT NULL);
CREATE INDEX idx_vehicle_status ON vehicles(status);
CREATE INDEX idx_vehicle_type ON vehicles(type);
CREATE TABLE vehicle_assignments (id uuid PRIMARY KEY, vehicle_id uuid NOT NULL REFERENCES vehicles(id), trip_id uuid NOT NULL REFERENCES trips(id), driver_id bigint,
 scheduled_start_at timestamp NOT NULL, scheduled_end_at timestamp NOT NULL CHECK(scheduled_end_at > scheduled_start_at), status varchar(255) NOT NULL,
 assigned_at timestamptz NOT NULL, released_at timestamptz);
CREATE UNIQUE INDEX uk_active_trip_assignment ON vehicle_assignments(trip_id) WHERE status='ACTIVE';
ALTER TABLE vehicle_assignments ADD CONSTRAINT no_vehicle_overlap EXCLUDE USING gist (vehicle_id WITH =, tsrange(scheduled_start_at, scheduled_end_at, '[)') WITH &&) WHERE (status='ACTIVE');
ALTER TABLE vehicle_assignments ADD CONSTRAINT no_driver_overlap EXCLUDE USING gist (driver_id WITH =, tsrange(scheduled_start_at, scheduled_end_at, '[)') WITH &&) WHERE (status='ACTIVE' AND driver_id IS NOT NULL);
CREATE INDEX idx_assignment_vehicle ON vehicle_assignments(vehicle_id);
CREATE INDEX idx_assignment_trip ON vehicle_assignments(trip_id);
CREATE INDEX idx_assignment_status ON vehicle_assignments(status);
CREATE INDEX idx_assignment_driver ON vehicle_assignments(driver_id);
CREATE TABLE bookings (
 id uuid PRIMARY KEY, passenger_id bigint NOT NULL, trip_id uuid NOT NULL REFERENCES trips(id),
 origin_station_id uuid NOT NULL REFERENCES stations(id), destination_station_id uuid NOT NULL REFERENCES stations(id),
 origin_order integer NOT NULL, destination_order integer NOT NULL CHECK(destination_order > origin_order),
 seat_number integer NOT NULL CHECK(seat_number>0), price numeric(12,2) NOT NULL CHECK(price>=0),
 status varchar(20) NOT NULL, created_at timestamptz NOT NULL, checked_in_at timestamptz
);
ALTER TABLE bookings ADD CONSTRAINT no_seat_overlap EXCLUDE USING gist (trip_id WITH =, seat_number WITH =, int4range(origin_order,destination_order,'[)') WITH &&) WHERE (status='CONFIRMED');
CREATE INDEX idx_booking_passenger ON bookings(passenger_id);
CREATE INDEX idx_booking_trip ON bookings(trip_id);
