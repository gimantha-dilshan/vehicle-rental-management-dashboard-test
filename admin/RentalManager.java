import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.util.ArrayList;

// Manages Vehicles, Customers, and Rentals using ArrayLists and simple loops.
// Every change is saved through DataStorage first, then the lists are loaded again.
public class RentalManager {
    private final DataStorage storage; // Abstraction: any class that implements DataStorage
    private ArrayList<Vehicle> vehicles = new ArrayList<>();
    private ArrayList<Customer> customers = new ArrayList<>();
    private ArrayList<Rental> rentals = new ArrayList<>();

    // Holds one full copy of the data, so it can be loaded on a background thread
    public static class RentalData {
        private final ArrayList<Vehicle> vehicles;
        private final ArrayList<Customer> customers;
        private final ArrayList<Rental> rentals;

        private RentalData(DataStorage storage) {
            this.vehicles = storage.loadVehicles();
            this.customers = storage.loadCustomers();
            this.rentals = storage.loadRentals();
        }
    }

    public RentalManager(DataStorage storage) {
        this.storage = storage;
        reload();
    }

    public boolean isDemo() {
        return storage instanceof MemoryStorage;
    }

    /** Reads the newest data without changing the lists. Safe to call from a background thread. */
    public RentalData loadLatest() {
        return new RentalData(storage);
    }

    public void useData(RentalData data) {
        vehicles = data.vehicles;
        customers = data.customers;
        rentals = data.rentals;
    }

    private void reload() {
        useData(loadLatest());
    }

    // --- VEHICLE CRUD ---
    public boolean addVehicle(Vehicle v) {
        if (searchVehicle(v.getNumberPlate()) != null) {
            return false; // Duplicate number plate
        }
        storage.addVehicle(v);
        reload();
        return true;
    }

    public boolean saveVehiclePhoto(String numberPlate, byte[] photo) {
        Vehicle vehicle = searchVehicle(numberPlate);
        if (vehicle == null) {
            return false;
        }
        storage.savePhoto(vehicle.getNumberPlate(), photo);
        return true;
    }

    /** Returns null if the vehicle has no photo. */
    public BufferedImage getVehiclePhoto(String numberPlate) {
        return PhotoFile.read(storage.loadPhoto(numberPlate));
    }

    public ArrayList<Vehicle> getVehicles() {
        return vehicles;
    }

    // Lesson 06: Method Overloading (same method name, different parameters)
    public Vehicle searchVehicle(String vehicleId) {
        for (int i = 0; i < vehicles.size(); i++) {
            Vehicle v = vehicles.get(i);
            if (v.getNumberPlate().equalsIgnoreCase(vehicleId)) {
                return v;
            }
        }
        return null;
    }

    // Overloaded searchVehicle by brand and type
    public ArrayList<Vehicle> searchVehicle(String brand, String type) {
        ArrayList<Vehicle> result = new ArrayList<>();
        for (int i = 0; i < vehicles.size(); i++) {
            Vehicle v = vehicles.get(i);
            if (v.getBrand().equalsIgnoreCase(brand) && v.getVehicleType().equalsIgnoreCase(type)) {
                result.add(v);
            }
        }
        return result;
    }

    public boolean deleteVehicle(String vehicleId) {
        Vehicle v = searchVehicle(vehicleId);
        if (v != null && v.getStatus().equals("Available") && !hasRentals(v)) {
            storage.deleteVehicle(v.getNumberPlate());
            reload();
            return true;
        }
        return false;
    }

    public boolean updateVehicleRate(String numberPlate, double newRate) {
        Vehicle vehicle = searchVehicle(numberPlate);
        if (vehicle != null && newRate > 0) {
            storage.updateVehicleRate(vehicle.getNumberPlate(), newRate);
            reload();
            return true;
        }
        return false;
    }

    public boolean updateVehicleMileage(String numberPlate, double mileage) {
        Vehicle vehicle = searchVehicle(numberPlate);
        if (vehicle != null && mileage >= 0) {
            storage.updateVehicleMileage(vehicle.getNumberPlate(), mileage);
            reload();
            return true;
        }
        return false;
    }

