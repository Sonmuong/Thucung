package dao;

import model.QuanLyPET;
import java.util.ArrayList;
import java.util.List;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class QuanLyThuCungDAO {

    // Thông tin kết nối SQL của bạn
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=BTL;encrypt=false;trustServerCertificate=true";
    private static final String USER = "sa";
    private static final String PASSWORD = "123";
    private static final String TABLE_NAME = "dbo.QuanLiThuCung";

    // Cần dùng để lấy thông tin Giống VÀ TÊN NCC
    private final NhaCungCapDAO nccDAO; 

    // Danh sách chứa đối tượng Model (QuanLyPET)
    private List<QuanLyPET> petList;

    // Constructor
    public QuanLyThuCungDAO() {
        this.nccDAO = new NhaCungCapDAO(); 
        petList = new ArrayList<>();
        loadDataFromDatabase();
    }

    // -------------------------------------------------------------
    // PHƯƠNG THỨC HỖ TRỢ CHUYỂN ĐỔI KIỂU DỮ LIỆU
    // -------------------------------------------------------------

    private int convertStatusToBit(String tinhTrang) {
        if (tinhTrang != null) {
            if (tinhTrang.toLowerCase().contains("đã bán") || tinhTrang.toLowerCase().contains("đã thanh toán")) {
                return 1;
            }
        }
        return 0;
    }

    private String convertBitToStatus(int tinhTrangBit) {
        return tinhTrangBit == 1 ? "Đã bán" : "Chưa bán";
    }

    // -------------------------------------------------------------
    // PHƯƠNG THỨC KẾT NỐI VÀ TẢI DỮ LIỆU TỪ SQL SERVER
    // -------------------------------------------------------------

    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("Không tìm thấy Driver SQL Server: " + e.getMessage());
            throw new SQLException("Driver SQL Server not found.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private void loadDataFromDatabase() {
        petList.clear();

        String sql = "SELECT MaPet, TenThuCung, Tuoi, MaNCC, GiaBan, TinhTrang FROM " + TABLE_NAME;

        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String maNhaCungCap = rs.getString("MaNCC");
                
                // ⭐️ FIX LỖI HIỂN THỊ: Lấy Tên Giống VÀ Tên Nhà Cung Cấp
                // Lưu ý: Phương thức getGiongByMa trong NhaCungCapDAO cũng cần dùng tên cột 'GiongCungCap'
                String giong = nccDAO.getGiongByMa(maNhaCungCap); 
                String tenNhaCungCap = nccDAO.getTenByMa(maNhaCungCap); 
                
                int tinhTrangBit = rs.getInt("TinhTrang");
                String tinhTrangString = convertBitToStatus(tinhTrangBit);

                // Khởi tạo QuanLyPET với 8 tham số (bao gồm tenNhaCungCap)
                QuanLyPET pet = new QuanLyPET(
                    rs.getString("MaPet"),
                    rs.getString("TenThuCung"),
                    giong, 
                    rs.getInt("Tuoi"),
                    maNhaCungCap,
                    tenNhaCungCap, // ⭐️ Truyền TenNhaCungCap
                    rs.getLong("GiaBan"), 
                    tinhTrangString 
                );
                petList.add(pet);
            }
        } catch (SQLException e) {
            System.err.println("Lỗi tải dữ liệu từ CSDL. Đảm bảo SQL Server đang chạy, Driver đã được thêm và Tên Cột Chính Xác: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------
    // PHƯƠNG THỨC TRUY VẤN VÀ LỌC (Đảm bảo là public để UI gọi)
    // -------------------------------------------------------------

    public List<QuanLyPET> getAllPets() {
        return petList;
    }

    public QuanLyPET getPetById(String maPet) {
        for (QuanLyPET pet : petList) {
            if (pet.getMaPet().equalsIgnoreCase(maPet)) {
                return pet;
            }
        }
        return null;
    }
    
    // ⭐ ĐÃ SỬA: Lấy danh sách Giống (Species) phân biệt bằng cách truy vấn
    // ⭐ trực tiếp vào bảng QuanLiNhaCungCap, dùng cột GiongCungCap
    /**
     * Lấy danh sách các Giống (Species) phân biệt hiện có trong CSDL.
     * Truy vấn trực tiếp vào bảng dbo.QuanLiNhaCungCap, dùng cột GiongCungCap.
     * @return List<String> danh sách các giống thú cưng.
     * @throws SQLException nếu có lỗi truy vấn DB.
     */
    public List<String> getDistinctSpecies() throws SQLException {
        List<String> speciesList = new ArrayList<>();
        
        // ⭐ ĐÃ SỬA: Dùng tên cột chính xác là GiongCungCap
        String sql = "SELECT DISTINCT GiongCungCap FROM dbo.QuanLiNhaCungCap " 
                   + "WHERE GiongCungCap IS NOT NULL "
                   + "ORDER BY GiongCungCap ASC";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                speciesList.add(rs.getString("GiongCungCap")); // Lấy dữ liệu từ cột GiongCungCap
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi lấy danh sách giống (Kiểm tra cột 'GiongCungCap' trong QuanLiNhaCungCap): " + e.getMessage());
            throw e;
        }
        return speciesList;
    }

    public List<QuanLyPET> filterAndSearchPets(String keyword, String species, String status, String priceRange) {
        List<QuanLyPET> filteredList = new ArrayList<>();

        String lowerKeyword = keyword != null ? keyword.toLowerCase().trim() : null;

        for (QuanLyPET pet : petList) {
            boolean matches = true;

            // 1. Lọc theo Từ khóa (Search)
            if (lowerKeyword != null && !lowerKeyword.isEmpty()) {
                if (!(pet.getMaPet().toLowerCase().contains(lowerKeyword) ||
                        pet.getTenPet().toLowerCase().contains(lowerKeyword) ||
                        pet.getGiong().toLowerCase().contains(lowerKeyword))) {
                    matches = false;
                }
            }

            // 2. Lọc theo Giống (Species)
            if (matches && species != null) {
                // Giả sử UI dùng 'Giống' hoặc 'Tất cả' làm giá trị mặc định,
                // và bạn đã chỉnh lại UI để dùng 'Giống'
                if (!species.equalsIgnoreCase("Giống") && !species.equalsIgnoreCase("Tất cả") && !pet.getGiong().equalsIgnoreCase(species)) {
                    matches = false;
                }
            }

            // 3. Lọc theo Tình trạng (Status)
            if (matches && status != null) {
                if (!status.equalsIgnoreCase("Tất cả") && !pet.getTinhTrang().equalsIgnoreCase(status)) {
                    matches = false;
                }
            }

            // 4. Lọc theo Khoảng giá (Price Range)
            if (matches && priceRange != null && !priceRange.equalsIgnoreCase("Tất cả")) {
                long giaBan = pet.getGiaBan();

                if (priceRange.contains(">=")) {
                    if (giaBan < 5000000L) {
                        matches = false;
                    }
                } else if (priceRange.contains("<=")) {
                    if (giaBan > 5000000L) {
                        matches = false;
                    }
                } else if (priceRange.contains("dưới 1")) { // Thêm logic cho khoảng giá cụ thể nếu cần
                    if (giaBan >= 1000000L) {
                        matches = false;
                    }
                }
            }

            if (matches) {
                filteredList.add(pet);
            }
        }
        return filteredList;
    }

    // -------------------------------------------------------------
    // PHƯƠNG THỨC SINH MÃ (Đảm bảo là public)
    // -------------------------------------------------------------

    public String getLatestMaPet() throws SQLException {
        String latestMa = null;
        String sql = "SELECT TOP 1 MaPet FROM " + TABLE_NAME + " ORDER BY MaPet DESC";

        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                latestMa = rs.getString("MaPet");
            }
        }
        return latestMa;
    }

    public String generateNewMaPet() throws SQLException {
        String latestMa = getLatestMaPet();

        if (latestMa == null || latestMa.trim().isEmpty()) {
            return "P001";
        }

        if (latestMa.length() < 4) return "P001";

        try {
            char prefix = latestMa.charAt(0);
            int number = Integer.parseInt(latestMa.substring(1));
            int newNumber = number + 1;
            return String.format("%c%03d", prefix, newNumber);

        } catch (NumberFormatException e) {
            Logger.getLogger(QuanLyThuCungDAO.class.getName()).log(Level.WARNING, "Mã thú cưng không hợp lệ: " + latestMa, e);
            return "P001";
        }
    }

    // -------------------------------------------------------------
    // PHƯƠNG THỨC THÊM MỚI (ADD)
    // -------------------------------------------------------------

    public boolean addPet(QuanLyPET pet) throws SQLException {

        if (pet.getMaPet() == null || pet.getMaPet().isEmpty()) {
            String newMaPet = generateNewMaPet();
            pet.setMaPet(newMaPet);
        }

        String sql = "INSERT INTO " + TABLE_NAME +
                        " (MaPet, TenThuCung, Tuoi, MaNCC, GiaBan, TinhTrang) " +
                        " VALUES (?, ?, ?, ?, ?, ?)"; 

        try (Connection con = getConnection();
                PreparedStatement pstmt = con.prepareStatement(sql)) {

            int i = 1;
            pstmt.setString(i++, pet.getMaPet());
            pstmt.setString(i++, pet.getTenPet());
            pstmt.setInt(i++, pet.getTuoi());
            pstmt.setString(i++, pet.getMaNhaCungCap());
            pstmt.setLong(i++, pet.getGiaBan());
            
            // Chuyển đổi String ('Chưa bán') sang int (0 hoặc 1) cho cột BIT
            int statusBit = convertStatusToBit(pet.getTinhTrang());
            pstmt.setInt(i++, statusBit);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                // Thêm vào danh sách trong bộ nhớ (đã có đủ thông tin Giống và TenNCC)
                petList.add(pet); 
                return true;
            }
            return false;

        } catch (SQLException e) {
            Logger.getLogger(QuanLyThuCungDAO.class.getName()).log(Level.SEVERE, "Lỗi khi thêm thú cưng vào DB", e);
            throw e;
        }
    }

    // -------------------------------------------------------------
    // PHƯƠNG THỨC XÓA (DELETE) VÀ CẬP NHẬT (UPDATE)
    // -------------------------------------------------------------

    public boolean deletePet(String maPet) throws SQLException {
        String sql = "DELETE FROM " + TABLE_NAME + " WHERE MaPet = ?";

        try (Connection con = getConnection();
                PreparedStatement pstmt = con.prepareStatement(sql)) {

            pstmt.setString(1, maPet);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                petList.removeIf(pet -> pet.getMaPet().equalsIgnoreCase(maPet));
                return true;
            }
            return false;

        } catch (SQLException e) {
            Logger.getLogger(QuanLyThuCungDAO.class.getName()).log(Level.SEVERE, "Lỗi khi xóa thú cưng khỏi DB", e);
            throw e;
        }
    }

    public boolean updatePet(QuanLyPET pet) throws SQLException {
        String sql = "UPDATE " + TABLE_NAME + " SET " +
                        "TenThuCung = ?, Tuoi = ?, MaNCC = ?, GiaBan = ?, TinhTrang = ? " +
                        "WHERE MaPet = ?"; 

        try (Connection con = getConnection();
                PreparedStatement pstmt = con.prepareStatement(sql)) {

            int i = 1;
            pstmt.setString(i++, pet.getTenPet());
            pstmt.setInt(i++, pet.getTuoi());
            pstmt.setString(i++, pet.getMaNhaCungCap());
            pstmt.setLong(i++, pet.getGiaBan());
            
            int statusBit = convertStatusToBit(pet.getTinhTrang());
            pstmt.setInt(i++, statusBit);
            
            pstmt.setString(i++, pet.getMaPet());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                // Cập nhật các thông tin liên quan (Giống và Tên NCC) từ DAO phụ
                // Lưu ý: Phương thức getGiongByMa trong NhaCungCapDAO cũng cần dùng tên cột 'GiongCungCap'
                pet.setGiong(nccDAO.getGiongByMa(pet.getMaNhaCungCap()));
                pet.setTenNhaCungCap(nccDAO.getTenByMa(pet.getMaNhaCungCap()));

                // Cập nhật đối tượng trong danh sách bộ nhớ
                for (int j = 0; j < petList.size(); j++) {
                    if (petList.get(j).getMaPet().equalsIgnoreCase(pet.getMaPet())) {
                        petList.set(j, pet);
                        break;
                    }
                }
                return true;
            }
            return false;

        } catch (SQLException e) {
            Logger.getLogger(QuanLyThuCungDAO.class.getName()).log(Level.SEVERE, "Lỗi khi cập nhật thú cưng", e);
            throw e;
        }
    }
}