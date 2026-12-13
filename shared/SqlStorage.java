import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;

// Polymorphism: a DataStorage that uses SQL on the online PostgreSQL (Supabase) database.
// Every value goes in through a PreparedStatement "?", which prevents SQL injection.
// Methods are synchronized because the automatic refresh runs on a second thread.
public class SqlStorage implements DataStorage {
    private static final String RENTAL_QUERY =
            "SELECT r.rental_id, r.start_date, r.end_date, r.base_cost, r.total_cost, "
            + "r.status AS rental_status, b.issued_on, v.*, c.* "
            + "FROM rentals r "
            + "JOIN vehicles v ON v.number_plate = r.number_plate "
            + "JOIN customers c ON c.nic = r.nic "
            + "LEFT JOIN bills b ON b.rental_id = r.rental_id ";

    private final String url;
    private final Properties settings = new Properties();
    private Connection connection;
    private long lastUsed;

    public SqlStorage(String configFile) {
        Properties file = new Properties();
        try (FileInputStream input = new FileInputStream(configFile)) {
            file.load(input);
        } catch (IOException ex) {
            throw new StorageException("Could not read " + configFile + ".", ex);
        }
        url = file.getProperty("db.url", "").trim();
        settings.setProperty("user", file.getProperty("db.user", "").trim());
        settings.setProperty("password", file.getProperty("db.password", "").trim());
        settings.setProperty("sslmode", file.getProperty("db.sslmode", "require").trim());
        settings.setProperty("connectTimeout", "10");
        settings.setProperty("socketTimeout", "15");
        settings.setProperty("prepareThreshold", "0"); // works with Supabase's connection pooler
    }

    private Connection connect() throws SQLException {
        // After a quiet minute, check that the server has not dropped the connection
        boolean idle = System.currentTimeMillis() - lastUsed > 60_000;
        if (connection == null || connection.isClosed() || (idle && !connection.isValid(5))) {
            connection = DriverManager.getConnection(url, settings);
        }
        lastUsed = System.currentTimeMillis();
        return connection;
    }

    // Turns a technical SQL error into a message the user can understand
    private StorageException failure(SQLException ex) {
        String code = ex.getSQLState() == null ? "" : ex.getSQLState();
        if (code.startsWith("28")) {
            return new StorageException("The database refused the username or password.", ex);
        }
        if (code.equals("23505")) {
            return new StorageException("That record already exists.", ex);
        }
        if (code.equals("23503")) {
            return new StorageException("This record is used by a rental, so it cannot be deleted.", ex);
        }
        if (code.equals("42P01")) {
            return new StorageException("A database table is missing. Run the scripts in the database folder.", ex);
        }
        if (code.startsWith("08")) {
            return new StorageException(
                    "Could not reach the online database. Check your internet connection and try again.", ex);
        }
        return new StorageException("The database could not complete this action.\n" + ex.getMessage(), ex);
    }

