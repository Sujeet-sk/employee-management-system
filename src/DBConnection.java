import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection.java
 *
 * Small utility class that centralizes JDBC connection creation so the
 * DAO layer doesn't repeat connection strings everywhere.
 *
 * Update DB_USER / DB_PASSWORD to match your local MySQL setup before running.
 */
public class DBConnection {

    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/employee_management?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "your_password_here";

    static {
        try {
            // Explicit driver load; not strictly required on modern JDBC
            // drivers (they auto-register via SPI) but kept for clarity
            // and to fail fast with a clear error if the driver jar is missing.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found on classpath.", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
