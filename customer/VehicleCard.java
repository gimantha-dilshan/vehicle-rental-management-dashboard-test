import com.formdev.flatlaf.ui.FlatLineBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;
import javax.swing.*;

// Inheritance: a JPanel that shows one vehicle with a Rent button.
// Polymorphism: getVehicleType() and calculateRentalCost() give the right answer for each type.
public class VehicleCard extends JPanel {
    private static final long serialVersionUID = 1L;

    public VehicleCard(Vehicle vehicle, BufferedImage photo, Consumer<Vehicle> onRent) {
        super(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(new FlatLineBorder(new Insets(14, 14, 14, 14), Theme.LINE, 1, 12));

        add(new VehiclePhoto(photo, vehicle.getVehicleType()), BorderLayout.NORTH);

        JPanel text = new JPanel(new BorderLayout(0, 10));
        text.setOpaque(false);
        text.add(Theme.label(vehicle.getBrand() + " " + vehicle.getModel(), 17f, true, Theme.TEXT), BorderLayout.NORTH);
        text.add(createDetails(vehicle), BorderLayout.CENTER);
        JPanel textHolder = new JPanel(new BorderLayout()); // keeps the text at the top of a tall card
        textHolder.setOpaque(false);
        textHolder.add(text, BorderLayout.NORTH);
        add(textHolder, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        // One day's cost already includes AC or insurance, so there are no surprises later
        bottom.add(detail("Price per day", Theme.money(vehicle.calculateRentalCost(1)), 18f), BorderLayout.WEST);
        JButton rent = Theme.primaryButton("Rent");
        rent.getAccessibleContext().setAccessibleName("Rent " + vehicle.getBrand() + " " + vehicle.getModel());
        rent.addActionListener(e -> onRent.accept(vehicle));
        JPanel rentHolder = new JPanel(new GridBagLayout()); // keeps the button at its normal height
        rentHolder.setOpaque(false);
        rentHolder.add(rent);
        bottom.add(rentHolder, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
    }

    private JPanel createDetails(Vehicle vehicle) {
        JPanel details = new JPanel(new GridLayout(0, 2, 12, 8));
        details.setOpaque(false);
        details.add(detail("Type", vehicle.getVehicleType(), 14f));
        details.add(detail("Number plate", vehicle.getNumberPlate(), 14f));
        details.add(detail("Year", String.valueOf(vehicle.getManufacturedYear()), 14f));
        details.add(detail("Mileage", String.format("%,.0f km", vehicle.getMileageKm()), 14f));
        details.add(detail("Engine", String.format("%,d cc", vehicle.getEngineCapacityCC()), 14f));

        // Details that only some vehicle types have
        if (vehicle instanceof Car) {
            Car car = (Car) vehicle;
            details.add(detail("Seats", String.valueOf(car.getSeats()), 14f));
            details.add(detail("Air conditioning", car.isHasAC() ? "Yes" : "No", 14f));
        } else if (vehicle instanceof Van) {
            Van van = (Van) vehicle;
            details.add(detail("Seats", String.valueOf(van.getSeats()), 14f));
            details.add(detail("Air conditioning", van.isHasAC() ? "Yes" : "No", 14f));
            details.add(detail("Cargo capacity", String.format("%,.0f kg", van.getCargoCapacityKg()), 14f));
        } else if (vehicle instanceof CargoVehicle) {
            details.add(detail("Cargo capacity",
                    String.format("%,.0f kg", ((CargoVehicle) vehicle).getCargoCapacityKg()), 14f));
        }
        return details;
    }

    // A small grey title with its value below
    private JPanel detail(String title, String value, float valueSize) {
        JPanel panel = new JPanel(new BorderLayout(0, 1));
        panel.setOpaque(false);
        panel.add(Theme.label(title, 12f, false, Theme.MUTED), BorderLayout.NORTH);
        panel.add(Theme.label(value, valueSize, true, Theme.TEXT), BorderLayout.CENTER);
        return panel;
    }
}
