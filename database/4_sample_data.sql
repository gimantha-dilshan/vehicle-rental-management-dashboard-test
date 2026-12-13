-- STEP 4 (optional): sample vehicles and customers for testing and the presentation.
-- Safe to run again: a vehicle or customer that already exists is left as it is.

INSERT INTO vehicles (number_plate, type, brand, model, daily_rate, mileage_km, engine_cc,
                      manufactured_year, seats, cargo_capacity_kg, has_ac) VALUES
    ('CAB-1234',    'Car',           'Toyota',     'Corolla',  10000.00, 42000, 1800, 2021, 5,    NULL, TRUE),
    ('CBA-7788',    'Car',           'Honda',      'Civic',    11000.00, 31000, 1500, 2022, 5,    NULL, TRUE),
    ('CAR-3456',    'Car',           'Suzuki',     'Alto',     5000.00, 58000, 800,  2018, 4,    NULL, FALSE),
    ('CBH-9012',    'Car',           'Toyota',     'Prius',    12000.00, 47500, 1800, 2020, 5,    NULL, TRUE),
    ('WP-ABC-5678', 'Van',           'Toyota',     'HiAce',    17000.00, 68000, 2800, 2019, 12,   1200, TRUE),
    ('NC-4590',     'Van',           'Nissan',     'Caravan',  16000.00, 74000, 2500, 2018, 10,   1000, TRUE),
    ('BJA-4321',    'Motorbike',     'Yamaha',     'MT-03',    6000.00, 12500, 321,  2022, NULL, NULL, NULL),
    ('BGK-6677',    'Motorbike',     'Honda',      'CB150R',   4000.00, 18200, 149,  2021, NULL, NULL, NULL),
    ('WP-LOR-2468', 'Cargo Vehicle', 'Isuzu',      'Elf',      19000.00, 90000, 3000, 2018, NULL, 2500, NULL),
    ('LK-8123',     'Cargo Vehicle', 'Mitsubishi', 'Canter',   18000.00, 81000, 3000, 2019, NULL, 3000, NULL)
ON CONFLICT (number_plate) DO NOTHING;

-- These people are made up
INSERT INTO customers (nic, name, phone, license_no) VALUES
    ('200012345678', 'Kasun Perera',      '0771234567', 'DL-1001'),
    ('199876543210', 'Nimali Silva',      '0719876543', 'DL-1002'),
    ('199500000003', 'Tharindu Fernando', '0760000003', 'DL-1003'),
    ('900000004V',   'Dilani Jayasinghe', '0700000004', 'DL-1004')
ON CONFLICT (nic) DO NOTHING;
