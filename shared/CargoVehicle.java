// A vehicle intended only for transporting cargo and goods.
public class CargoVehicle extends Vehicle {
    private double cargoCapacityKg;

    public CargoVehicle(String numberPlate, String brand, String model, double dailyRate, double mileageKm,
            int engineCapacityCC, int manufacturedYear, double cargoCapacityKg) {
        super(numberPlate, brand, model, dailyRate, mileageKm, engineCapacityCC, manufacturedYear);
        this.cargoCapacityKg = cargoCapacityKg;
    }

    @Override
    public String getVehicleType() {
        return "Cargo Vehicle";
    }

    @Override
    public String getDetails() {
        return "Cargo capacity: " + cargoCapacityKg + " kg";
    }

    @Override
    public double calculateRentalCost(int days) {
        return getDailyRate() * days;
    }

    public double getCargoCapacityKg() {
        return cargoCapacityKg;
    }

    public void setCargoCapacityKg(double cargoCapacityKg) {
        this.cargoCapacityKg = cargoCapacityKg;
    }
}
