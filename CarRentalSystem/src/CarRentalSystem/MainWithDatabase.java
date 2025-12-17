package CarRentalSystem;

import config.ConnectionToDB;
import java.sql.*;
import java.util.List;

/**
 * Демонстрація роботи системи прокату з інтеграцією MySQL
 */
public class MainWithDatabase {

    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════════════════╗");
        System.out.println("║   СИСТЕМА ПРОКАТУ З ІНТЕГРАЦІЄЮ MYSQL            ║");
        System.out.println("╚═══════════════════════════════════════════════════╝\n");

        // ═══════════════════════════════════════════════════════════
        // КРОК 1: ПЕРЕВІРКА ПІДКЛЮЧЕННЯ
        // ═══════════════════════════════════════════════════════════
        System.out.println("█ КРОК 1: ПІДКЛЮЧЕННЯ ДО БАЗИ ДАНИХ");
        System.out.println("═══════════════════════════════════════════════════\n");

        if (!ConnectionToDB.testConnection()) {
            System.err.println("\n❌ Не вдалося підключитися до бази даних!");
            System.err.println("Переконайтеся що:");
            System.err.println("1. MySQL Server запущений");
            System.err.println("2. База даних 'car_rental_system' існує");
            System.err.println("3. Логін та пароль в ConnectionToDB.java правильні");
            return;
        }

        ConnectionToDB.printDatabaseInfo();

        // ═══════════════════════════════════════════════════════════
        // КРОК 2: ЗАВАНТАЖЕННЯ ДАНИХ З БД
        // ═══════════════════════════════════════════════════════════
        System.out.println("\n█ КРОК 2: ЗАВАНТАЖЕННЯ АВТОМОБІЛІВ З БД");
        System.out.println("═══════════════════════════════════════════════════\n");

        List<Car> carsFromDB = CarDAO.getAllCars();

        if (carsFromDB.isEmpty()) {
            System.out.println("⚠ База даних порожня. Додайте автомобілі спочатку.");
        } else {
            System.out.println("Автомобілі з бази даних:\n");
            for (int i = 0; i < carsFromDB.size(); i++) {
                System.out.print((i + 1) + ". ");
                carsFromDB.get(i).showInfo();
            }
        }

        // ═══════════════════════════════════════════════════════════
        // КРОК 3: ДОДАВАННЯ НОВОГО АВТОМОБІЛЯ
        // ═══════════════════════════════════════════════════════════
        System.out.println("\n\n█ КРОК 3: ДОДАВАННЯ НОВОГО АВТОМОБІЛЯ");
        System.out.println("═══════════════════════════════════════════════════\n");

        Car newCar = CarFactory.createCar("premium", "Tesla", "Model S", 3500);
        int categoryId = CarDAO.getCategoryId("Преміум");

        if (CarDAO.saveCar(newCar, categoryId)) {
            System.out.println("✓ Новий автомобіль додано:");
            newCar.showInfo();
        }

        // ═══════════════════════════════════════════════════════════
        // КРОК 4: ПОКАЗАТИ ДОСТУПНІ АВТОМОБІЛІ
        // ═══════════════════════════════════════════════════════════
        System.out.println("\n\n█ КРОК 4: ДОСТУПНІ АВТОМОБІЛІ");
        System.out.println("═══════════════════════════════════════════════════\n");

        List<Car> availableCars = CarDAO.getAvailableCars();
        System.out.println("Доступно для оренди: " + availableCars.size() + " автомобілів\n");

        for (int i = 0; i < Math.min(5, availableCars.size()); i++) {
            System.out.print((i + 1) + ". ");
            availableCars.get(i).showInfo();
        }

        // ═══════════════════════════════════════════════════════════
        // КРОК 5: ПОКАЗАТИ АКТИВНІ ОРЕНДИ З БД
        // ═══════════════════════════════════════════════════════════
        System.out.println("\n\n█ КРОК 5: АКТИВНІ ОРЕНДИ З БАЗИ ДАНИХ");
        System.out.println("═══════════════════════════════════════════════════\n");

        showActiveRentals();

        // ═══════════════════════════════════════════════════════════
        // КРОК 6: СТАТИСТИКА З БД
        // ═══════════════════════════════════════════════════════════
        System.out.println("\n\n█ КРОК 6: СТАТИСТИКА");
        System.out.println("═══════════════════════════════════════════════════");

        CarDAO.showCarStatistics();

        // ═══════════════════════════════════════════════════════════
        // КРОК 7: ТОП КЛІЄНТІВ
        // ═══════════════════════════════════════════════════════════
        System.out.println("\n\n█ КРОК 7: ТОП-5 КЛІЄНТІВ");
        System.out.println("═══════════════════════════════════════════════════\n");

        showTopClients();

        // ═══════════════════════════════════════════════════════════
        // КРОК 8: ФІНАНСОВИЙ ЗВІТ
        // ═══════════════════════════════════════════════════════════
        System.out.println("\n\n█ КРОК 8: ФІНАНСОВИЙ ЗВІТ ЗА ГРУДЕНЬ");
        System.out.println("═══════════════════════════════════════════════════\n");

        showFinancialReport();

