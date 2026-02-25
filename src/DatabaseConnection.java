import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/habit_tracker";
    private static final String USER = "root";
    private static final String PASSWORD = "AnhMinh@110904";

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
        System.out.println("✅ Connected to MySQL successfully!");
        return conn;
    }
}
