package model;

import java.util.Objects;

/**
 * Lớp Model đại diện cho thông tin quản lý một thú cưng.
 * ĐÃ SỬA: Thay đổi tuổi (tuoi) từ int sang Integer để cho phép giá trị null (để kiểm tra xem đã chọn hay chưa).
 */
public class QuanLyPET {
    
    // --- Thuộc tính (Fields) ---
    private String maPet;
    private String tenPet;
    private String giong;           // Giống/Loài (Breed)
    private Integer tuoi;           // Tuổi (Age) <--- ĐÃ SỬA TỪ int SANG Integer
    private String maNhaCungCap;    // Mã Nhà Cung Cấp (Supplier ID)
    private String tenNhaCungCap;   // Tên Nhà Cung Cấp
    private long giaBan;            // Giá bán (Selling Price)
    private String tinhTrang;       // Tình trạng (Status: Đã bán, Chưa bán)
    

    // --- Constructor Mặc định (Default Constructor) ---
    public QuanLyPET() {
    }

    // --- Constructor ĐẦY ĐỦ (8 tham số, DÙNG ĐỂ TẢI DỮ LIỆU TỪ DAO) ---
    /**
     * Khởi tạo đối tượng QuanLyPET với đầy đủ thông tin.
     */
    public QuanLyPET(String maPet, String tenPet, String giong, Integer tuoi, String maNhaCungCap, String tenNhaCungCap, long giaBan, String tinhTrang) {
        this.maPet = maPet;
        this.tenPet = tenPet;
        this.giong = giong;
        this.tuoi = tuoi; // Đã là Integer
        this.maNhaCungCap = maNhaCungCap;
        this.tenNhaCungCap = tenNhaCungCap;
        this.giaBan = giaBan;
        this.tinhTrang = tinhTrang;
    }

    // --- Constructor 7 tham số (Dùng cho thêm mới) ---
    /**
     * Khởi tạo đối tượng QuanLyPET khi thêm mới (chưa biết tên NCC).
     */
    public QuanLyPET(String maPet, String tenPet, String giong, Integer tuoi, String maNhaCungCap, long giaBan, String tinhTrang) {
        this.maPet = maPet;
        this.tenPet = tenPet;
        this.giong = giong;
        this.tuoi = tuoi; // Đã là Integer
        this.maNhaCungCap = maNhaCungCap;
        this.giaBan = giaBan;
        this.tinhTrang = tinhTrang;
        this.tenNhaCungCap = ""; 
    }

    // --- Getters và Setters ---

    public String getMaPet() {
        return maPet;
    }

    public void setMaPet(String maPet) {
        this.maPet = maPet;
    }

    public String getTenPet() {
        return tenPet;
    }

    public void setTenPet(String tenPet) {
        this.tenPet = tenPet;
    }

    public String getGiong() {
        return giong;
    }

    public void setGiong(String giong) {
        this.giong = giong;
    }

    public Integer getTuoi() { // ĐÃ SỬA KIỂU TRẢ VỀ LÀ Integer
        return tuoi;
    }

    public void setTuoi(Integer tuoi) { // ĐÃ SỬA KIỂU THAM SỐ LÀ Integer
        this.tuoi = tuoi;
    }

    public String getMaNhaCungCap() {
        return maNhaCungCap;
    }

    public void setMaNhaCungCap(String maNhaCungCap) {
        this.maNhaCungCap = maNhaCungCap;
    }
    
    public String getTenNhaCungCap() {
        return tenNhaCungCap;
    }

    public void setTenNhaCungCap(String tenNhaCungCap) {
        this.tenNhaCungCap = tenNhaCungCap;
    }

    public long getGiaBan() {
        return giaBan;
    }

    public void setGiaBan(long giaBan) {
        this.giaBan = giaBan;
    }

    public String getTinhTrang() {
        return tinhTrang;
    }

    public void setTinhTrang(String tinhTrang) {
        this.tinhTrang = tinhTrang;
    }

    
    
    // --- Các phương thức Override ---

    @Override
    public String toString() {
        return "QuanLyPET{" + 
                "maPet='" + maPet + '\'' + 
                ", tenPet='" + tenPet + '\'' + 
                ", giong='" + giong + '\'' + 
                ", tuoi=" + tuoi + 
                ", maNhaCungCap='" + maNhaCungCap + '\'' + 
                ", tenNhaCungCap='" + tenNhaCungCap + '\'' + 
                ", giaBan=" + giaBan + 
                ", tinhTrang='" + tinhTrang + '\'' + 
                '}';
    }
    
    /**
     * Phương thức equals dựa trên maPet (thường là khóa chính)
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        QuanLyPET quanLyPET = (QuanLyPET) o;
        return Objects.equals(maPet, quanLyPET.maPet);
    }

    /**
     * Phương thức hashCode dựa trên maPet
     */
    @Override
    public int hashCode() {
        return Objects.hash(maPet);
    }
}