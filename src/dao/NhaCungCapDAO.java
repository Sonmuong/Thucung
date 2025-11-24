package dao;

import model.NhaCungCap;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class NhaCungCapDAO {
    // Sử dụng public/protected để các DAO khác (như QuanLyThuCungDAO) có thể dùng chung thông tin
    public static final String DB_URL = "jdbc:sqlserver://localhost:1433;databaseName=BTL;encrypt=false;trustServerCertificate=true";
    public static final String DB_USER = "sa";
    public static final String DB_PASS = "123456";

    private static final String TABLE_NAME = "QuanLiNhaCungCap"; 
    private static final String ALL_COLUMNS_SQL = 
            "SELECT MaNCC, TenNCC, SoLuongCungCap, GiongCungCap, SoDienThoai, DiaChi, TrangThai FROM " + TABLE_NAME;

    // --- KẾT NỐI CƠ SỞ DỮ LIỆU ---
    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("SQL Server Driver not found.");
            throw new SQLException("SQL Server Driver not found.", e);
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    // --- TRÍCH XUẤT DỮ LIỆU TỪ RESULTSET ---
    private NhaCungCap extractNhaCungCapFromResultSet(ResultSet rs) throws SQLException {
        NhaCungCap ncc = new NhaCungCap();
        
        ncc.setMaNCC(rs.getString("MaNCC"));
        ncc.setTenNCC(rs.getString("TenNCC"));
        
        // Xử lý cột SoLuongCungCap
        try {
            ncc.setSoLuongCungCap(rs.getInt("SoLuongCungCap"));
        } catch (SQLException e) {
             String soLuongStr = rs.getString("SoLuongCungCap");
             try {
                 if (soLuongStr != null) {
                     ncc.setSoLuongCungCap(Integer.parseInt(soLuongStr.trim()));
                 } else {
                     ncc.setSoLuongCungCap(0);
                 }
             } catch (NumberFormatException ex) {
                 Logger.getLogger(NhaCungCapDAO.class.getName()).log(Level.WARNING, "Lỗi chuyển đổi SoLuongCungCap: " + soLuongStr, ex);
                 ncc.setSoLuongCungCap(0); 
             }
        }
        
        String giong = rs.getString("GiongCungCap");
        ncc.setGiongCungCap(giong == null ? "Không rõ" : giong.trim());
        
        ncc.setSoDienThoai(rs.getString("SoDienThoai"));
        ncc.setDiaChi(rs.getString("DiaChi"));
        ncc.setTrangThai(rs.getBoolean("TrangThai"));
        
        ncc.setTenGiong(ncc.getGiongCungCap()); 
        
        return ncc;
    }

    // -----------------------------------------------------------------
    // PHƯƠNG THỨC HỖ TRỢ CHO QuanLyThuCungDAO (QUAN TRỌNG NHẤT)
    // -----------------------------------------------------------------

    /**
     * Lấy tên Nhà Cung Cấp (TenNCC) từ Mã Nhà Cung Cấp.
     * @param maNhaCungCap Mã NCC cần tìm.
     * @return Tên NCC, hoặc "Không xác định" nếu không tìm thấy/lỗi.
     */
    public String getTenByMa(String maNhaCungCap) { // Đã sửa từ 'String' mặc định thành 'public String'
        String tenNCC = "Không xác định";
        if (maNhaCungCap == null || maNhaCungCap.isEmpty()) return tenNCC;

        String sql = "SELECT TenNCC FROM " + TABLE_NAME + " WHERE MaNCC = ?";
        
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maNhaCungCap);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    tenNCC = rs.getString("TenNCC");
                }
            }
        } catch (SQLException e) {
            Logger.getLogger(NhaCungCapDAO.class.getName()).log(Level.SEVERE, "Lỗi truy vấn TenNCC cho mã " + maNhaCungCap, e);
        }
        // Trả về giá trị tenNCC, nếu null thì trả về một chuỗi mặc định
        return tenNCC != null ? tenNCC.trim() : "Không xác định";
    }

    /**
     * Lấy tên giống (GiongCungCap) từ Mã Nhà Cung Cấp.
     * @param maNhaCungCap Mã NCC cần tìm.
     * @return Giống thú cưng, hoặc "Không rõ giống" nếu không tìm thấy/lỗi.
     */
    public String getGiongByMa(String maNhaCungCap) {
        String giong = null;
        if (maNhaCungCap == null || maNhaCungCap.isEmpty()) return "Không rõ giống";
        
        String sql = "SELECT GiongCungCap FROM " + TABLE_NAME + " WHERE MaNCC = ?"; 
        
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maNhaCungCap);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    giong = rs.getString("GiongCungCap"); 
                }
            }
        } catch (SQLException e) {
            Logger.getLogger(NhaCungCapDAO.class.getName()).log(Level.SEVERE, "Lỗi truy vấn Giống từ NCC: " + maNhaCungCap, e);
        }
        return giong != null ? giong.trim() : "Không rõ giống";
    }
    
    // -----------------------------------------------------------------
    // PHƯƠNG THỨC TRUY VẤN CƠ BẢN (Đã giữ lại)
    // -----------------------------------------------------------------
    
    public List<NhaCungCap> getAllNhaCungCap() throws SQLException {
        List<NhaCungCap> danhSach = new ArrayList<>();
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(ALL_COLUMNS_SQL)) {
            
            while (rs.next()) {
                danhSach.add(extractNhaCungCapFromResultSet(rs));
            }
        }
        return danhSach;
    }
    
    public NhaCungCap getNhaCungCapByMa(String maNCC) throws SQLException {
        String sql = ALL_COLUMNS_SQL + " WHERE MaNCC = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, maNCC);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractNhaCungCapFromResultSet(rs);
                }
            }
        }
        return null;
    }

    public List<NhaCungCap> searchNhaCungCap(String keyword) throws SQLException {
        List<NhaCungCap> danhSach = new ArrayList<>();
        String sql = ALL_COLUMNS_SQL + " WHERE MaNCC LIKE ? OR TenNCC LIKE ? OR SoDienThoai LIKE ? OR DiaChi LIKE ? OR GiongCungCap LIKE ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchKeyword = "%" + keyword + "%";
            pstmt.setString(1, searchKeyword);
            pstmt.setString(2, searchKeyword);
            pstmt.setString(3, searchKeyword);
            pstmt.setString(4, searchKeyword);
            pstmt.setString(5, searchKeyword);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(extractNhaCungCapFromResultSet(rs));
                }
            }
        }
        return danhSach;
    }
    
    public List<String> getDistinctTenGiong() throws SQLException {
        List<String> giongList = new ArrayList<>();
        String sql = "SELECT DISTINCT GiongCungCap FROM " + TABLE_NAME + " WHERE GiongCungCap IS NOT NULL AND GiongCungCap != ''";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                giongList.add(rs.getString("GiongCungCap").trim());
            }
        }
        return giongList;
    }
    
    public List<String> getDistinctDiaChi() throws SQLException {
        List<String> diaChiList = new ArrayList<>();
        String sql = "SELECT DISTINCT DiaChi FROM " + TABLE_NAME + " WHERE DiaChi IS NOT NULL AND DiaChi != ''";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                diaChiList.add(rs.getString("DiaChi").trim());
            }
        }
        return diaChiList;
    }
    
    // --- PHƯƠNG THỨC THÊM DỮ LIỆU ---
    
    public boolean themNhaCungCap(NhaCungCap ncc) throws SQLException {
        String sql = "INSERT INTO " + TABLE_NAME + " (MaNCC, TenNCC, SoLuongCungCap, GiongCungCap, SoDienThoai, DiaChi, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ncc.getMaNCC()); 
            ps.setString(2, ncc.getTenNCC());
            ps.setInt(3, ncc.getSoLuongCungCap()); 
            ps.setString(4, ncc.getGiongCungCap());
            ps.setString(5, ncc.getSoDienThoai());
            ps.setString(6, ncc.getDiaChi());
            ps.setBoolean(7, ncc.isTrangThai());

            int n = ps.executeUpdate();
            return n > 0;

        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi thêm Nhà Cung Cấp: " + e.getMessage());
            throw e; 
        }
    }

    // --- PHƯƠNG THỨC SỬA DỮ LIỆU (UPDATE) ---
    
    public boolean suaNhaCungCap(NhaCungCap ncc) throws SQLException {
        String sql = "UPDATE " + TABLE_NAME + 
                      " SET TenNCC=?, SoLuongCungCap=?, GiongCungCap=?, SoDienThoai=?, DiaChi=?, TrangThai=?" +
                      " WHERE MaNCC=?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ncc.getTenNCC());
            ps.setInt(2, ncc.getSoLuongCungCap());
            ps.setString(3, ncc.getGiongCungCap());
            ps.setString(4, ncc.getSoDienThoai());
            ps.setString(5, ncc.getDiaChi());
            ps.setBoolean(6, ncc.isTrangThai());
            ps.setString(7, ncc.getMaNCC());

            int n = ps.executeUpdate();
            return n > 0;

        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi sửa Nhà Cung Cấp: " + e.getMessage());
            throw e;
        }
    }

    // --- PHƯƠNG THỨC XÓA DỮ LIỆU (DELETE) ---

    public boolean xoaNhaCungCap(String maNCC) throws SQLException {
        String sql = "DELETE FROM " + TABLE_NAME + " WHERE MaNCC = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maNCC);

            int n = ps.executeUpdate();
            return n > 0;

        } catch (SQLException e) {
            if (e.getMessage().contains("FOREIGN KEY")) {
                throw new SQLException("Không thể xóa Nhà Cung Cấp " + maNCC + " vì đang có dữ liệu liên quan trong hệ thống.", e);
            }
            System.err.println("Lỗi SQL khi xóa Nhà Cung Cấp: " + e.getMessage());
            throw e;
        }
    }

    // --- PHƯƠNG THỨC HỖ TRỢ SINH MÃ ---
    
    public String getLatestMaNCC() throws SQLException {
        String latestMa = null;
        String sql = "SELECT TOP 1 MaNCC FROM " + TABLE_NAME + " ORDER BY MaNCC DESC";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                latestMa = rs.getString("MaNCC");
            }
        }
        return latestMa;
    }

    public String generateNewMaNCC() throws SQLException {
        String latestMa = getLatestMaNCC();
        int newNum = 1;
        
        if (latestMa != null && latestMa.toUpperCase().startsWith("NCC") && latestMa.length() > 3) {
            try {
                // Lấy phần số của mã (chỉ lấy 2 ký tự cuối, ví dụ: "15")
                String numPart = latestMa.substring(latestMa.length() - 2); 
                newNum = Integer.parseInt(numPart) + 1;
            } catch (NumberFormatException e) {
                Logger.getLogger(NhaCungCapDAO.class.getName()).log(Level.WARNING, "Lỗi phân tích cú pháp số từ Mã NCC: " + latestMa, e);
                newNum = 1;
            }
        }
        
        return String.format("NCC%02d", newNum);
    }
}