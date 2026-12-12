import java.util.ArrayList;

// Manages Vehicles, Customers, and Rentals using ArrayLists and simple loops
public class RentalManager {
    private ArrayList<Vehicle> vehicles = new ArrayList<>();
    private ArrayList<Customer> customers = new ArrayList<>();
    private ArrayList<Rental> rentals = new ArrayList<>();
    private int rentalCounter = 1;

    public RentalManager() {
        DataStore.RentalData savedData = DataStore.load();
        if (savedData != null && savedData.getVehicles() != null
                && savedData.getCustomers() != null && savedData.getRentals() != null) {
            vehicles = savedData.getVehicles();
            customers = savedData.getCustomers();
            rentals = savedData.getRentals();
            rentalCounter = savedData.getRentalCounter();
        } else {
            loadSampleData();
            saveData();
        }
    }

    private void loadSampleData() {
        vehicles.add(new Car("CAB-1234", "Toyota", "Corolla", 50.0, 42000, 1800, 2021, 5, true));
        vehicles.add(new Van("WP-ABC-5678", "Toyota", "HiAce", 85.0, 68000, 2800, 2019, 12, 1200.0, true));
        vehicles.add(new Motorbike("BJA-4321", "Yamaha", "MT-03", 30.0, 12500, 321, 2022));
        vehicles.add(new CargoVehicle("WP-LOR-2468", "Isuzu", "Elf", 95.0, 90000, 3000, 2018, 2500.0));

        customers.add(new Customer("200012345678", "Kasun Perera", "0771234567", "DL-1001"));
        customers.add(new Customer("199876543210", "Nimali Silva", "0719876543", "DL-1002"));
    }

    private boolean saveData() {
        return DataStore.save(vehicles, customers, rentals, rentalCounter);
    }

    // --- VEHICLE CRUD ---
    public boolean addVehicle(Vehicle v) {
        if (searchVehicle(v.getNumberPlate()) != null) {
            return false; // Duplicate number plate
        }
        vehicles.add(v);
        saveData();
        return true;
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
        if (v != null && v.getStatus().equals("Available")) {
            vehicles.remove(v);
            saveData();
            return true;
        }
        return false;
    }

    public boolean updateVehicleRate(String numberPlate, double newRate) {
        Vehicle vehicle = searchVehicle(numberPlate);
        if (vehicle != null && newRate > 0) {
            vehicle.setDailyRate(newRate);
            saveData();
            return true;
        }
        return false;
    }

    public boolean updateVehicleMileage(String numberPlate, double mileage) {
        Vehicle vehicle = searchVehicle(numberPlate);
        if (vehicle != null && mileage >= 0) {
            vehicle.setMileageKm(mileage);
            saveData();
            return true;
        }
        return false;
    }

    public boolean setVehicleMaintenance(String numberPlate, boolean inMaintenance) {
        Vehicle vehicle = searchVehicle(numberPlate);
        if (vehicle == null || "Rented".equals(vehicle.getStatus())) {
            return false;
        }
        vehicle.setStatus(inMaintenance ? "Maintenance" : "Available");
        saveData();
        return true;
    }

    // --- CUSTOMER CRUD ---
    public boolean addCustomer(Customer c) {
        if (searchCustomer(c.getNIC()) != null) {
            return false;
        }
        customers.add(c);
        saveData();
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
            if (r.getCustomer().getNIC().equalsIgnoreCase(customerId)
                    && r.getStatus().equals("Active")) {
                return false; // Cannot delete customer with active rental
            }
        }
        customers.remove(c);
        saveData();
        return true;
    }

    public boolean updateCustomerPhone(String nic, String newPhone) {
        Customer customer = searchCustomer(nic);
        if (customer != null && newPhone != null && !newPhone.trim().isEmpty()) {
            customer.setPhone(newPhone.trim());
            saveData();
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

        String rentalId = "R" + String.format("%03d", rentalCounter++);
        Rental rental = new Rental(rentalId, v, c, days);
        v.setStatus("Rented");
        rentals.add(rental);
        saveData();
        return rental;
    }

    public boolean returnVehicle(String rentalId) {
        for (int i = 0; i < rentals.size(); i++) {
            Rental r = rentals.get(i);
            if (r.getRentalId().equalsIgnoreCase(rentalId) && r.getStatus().equals("Active")) {
                r.setStatus("Returned");
                r.getVehicle().setStatus("Available");
                saveData();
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
            total += rentals.get(i).getTotalCost();
        }
        return total;
    }
}
