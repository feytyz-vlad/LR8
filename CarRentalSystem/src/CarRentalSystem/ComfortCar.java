package CarRentalSystem;

public class ComfortCar extends Car {

    public ComfortCar(String brand, String model, double pricePerDay) {
        super(brand, model, pricePerDay);
    }

    @Override
    public void showInfo() {
        System.out.println("Комфорт: " + getBrand() + " " + getModel() +
                " - " + getPricePerDay() + " грн/день" +
                (isAvailable() ? " [Доступний]" : " [Зайнятий]"));
    }

    @Override
    public double getPrice(int days) {
        return getPricePerDay() * days;
    }
}