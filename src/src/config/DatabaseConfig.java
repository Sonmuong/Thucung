package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Cấu hình kết nối Database tập trung
 * Thay đổi thông tin kết nối ở đây để áp dụng cho toàn bộ ứng dụng
 */
public class DatabaseConfig {
    
    // ============================================
    // CẤU HÌNH KẾT NỐI - CHỈNH SỬA Ở ĐÂY
    // ============================================
    private static final String SERVER = "localhost"; // Hoặc "LAPTOP-GKASUH60"
    private static final String DATABASE = "BTL";
    private static final String USERNAME = "sa";
    private static final String PASSWORD = "123"; // ⭐ THAY ĐỔI MẬT KHẨU CỦA BẠN Ở ĐÂY
    private static final int PORT = 1433;
    
    // URL kết nối đầy đủ
    private static final String CONNECTION_URL = 
        "jdbc:sqlserver://" + SERVER + ":" + PORT + 
        ";databaseName=" + DATABASE + 
        ";encrypt=false;trustServerCertificate=true";
    
    /**
     * Lấy Connection tới Database
     * @return Connection object
     * @throws SQLException nếu kết nối thất bại
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Load driver
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            
            // Tạo kết nối
            return DriverManager.getConnection(CONNECTION_URL, USERNAME, PASSWORD);
            
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQL Server Driver không tìm thấy: " + e.getMessage(), e);
        } catch (SQLException e) {
            throw new SQLException(
                "Lỗi kết nối Database. Vui lòng kiểm tra:\n" +
                "- SQL Server đang chạy\n" +
                "- Thông tin kết nối: " + SERVER + ":" + PORT + "/" + DATABASE + "\n" +
                "- Username/Password: " + USERNAME + "/***\n" +
                "Chi tiết lỗi: " + e.getMessage(), 
                e
            );
        }
    }
    
    /**
     * Kiểm tra kết nối Database
     * @return true nếu kết nối thành công
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Test connection failed: " + e.getMessage());
            return false;
        }
    }
    
    // Getter methods (optional)
    public static String getConnectionUrl() { return CONNECTION_URL; }
    public static String getServer() { return SERVER; }
    public static String getDatabase() { return DATABASE; }
    public static String getUsername() { return USERNAME; }
}