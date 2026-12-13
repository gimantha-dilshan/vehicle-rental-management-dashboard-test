-- STEP 3: adds vehicle photos. Run after steps 1 and 2 (once only).

-- A separate table, so loading the vehicle list stays fast.
-- Deleting a vehicle also deletes its photo (ON DELETE CASCADE).
CREATE TABLE vehicle_photos (
    number_plate VARCHAR(20) PRIMARY KEY REFERENCES vehicles (number_plate) ON DELETE CASCADE,
    photo        BYTEA       NOT NULL -- the picture file itself (JPEG)
);

-- Only the admin login can save photos. The customer app can only read them.
ALTER TABLE vehicle_photos ENABLE ROW LEVEL SECURITY;
GRANT SELECT ON vehicle_photos TO customer_app;
CREATE POLICY customer_reads_photos ON vehicle_photos FOR SELECT TO customer_app USING (true);
