import java.util.ArrayList;
import java.util.HashMap;

// Polymorphism: a DataStorage that only lives while the program is running.
// Used for demo mode (no database set up yet) and for the tests.
public class MemoryStorage implements DataStorage {
    private final ArrayList<Vehicle> vehicles = new ArrayList<>();
    private final ArrayList<Customer> customers = new ArrayList<>();
    private final ArrayList<Rental> rentals = new ArrayList<>();
    private final HashMap<String, byte[]> photos = new HashMap<>();
    private int rentalCounter = 1;

    public MemoryStorage() {
        vehicles.add(new Car("CAB-1234", "Toyota", "Corolla", 10000.0, 42000, 1800, 2021, 5, true));
        vehicles.add(new Van("WP-ABC-5678", "Toyota", "HiAce", 17000.0, 68000, 2800, 2019, 12, 1200.0, true));
        vehicles.add(new Motorbike("BJA-4321", "Yamaha", "MT-03", 6000.0, 12500, 321, 2022));
        vehicles.add(new CargoVehicle("WP-LOR-2468", "Isuzu", "Elf", 19000.0, 90000, 3000, 2018, 2500.0));

        customers.add(new Customer("200012345678", "Kasun Perera", "0771234567", "DL-1001"));
        customers.add(new Customer("199876543210", "Nimali Silva", "0719876543", "DL-1002"));
    }

    private Vehicle findVehicle(String numberPlate) {
        for (Vehicle vehicle : vehicles) {
            if (vehicle.getNumberPlate().equalsIgnoreCase(numberPlate)) {
                return vehicle;
            }
        }
        return null;
    }

    @Override
    public ArrayList<Vehicle> loadVehicles() {
        return new ArrayList<>(vehicles);
    }

    @Override
    public void addVehicle(Vehicle vehicle) {
        vehicles.add(vehicle);
    }

    @Override
    public void updateVehicleRate(String numberPlate, double dailyRate) {
        findVehicle(numberPlate).setDailyRate(dailyRate);
    }

    @Override
    public void updateVehicleMileage(String numberPlate, double mileageKm) {
        findVehicle(numberPlate).setMileageKm(mileageKm);
    }

    @Override
    public boolean updateVehicleStatus(String numberPlate, String oldStatus, String newStatus) {
        Vehicle vehicle = findVehicle(numberPlate);
        if (vehicle == null || !vehicle.getStatus().equals(oldStatus)) {
            return false;
        }
        vehicle.setStatus(newStatus);
        return true;
    }

    @Override
    public void deleteVehicle(String numberPlate) {
        vehicles.remove(findVehicle(numberPlate));
        photos.remove(numberPlate);
    }

    @Override
    public void savePhoto(String numberPlate, byte[] photo) {
        photos.put(numberPlate, photo);
    }

    @Override
    public byte[] loadPhoto(String numberPlate) {
        return photos.get(numberPlate);
    }

    @Override
    public HashMap<String, byte[]> loadPhotos() {
        return new HashMap<>(photos);
    }

    @Override
    public ArrayList<Customer> loadCustomers() {
        return new ArrayList<>(customers);
    }

    @Override
    public Customer findCustomer(String nic) {
        for (Customer customer : customers) {
            if (customer.getNIC().equalsIgnoreCase(nic)) {
                return customer;
            }
        }
        return null;
    }

    @Override
    public void addCustomer(Customer customer) {
        customers.add(customer);
    }

    @Override
    public void updateCustomerPhone(String nic, String phone) {
        findCustomer(nic).setPhone(phone);
    }

    @Override
    public void deleteCustomer(String nic) {
        customers.remove(findCustomer(nic));
    }

    @Override
    public String nextRentalId() {
        return "R" + String.format("%03d", rentalCounter++);
    }

    @Override
    public ArrayList<Rental> loadRentals() {
        return new ArrayList<>(rentals);
    }

    @Override
    public ArrayList<Rental> loadRentals(String nic) {
        ArrayList<Rental> result = new ArrayList<>();
        for (Rental rental : rentals) {
            if (rental.getCustomer().getNIC().equalsIgnoreCase(nic)) {
                result.add(rental);
            }
        }
        return result;
    }

    @Override
    public boolean addRental(Rental rental) {
        if (rental.getStatus().equals("Active")
                && !updateVehicleStatus(rental.getVehicle().getNumberPlate(), "Available", "Rented")) {
            return false;
        }
        rentals.add(rental);
        return true;
    }

    @Override
    public boolean acceptRental(Rental rental) {
        return rental.getStatus().equals("Pending")
                && updateVehicleStatus(rental.getVehicle().getNumberPlate(), "Available", "Rented");
    }

    @Override
    public boolean rejectRental(Rental rental) {
        return rental.getStatus().equals("Pending");
    }

    @Override
    public boolean returnRental(Rental rental) {
        return rental.getStatus().equals("Active")
                && updateVehicleStatus(rental.getVehicle().getNumberPlate(), "Rented", "Available");
    }
}
