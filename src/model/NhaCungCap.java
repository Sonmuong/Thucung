package model;

public class NhaCungCap {
    private String maNCC;
    private String tenNCC;
    private String soDienThoai;
    private String diaChi;
    private int soLuongCungCap; 
    private boolean trangThai;
    
    // ⭐ GIỮ LẠI: Chỉ dùng một trường cho thông tin Giống
    private String giongCungCap; 
    
    // private String tenGiong; // ⭐ ĐÃ XÓA: Trường này bị thừa, dùng giongCungCap là đủ

    public NhaCungCap() {
    }

    // *** CONSTRUCTOR ĐẦY ĐỦ THAM SỐ (Đã bỏ tenGiong) ***
    /**
     * Constructor đầy đủ tham số. 
     * Lưu ý: Thêm tham số giongCungCap vào vị trí khớp với cơ sở dữ liệu.
     */
    public NhaCungCap(String maNCC, String tenNCC, int soLuongCungCap, String giongCungCap, String soDienThoai, String diaChi, boolean trangThai) {
        this.maNCC = maNCC;
        this.tenNCC = tenNCC;
        this.soLuongCungCap = soLuongCungCap; 
        this.giongCungCap = giongCungCap; // Gán Giống
        this.soDienThoai = soDienThoai;
        this.diaChi = diaChi;
        this.trangThai = trangThai;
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

    // ⭐ GiongCungCap (Là thông tin Giống duy nhất)
    public String getGiongCungCap() { return giongCungCap; }
    public void setGiongCungCap(String giongCungCap) { this.giongCungCap = giongCungCap; }

    // public String getTenGiong() { return tenGiong; } // ⭐ ĐÃ XÓA
    // public void setTenGiong(String tenGiong) { this.tenGiong = tenGiong; } // ⭐ ĐÃ XÓA
    
    @Override
    public String toString() {
        return "NhaCungCap [MaNCC=" + maNCC + ", TenNCC=" + tenNCC + ", SoLuong=" + soLuongCungCap + ", Giong=" + giongCungCap + ", TrangThai=" + trangThai + "]";
    }
}