        // ═══════════════════════════════════════════════════════════
        // КРОК 9: ВИКОНАННЯ ПРОЦЕДУРИ
        // ═══════════════════════════════════════════════════════════
        System.out.println("\n\n█ КРОК 9: ВИКЛИК ЗБЕРЕЖЕНОЇ ПРОЦЕДУРИ");
        System.out.println("═══════════════════════════════════════════════════\n");

        callRevenueReportProcedure();

        // ═══════════════════════════════════════════════════════════
        // ЗАВЕРШЕННЯ
        // ═══════════════════════════════════════════════════════════
        System.out.println("\n\n╔═══════════════════════════════════════════════════╗");
        System.out.println("║   ДЕМОНСТРАЦІЯ ЗАВЕРШЕНА!                         ║");
        System.out.println("╚═══════════════════════════════════════════════════╝\n");

        // Закрити з'єднання
        ConnectionToDB.closeConnection();
    }

    // ═══════════════════════════════════════════════════════════
    // ДОПОМІЖНІ МЕТОДИ
    // ═══════════════════════════════════════════════════════════

    /**
     * Показати активні оренди з бази даних
     */
    private static void showActiveRentals() {
        String sql = "SELECT * FROM v_active_rentals";

        try (Connection conn = ConnectionToDB.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            int count = 0;
            while (rs.next()) {
                count++;
                System.out.println(count + ". Оренда #" + rs.getInt("rental_id"));
                System.out.println("   Клієнт: " + rs.getString("client_name"));
                System.out.println("   Телефон: " + rs.getString("client_phone"));
                System.out.println("   Автомобіль: " + rs.getString("car_name"));
                System.out.println("   Номер: " + rs.getString("license_plate"));
                System.out.println("   Період: " + rs.getDate("start_date") + " - " + rs.getDate("end_date"));
                System.out.println("   Залишилось днів: " + rs.getInt("days_remaining"));
                System.out.println("   Вартість: " + rs.getDouble("total_price") + " грн");
                System.out.println("   ────────────────────────────────────────");
            }

            if (count == 0) {
                System.out.println("Немає активних оренд");
            }

        } catch (SQLException e) {
            System.err.println("✗ Помилка отримання активних оренд");
            e.printStackTrace();
        }
    }

    /**
     * Показати топ-5 клієнтів
     */
    private static void showTopClients() {
        String sql = "SELECT * FROM v_client_statistics " +
                "ORDER BY total_spent DESC LIMIT 5";

        try (Connection conn = ConnectionToDB.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            int count = 0;
            while (rs.next()) {
                count++;
                System.out.println(count + ". " + rs.getString("client_name"));
                System.out.println("   Email: " + rs.getString("email"));
                System.out.println("   Телефон: " + rs.getString("phone"));
                System.out.println("   Оренд: " + rs.getInt("total_rentals"));
                System.out.println("   Витрачено: " + rs.getDouble("total_spent") + " грн");
                System.out.println("   Рейтинг: " + String.format("%.1f", rs.getDouble("avg_rating_given")));
                System.out.println("   ────────────────────────────────────────");
            }

            if (count == 0) {
                System.out.println("Немає даних про клієнтів");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Показати фінансовий звіт
     */
    private static void showFinancialReport() {
        String sql = "SELECT " +
                "COUNT(rental_id) AS total_rentals, " +
                "SUM(total_price) AS total_revenue, " +
                "AVG(total_price) AS avg_rental_price, " +
                "SUM(deposit) AS total_deposits " +
                "FROM rentals " +
                "WHERE MONTH(created_at) = 12 AND YEAR(created_at) = 2024";

        try (Connection conn = ConnectionToDB.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                System.out.println("📊 Фінансові показники:");
                System.out.println("   Всього оренд: " + rs.getInt("total_rentals"));
                System.out.println("   Загальний дохід: " + String.format("%.2f", rs.getDouble("total_revenue")) + " грн");
                System.out.println("   Середня оренда: " + String.format("%.2f", rs.getDouble("avg_rental_price")) + " грн");
                System.out.println("   Застави: " + String.format("%.2f", rs.getDouble("total_deposits")) + " грн");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Викликати збережену процедуру для звіту про доходи
     */
    private static void callRevenueReportProcedure() {
        String sql = "{CALL sp_revenue_report(?, ?)}";

        try (Connection conn = ConnectionToDB.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {

            cstmt.setDate(1, Date.valueOf("2024-12-01"));
            cstmt.setDate(2, Date.valueOf("2024-12-31"));

            ResultSet rs = cstmt.executeQuery();

            System.out.println("📅 Дохід по днях:");
            System.out.println("   " + "─".repeat(60));

            int count = 0;
            while (rs.next()) {
                count++;
                System.out.println("   " + rs.getDate("rental_date") +
                        " | Оренд: " + rs.getInt("total_rentals") +
                        " | Дохід: " + String.format("%.2f", rs.getDouble("total_revenue")) + " грн");
            }

            if (count == 0) {
                System.out.println("   Немає даних за цей період");
            }

            System.out.println("   " + "─".repeat(60));

        } catch (SQLException e) {
            System.err.println("✗ Помилка виклику процедури");
            e.printStackTrace();
        }
    }
}