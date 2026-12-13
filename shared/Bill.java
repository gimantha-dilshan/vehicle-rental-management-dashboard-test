import java.time.LocalDate;

// Lesson 04: Composition - a Bill is created by its Rental and cannot exist without one
public class Bill {
    private final String billNo;
    private final LocalDate issuedOn;
    private final double baseCost;
    private final double totalCost;

    // Not public on purpose: only Rental creates a Bill
    Bill(String rentalId, LocalDate issuedOn, double baseCost, double totalCost) {
        this.billNo = numberFor(rentalId);
        this.issuedOn = issuedOn;
        this.baseCost = baseCost;
        this.totalCost = totalCost;
    }

    // Lesson 03: static member - belongs to the class, not to one bill
    public static String numberFor(String rentalId) {
        return "B-" + rentalId;
    }

    public String getBillNo() {
        return billNo;
    }

    public LocalDate getIssuedOn() {
        return issuedOn;
    }

    public double getBaseCost() {
        return baseCost;
    }

    /** Positive for extras such as AC or insurance, negative for a discount. */
    public double getAdjustment() {
        return totalCost - baseCost;
    }

    public String getAdjustmentLabel() {
        return getAdjustment() < 0 ? "Long rental discount" : "Extras (AC / insurance)";
    }

    public double getTotalCost() {
        return totalCost;
    }
}
