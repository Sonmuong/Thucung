package dao;

import model.QuanLiGiaoDich;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import ui.GiaoDich;

public class QuanLiGiaoDichDAO {

    // --- CẤU HÌNH KẾT NỐI DB ---
    private static final String CONNECTION_URL = "jdbc:sqlserver://localhost:1433;databaseName=BTL;encrypt=true;trustServerCertificate=true;";
    private static final String DB_USER = "sa"; 
    private static final String DB_PASS = "123"; 
    // --- END CẤU HÌNH ---
    
    private static final String TABLE_NAME = "dbo.QuanLiGiaoDich";
    
    // Định dạng ngày cho giao tiếp UI (DD/MM/YYYY)
    public static final DateTimeFormatter DATE_FORMATTER_VN = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    /**
     * Thiết lập và trả về đối tượng Connection tới CSDL SQL Server.
     */
    public Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            return DriverManager.getConnection(CONNECTION_URL, DB_USER, DB_PASS);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Không tìm thấy JDBC Driver: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Lỗi kết nối CSDL: " + e.getMessage());
            throw new SQLException("Lỗi kết nối cơ sở dữ liệu: Vui lòng cập nhật thông tin user/pass DB trong QuanLiGiaoDichDAO.java");
        }
    }

    // --- PHƯƠNG THỨC HỖ TRỢ ĐỌC DỮ LIỆU TỪ RESULTSET ---
    private QuanLiGiaoDich mapResultSetToGiaoDich(ResultSet rs) throws SQLException {
        QuanLiGiaoDich gd = new QuanLiGiaoDich();
        
        gd.setMaHD(rs.getString("MaHD"));
        
        // Đọc và chuyển đổi Date (từ java.sql.Date sang java.time.LocalDate)
        Date sqlDate = rs.getDate("Ngaylap");
        if (sqlDate != null) {
            gd.setNgayLap(sqlDate.toLocalDate());
        } else {
            gd.setNgayLap(null);
        }
        
        gd.setTenKhachHang(rs.getString("TenKhachHang"));
        gd.setSDT(rs.getString("SDT"));
        gd.setTongTien(rs.getDouble("TongTien"));
        gd.setTrangThai(rs.getString("TrangThai"));
        
        return gd;
    }

    // ==================================================================================
    // LOGIC TỰ ĐỘNG SINH MÃ HĐ & THÊM DỮ LIỆU MỚI (Giữ nguyên)
    // ==================================================================================
    
    public String generateNewMaHD() throws SQLException {
        String newMaHD = "HD01"; 
        String sql = "SELECT MAX(MaHD) AS LastMaHD FROM QuanLiGiaoDich";
        
        try (Connection conn = getConnection(); 
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                String lastMaHD = rs.getString("LastMaHD");
                if (lastMaHD != null) {
                    String numPart = lastMaHD.substring(2); 
                    int currentNum = Integer.parseInt(numPart);
                    int nextNum = currentNum + 1;
                    String formattedNum = String.format("%02d", nextNum); 
                    newMaHD = "HD" + formattedNum;
                }
            }
        } catch (NumberFormatException e) {
            System.err.println("Lỗi parse mã hóa đơn cũ: " + e.getMessage());
            return "HD01"; 
        }
        return newMaHD;
    }

    public boolean addGiaoDich(QuanLiGiaoDich gd) throws SQLException {
        String newMaHD = generateNewMaHD();
        gd.setMaHD(newMaHD); 

        String sql = "INSERT INTO " + TABLE_NAME + " (MaHD, Ngaylap, TenKhachHang, SDT, TongTien, TrangThai) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection con = getConnection();
             PreparedStatement pstmt = con.prepareStatement(sql)) {

            pstmt.setString(1, gd.getMaHD());
            
            if (gd.getNgayLap() != null) {
                pstmt.setDate(2, java.sql.Date.valueOf(gd.getNgayLap()));
            } else {
                pstmt.setNull(2, java.sql.Types.DATE);
            }
            
            pstmt.setString(3, gd.getTenKhachHang());
            pstmt.setString(4, gd.getSDT());
            pstmt.setDouble(5, gd.getTongTien());
            pstmt.setString(6, gd.getTrangThai());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            throw e;
        }
    }
    
    // ==================================================================================
    // PHƯƠNG THỨC LỌC VÀ TẢI DỮ LIỆU (Giữ nguyên)
    // ==================================================================================

    /**
     * Lấy tất cả các giao dịch từ DB (dùng cho việc tải bảng ban đầu).
     */
    public List<QuanLiGiaoDich> getAllGiaoDich() throws SQLException {
        // Gọi phương thức lọc với ngày rỗng để lấy tất cả
        return filterGiaoDichByDateRange(null, null);
    }
    
    /**
     * Lọc danh sách giao dịch theo Ngày Lập (NgayLap) trong khoảng từ ngày bắt đầu đến ngày kết thúc.
     * @param startDateStr Ngày bắt đầu (định dạng DD/MM/YYYY hoặc null/empty).
     * @param endDateStr Ngày kết thúc (định dạng DD/MM/YYYY hoặc null/empty).
     * @return Danh sách các giao dịch trong khoảng ngày đã lọc.
     */
    public List<QuanLiGiaoDich> filterGiaoDichByDateRange(String startDateStr, String endDateStr) throws SQLException {
        List<QuanLiGiaoDich> danhSach = new ArrayList<>();
        StringBuilder sqlBuilder = new StringBuilder();
        
        sqlBuilder.append("SELECT MaHD, Ngaylap, TenKhachHang, SDT, TongTien, TrangThai FROM ").append(TABLE_NAME);
        
        boolean hasWhereClause = false;
        LocalDate startDate = null;
        LocalDate endDate = null;
        
        try {
            if (startDateStr != null && !startDateStr.trim().isEmpty()) {
                startDate = LocalDate.parse(startDateStr.trim(), DATE_FORMATTER_VN);
            }
            if (endDateStr != null && !endDateStr.trim().isEmpty()) {
                endDate = LocalDate.parse(endDateStr.trim(), DATE_FORMATTER_VN);
            }
        } catch (Exception e) {
             System.err.println("Lỗi định dạng ngày trong UI. Lỗi: " + e.getMessage());
             return new ArrayList<>(); 
        }

        if (startDate != null || endDate != null) {
            sqlBuilder.append(" WHERE ");
            
            if (startDate != null) {
                sqlBuilder.append(" Ngaylap >= ? ");
                hasWhereClause = true;
            }
            
            if (endDate != null) {
                if (hasWhereClause) {
                    sqlBuilder.append(" AND ");
                }
                sqlBuilder.append(" Ngaylap <= ? "); 
            }
        }

        String sql = sqlBuilder.toString();
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            int paramIndex = 1;
            
            if (startDate != null) {
                stmt.setDate(paramIndex++, java.sql.Date.valueOf(startDate));
            }
            
            if (endDate != null) {
                stmt.setDate(paramIndex++, java.sql.Date.valueOf(endDate));
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(mapResultSetToGiaoDich(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi lọc theo ngày: " + e.getMessage());
            throw e;
        }
        return danhSach;
    }
    
    // ==================================================================================
    // CÁC PHƯƠNG THỨC KHÁC (Đã Sửa & Giữ nguyên)
    // ==================================================================================

    public List<QuanLiGiaoDich> searchGiaoDich(String keyword) throws SQLException {
        List<QuanLiGiaoDich> searchResults = new ArrayList<>();
        String searchParam = "%" + keyword.trim() + "%";

        String sql = "SELECT MaHD, Ngaylap, TenKhachHang, SDT, TongTien, TrangThai FROM " + TABLE_NAME + 
                     " WHERE MaHD LIKE ? " +
                     " OR TenKhachHang COLLATE Vietnamese_CI_AS LIKE N'" + searchParam + "'" + 
                     " OR SDT LIKE ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, searchParam); 
            stmt.setString(2, searchParam); 

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    searchResults.add(mapResultSetToGiaoDich(rs));
                }
            }
        } catch (SQLException e) {
            throw e;
        }
        return searchResults;
    }
    
    public List<String> getDistinctNgayLapFormatted() throws SQLException {
        Set<String> distinctDates = new HashSet<>(); 
        
        String sql = "SELECT DISTINCT NgayLap FROM " + TABLE_NAME + " WHERE NgayLap IS NOT NULL ORDER BY NgayLap DESC";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                java.sql.Date sqlDate = rs.getDate("NgayLap");
                if (sqlDate != null) {
                    LocalDate localDate = sqlDate.toLocalDate();
                    distinctDates.add(localDate.format(DATE_FORMATTER_VN)); 
                }
            }
        }
        
        return new ArrayList<>(distinctDates);
    }
    
    /**
     * ⭐ PHƯƠNG THỨC MỚI: Xóa giao dịch (hóa đơn) theo Mã HĐ.
     * @param maHD Mã hóa đơn cần xóa.
     * @return true nếu xóa thành công, false nếu không tìm thấy hoặc lỗi.
     */
    public boolean deleteGiaoDich(String maHD) throws SQLException {
        // Sử dụng DELETE FROM để xóa vĩnh viễn
        String sql = "DELETE FROM " + TABLE_NAME + " WHERE MaHD = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, maHD);
            
            // Trả về true nếu có ít nhất 1 hàng bị ảnh hưởng (tức là đã xóa)
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi xóa hóa đơn MaHD=" + maHD + ": " + e.getMessage());
            throw e;
        }
    }

    public GiaoDich getGiaoDichById(String maDonHang) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    // ⭐ SỬA LỖI: Cập nhật lại các phương thức update và delete thừa
    // public boolean updateGiaoDich(GiaoDich giaoDichHienTai) {
    //     throw new UnsupportedOperationException("Not supported yet.");
    // }
    // public boolean updateGiaoDich(QuanLiGiaoDich giaoDichHienTai) {
    //     throw new UnsupportedOperationException("Not supported yet.");
    // }

}