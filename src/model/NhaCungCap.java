/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class NhaCungCap {
    private String maNCC;
    private String tenNCC;
    private String soDienThoai;
    private String diaChi;
    private int soLuongCungCap; 
    private boolean trangThai;
    
    private String giongCungCap; 
    private String tenGiong; 

    public NhaCungCap() {
    }

    // *** ĐÃ THÊM: CONSTRUCTOR ĐẦY ĐỦ THAM SỐ ***
    /**
     * Constructor đầy đủ tham số, cần thiết cho việc tạo đối tượng từ UI và DAO.
     * Thứ tự tham số phải khớp với lời gọi trong ThemNCCDialog.
     */
    public NhaCungCap(String maNCC, String tenNCC, int soLuongCungCap, String giongCungCap, String soDienThoai, String diaChi, boolean trangThai) {
        this.maNCC = maNCC;
        this.tenNCC = tenNCC;
        this.soLuongCungCap = soLuongCungCap; // Lưu ý: SoLuongCungCap đứng thứ 3
        this.giongCungCap = giongCungCap;
        this.soDienThoai = soDienThoai;
        this.diaChi = diaChi;
        this.trangThai = trangThai;
        
        // Gán luôn cho tenGiong vì chúng có cùng giá trị trong trường hợp này
        this.tenGiong = giongCungCap;
    }
    // **********************************************

    // Getters and Setters
    public String getMaNCC() { return maNCC; }
    public void setMaNCC(String maNCC) { this.maNCC = maNCC; }

    public String getTenNCC() { return tenNCC; }
    public void setTenNCC(String tenNCC) { this.tenNCC = tenNCC; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    public int getSoLuongCungCap() { return soLuongCungCap; }
    public void setSoLuongCungCap(int soLuongCungCap) { this.soLuongCungCap = soLuongCungCap; }

    public boolean isTrangThai() { return trangThai; }
    public void setTrangThai(boolean trangThai) { this.trangThai = trangThai; }

    // GiongCungCap
    public String getGiongCungCap() { return giongCungCap; }
    public void setGiongCungCap(String giongCungCap) { this.giongCungCap = giongCungCap; }

    // TenGiong (để UI sử dụng)
    public String getTenGiong() { return tenGiong; }
    public void setTenGiong(String tenGiong) { this.tenGiong = tenGiong; }
    
    // Bạn có thể thêm phương thức toString() để dễ dàng debug
    @Override
    public String toString() {
        return "NhaCungCap [MaNCC=" + maNCC + ", TenNCC=" + tenNCC + ", SoLuong=" + soLuongCungCap + ", Giong=" + giongCungCap + ", TrangThai=" + trangThai + "]";
    }
}