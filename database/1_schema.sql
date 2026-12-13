-- STEP 1: paste this whole file into Supabase > SQL Editor and press Run (once only).

CREATE TABLE vehicles (
    number_plate      VARCHAR(20)   PRIMARY KEY,
    type              VARCHAR(20)   NOT NULL CHECK (type IN ('Car', 'Van', 'Motorbike', 'Cargo Vehicle')),
    brand             VARCHAR(50)   NOT NULL,
    model             VARCHAR(50)   NOT NULL,
    daily_rate        NUMERIC(10,2) NOT NULL CHECK (daily_rate > 0),
    mileage_km        NUMERIC(10,1) NOT NULL CHECK (mileage_km >= 0),
    engine_cc         INTEGER       NOT NULL CHECK (engine_cc > 0),
    manufactured_year INTEGER       NOT NULL,
    status            VARCHAR(20)   NOT NULL DEFAULT 'Available'
                      CHECK (status IN ('Available', 'Rented', 'Maintenance')),
    seats             INTEGER,       -- Car and Van only
    cargo_capacity_kg NUMERIC(10,1), -- Van and Cargo Vehicle only
    has_ac            BOOLEAN        -- Car and Van only
);

CREATE TABLE customers (
    nic        VARCHAR(12)  PRIMARY KEY CHECK (nic ~ '^([0-9]{12}|[0-9]{9}[VX])$'),
    name       VARCHAR(100) NOT NULL,
    phone      VARCHAR(15)  NOT NULL CHECK (phone ~ '^[0-9]+$'),
    license_no VARCHAR(30)  NOT NULL
);

CREATE TABLE rentals (
    rental_id    VARCHAR(10)   PRIMARY KEY,
    number_plate VARCHAR(20)   NOT NULL REFERENCES vehicles (number_plate),
    nic          VARCHAR(12)   NOT NULL REFERENCES customers (nic),
    start_date   DATE          NOT NULL,
    end_date     DATE          NOT NULL,
    base_cost    NUMERIC(10,2) NOT NULL,
    total_cost   NUMERIC(10,2) NOT NULL,
    status       VARCHAR(20)   NOT NULL DEFAULT 'Pending'
                 CHECK (status IN ('Pending', 'Active', 'Returned', 'Rejected')),
    created_at   TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CHECK (end_date > start_date)
);

-- One rental has at most one bill
CREATE TABLE bills (
    bill_no   VARCHAR(12)   PRIMARY KEY,
    rental_id VARCHAR(10)   NOT NULL UNIQUE REFERENCES rentals (rental_id),
    issued_on DATE          NOT NULL,
    amount    NUMERIC(10,2) NOT NULL
);

-- Gives every rental a new number, even when both apps save at the same moment
CREATE SEQUENCE rental_number START 1;

-- Row Level Security: only the admin login can use the tables
-- until a policy allows someone else (see 2_customer_login.sql).
ALTER TABLE vehicles  ENABLE ROW LEVEL SECURITY;
ALTER TABLE customers ENABLE ROW LEVEL SECURITY;
ALTER TABLE rentals   ENABLE ROW LEVEL SECURITY;
ALTER TABLE bills     ENABLE ROW LEVEL SECURITY;

-- Sample data
INSERT INTO vehicles (number_plate, type, brand, model, daily_rate, mileage_km, engine_cc,
                      manufactured_year, seats, cargo_capacity_kg, has_ac) VALUES
    ('CAB-1234',    'Car',           'Toyota', 'Corolla', 10000.00, 42000, 1800, 2021, 5,    NULL, TRUE),
    ('WP-ABC-5678', 'Van',           'Toyota', 'HiAce',   17000.00, 68000, 2800, 2019, 12,   1200, TRUE),
    ('BJA-4321',    'Motorbike',     'Yamaha', 'MT-03',   6000.00, 12500, 321,  2022, NULL, NULL, NULL),
    ('WP-LOR-2468', 'Cargo Vehicle', 'Isuzu',  'Elf',     19000.00, 90000, 3000, 2018, NULL, 2500, NULL);

INSERT INTO customers (nic, name, phone, license_no) VALUES
    ('200012345678', 'Kasun Perera', '0771234567', 'DL-1001'),
    ('199876543210', 'Nimali Silva', '0719876543', 'DL-1002');
