/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package btl;

import java.sql.Connection;
import com.microsoft.sqlserver.jdbc.SQLServerDataSource;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BTL {

    // --- Phương thức getConnection ĐÃ ĐƯỢC SỬA ---
    // Phương thức này được các lớp DAO gọi để lấy Connection.
    public static Connection getConnection() throws SQLException {
        // Tham số kết nối của bạn (Được lấy từ hàm main trước đó)
        String server = "LAPTOP-GKASUH60"; // Giả định Server Instance Name là "SQLSERVER"
        String user = "sa";
        String password = "123";
        String db = "BTL";
        int port = 1433;
        
        // Cấu hình DataSource
        SQLServerDataSource ds = new SQLServerDataSource();
        ds.setUser(user);
        ds.setPassword(password);
        ds.setDatabaseName(db);
        ds.setServerName(server);
        ds.setPortNumber(port);
        ds.setTrustServerCertificate(true); // Cần thiết cho các phiên bản JDBC mới

        // Trả về Connection
        return ds.getConnection();
    }

    // --- Hàm main (Giữ nguyên hoặc dùng để kiểm tra) ---
    public static void main(String[] args) {
        
        try (Connection conn = getConnection()) {
            System.out.println("Ket noi thanh cong");
            System.out.println("Database Catalog: " + conn.getCatalog());
        } catch (SQLException ex) {
             Logger.getLogger(BTL.class.getName()).log(Level.SEVERE, "Lỗi kết nối CSDL:", ex);
        }
    }
}