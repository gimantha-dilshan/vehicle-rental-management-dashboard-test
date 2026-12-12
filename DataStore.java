import java.io.*;
import java.util.ArrayList;

// Stores and restores all application data in one Java serialization file.
public class DataStore {
    public static final String FILE_NAME = "vehicle_rental.dat";

    public static class RentalData implements Serializable {
        private static final long serialVersionUID = 1L;

        private ArrayList<Vehicle> vehicles;
        private ArrayList<Customer> customers;
        private ArrayList<Rental> rentals;
        private int rentalCounter;

        public RentalData(ArrayList<Vehicle> vehicles, ArrayList<Customer> customers,
                ArrayList<Rental> rentals, int rentalCounter) {
            this.vehicles = vehicles;
            this.customers = customers;
            this.rentals = rentals;
            this.rentalCounter = rentalCounter;
        }

        public ArrayList<Vehicle> getVehicles() {
            return vehicles;
        }

        public ArrayList<Customer> getCustomers() {
            return customers;
        }

        public ArrayList<Rental> getRentals() {
            return rentals;
        }

        public int getRentalCounter() {
            return rentalCounter;
        }
    }

    public static boolean save(ArrayList<Vehicle> vehicles, ArrayList<Customer> customers,
            ArrayList<Rental> rentals, int rentalCounter) {
        RentalData data = new RentalData(vehicles, customers, rentals, rentalCounter);
        try (ObjectOutputStream output = new ObjectOutputStream(
                new FileOutputStream(FILE_NAME))) {
            output.writeObject(data);
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    public static RentalData load() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return null;
        }

        try (ObjectInputStream input = new ObjectInputStream(
                new FileInputStream(file))) {
            Object object = input.readObject();
            if (object instanceof RentalData) {
                return (RentalData) object;
            }
        } catch (IOException | ClassNotFoundException ex) {
            // Invalid or old data files are ignored so the application can start safely.
        }
        return null;
    }
}
