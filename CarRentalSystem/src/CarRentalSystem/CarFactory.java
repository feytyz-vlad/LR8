package CarRentalSystem;

public class CarFactory {
    // Метод для створення автомобіля за типом
    public static Car createCar(String type, String brand, String model, double pricePerDay) {
        switch (type.toLowerCase()) {
            case "economy":
            case "економ":
                return new EconomyCar(brand, model, pricePerDay);
            case "comfort":
            case "комфорт":
                return new ComfortCar(brand, model, pricePerDay);
            case "premium":
            case "преміум":
                return new PremiumCar(brand, model, pricePerDay);
            default:
                throw new IllegalArgumentException("Невідомий тип автомобіля: " + type);
        }
    }

    // Додатковий метод для створення автомобіля з параметрами за замовчуванням
    public static Car createDefaultCar(String type) {
        switch (type.toLowerCase()) {
            case "economy":
                return new EconomyCar("Renault", "Logan", 600);
            case "comfort":
                return new ComfortCar("Toyota", "Corolla", 1000);
            case "premium":
                return new PremiumCar("BMW", "5-Series", 2000);
            default:
                throw new IllegalArgumentException("Невідомий тип автомобіля: " + type);
        }
    }
}