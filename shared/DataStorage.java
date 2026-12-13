import java.util.ArrayList;
import java.util.HashMap;

// Lesson 06: Abstraction (Interface)
// Says WHAT can be stored, not HOW. SqlStorage uses the online database,
// MemoryStorage keeps everything in ArrayLists for demos and tests.
public interface DataStorage {
    // Vehicles
    ArrayList<Vehicle> loadVehicles();
    void addVehicle(Vehicle vehicle);
    void updateVehicleRate(String numberPlate, double dailyRate);
    void updateVehicleMileage(String numberPlate, double mileageKm);
    /** Changes the status only if it is still oldStatus. Returns false if it was not. */
    boolean updateVehicleStatus(String numberPlate, String oldStatus, String newStatus);
    void deleteVehicle(String numberPlate);
    /** Adds the photo, or replaces the old one. */
    void savePhoto(String numberPlate, byte[] photo);
    /** One photo, or null if the vehicle has none. */
    byte[] loadPhoto(String numberPlate);
    /** Every photo, found by number plate. */
    HashMap<String, byte[]> loadPhotos();

    // Customers
    ArrayList<Customer> loadCustomers();
    Customer findCustomer(String nic);
    void addCustomer(Customer customer);
    void updateCustomerPhone(String nic, String phone);
    void deleteCustomer(String nic);

    // Rentals
    String nextRentalId();
    ArrayList<Rental> loadRentals();
    ArrayList<Rental> loadRentals(String nic);
    /** Saves a new rental. Returns false if the vehicle is no longer available. */
    boolean addRental(Rental rental);
    /** Pending to Active, vehicle to Rented, and saves the bill. */
    boolean acceptRental(Rental rental);
    boolean rejectRental(Rental rental);
    /** Active to Returned, and the vehicle becomes Available again. */
    boolean returnRental(Rental rental);
}
