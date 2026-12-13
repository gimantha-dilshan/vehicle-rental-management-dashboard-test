-- STEP 2: creates the limited database login used by the customer app.
-- Paste into Supabase > SQL Editor, change the password THERE, then press Run.
-- Do not save the real password in this file, because this file is in Git.

CREATE ROLE customer_app LOGIN PASSWORD 'CHANGE_THIS_PASSWORD';

GRANT USAGE ON SCHEMA public TO customer_app;
GRANT SELECT ON vehicles, customers, rentals, bills TO customer_app;
GRANT INSERT ON customers, rentals TO customer_app;
GRANT USAGE ON SEQUENCE rental_number TO customer_app;

CREATE POLICY customer_reads_vehicles  ON vehicles  FOR SELECT TO customer_app USING (true);
CREATE POLICY customer_reads_customers ON customers FOR SELECT TO customer_app USING (true);
CREATE POLICY customer_reads_rentals   ON rentals   FOR SELECT TO customer_app USING (true);
CREATE POLICY customer_reads_bills     ON bills     FOR SELECT TO customer_app USING (true);

CREATE POLICY customer_registers ON customers FOR INSERT TO customer_app WITH CHECK (true);

-- The customer app can only create Pending orders. It can never accept one.
CREATE POLICY customer_orders ON rentals FOR INSERT TO customer_app WITH CHECK (status = 'Pending');