    // Runs one INSERT, UPDATE or DELETE and returns how many rows changed
    private int execute(String sql, Object... values) throws SQLException {
        try (PreparedStatement statement = connect().prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                statement.setObject(i + 1, values[i]);
            }
            return statement.executeUpdate();
        }
    }

    private synchronized int update(String sql, Object... values) {
        try {
            return execute(sql, values);
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    // --- VEHICLES ---
    @Override
    public synchronized ArrayList<Vehicle> loadVehicles() {
        ArrayList<Vehicle> vehicles = new ArrayList<>();
        try (PreparedStatement statement = connect().prepareStatement(
                "SELECT * FROM vehicles ORDER BY brand, model, number_plate");
                ResultSet row = statement.executeQuery()) {
            while (row.next()) {
                vehicles.add(readVehicle(row));
            }
            return vehicles;
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    // Turns one table row into the correct Vehicle subclass
    private Vehicle readVehicle(ResultSet row) throws SQLException {
        String plate = row.getString("number_plate");
        String brand = row.getString("brand");
        String model = row.getString("model");
        double rate = row.getDouble("daily_rate");
        double mileage = row.getDouble("mileage_km");
        int engine = row.getInt("engine_cc");
        int year = row.getInt("manufactured_year");
        int seats = row.getInt("seats");
        double cargo = row.getDouble("cargo_capacity_kg");
        boolean hasAC = row.getBoolean("has_ac");

        Vehicle vehicle;
        switch (row.getString("type")) {
            case "Car":
                vehicle = new Car(plate, brand, model, rate, mileage, engine, year, seats, hasAC);
                break;
            case "Van":
                vehicle = new Van(plate, brand, model, rate, mileage, engine, year, seats, cargo, hasAC);
                break;
            case "Motorbike":
                vehicle = new Motorbike(plate, brand, model, rate, mileage, engine, year);
                break;
            default:
                vehicle = new CargoVehicle(plate, brand, model, rate, mileage, engine, year, cargo);
        }
        vehicle.setStatus(row.getString("status"));
        return vehicle;
    }

    @Override
    public synchronized void addVehicle(Vehicle vehicle) {
        String sql = "INSERT INTO vehicles (number_plate, type, brand, model, daily_rate, mileage_km, engine_cc, "
                + "manufactured_year, status, seats, cargo_capacity_kg, has_ac) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement statement = connect().prepareStatement(sql)) {
            statement.setString(1, vehicle.getNumberPlate());
            statement.setString(2, vehicle.getVehicleType());
            statement.setString(3, vehicle.getBrand());
            statement.setString(4, vehicle.getModel());
            statement.setDouble(5, vehicle.getDailyRate());
            statement.setDouble(6, vehicle.getMileageKm());
            statement.setInt(7, vehicle.getEngineCapacityCC());
            statement.setInt(8, vehicle.getManufacturedYear());
            statement.setString(9, vehicle.getStatus());
            // Columns that a vehicle type does not have stay NULL
            statement.setNull(10, Types.INTEGER);
            statement.setNull(11, Types.NUMERIC);
            statement.setNull(12, Types.BOOLEAN);
            if (vehicle instanceof Car) {
                Car car = (Car) vehicle;
                statement.setInt(10, car.getSeats());
                statement.setBoolean(12, car.isHasAC());
            } else if (vehicle instanceof Van) {
                Van van = (Van) vehicle;
                statement.setInt(10, van.getSeats());
                statement.setDouble(11, van.getCargoCapacityKg());
                statement.setBoolean(12, van.isHasAC());
            } else if (vehicle instanceof CargoVehicle) {
                statement.setDouble(11, ((CargoVehicle) vehicle).getCargoCapacityKg());
            }
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    @Override
    public void updateVehicleRate(String numberPlate, double dailyRate) {
        update("UPDATE vehicles SET daily_rate = ? WHERE number_plate = ?", dailyRate, numberPlate);
    }

    @Override
    public void updateVehicleMileage(String numberPlate, double mileageKm) {
        update("UPDATE vehicles SET mileage_km = ? WHERE number_plate = ?", mileageKm, numberPlate);
    }

    @Override
    public boolean updateVehicleStatus(String numberPlate, String oldStatus, String newStatus) {
        return update("UPDATE vehicles SET status = ? WHERE number_plate = ? AND status = ?",
                newStatus, numberPlate, oldStatus) == 1;
    }

    @Override
    public void deleteVehicle(String numberPlate) {
        update("DELETE FROM vehicles WHERE number_plate = ?", numberPlate);
    }

    @Override
    public void savePhoto(String numberPlate, byte[] photo) {
        update("INSERT INTO vehicle_photos (number_plate, photo) VALUES (?,?) "
                + "ON CONFLICT (number_plate) DO UPDATE SET photo = EXCLUDED.photo", numberPlate, photo);
    }

    @Override
    public synchronized byte[] loadPhoto(String numberPlate) {
        try (PreparedStatement statement = connect().prepareStatement(
                "SELECT photo FROM vehicle_photos WHERE number_plate = ?")) {
            statement.setString(1, numberPlate);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? row.getBytes("photo") : null;
            }
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    @Override
    public synchronized HashMap<String, byte[]> loadPhotos() {
        HashMap<String, byte[]> photos = new HashMap<>();
        try (PreparedStatement statement = connect().prepareStatement("SELECT number_plate, photo FROM vehicle_photos");
                ResultSet row = statement.executeQuery()) {
            while (row.next()) {
                photos.put(row.getString("number_plate"), row.getBytes("photo"));
            }
            return photos;
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    // --- CUSTOMERS ---
    private Customer readCustomer(ResultSet row) throws SQLException {
        return new Customer(row.getString("nic"), row.getString("name"),
                row.getString("phone"), row.getString("license_no"));
    }

    @Override
    public synchronized ArrayList<Customer> loadCustomers() {
        ArrayList<Customer> customers = new ArrayList<>();
        try (PreparedStatement statement = connect().prepareStatement("SELECT * FROM customers ORDER BY name");
                ResultSet row = statement.executeQuery()) {
            while (row.next()) {
                customers.add(readCustomer(row));
            }
            return customers;
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    @Override
    public synchronized Customer findCustomer(String nic) {
        try (PreparedStatement statement = connect().prepareStatement("SELECT * FROM customers WHERE nic = ?")) {
            statement.setString(1, nic.toUpperCase());
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? readCustomer(row) : null;
            }
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    @Override
    public void addCustomer(Customer customer) {
        update("INSERT INTO customers (nic, name, phone, license_no) VALUES (?,?,?,?)",
                customer.getNIC(), customer.getName(), customer.getPhone(), customer.getLicenseNo());
    }

    @Override
    public void updateCustomerPhone(String nic, String phone) {
        update("UPDATE customers SET phone = ? WHERE nic = ?", phone, nic);
    }

    @Override
    public void deleteCustomer(String nic) {
        update("DELETE FROM customers WHERE nic = ?", nic);
    }

    // --- RENTALS ---
    @Override
    public synchronized String nextRentalId() {
        try (PreparedStatement statement = connect().prepareStatement("SELECT nextval('rental_number')");
                ResultSet row = statement.executeQuery()) {
            row.next();
            return "R" + String.format("%03d", row.getInt(1));
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    @Override
    public ArrayList<Rental> loadRentals() {
        return readRentals(RENTAL_QUERY + "ORDER BY r.created_at", null);
    }

    // Method overloading: only one customer's rentals
    @Override
    public ArrayList<Rental> loadRentals(String nic) {
        return readRentals(RENTAL_QUERY + "WHERE r.nic = ? ORDER BY r.created_at", nic.toUpperCase());
    }

    private synchronized ArrayList<Rental> readRentals(String sql, String nic) {
        ArrayList<Rental> rentals = new ArrayList<>();
        try (PreparedStatement statement = connect().prepareStatement(sql)) {
            if (nic != null) {
                statement.setString(1, nic);
            }
            try (ResultSet row = statement.executeQuery()) {
                while (row.next()) {
                    Date issuedOn = row.getDate("issued_on"); // null when there is no bill yet
                    rentals.add(new Rental(row.getString("rental_id"), readVehicle(row), readCustomer(row),
                            row.getDate("start_date").toLocalDate(), row.getDate("end_date").toLocalDate(),
                            row.getDouble("base_cost"), row.getDouble("total_cost"),
                            row.getString("rental_status"), issuedOn == null ? null : issuedOn.toLocalDate()));
                }
            }
            return rentals;
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    private void insertRental(Rental rental) throws SQLException {
        execute("INSERT INTO rentals (rental_id, number_plate, nic, start_date, end_date, base_cost, total_cost, "
                + "status) VALUES (?,?,?,?,?,?,?,?)",
                rental.getRentalId(), rental.getVehicle().getNumberPlate(), rental.getCustomer().getNIC(),
                rental.getStartDate(), rental.getEndDate(), rental.getBaseCost(), rental.getTotalCost(),
                rental.getStatus());
    }

    private void insertBill(Rental rental) throws SQLException {
        execute("INSERT INTO bills (bill_no, rental_id, issued_on, amount) VALUES (?,?,?,?)",
                Bill.numberFor(rental.getRentalId()), rental.getRentalId(), LocalDate.now(), rental.getTotalCost());
    }

    private boolean changeVehicle(Rental rental, String from, String to) throws SQLException {
        return execute("UPDATE vehicles SET status = ? WHERE number_plate = ? AND status = ?",
                to, rental.getVehicle().getNumberPlate(), from) == 1;
    }

    private boolean changeRental(Rental rental, String from, String to) throws SQLException {
        return execute("UPDATE rentals SET status = ? WHERE rental_id = ? AND status = ?",
                to, rental.getRentalId(), from) == 1;
    }

    @Override
    public boolean addRental(Rental rental) {
        boolean active = rental.getStatus().equals("Active");
        return transaction(() -> {
            if (active && !changeVehicle(rental, "Available", "Rented")) {
                return false;
            }
            insertRental(rental);
            if (active) {
                insertBill(rental);
            }
            return true;
        });
    }

    @Override
    public boolean acceptRental(Rental rental) {
        return transaction(() -> {
            if (!changeRental(rental, "Pending", "Active") || !changeVehicle(rental, "Available", "Rented")) {
                return false;
            }
            insertBill(rental);
            return true;
        });
    }

    @Override
    public boolean rejectRental(Rental rental) {
        return transaction(() -> changeRental(rental, "Pending", "Rejected"));
    }

    @Override
    public boolean returnRental(Rental rental) {
        return transaction(() -> changeRental(rental, "Active", "Returned")
                && changeVehicle(rental, "Rented", "Available"));
    }

    private interface SqlWork {
        boolean run() throws SQLException;
    }

    // Transaction: either every step is saved, or none of them is
    private synchronized boolean transaction(SqlWork work) {
        try {
            Connection current = connect();
            current.setAutoCommit(false);
            boolean saved = false;
            try {
                saved = work.run();
                if (saved) {
                    current.commit();
                }
                return saved;
            } finally {
                if (!current.isClosed()) {
                    if (!saved) {
                        current.rollback();
                    }
                    current.setAutoCommit(true);
                }
            }
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }
}
