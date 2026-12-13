// Lesson 05 & 06: Inheritance (extends + super) and Polymorphism (Method Overriding)
public class Van extends Vehicle {
    private double cargoCapacityKg;
    private int seats;
    private boolean hasAC;

    public Van(String numberPlate, String brand, String model, double dailyRate, double mileageKm,
            int engineCapacityCC, int manufacturedYear, int seats, double cargoCapacityKg, boolean hasAC) {
        super(numberPlate, brand, model, dailyRate, mileageKm, engineCapacityCC, manufacturedYear);
        this.seats = seats;
        this.cargoCapacityKg = cargoCapacityKg;
        this.hasAC = hasAC;
    }

    public String getVehicleType() {
        return "Van";
    }

    public String getDetails() {
        return seats + " Seats, Cargo: " + cargoCapacityKg + " kg, AC: " + (hasAC ? "Yes" : "No");
    }

    // Polymorphism: Van adds a Rs. 2,000/day insurance fee
    public double calculateRentalCost(int days) {
        return (getDailyRate() + 2000.0) * days;
    }

    public double getCargoCapacityKg() {
        return cargoCapacityKg;
    }

    public void setCargoCapacityKg(double cargoCapacityKg) {
        this.cargoCapacityKg = cargoCapacityKg;
    }

    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = seats;
    }

    public boolean isHasAC() {
        return hasAC;
    }

    public void setHasAC(boolean hasAC) {
        this.hasAC = hasAC;
    }
}
