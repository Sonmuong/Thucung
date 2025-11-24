package dao;

import model.QuanLiGiaoDich;
import config.DatabaseConfig; // ⭐ Sử dụng config chung
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

public class QuanLiGiaoDichDAO {
    
    private static final String TABLE_NAME = "dbo.QuanLiGiaoDich";
    
    // Định dạng ngày cho giao tiếp UI (DD/MM/YYYY)
    public static final DateTimeFormatter DATE_FORMATTER_VN = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    /**
     * Lấy Connection từ DatabaseConfig
     */
    public Connection getConnection() throws SQLException {
        return DatabaseConfig.getConnection();
    }

    // --- PHƯƠNG THỨC HỖ TRỢ ĐỌC DỮ LIỆU TỪ RESULTSET ---
    private QuanLiGiaoDich mapResultSetToGiaoDich(ResultSet rs) throws SQLException {
        QuanLiGiaoDich gd = new QuanLiGiaoDich();
        
        gd.setMaHD(rs.getString("MaHD"));
        
        Date sqlDate = rs.getDate("Ngaylap");
        if (sqlDate != null) {
            gd.setNgayLap(sqlDate.toLocalDate());
        }
        
        gd.setTenKhachHang(rs.getString("TenKhachHang"));
        gd.setSDT(rs.getString("SDT"));
        gd.setTongTien(rs.getDouble("TongTien"));
        gd.setTrangThai(rs.getString("TrangThai"));
        
        return gd;
    }

    // ==================================================================================
    // LOGIC TỰ ĐỘNG SINH MÃ HĐ & THÊM DỮ LIỆU MỚI
    // ==================================================================================
    
    public String generateNewMaHD() throws SQLException {
        String newMaHD = "HD01"; 
        String sql = "SELECT MAX(MaHD) AS LastMaHD FROM " + TABLE_NAME;
        
        try (Connection conn = getConnection(); 
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                String lastMaHD = rs.getString("LastMaHD");
                if (lastMaHD != null && lastMaHD.startsWith("HD")) {
                    try {
                        String numPart = lastMaHD.substring(2); 
                        int currentNum = Integer.parseInt(numPart);
                        int nextNum = currentNum + 1;
                        newMaHD = String.format("HD%02d", nextNum);
                    } catch (NumberFormatException e) {
                        System.err.println("Lỗi parse mã hóa đơn: " + e.getMessage());
                    }
                }
            }
        }
        return newMaHD;
    }

    public boolean addGiaoDich(QuanLiGiaoDich gd) throws SQLException {
        String newMaHD = generateNewMaHD();
        gd.setMaHD(newMaHD); 

        String sql = "INSERT INTO " + TABLE_NAME + 
                    " (MaHD, Ngaylap, TenKhachHang, SDT, TongTien, TrangThai) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        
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

            return pstmt.executeUpdate() > 0;
        }
    }
    
    // ==================================================================================
    // ⭐ PHƯƠNG THỨC MỚI: CẬP NHẬT GIAO DỊCH
    // ==================================================================================
    
    public boolean updateGiaoDich(QuanLiGiaoDich gd) throws SQLException {
        String sql = "UPDATE " + TABLE_NAME + 
                    " SET Ngaylap = ?, TenKhachHang = ?, SDT = ?, TongTien = ?, TrangThai = ? " +
                    "WHERE MaHD = ?";
        
        try (Connection con = getConnection();
             PreparedStatement pstmt = con.prepareStatement(sql)) {

            if (gd.getNgayLap() != null) {
                pstmt.setDate(1, java.sql.Date.valueOf(gd.getNgayLap()));
            } else {
                pstmt.setNull(1, java.sql.Types.DATE);
            }
            
            pstmt.setString(2, gd.getTenKhachHang());
            pstmt.setString(3, gd.getSDT());
            pstmt.setDouble(4, gd.getTongTien());
            pstmt.setString(5, gd.getTrangThai());
            pstmt.setString(6, gd.getMaHD()); // WHERE clause
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    // ==================================================================================
    // ⭐ PHƯƠNG THỨC MỚI: XÓA GIAO DỊCH
    // ==================================================================================
    
    public boolean deleteGiaoDich(String maHD) throws SQLException {
        String sql = "DELETE FROM " + TABLE_NAME + " WHERE MaHD = ?";
        
        try (Connection con = getConnection();
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            
            pstmt.setString(1, maHD);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    // ==================================================================================
    // ⭐ PHƯƠNG THỨC MỚI: LẤY GIAO DỊCH THEO MÃ
    // ==================================================================================
    
    public QuanLiGiaoDich getGiaoDichByMa(String maHD) throws SQLException {
        String sql = "SELECT MaHD, Ngaylap, TenKhachHang, SDT, TongTien, TrangThai " +
                    "FROM " + TABLE_NAME + " WHERE MaHD = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, maHD);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToGiaoDich(rs);
                }
            }
        }
        return null;
    }
    
    // ==================================================================================
    // PHƯƠNG THỨC LỌC VÀ TẢI DỮ LIỆU
    // ==================================================================================

    public List<QuanLiGiaoDich> getAllGiaoDich() throws SQLException {
        return filterGiaoDichByDateRange(null, null);
    }
    
    public List<QuanLiGiaoDich> filterGiaoDichByDateRange(String startDateStr, String endDateStr) throws SQLException {
        List<QuanLiGiaoDich> danhSach = new ArrayList<>();
        StringBuilder sqlBuilder = new StringBuilder();
        
        sqlBuilder.append("SELECT MaHD, Ngaylap, TenKhachHang, SDT, TongTien, TrangThai FROM ")
                  .append(TABLE_NAME);
        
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
             System.err.println("Lỗi định dạng ngày: " + e.getMessage());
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
        }
        return danhSach;
    }
    
    public List<QuanLiGiaoDich> searchGiaoDich(String keyword) throws SQLException {
        List<QuanLiGiaoDich> searchResults = new ArrayList<>();
        String searchParam = "%" + keyword.trim() + "%";

        String sql = "SELECT MaHD, Ngaylap, TenKhachHang, SDT, TongTien, TrangThai FROM " + TABLE_NAME + 
                     " WHERE MaHD LIKE ? " +
                     " OR TenKhachHang COLLATE Vietnamese_CI_AS LIKE ? " + 
                     " OR SDT LIKE ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, searchParam); 
            stmt.setString(2, searchParam);
            stmt.setString(3, searchParam); 

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    searchResults.add(mapResultSetToGiaoDich(rs));
                }
            }
        }
        return searchResults;
    }
    
    public List<String> getDistinctNgayLapFormatted() throws SQLException {
        Set<String> distinctDates = new HashSet<>(); 
        
        String sql = "SELECT DISTINCT NgayLap FROM " + TABLE_NAME + 
                    " WHERE NgayLap IS NOT NULL ORDER BY NgayLap DESC";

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
}