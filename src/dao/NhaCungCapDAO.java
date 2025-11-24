package dao;

import model.NhaCungCap;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class NhaCungCapDAO {
    // ⭐ Tối ưu: Giữ lại các hằng số kết nối
    public static final String DB_URL = "jdbc:sqlserver://localhost:1433;databaseName=BTL;encrypt=false;trustServerCertificate=true";
    public static final String DB_USER = "sa";
    public static final String DB_PASS = "123";

    private static final String TABLE_NAME = "QuanLiNhaCungCap"; 
    private static final String ALL_COLUMNS_SQL = 
             "SELECT MaNCC, TenNCC, SoLuongCungCap, GiongCungCap, SoDienThoai, DiaChi, TrangThai FROM " + TABLE_NAME;

    // --- KẾT NỐI CƠ SỞ DỮ LIỆU ---
    private Connection getConnection() throws SQLException {
        // Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver"); // Không cần thiết từ JDBC 4.0
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    // --- TRÍCH XUẤT DỮ LIỆU TỪ RESULTSET ---
    private NhaCungCap extractNhaCungCapFromResultSet(ResultSet rs) throws SQLException {
        NhaCungCap ncc = new NhaCungCap();
        
        ncc.setMaNCC(rs.getString("MaNCC"));
        ncc.setTenNCC(rs.getString("TenNCC"));
        
        // ⭐ ĐÃ SỬA LỖI: Xử lý SoLuongCungCap
        try {
            int soLuong = rs.getInt("SoLuongCungCap");
            if (rs.wasNull()) {
                ncc.setSoLuongCungCap(0);
            } else {
                ncc.setSoLuongCungCap(soLuong);
            }
        } catch (SQLException e) {
            // Trường hợp cột không phải kiểu số
            try {
                String soLuongStr = rs.getString("SoLuongCungCap");
                if (soLuongStr != null && !soLuongStr.trim().isEmpty()) {
                    ncc.setSoLuongCungCap(Integer.parseInt(soLuongStr.trim()));
                } else {
                    ncc.setSoLuongCungCap(0); 
                }
            } catch (NumberFormatException ex) {
                Logger.getLogger(NhaCungCapDAO.class.getName()).log(Level.WARNING, "Lỗi chuyển đổi SoLuongCungCap: " + rs.getString("SoLuongCungCap"), ex);
                ncc.setSoLuongCungCap(0);
            }
        }
        
        // ⭐ ĐÃ SỬA: Thay thế setTenGiong() bằng setGiongCungCap()
        String giong = rs.getString("GiongCungCap");
        ncc.setGiongCungCap(giong == null ? "Không rõ" : giong.trim());
        
        ncc.setSoDienThoai(rs.getString("SoDienThoai"));
        ncc.setDiaChi(rs.getString("DiaChi"));
        
        // ⭐ ĐÃ SỬA LỖI: Xử lý TrangThai
        Object trangThaiObj = rs.getObject("TrangThai");
        ncc.setTrangThai(trangThaiObj != null && rs.getBoolean("TrangThai"));
        
        return ncc;
    }

    // -----------------------------------------------------------------
    // PHƯƠNG THỨC HỖ TRỢ CHO QuanLyThuCungDAO 
    // -----------------------------------------------------------------

    /**
     * Lấy tên Nhà Cung Cấp (TenNCC) từ Mã Nhà Cung Cấp.
     */
    public String getTenByMa(String maNhaCungCap) {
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
        return tenNCC != null ? tenNCC.trim() : "Không xác định";
    }

    /**
     * Lấy tên giống (GiongCungCap) từ Mã Nhà Cung Cấp.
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
    // PHƯƠNG THỨC TRUY VẤN CƠ BẢN (getAll, getByMa, search)
    // -----------------------------------------------------------------
    
    public List<NhaCungCap> getAllNhaCungCap() throws SQLException {
        List<NhaCungCap> danhSach = new ArrayList<>();
        String sql = ALL_COLUMNS_SQL;
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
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
    
    // -----------------------------------------------------------------
    // ⭐ PHƯƠNG THỨC LẤY DỮ LIỆU DISTINCT 
    // -----------------------------------------------------------------
    
    public List<String> getDistinctDiaChi() throws SQLException {
        List<String> diaChiList = new ArrayList<>();
        String sql = "SELECT DISTINCT DiaChi FROM " + TABLE_NAME + " WHERE DiaChi IS NOT NULL AND DiaChi != ''";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String diaChi = rs.getString("DiaChi");
                if (diaChi != null) {
                    diaChiList.add(diaChi.trim());
                }
            }
        }
        return diaChiList;
    }

    /**
     * Lấy danh sách Giống (GiongCungCap) phân biệt từ CSDL
     */
    public List<String> getDistinctTenGiong() throws SQLException {
        List<String> giongList = new ArrayList<>();
        String sql = "SELECT DISTINCT GiongCungCap FROM " + TABLE_NAME + " WHERE GiongCungCap IS NOT NULL AND GiongCungCap != ''";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String giong = rs.getString("GiongCungCap");
                if (giong != null) {
                    giongList.add(giong.trim());
                }
            }
        }
        return giongList;
    }
    
    // -----------------------------------------------------------------
    // ⭐ PHƯƠNG THỨC SINH MÃ 
    // -----------------------------------------------------------------

    /**
     * Sinh mã NCC mới theo định dạng NCCxxx (ví dụ: NCC001, NCC010, NCC100)
     */
    public String generateNewMaNCC() throws SQLException {
        String lastMa = "NCC000";
        String sql = "SELECT TOP 1 MaNCC FROM " + TABLE_NAME + " ORDER BY MaNCC DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) {
                lastMa = rs.getString("MaNCC");
            }
        }
        
        // Tách số từ mã cuối cùng
        int number = 0;
        if (lastMa != null && lastMa.startsWith("NCC")) {
            try {
                number = Integer.parseInt(lastMa.substring(3));
            } catch (NumberFormatException e) {
                // Giữ nguyên số 0 nếu có lỗi format
                number = 0;
            }
        }
        
        number++; // Tăng mã số lên 1
        
        // Format lại thành NCCxxx
        return String.format("NCC%03d", number);
    }

    // --- PHƯƠNG THỨC THÊM DỮ LIỆU (INSERT) ---
    
    public boolean themNhaCungCap(NhaCungCap ncc) throws SQLException {
        String sql = "INSERT INTO " + TABLE_NAME + " (MaNCC, TenNCC, SoLuongCungCap, GiongCungCap, SoDienThoai, DiaChi, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ncc.getMaNCC()); 
            ps.setString(2, ncc.getTenNCC());
            ps.setInt(3, ncc.getSoLuongCungCap()); 
            // ⭐ ĐÃ SỬA: Dùng getGiongCungCap()
            ps.setString(4, ncc.getGiongCungCap()); 
            ps.setString(5, ncc.getSoDienThoai());
            ps.setString(6, ncc.getDiaChi());
            ps.setBoolean(7, ncc.isTrangThai());

            int n = ps.executeUpdate();
            return n > 0;

        } catch (SQLException e) {
            Logger.getLogger(NhaCungCapDAO.class.getName()).log(Level.SEVERE, "Lỗi SQL khi thêm Nhà Cung Cấp: " + ncc.getMaNCC(), e);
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
            // ⭐ ĐÃ SỬA: Dùng getGiongCungCap()
            ps.setString(3, ncc.getGiongCungCap());
            ps.setString(4, ncc.getSoDienThoai());
            ps.setString(5, ncc.getDiaChi());
            ps.setBoolean(6, ncc.isTrangThai());
            ps.setString(7, ncc.getMaNCC());

            int n = ps.executeUpdate();
            return n > 0;

        } catch (SQLException e) {
            Logger.getLogger(NhaCungCapDAO.class.getName()).log(Level.SEVERE, "Lỗi SQL khi sửa Nhà Cung Cấp: " + ncc.getMaNCC(), e);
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
            if (e.getMessage() != null && e.getMessage().contains("FOREIGN KEY")) {
                throw new SQLException("Không thể xóa Nhà Cung Cấp " + maNCC + " vì đang có dữ liệu liên quan trong hệ thống (ràng buộc khóa ngoại).", e);
            }
            Logger.getLogger(NhaCungCapDAO.class.getName()).log(Level.SEVERE, "Lỗi SQL khi xóa Nhà Cung Cấp: " + maNCC, e);
            throw e;
        }
    }
}