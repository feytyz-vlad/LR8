package CarRentalSystem;

public class EconomyCar extends Car {
    public EconomyCar(String brand, String model, double pricePerDay) {
        super(brand, model, pricePerDay);
    }

    @Override
    public void showInfo() {
        System.out.println("Економ: " + getBrand() + " " + getModel() +
                " - " + getPricePerDay() + " грн/день" +
                (isAvailable() ? " [Доступний]" : " [Зайнятий]"));
    }

    @Override
    public double getPrice(int days) {
        return getPricePerDay() * days;
    }
}
