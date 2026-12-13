// Lesson 05 & 06: Inheritance (extends + super) and Polymorphism (Method Overriding)
public class Motorbike extends Vehicle {
    public Motorbike(String numberPlate, String brand, String model, double dailyRate, double mileageKm,
            int engineCapacityCC, int manufacturedYear) {
        super(numberPlate, brand, model, dailyRate, mileageKm, engineCapacityCC, manufacturedYear);
    }

    public String getVehicleType() {
        return "Motorbike";
    }

    public String getDetails() {
        return "Motorbike";
    }

    // Polymorphism: Motorbike gives a 5% discount for 5 or more days
    public double calculateRentalCost(int days) {
        double total = getDailyRate() * days;
        if (days >= 5) {
            total = total * 0.95;
        }
        return total;
    }

}
