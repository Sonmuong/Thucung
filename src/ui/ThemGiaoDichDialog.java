/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui;

import dao.QuanLiGiaoDichDAO;
import model.QuanLiGiaoDich;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class ThemGiaoDichDialog extends JDialog {

    // 1. Tham chiếu và Cấu hình
    private GiaoDich parentPanel;
    private QuanLiGiaoDichDAO giaoDichDAO;
    private final Color pinkDark = new Color(139, 23, 62);
    private final Color pinkMain = new Color(210, 105, 130);
    private final Color lightPink = new Color(250, 241, 245);
    private final Color primaryBg = new Color(255, 230, 235);
    private final Color btnSaveBg = new Color(240, 130, 160);
    
    // Định dạng ngày
    private static final DateTimeFormatter DATE_FORMATTER_VN = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // 2. Các thành phần nhập liệu
    // Đã loại bỏ cbTrangThai
    private JTextField txtNgayLap, txtSDT, txtTenKH;
    
    // Thêm trường hiển thị trạng thái mặc định (chỉ để người dùng thấy)
    private JTextField txtTrangThaiMacDinh; 

    public ThemGiaoDichDialog(JFrame parentFrame, GiaoDich giaoDichPanel) {
        super(parentFrame, "Thêm giao dịch", true);
        this.parentPanel = giaoDichPanel;
        this.giaoDichDAO = new QuanLiGiaoDichDAO();
        
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        // Giữ nguyên kích thước 550x450
        setSize(550, 450); 
        setLocationRelativeTo(parentFrame);
        setResizable(false);
        
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(lightPink);
        
        contentPane.add(createHeader(), BorderLayout.NORTH);
        contentPane.add(createFormArea(), BorderLayout.CENTER);
        
        setContentPane(contentPane);
    }
    
    // --- Phần tạo UI ---

    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 30));
        header.setBackground(lightPink);
        
        JLabel title = new JLabel("Thêm giao dịch");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(pinkDark);
        
        RoundedPanel titlePanel = new RoundedPanel(25, primaryBg);
        titlePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 10));
        titlePanel.add(title);
        titlePanel.setBorder(new EmptyBorder(10, 40, 10, 40)); 
        titlePanel.setMaximumSize(new Dimension(300, 70));
        
        header.add(titlePanel);
        return header;
    }

    private JPanel createFormArea() {
        RoundedPanel formWrapper = new RoundedPanel(25, Color.WHITE);
        formWrapper.setLayout(new BoxLayout(formWrapper, BoxLayout.Y_AXIS));
        formWrapper.setBorder(new EmptyBorder(30, 40, 30, 40)); 

        // 1. INPUT FIELDS (5 trường: Ngày Lập, SDT, Tên KH, Trạng Thái (đọc))
        JPanel inputGrid = new JPanel(new GridBagLayout());
        inputGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.weightx = 0.5;
        
        // --- 1. Ngày Lập (Tự động) ---
        txtNgayLap = createStyledTextField("Ngày lập", false);
        txtNgayLap.setText(LocalDate.now().format(DATE_FORMATTER_VN)); 
        gbc.gridx = 0; gbc.gridy = 0;
        inputGrid.add(txtNgayLap, gbc);

        // --- 2. Số Điện Thoại ---
        txtSDT = createStyledTextField("Số điện thoại", true);
        gbc.gridx = 1; gbc.gridy = 0;
        inputGrid.add(txtSDT, gbc);

        // --- 3. Tên Khách Hàng ---
        txtTenKH = createStyledTextField("Tên khách hàng", true);
        gbc.gridx = 0; gbc.gridy = 1;
        inputGrid.add(txtTenKH, gbc);

        // --- 4. Trạng Thái (Chỉ để hiển thị, không cho sửa) ---
        txtTrangThaiMacDinh = createStyledTextField("Trạng thái", false);
        txtTrangThaiMacDinh.setText("Chưa thanh toán");
        txtTrangThaiMacDinh.setForeground(pinkDark); // Highlight màu cho dễ thấy
        gbc.gridx = 1; gbc.gridy = 1; 
        inputGrid.add(txtTrangThaiMacDinh, gbc);
        
        // 2. BUTTONS
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 50, 20));
        buttonPanel.setOpaque(false);
        
        JButton btnSave = createRoundedButton("Lưu", btnSaveBg, Color.WHITE, 120, 50);
        btnSave.addActionListener(this::handleSave);
        
        JButton btnCancel = createRoundedButton("Hủy", pinkMain, Color.WHITE, 120, 50);
        btnCancel.addActionListener(e -> dispose());
        
        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);

        // Kết hợp các phần tử
        formWrapper.add(inputGrid);
        formWrapper.add(buttonPanel);
        
        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerWrapper.setBackground(lightPink);
        centerWrapper.add(formWrapper);
        return centerWrapper;
    }

    // --- Phương thức tạo UI tùy chỉnh ---
    
    private JTextField createStyledTextField(String placeholder, boolean editable) {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(200, 45));
        field.setFont(new Font("SansSerif", Font.PLAIN, 15));
        
        // Tùy chỉnh màu nền và border cho trường không chỉnh sửa được
        if (!editable) {
             field.setText(placeholder);
             field.setForeground(pinkDark);
             field.setBackground(new Color(255, 250, 252));
             field.setBorder(new RoundedBorder(25, new Color(220, 190, 200)));
        } else {
             field.setText(placeholder);
             field.setForeground(Color.GRAY.brighter());
             field.setBorder(new RoundedBorder(25, new Color(245, 210, 220)));
        }
        
        field.setEditable(editable);
        
        // Hiệu ứng placeholder chỉ áp dụng cho trường có thể chỉnh sửa
        if (editable) {
            field.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    if (field.getText().equals(placeholder)) {
                        field.setText("");  
                        field.setForeground(Color.BLACK);  
                    }
                }
                @Override
                public void focusLost(FocusEvent e) {
                    if (field.getText().isEmpty()) {
                        field.setForeground(Color.GRAY.brighter());  
                        field.setText(placeholder);  
                    }
                }
            });
        }
        
        return field;
    }
    
    // (Bỏ createStyledComboBox vì không dùng JComboBox nữa)

    private JButton createRoundedButton(String text, Color bg, Color fg, int w, int h) {
        // Sử dụng lớp tùy chỉnh RoundedButton (giả sử đã được định nghĩa)
        JButton btn = new RoundedButton(text, bg, fg);
        btn.setPreferredSize(new Dimension(w, h));
        return btn;
    }

    // --- Phần Logic Xử lý Dữ liệu ---

    private void handleSave(ActionEvent e) {
        // 1. Thu thập và Validate dữ liệu
        String tenKH = txtTenKH.getText().trim();
        String sdt = txtSDT.getText().trim();
        
        // *** GÁN CỨNG TRẠNG THÁI VÀ TỔNG TIỀN ***
        final String trangThai = "Chưa thanh toán"; 
        final double tongTien = 0.0; 
        
        LocalDate ngayLap = LocalDate.now(); 

        // Kiểm tra placeholder
        if (tenKH.equals("Tên khách hàng") || sdt.equals("Số điện thoại")) {
            JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ thông tin Tên Khách Hàng và Số Điện Thoại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 2. Tạo đối tượng và gọi DAO
        QuanLiGiaoDich newGiaoDich = new QuanLiGiaoDich();
        newGiaoDich.setNgayLap(ngayLap);
        newGiaoDich.setTenKhachHang(tenKH);
        newGiaoDich.setSDT(sdt);
        newGiaoDich.setTongTien(tongTien); 
        newGiaoDich.setTrangThai(trangThai); // SỬ DỤNG GIÁ TRỊ GÁN CỨNG

        try {
            boolean success = giaoDichDAO.addGiaoDich(newGiaoDich);

            if (success) {
                String newMaHD = newGiaoDich.getMaHD(); 
                JOptionPane.showMessageDialog(this, 
                        "Thêm giao dịch thành công!\nMã HĐ: " + newMaHD + "\nTrạng thái: Chưa thanh toán.", 
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);

                // Cập nhật bảng chính
                parentPanel.loadDataToTable();
                
                // Đóng Dialog
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Thêm giao dịch thất bại.", "Lỗi DB", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi cơ sở dữ liệu: " + ex.getMessage(), "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}