import java.io.Serializable;

// Lesson 03 & 06: Encapsulation + Abstraction (Abstract Class)
public abstract class Vehicle implements Serializable {
    private static final long serialVersionUID = 1L;
    private String numberPlate;
    private String brand;
    private String model;
    private double dailyRate;
    private double mileageKm;
    private int engineCapacityCC;
    private int manufacturedYear;
    private String status; // "Available" or "Rented"

    public Vehicle(String numberPlate, String brand, String model, double dailyRate,
            double mileageKm, int engineCapacityCC, int manufacturedYear) {
        this.numberPlate = numberPlate;
        this.brand = brand;
        this.model = model;
        this.dailyRate = dailyRate;
        this.mileageKm = mileageKm;
        this.engineCapacityCC = engineCapacityCC;
        this.manufacturedYear = manufacturedYear;
        this.status = "Available";
    }

    // Abstract methods: subclasses MUST override these
    public abstract double calculateRentalCost(int days);
    public abstract String getVehicleType();
    public abstract String getDetails();

    // Getters and Setters (Encapsulation)
    public String getNumberPlate() {
        return numberPlate;
    }

    /** Kept as a compatibility alias; vehicle identity is the number plate. */
    public String getVehicleId() {
        return numberPlate;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public double getMileageKm() {
        return mileageKm;
    }

    public void setMileageKm(double mileageKm) {
        if (mileageKm >= 0) {
            this.mileageKm = mileageKm;
        }
    }

    public int getEngineCapacityCC() {
        return engineCapacityCC;
    }

    public void setEngineCapacityCC(int engineCapacityCC) {
        if (engineCapacityCC > 0) {
            this.engineCapacityCC = engineCapacityCC;
        }
    }

    public int getManufacturedYear() {
        return manufacturedYear;
    }

    public void setManufacturedYear(int manufacturedYear) {
        if (manufacturedYear > 0) {
            this.manufacturedYear = manufacturedYear;
        }
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(double dailyRate) {
        if (dailyRate > 0) {
            this.dailyRate = dailyRate;
        }
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String toString() {
        return numberPlate + " - " + brand + " " + model + " (Rs. " + dailyRate + "/day)";
    }
}
