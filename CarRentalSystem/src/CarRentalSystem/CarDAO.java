package CarRentalSystem;

import config.ConnectionToDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) для роботи з автомобілями в базі даних
 */
public class CarDAO {

    public static Car getCarById(int carId) {
        String sql = "SELECT c.*, cc.category_name FROM cars c " +
                "JOIN car_categories cc ON c.category_id = cc.category_id " +
                "WHERE c.car_id = ?";

        try (Connection conn = ConnectionToDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, carId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String category = rs.getString("category_name");
                String brand = rs.getString("brand");
                String model = rs.getString("model");
                double pricePerDay = rs.getDouble("price_per_day");
                boolean isAvailable = rs.getBoolean("is_available");

                Car car = createCarByCategory(category, brand, model, pricePerDay);
                if (car != null) {
                    car.setAvailable(isAvailable);
                }
                return car;
            }

        } catch (SQLException e) {
            System.err.println("✗ Помилка пошуку авто за ID");
            e.printStackTrace();
        }

        return null;
    }

    public static boolean saveCar(Car car, int categoryId) {
        String sql = "INSERT INTO cars (brand, model, year, color, license_plate, " +
                "category_id, price_per_day, is_available, mileage) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionToDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, car.getBrand());
            pstmt.setString(2, car.getModel());
            pstmt.setInt(3, 2024); // Рік за замовчуванням
            pstmt.setString(4, "Білий"); // Колір за замовчуванням
            pstmt.setString(5, generateLicensePlate()); // Генеруємо номер
            pstmt.setInt(6, categoryId);
            pstmt.setDouble(7, car.getPricePerDay());
            pstmt.setBoolean(8, car.isAvailable());
            pstmt.setInt(9, 0); // Пробіг 0 для нового авто

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                // Отримати згенерований ID
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int carId = rs.getInt(1);
                    System.out.println("✓ Автомобіль збережено в БД з ID: " + carId);
                    return true;
                }
            }

        } catch (SQLException e) {
            System.err.println("✗ Помилка збереження автомобіля в БД");
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Отримати всі автомобілі з бази даних
     */
    public static List<Car> getAllCars() {
        List<Car> cars = new ArrayList<>();
        String sql = "SELECT c.*, cc.category_name FROM cars c " +
                "JOIN car_categories cc ON c.category_id = cc.category_id";

        try (Connection conn = ConnectionToDB.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String categoryName = rs.getString("category_name");
                String brand = rs.getString("brand");
                String model = rs.getString("model");
                double pricePerDay = rs.getDouble("price_per_day");
                boolean isAvailable = rs.getBoolean("is_available");

                Car car = createCarByCategory(categoryName, brand, model, pricePerDay);
                if (car != null) {
                    car.setAvailable(isAvailable);
                    cars.add(car);
                }
            }

            System.out.println("✓ Завантажено " + cars.size() + " автомобілів з БД");

        } catch (SQLException e) {
            System.err.println("✗ Помилка завантаження автомобілів з БД");
            e.printStackTrace();
        }

        return cars;
    }

    /**
     * Отримати доступні автомобілі
     */
    public static List<Car> getAvailableCars() {
        List<Car> cars = new ArrayList<>();
        String sql = "SELECT c.*, cc.category_name FROM cars c " +
                "JOIN car_categories cc ON c.category_id = cc.category_id " +
                "WHERE c.is_available = TRUE";

        try (Connection conn = ConnectionToDB.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String categoryName = rs.getString("category_name");
                String brand = rs.getString("brand");
                String model = rs.getString("model");
                double pricePerDay = rs.getDouble("price_per_day");

                Car car = createCarByCategory(categoryName, brand, model, pricePerDay);
                if (car != null) {
                    cars.add(car);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return cars;
    }

    /**
     * Оновити статус доступності автомобіля
     */
    public static boolean updateCarAvailability(String brand, String model, boolean isAvailable) {
        String sql = "UPDATE cars SET is_available = ? WHERE brand = ? AND model = ?";

        try (Connection conn = ConnectionToDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setBoolean(1, isAvailable);
            pstmt.setString(2, brand);
            pstmt.setString(3, model);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✓ Статус автомобіля оновлено в БД");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("✗ Помилка оновлення статусу автомобіля");
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Видалити автомобіль з БД
     */
    public static boolean deleteCar(String brand, String model) {
        String sql = "DELETE FROM cars WHERE brand = ? AND model = ?";

        try (Connection conn = ConnectionToDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, brand);
            pstmt.setString(2, model);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✓ Автомобіль видалено з БД");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("✗ Помилка видалення автомобіля");
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Отримати статистику по автомобілях з БД
     */
    public static void showCarStatistics() {
        String sql = "SELECT * FROM v_car_statistics ORDER BY total_revenue DESC";

        System.out.println("\n╔════════════════════════════════════════════════════╗");
        System.out.println("║     СТАТИСТИКА АВТОМОБІЛІВ З БАЗИ ДАНИХ            ║");
        System.out.println("╚════════════════════════════════════════════════════╝\n");

        try (Connection conn = ConnectionToDB.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            int count = 0;
            while (rs.next()) {
                count++;
                System.out.println(count + ". " + rs.getString("car_name"));
                System.out.println("   Категорія: " + rs.getString("category_name"));
                System.out.println("   Ціна: " + rs.getDouble("price_per_day") + " грн/день");
                System.out.println("   Оренд: " + rs.getInt("total_rentals"));
                System.out.println("   Дохід: " + rs.getDouble("total_revenue") + " грн");
                System.out.println("   Рейтинг: " + String.format("%.1f", rs.getDouble("avg_rating")));
                System.out.println("   ────────────────────────────────────────");
            }

            if (count == 0) {
                System.out.println("Немає даних");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ═══════════════ ДОПОМІЖНІ МЕТОДИ ═══════════════

    /**
     * Створити автомобіль за категорією
     */
    private static Car createCarByCategory(String category, String brand, String model, double price) {
        switch (category.toLowerCase()) {
            case "економ":
                return new EconomyCar(brand, model, price);
            case "комфорт":
                return new ComfortCar(brand, model, price);
            case "преміум":
                return new PremiumCar(brand, model, price);
            default:
                return null;
        }
    }

    /**
     * Генерувати випадковий номерний знак
     */
    private static String generateLicensePlate() {
        String letters = "ABCEHIKMOPTXY";
        String numbers = "0123456789";

        StringBuilder plate = new StringBuilder();

        // Формат: AA1234BB
        for (int i = 0; i < 2; i++) {
            plate.append(letters.charAt((int)(Math.random() * letters.length())));
        }
        for (int i = 0; i < 4; i++) {
            plate.append(numbers.charAt((int)(Math.random() * numbers.length())));
        }
        for (int i = 0; i < 2; i++) {
            plate.append(letters.charAt((int)(Math.random() * letters.length())));
        }

        return plate.toString();
    }

    /**
     * Отримати ID категорії за назвою
     */
    public static int getCategoryId(String categoryName) {
        String sql = "SELECT category_id FROM car_categories WHERE category_name = ?";

        try (Connection conn = ConnectionToDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, categoryName);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("category_id");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 1; // За замовчуванням повертаємо Економ (ID = 1)
    }
}