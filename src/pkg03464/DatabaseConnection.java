package pkg03464;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // رابط الاتصال بقاعدة البيانات على خادم XAMPP المحلي
    private static final String URL = "jdbc:mysql://localhost:3306/project_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // دالة رئيسية لاختبار الاتصال والتأكد من عمله
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                System.out.println("تم الاتصال بقاعدة البيانات بنجاح!");
            }
        } catch (SQLException e) {
            System.out.println("فشل الاتصال بقاعدة البيانات: " + e.getMessage());
        }
    }
}