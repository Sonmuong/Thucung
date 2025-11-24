package model;

import java.time.LocalDate;

public class QuanLiGiaoDich {
    private String maHD;
    private LocalDate ngayLap;
    // BỎ maKhachHang vì nó không có trong bảng DB
    private String tenKhachHang;
    private String SDT; 
    private double tongTien;
    private String trangThai;

    public QuanLiGiaoDich() {
    }

    // Cập nhật Constructor (Bỏ maKhachHang)
    public QuanLiGiaoDich(String maHD, LocalDate ngayLap, String tenKhachHang, String SDT, double tongTien, String trangThai) {
        this.maHD = maHD;
        this.ngayLap = ngayLap;
        this.tenKhachHang = tenKhachHang;
        this.SDT = SDT;
        this.tongTien = tongTien;
        this.trangThai = trangThai;
    }

    // --- Getters và Setters ---

    public String getMaHD() {
        return maHD;
    }

    public void setMaHD(String maHD) {
        this.maHD = maHD;
    }

    public LocalDate getNgayLap() {
        return ngayLap;
    }

    public void setNgayLap(LocalDate ngayLap) {
        this.ngayLap = ngayLap;
    }
    
    // ĐÃ BỎ get/setMaKhachHang()
    
    public String getTenKhachHang() {
        return tenKhachHang;
    }

    public void setTenKhachHang(String tenKhachHang) {
        this.tenKhachHang = tenKhachHang;
    }
    
    public String getSDT() {
        return SDT; 
    }

    public void setSDT(String SDT) {
        this.SDT = SDT;
    }

    public double getTongTien() {
        return tongTien;
    }

    public void setTongTien(double tongTien) {
        this.tongTien = tongTien;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() {
        return "QuanLiGiaoDich{" + "maHD=" + maHD + ", ngayLap=" + ngayLap + ", tenKhachHang=" + tenKhachHang + ", SDT=" + SDT + ", tongTien=" + tongTien + ", trangThai=" + trangThai + '}';
    }
}
