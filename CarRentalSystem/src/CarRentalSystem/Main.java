package CarRentalSystem;

import config.ConnectionToDB;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════════════════╗");
        System.out.println("║   СИСТЕМА ПРОКАТУ АВТОМОБІЛІВ                     ║");
        System.out.println("║   З ПІДТРИМКОЮ БАЗИ ДАНИХ MYSQL                   ║");
        System.out.println("╚═══════════════════════════════════════════════════╝\n");

        Scanner scanner = new Scanner(System.in);

        // Питаємо користувача чи використовувати БД
        System.out.println("Виберіть режим роботи:");
        System.out.println("1 - Локальний режим (без БД)");
        System.out.println("2 - Режим з базою даних MySQL");
        System.out.print("\nВаш вибір (1/2): ");

        String choice = scanner.nextLine().trim();

        if (choice.equals("2")) {
            // Режим з БД
            runWithDatabase();
        } else {
            // Локальний режим
            runLocalMode();
        }

        scanner.close();
    }

    /**
     * РЕЖИМ 1: Локальна робота без БД (як було раніше)
     */
    private static void runLocalMode() {
        System.out.println("\n█ ЛОКАЛЬНИЙ РЕЖИМ (БЕЗ БД)");
        System.out.println("═══════════════════════════════════════════════════\n");

        List<Car> cars = new ArrayList<>();

        // Створення автомобілів через фабрику
        cars.add(CarFactory.createCar("economy", "Renault", "Logan", 600));
        cars.add(CarFactory.createCar("economy", "Hyundai", "Accent", 650));
        cars.add(CarFactory.createCar("economy", "Skoda", "Rapid", 700));
        cars.add(CarFactory.createCar("comfort", "Toyota", "Corolla", 1000));
        cars.add(CarFactory.createCar("comfort", "Volkswagen", "Passat", 1100));
        cars.add(CarFactory.createCar("premium", "BMW", "5-Series", 2000));
        cars.add(CarFactory.createCar("premium", "Mercedes", "E-Class", 2200));
        cars.add(CarFactory.createCar("premium", "Audi", "A6", 2100));

        System.out.println("Створено " + cars.size() + " автомобілів\n");

        // Показати всі автомобілі
        System.out.println("█ СПИСОК АВТОМОБІЛІВ");
        System.out.println("═══════════════════════════════════════════════════\n");
        for (int i = 0; i < cars.size(); i++) {
            System.out.print((i + 1) + ". ");
            cars.get(i).showInfo();
        }

        // Створення клієнтів
        System.out.println("\n\n█ КЛІЄНТИ");
        System.out.println("═══════════════════════════════════════════════════\n");

        Client client1 = new Client("Іван Петренко", "+380501234567", "ВО123456");
        Client client2 = new Client("Марія Коваленко", "+380671234567", "СН987654");
        Client client3 = new Client("Олег Шевченко", "+380931234567", "АХ456789");

        client1.showInfo();
        client2.showInfo();
        client3.showInfo();

        // Створення оренд
        System.out.println("\n\n█ СТВОРЕННЯ ОРЕНД");
        System.out.println("═══════════════════════════════════════════════════");

        Rental rental1 = new Rental(client1, cars.get(0), 3);
        rental1.showRentalInfo();

        Rental rental2 = new Rental(client2, cars.get(5), 7);
        rental2.showRentalInfo();

        Rental rental3 = new Rental(client3, cars.get(3), 5);
        rental3.showRentalInfo();

        // Показати оновлений список
        System.out.println("\n\n█ ОНОВЛЕНИЙ СПИСОК АВТОМОБІЛІВ");
        System.out.println("═══════════════════════════════════════════════════\n");
        for (int i = 0; i < cars.size(); i++) {
            System.out.print((i + 1) + ". ");
            cars.get(i).showInfo();
        }

        // Завершення оренд
        System.out.println("\n\n█ ЗАВЕРШЕННЯ ОРЕНД");
        System.out.println("═══════════════════════════════════════════════════\n");

        rental1.completeRental();
        rental2.completeRental();
        rental3.completeRental();

        System.out.println("\n╔═══════════════════════════════════════════════════╗");
        System.out.println("║   ЛОКАЛЬНИЙ РЕЖИМ ЗАВЕРШЕНО                      ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");
    }

    /**
     * РЕЖИМ 2: Робота з базою даних MySQL
     */
    private static void runWithDatabase() {
        System.out.println("\n█ РЕЖИМ З БАЗОЮ ДАНИХ");
        System.out.println("═══════════════════════════════════════════════════\n");

        // Крок 1: Перевірка підключення
        System.out.println("▸ Перевірка підключення до MySQL...");
        if (!ConnectionToDB.testConnection()) {
            System.err.println("\n❌ Не вдалося підключитися до бази даних!");
            System.err.println("\nПереконайтеся що:");
            System.err.println("1. MySQL Server запущений");
            System.err.println("2. База даних 'car_rental_system' існує");
            System.err.println("3. Пароль в ConnectionToDB.java правильний");
            System.err.println("\nПерехід на локальний режим...\n");
            runLocalMode();
            return;
        }

        ConnectionToDB.printDatabaseInfo();

        // Крок 2: Завантаження автомобілів з БД
        System.out.println("\n█ ЗАВАНТАЖЕННЯ ДАНИХ З БД");
        System.out.println("═══════════════════════════════════════════════════\n");

        List<Car> carsFromDB = CarDAO.getAllCars();

        if (carsFromDB.isEmpty()) {
            System.out.println("⚠ База даних порожня!");
            System.out.println("Додаємо тестові автомобілі...\n");

            // Додати автомобілі в БД
            Car car1 = CarFactory.createCar("economy", "Renault", "Logan", 600);
            Car car2 = CarFactory.createCar("premium", "BMW", "5-Series", 2000);

            CarDAO.saveCar(car1, 1); // 1 = Економ
            CarDAO.saveCar(car2, 3); // 3 = Преміум

            // Перезавантажити список
            carsFromDB = CarDAO.getAllCars();
        }

        // Показати автомобілі
        System.out.println("\n▸ Автомобілі в системі:\n");
        for (int i = 0; i < Math.min(10, carsFromDB.size()); i++) {
            System.out.print((i + 1) + ". ");
            carsFromDB.get(i).showInfo();
        }

        // Крок 3: Показати доступні автомобілі
        System.out.println("\n\n█ ДОСТУПНІ ДЛЯ ОРЕНДИ");
        System.out.println("═══════════════════════════════════════════════════\n");

        List<Car> availableCars = CarDAO.getAvailableCars();
        System.out.println("Доступно: " + availableCars.size() + " автомобілів\n");

        for (int i = 0; i < Math.min(5, availableCars.size()); i++) {
            System.out.print((i + 1) + ". ");
            availableCars.get(i).showInfo();
        }

        // Крок 4: Активні оренди
        System.out.println("\n\n█ АКТИВНІ ОРЕНДИ");
        System.out.println("═══════════════════════════════════════════════════\n");

        showActiveRentalsFromDB();

        // Крок 5: Статистика
        System.out.println("\n\n█ СТАТИСТИКА");
        System.out.println("═══════════════════════════════════════════════════");

        CarDAO.showCarStatistics();

        // Крок 6: Топ клієнтів
        System.out.println("\n\n█ ТОП-5 КЛІЄНТІВ");
        System.out.println("═══════════════════════════════════════════════════\n");

        showTopClientsFromDB();

        System.out.println("\n╔═══════════════════════════════════════════════════╗");
        System.out.println("║   РОБОТА З БАЗОЮ ДАНИХ ЗАВЕРШЕНА                 ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");

        // Закрити з'єднання
        ConnectionToDB.closeConnection();
    }

    /**
     * Показати активні оренди з БД
     */
    private static void showActiveRentalsFromDB() {
        String sql = "SELECT * FROM v_active_rentals LIMIT 5";

        try {
            ConnectionToDB.executeQuery(sql);
        } catch (Exception e) {
            System.err.println("Помилка отримання активних оренд");
            e.printStackTrace();
        }
    }

    /**
     * Показати топ клієнтів з БД
     */
    private static void showTopClientsFromDB() {
        String sql = "SELECT client_name, phone, total_rentals, total_spent " +
                "FROM v_client_statistics " +
                "ORDER BY total_spent DESC LIMIT 5";

        try {
            ConnectionToDB.executeQuery(sql);
        } catch (Exception e) {
            System.err.println("Помилка отримання клієнтів");
            e.printStackTrace();
        }
    }
}