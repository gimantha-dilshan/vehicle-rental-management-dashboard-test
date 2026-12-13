import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Lesson 04: Association
//   Aggregation - Rental has-a Vehicle and has-a Customer (they exist without the rental)
//   Composition - Rental has-a Bill (the rental creates it and owns it)
public class Rental implements Serializable {
    private static final long serialVersionUID = 1L;
    private String rentalId;
    private Vehicle vehicle;
    private Customer customer;
    private LocalDate startDate;
    private LocalDate endDate;
    private int days;
    private double baseCost;
    private double totalCost;
    private String status; // "Pending", "Active", "Returned" or "Rejected"
    private transient Bill bill; // null until the rental is accepted

    // Lesson 06: Overloading (three constructors with different parameters)
    // 1. Rental made at the counter by the admin: starts today and is active immediately
    public Rental(String rentalId, Vehicle vehicle, Customer customer, int days) {
        this(rentalId, vehicle, customer, LocalDate.now(), LocalDate.now().plusDays(days));
        accept(startDate);
    }

    // 2. Online order from a customer: waits for the admin to accept it
    public Rental(String rentalId, Vehicle vehicle, Customer customer, LocalDate startDate, LocalDate endDate) {
        this.rentalId = rentalId;
        this.vehicle = vehicle;
        this.customer = customer;
        this.startDate = startDate;
        this.endDate = endDate;
        this.days = countDays(startDate, endDate);
        this.baseCost = vehicle.getDailyRate() * days;
        // Polymorphism in action: calls Car, Van, or Motorbike's calculateRentalCost()
        this.totalCost = vehicle.calculateRentalCost(days);
        this.status = "Pending";
    }

    // 3. Rental loaded from the database: keeps the prices that were agreed at the time
    public Rental(String rentalId, Vehicle vehicle, Customer customer, LocalDate startDate, LocalDate endDate,
            double baseCost, double totalCost, String status, LocalDate billIssuedOn) {
        this(rentalId, vehicle, customer, startDate, endDate);
        this.baseCost = baseCost;
        this.totalCost = totalCost;
        this.status = status;
        if (billIssuedOn != null) {
            this.bill = new Bill(rentalId, billIssuedOn, baseCost, totalCost);
        }
    }

    public static int countDays(LocalDate startDate, LocalDate endDate) {
        int days = (int) ChronoUnit.DAYS.between(startDate, endDate);
        if (days <= 0) {
            throw new IllegalArgumentException("The return date must be after the start date");
        }
        return days;
    }

    /** Accepts a pending order and issues its bill. */
    public final void accept(LocalDate issuedOn) {
        if (!status.equals("Pending")) {
            throw new IllegalStateException("Only a pending rental can be accepted");
        }
        this.status = "Active";
        this.bill = new Bill(rentalId, issuedOn, baseCost, totalCost);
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

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public int getDays() {
        return days;
    }

    public double getBaseCost() {
        return baseCost;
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

    public Bill getBill() {
        return bill;
    }
}