    public boolean setVehicleMaintenance(String numberPlate, boolean inMaintenance) {
        Vehicle vehicle = searchVehicle(numberPlate);
        if (vehicle == null || "Rented".equals(vehicle.getStatus())) {
            return false;
        }
        boolean changed = storage.updateVehicleStatus(vehicle.getNumberPlate(), vehicle.getStatus(),
                inMaintenance ? "Maintenance" : "Available");
        reload();
        return changed;
    }

    // --- CUSTOMER CRUD ---
    public boolean addCustomer(Customer c) {
        if (searchCustomer(c.getNIC()) != null) {
            return false;
        }
        storage.addCustomer(c);
        reload();
        return true;
    }

    public ArrayList<Customer> getCustomers() {
        return customers;
    }

    public Customer searchCustomer(String customerId) {
        for (int i = 0; i < customers.size(); i++) {
            Customer c = customers.get(i);
            if (c.getNIC().equalsIgnoreCase(customerId)) {
                return c;
            }
        }
        return null;
    }

    public boolean deleteCustomer(String customerId) {
        Customer c = searchCustomer(customerId);
        if (c == null) {
            return false;
        }
        for (int i = 0; i < rentals.size(); i++) {
            Rental r = rentals.get(i);
            if (r.getCustomer().getNIC().equalsIgnoreCase(customerId)) {
                return false; // Keep customers with rental history, because their bills need them
            }
        }
        storage.deleteCustomer(c.getNIC());
        reload();
        return true;
    }

    public boolean updateCustomerPhone(String nic, String newPhone) {
        Customer customer = searchCustomer(nic);
        if (customer != null && newPhone != null && !newPhone.trim().isEmpty()) {
            customer.setPhone(newPhone.trim()); // the setter checks the format
            storage.updateCustomerPhone(customer.getNIC(), newPhone.trim());
            reload();
            return true;
        }
        return false;
    }

    // --- RENTAL OPERATIONS ---
    public Rental rentVehicle(String vehicleId, String customerId, int days) {
        Vehicle v = searchVehicle(vehicleId);
        Customer c = searchCustomer(customerId);

        if (v == null || c == null || days <= 0) {
            return null;
        }
        if (!v.getStatus().equals("Available")) {
            return null;
        }

        Rental rental = new Rental(storage.nextRentalId(), v, c, days);
        boolean saved = storage.addRental(rental);
        reload();
        return saved ? rental : null;
    }

    // Accepts an online order. The rental creates its own bill.
    public Rental acceptRental(String rentalId) {
        Rental rental = searchRental(rentalId);
        if (rental == null || !rental.getStatus().equals("Pending")) {
            return null;
        }
        boolean accepted = storage.acceptRental(rental);
        if (accepted) {
            rental.accept(LocalDate.now());
        }
        reload();
        return accepted ? rental : null;
    }

    public boolean rejectRental(String rentalId) {
        Rental rental = searchRental(rentalId);
        if (rental == null || !rental.getStatus().equals("Pending")) {
            return false;
        }
        boolean rejected = storage.rejectRental(rental);
        if (rejected) {
            rental.setStatus("Rejected");
        }
        reload();
        return rejected;
    }

    public boolean returnVehicle(String rentalId) {
        Rental rental = searchRental(rentalId);
        if (rental == null || !rental.getStatus().equals("Active")) {
            return false;
        }
        boolean returned = storage.returnRental(rental);
        if (returned) {
            rental.setStatus("Returned");
        }
        reload();
        return returned;
    }

    public Rental searchRental(String rentalId) {
        for (int i = 0; i < rentals.size(); i++) {
            if (rentals.get(i).getRentalId().equalsIgnoreCase(rentalId)) {
                return rentals.get(i);
            }
        }
        return null;
    }

    private boolean hasRentals(Vehicle vehicle) {
        for (int i = 0; i < rentals.size(); i++) {
            if (rentals.get(i).getVehicle().getNumberPlate().equals(vehicle.getNumberPlate())) {
                return true;
            }
        }
        return false;
    }

    public ArrayList<Rental> getRentals() {
        return rentals;
    }

    public double getTotalRentalEarnings() {
        double total = 0.0;
        for (int i = 0; i < rentals.size(); i++) {
            // Only accepted rentals have a bill, so pending and rejected orders are not income
            if (rentals.get(i).getBill() != null) {
                total += rentals.get(i).getBill().getTotalCost();
            }
        }
        return total;
    }
}
