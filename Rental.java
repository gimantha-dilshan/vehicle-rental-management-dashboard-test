import java.io.Serializable;

// Lesson 04: Association (Aggregation - Rental has-a Vehicle and has-a Customer)
public class Rental implements Serializable {
    private static final long serialVersionUID = 1L;
    private String rentalId;
    private Vehicle vehicle;
    private Customer customer;
    private int days;
    private double totalCost;
    private String status; // "Active" or "Returned"

    public Rental(String rentalId, Vehicle vehicle, Customer customer, int days) {
        this.rentalId = rentalId;
        this.vehicle = vehicle;
        this.customer = customer;
        this.days = days;
        // Polymorphism in action: calls Car, Van, or Motorbike's calculateRentalCost()
        this.totalCost = vehicle.calculateRentalCost(days);
        this.status = "Active";
    }

    public String getRentalId() {
        return rentalId;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Customer getCustomer() {
        return customer;
    }

    public int getDays() {
        return days;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
