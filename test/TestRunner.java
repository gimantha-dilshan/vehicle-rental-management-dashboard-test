import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import javax.imageio.ImageIO;

// Simple tests without any extra library. Run main(): every line should say PASS.
// The tests use MemoryStorage, so they never touch the online database.
public class TestRunner {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (ok) {
            passed++;
        } else {
            failed++;
        }
    }

    // True if the action is refused with an IllegalArgumentException
    private static boolean refused(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException ex) {
            return true;
        }
    }

    public static void main(String[] args) {
        DataStorage storage = new MemoryStorage();
        runAll(storage, storage);
        if (failed > 0) {
            System.exit(1);
        }
    }

    // Works with any DataStorage (polymorphism). Needs the sample data and no rentals.
    public static void runAll(DataStorage adminStorage, DataStorage customerStorage) {
        testPricing();
        testValidation();
        testOrderFlow(new RentalManager(adminStorage), new BookingManager(customerStorage));
        testCrud(new RentalManager(adminStorage), new BookingManager(customerStorage));
        System.out.println(passed + " passed, " + failed + " failed");
    }

    private static void testPricing() {
        Vehicle car = new Car("T-1", "A", "B", 10000, 0, 1000, 2020, 5, true);
        Vehicle carNoAc = new Car("T-2", "A", "B", 10000, 0, 1000, 2020, 5, false);
        Vehicle van = new Van("T-3", "A", "B", 17000, 0, 1000, 2020, 12, 1000, true);
        Vehicle bike = new Motorbike("T-4", "A", "B", 6000, 0, 300, 2020);
        Vehicle cargo = new CargoVehicle("T-5", "A", "B", 19000, 0, 3000, 2020, 2500);
        check("Car with AC, 3 days = 33000", car.calculateRentalCost(3) == 33000);
        check("Car without AC, 3 days = 30000", carNoAc.calculateRentalCost(3) == 30000);
        check("Van, 3 days = 57000", van.calculateRentalCost(3) == 57000);
        check("Motorbike, 4 days = 24000 (no discount)", bike.calculateRentalCost(4) == 24000);
        check("Motorbike, 5 days = 28500 (5% discount)", bike.calculateRentalCost(5) == 28500);
        check("Cargo vehicle, 2 days = 38000", cargo.calculateRentalCost(2) == 38000);
    }

    private static void testValidation() {
        check("12 digit NIC accepted", !refused(() -> new Customer("200012345678", "A", "0771234567", "D")));
        check("Old NIC with V accepted", !refused(() -> new Customer("901234567v", "A", "0771234567", "D")));
        check("Short NIC refused", refused(() -> new Customer("123", "A", "0771234567", "D")));
        check("Phone with letters refused", refused(() -> new Customer("200012345678", "A", "07712x", "D")));
        check("Return date before start refused",
                refused(() -> Rental.countDays(LocalDate.now(), LocalDate.now().minusDays(1))));
        check("Same day return refused", refused(() -> Rental.countDays(LocalDate.now(), LocalDate.now())));
    }

    private static Vehicle available(BookingManager booking, String plate) {
        for (Vehicle vehicle : booking.getAvailableVehicles()) {
            if (vehicle.getNumberPlate().equals(plate)) {
                return vehicle;
            }
        }
        return null;
    }

    private static void testOrderFlow(RentalManager admin, BookingManager booking) {
        LocalDate start = LocalDate.now().plusDays(1);
        LocalDate end = start.plusDays(3);
        Vehicle car = available(booking, "CAB-1234");

        Rental first = booking.requestRental(car, "901234567V", "Test One", "0711111111", "DL-1", start, end);
        Rental second = booking.requestRental(car, "200098765432", "Test Two", "0722222222", "DL-2", start, end);
        check("New order is Pending and has no bill", first.getStatus().equals("Pending") && first.getBill() == null);
        check("Orders get different IDs", !first.getRentalId().equals(second.getRentalId()));
        check("Past start date refused", refused(() -> booking.requestRental(car, "901234567V", "Test One",
                "0711111111", "DL-1", start.minusDays(5), end)));
        check("Known NIC with another phone refused", refused(() -> booking.requestRental(car, "901234567V",
                "Someone", "0799999999", "DL-9", start, end)));
        check("Lookup with wrong phone refused", refused(() -> booking.findMyRentals("901234567V", "0799999999")));

        admin.useData(admin.loadLatest());
        check("Admin sees both orders", admin.searchRental(first.getRentalId()) != null
                && admin.searchRental(second.getRentalId()) != null);
        check("Pending orders are not income", admin.getTotalRentalEarnings() == 0);

        Rental accepted = admin.acceptRental(first.getRentalId());
        check("Accepting creates the bill", accepted != null && accepted.getBill().getTotalCost() == 33000
                && accepted.getBill().getBaseCost() == 30000 && accepted.getBill().getAdjustment() == 3000);
        check("Vehicle is Rented", admin.searchVehicle("CAB-1234").getStatus().equals("Rented"));
        check("Income is 33000", admin.getTotalRentalEarnings() == 33000);
        check("Same order cannot be accepted twice", admin.acceptRental(first.getRentalId()) == null);
        check("Second order for the same car cannot be accepted", admin.acceptRental(second.getRentalId()) == null);
        check("Refused order stays Pending", admin.searchRental(second.getRentalId()).getStatus().equals("Pending"));
        check("Customer no longer sees the car", available(booking, "CAB-1234") == null);
        check("Ordering a taken car refused", refused(() -> booking.requestRental(car, "901234567V", "Test One",
                "0711111111", "DL-1", start, end)));

        Rental mine = booking.findMyRentals("901234567v", "0711111111").get(0);
        check("Customer sees Active and the bill", mine.getStatus().equals("Active")
                && mine.getBill() != null && mine.getBill().getTotalCost() == 33000);

        check("Reject works", admin.rejectRental(second.getRentalId()));
        check("Customer sees Rejected", booking.findMyRentals("200098765432", "0722222222").get(0)
                .getStatus().equals("Rejected"));

        admin.updateVehicleRate("CAB-1234", 19800);
        check("Old bill keeps its price after a rate change",
                admin.searchRental(first.getRentalId()).getBill().getTotalCost() == 33000);
        admin.updateVehicleRate("CAB-1234", 10000);

        check("Return works", admin.returnVehicle(first.getRentalId()));
        check("Cannot return twice", !admin.returnVehicle(first.getRentalId()));
        check("Car is available again", available(booking, "CAB-1234") != null);
        check("Vehicle with rental history cannot be deleted", !admin.deleteVehicle("CAB-1234"));
        check("Customer with rental history cannot be deleted", !admin.deleteCustomer("901234567V"));
    }

    private static void testPhotos(RentalManager admin, BookingManager booking) {
        try {
            File file = File.createTempFile("photo", ".png");
            file.deleteOnExit();
            check("File that is not a picture refused", refused(() -> PhotoFile.prepare(file)));
            ImageIO.write(new BufferedImage(3000, 1500, BufferedImage.TYPE_INT_ARGB), "png", file);
            check("Photo saved", admin.saveVehiclePhoto("TEST-1", PhotoFile.prepare(file)));
            BufferedImage photo = booking.getPhotos().get("TEST-1");
            check("Customer app gets the photo, made smaller", photo != null
                    && photo.getWidth() == 800 && photo.getHeight() == 400);
            check("Admin app gets the photo", admin.getVehiclePhoto("TEST-1") != null);
            check("Admin app: vehicle without a photo", admin.getVehiclePhoto("CAB-1234") == null);
            check("Vehicle without a photo", booking.getPhotos().get("CAB-1234") == null);
            check("Photo for an unknown vehicle refused", !admin.saveVehiclePhoto("NOPE", new byte[0]));
        } catch (IOException ex) {
            check("Photo test could use a temporary file", false);
        }
    }

    private static void testCrud(RentalManager admin, BookingManager booking) {
        check("Add vehicle", admin.addVehicle(new Van("TEST-1", "Nissan", "Caravan", 80, 100, 2500, 2020, 10, 900, false)));
        check("Duplicate plate refused", !admin.addVehicle(new Motorbike("test-1", "A", "B", 1, 1, 1, 2020)));
        Vehicle saved = admin.searchVehicle("TEST-1");
        check("Saved vehicle is still a Van with its details", saved instanceof Van && ((Van) saved).getSeats() == 10
                && ((Van) saved).getCargoCapacityKg() == 900 && !((Van) saved).isHasAC());
        check("Overloaded search by brand and type", admin.searchVehicle("Nissan", "Van").size() == 1);
        check("Update rate", admin.updateVehicleRate("TEST-1", 70) && admin.searchVehicle("TEST-1").getDailyRate() == 70);
        check("Negative rate refused", !admin.updateVehicleRate("TEST-1", -5));
        check("Update mileage", admin.updateVehicleMileage("TEST-1", 250)
                && admin.searchVehicle("TEST-1").getMileageKm() == 250);
        check("Maintenance on", admin.setVehicleMaintenance("TEST-1", true));
        check("Vehicle in maintenance cannot be rented", admin.rentVehicle("TEST-1", "200012345678", 2) == null);
        check("Maintenance off", admin.setVehicleMaintenance("TEST-1", false));
        testPhotos(admin, booking);
        check("Delete vehicle", admin.deleteVehicle("TEST-1") && admin.searchVehicle("TEST-1") == null);
        check("Deleting a vehicle deletes its photo", booking.getPhotos().isEmpty());

        check("Add customer", admin.addCustomer(new Customer("200111111111", "Temp", "0700000000", "DL-T")));
        check("Update phone", admin.updateCustomerPhone("200111111111", "0712345678")
                && admin.searchCustomer("200111111111").getPhone().equals("0712345678"));
        check("Delete customer", admin.deleteCustomer("200111111111"));

        Rental counter = admin.rentVehicle("BJA-4321", "200012345678", 5);
        check("Counter rental is Active with a bill", counter != null && counter.getStatus().equals("Active")
                && counter.getBill().getTotalCost() == 28500);
        check("Rented vehicle cannot go to maintenance", !admin.setVehicleMaintenance("BJA-4321", true));
        check("Counter rental returned", admin.returnVehicle(counter.getRentalId()));
    }
}
