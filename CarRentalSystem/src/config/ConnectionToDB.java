package config;

import java.sql.*;

public class ConnectionToDB {

    private static final String URL = "jdbc:mysql://localhost:3306/car_rental_system";
    private static final String USER = "root";
    private static final String PASSWORD = "VladBro2020_";

    private static final String FULL_URL = URL +
            "?useSSL=false" +
            "&serverTimezone=UTC" +
            "&allowPublicKeyRetrieval=true" +
            "&characterEncoding=utf8";

    private static Connection connection = null;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Завантаження драйвера MySQL
                Class.forName("com.mysql.cj.jdbc.Driver");

                // Створення підключення
                connection = DriverManager.getConnection(FULL_URL, USER, PASSWORD);
                System.out.println("✓ Підключення до бази даних успішне!");
            }
            return connection;

        } catch (ClassNotFoundException e) {
            System.err.println("✗ ПОМИЛКА: MySQL JDBC Driver не знайдено!");
            System.err.println("  Додайте mysql-connector-java до classpath");
            e.printStackTrace();
            return null;

        } catch (SQLException e) {
            System.err.println("✗ ПОМИЛКА підключення до бази даних!");
            System.err.println("  Перевірте:");
            System.err.println("  1. Чи запущений MySQL Server?");
            System.err.println("  2. Чи правильні URL, USER, PASSWORD?");
            System.err.println("  3. Чи існує база даних 'car_rental_system'?");
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Закрити підключення до бази даних
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ З'єднання з базою даних закрито");
            }
        } catch (SQLException e) {
            System.err.println("✗ Помилка при закритті з'єднання");
            e.printStackTrace();
        }
    }

    /**
     * Перевірити з'єднання з базою даних
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                // Виконати простий тестовий запит
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT 1");
                if (rs.next()) {
                    System.out.println("✓ Тестове підключення успішне!");
                    rs.close();
                    stmt.close();
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Тест підключення не пройдено");
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Отримати інформацію про базу даних
     */
    public static void printDatabaseInfo() {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                DatabaseMetaData metaData = conn.getMetaData();
                System.out.println("\n╔════════════════════════════════════════╗");
                System.out.println("║    ІНФОРМАЦІЯ ПРО БАЗУ ДАНИХ          ║");
                System.out.println("╚════════════════════════════════════════╝");
                System.out.println("База даних: " + metaData.getDatabaseProductName());
                System.out.println("Версія: " + metaData.getDatabaseProductVersion());
                System.out.println("Driver: " + metaData.getDriverName());
                System.out.println("URL: " + metaData.getURL());
                System.out.println("User: " + metaData.getUserName());
                System.out.println("════════════════════════════════════════\n");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Виконати SQL запит SELECT та вивести результати
     */
    public static void executeQuery(String sql) {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Отримати метадані результату
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            // Вивести назви колонок
            System.out.println("\n" + "═".repeat(80));
            for (int i = 1; i <= columnCount; i++) {
                System.out.print(metaData.getColumnName(i) + "\t");
            }
            System.out.println("\n" + "─".repeat(80));

            // Вивести дані
            while (rs.next()) {
                for (int i = 1; i <= columnCount; i++) {
                    System.out.print(rs.getString(i) + "\t");
                }
                System.out.println();
            }
            System.out.println("═".repeat(80) + "\n");

        } catch (SQLException e) {
            System.err.println("✗ Помилка виконання запиту: " + sql);
            e.printStackTrace();
        }
    }

    /**
     * Виконати SQL команду INSERT, UPDATE, DELETE
     */
    public static int executeUpdate(String sql) {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            int rowsAffected = stmt.executeUpdate(sql);
            System.out.println("✓ Виконано успішно. Рядків змінено: " + rowsAffected);
            return rowsAffected;

        } catch (SQLException e) {
            System.err.println("✗ Помилка виконання команди: " + sql);
            e.printStackTrace();
            return -1;
        }
    }
}