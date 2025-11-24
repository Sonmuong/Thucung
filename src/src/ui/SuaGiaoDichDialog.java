package ui;

import dao.QuanLiGiaoDichDAO;
import model.QuanLiGiaoDich;
import ui.UIHelpers.RoundedButton;
import ui.UIHelpers.RoundedPanel;
import ui.UIHelpers.RoundedBorder;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class SuaGiaoDichDialog extends JDialog {

    private GiaoDich parentPanel;
    private QuanLiGiaoDichDAO giaoDichDAO;
    private QuanLiGiaoDich currentGiaoDich;
    
    private final Color pinkDark = new Color(139, 23, 62);
    private final Color pinkMain = new Color(210, 105, 130);
    private final Color lightPink = new Color(250, 241, 245);
    private final Color primaryBg = new Color(255, 230, 235);
    private final Color btnSaveBg = new Color(240, 130, 160);
    private final Color btnDeleteBg = new Color(175, 45, 45);
    
    private static final DateTimeFormatter DATE_FORMATTER_VN = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private JTextField txtMaHD, txtNgayLap, txtTenKH, txtSDT, txtTongTien;
    private JComboBox<String> cbTrangThai;

    public SuaGiaoDichDialog(JFrame parentFrame, GiaoDich giaoDichPanel, String maHD) {
        super(parentFrame, "Sửa thông tin giao dịch", true);
        this.parentPanel = giaoDichPanel;
        this.giaoDichDAO = new QuanLiGiaoDichDAO();
        
        // Tải dữ liệu giao dịch
        try {
            currentGiaoDich = giaoDichDAO.getGiaoDichByMa(maHD);
            if (currentGiaoDich == null) {
                JOptionPane.showMessageDialog(parentFrame, 
                    "Không tìm thấy giao dịch có mã: " + maHD, 
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
                dispose();
                return;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parentFrame, 
                "Lỗi tải dữ liệu: " + e.getMessage(), 
                "Lỗi DB", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }
        
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(550, 500);
        setLocationRelativeTo(parentFrame);
        setResizable(false);
        
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(lightPink);
        
        contentPane.add(createHeader(), BorderLayout.NORTH);
        contentPane.add(createFormArea(), BorderLayout.CENTER);
        
        setContentPane(contentPane);
        
        // Load dữ liệu vào form
        loadDataToForm();
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 30));
        header.setBackground(lightPink);
        
        JLabel title = new JLabel("Sửa thông tin giao dịch");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(pinkDark);
        
        RoundedPanel titlePanel = new RoundedPanel(25, primaryBg);
        titlePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 10));
        titlePanel.add(title);
        titlePanel.setBorder(new EmptyBorder(10, 40, 10, 40));
        titlePanel.setMaximumSize(new Dimension(400, 70));
        
        header.add(titlePanel);
        return header;
    }

    private JPanel createFormArea() {
        RoundedPanel formWrapper = new RoundedPanel(25, Color.WHITE);
        formWrapper.setLayout(new BoxLayout(formWrapper, BoxLayout.Y_AXIS));
        formWrapper.setBorder(new EmptyBorder(30, 40, 30, 40));

        JPanel inputGrid = new JPanel(new GridBagLayout());
        inputGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.weightx = 0.5;
        
        // Mã HĐ (không sửa được)
        txtMaHD = createStyledTextField("Mã HĐ", false);
        txtMaHD.setForeground(pinkDark);
        gbc.gridx = 0; gbc.gridy = 0;
        inputGrid.add(txtMaHD, gbc);

        // Ngày lập (không sửa được)
        txtNgayLap = createStyledTextField("Ngày lập", false);
        txtNgayLap.setForeground(pinkDark);
        gbc.gridx = 1; gbc.gridy = 0;
        inputGrid.add(txtNgayLap, gbc);

        // Tên khách hàng
        txtTenKH = createStyledTextField("Tên khách hàng", true);
        gbc.gridx = 0; gbc.gridy = 1;
        inputGrid.add(txtTenKH, gbc);

        // Số điện thoại
        txtSDT = createStyledTextField("Số điện thoại", true);
        gbc.gridx = 1; gbc.gridy = 1;
        inputGrid.add(txtSDT, gbc);
        
        // Tổng tiền
        txtTongTien = createStyledTextField("Tổng tiền (VND)", true);
        gbc.gridx = 0; gbc.gridy = 2;
        inputGrid.add(txtTongTien, gbc);

        // Trạng thái
        cbTrangThai = createStyledComboBox(
            new String[]{"Chưa thanh toán", "Đã thanh toán"});
        gbc.gridx = 1; gbc.gridy = 2;
        inputGrid.add(createComboBoxWrapper(cbTrangThai), gbc);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 50, 20));
        buttonPanel.setOpaque(false);
        
        JButton btnSave = createRoundedButton("Lưu", btnSaveBg, Color.WHITE, 120, 50);
        btnSave.addActionListener(this::handleSave);
        
        JButton btnDelete = createRoundedButton("Xóa", btnDeleteBg, Color.WHITE, 120, 50);
        btnDelete.addActionListener(this::handleDelete);
        
        JButton btnCancel = createRoundedButton("Hủy", pinkMain, Color.WHITE, 120, 50);
        btnCancel.addActionListener(e -> dispose());
        
        buttonPanel.add(btnSave);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnCancel);

        formWrapper.add(inputGrid);
        formWrapper.add(buttonPanel);
        
        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerWrapper.setBackground(lightPink);
        centerWrapper.add(formWrapper);
        return centerWrapper;
    }

    private void loadDataToForm() {
        if (currentGiaoDich == null) return;
        
        txtMaHD.setText(currentGiaoDich.getMaHD());
        
        if (currentGiaoDich.getNgayLap() != null) {
            txtNgayLap.setText(currentGiaoDich.getNgayLap().format(DATE_FORMATTER_VN));
        }
        
        txtTenKH.setText(currentGiaoDich.getTenKhachHang());
        txtTenKH.setForeground(Color.BLACK);
        
        txtSDT.setText(currentGiaoDich.getSDT());
        txtSDT.setForeground(Color.BLACK);
        
        txtTongTien.setText(String.valueOf((long)currentGiaoDich.getTongTien()));
        txtTongTien.setForeground(Color.BLACK);
        
        cbTrangThai.setSelectedItem(currentGiaoDich.getTrangThai());
    }

    private void handleSave(ActionEvent e) {
        String tenKH = txtTenKH.getText().trim();
        String sdt = txtSDT.getText().trim();
        String tongTienStr = txtTongTien.getText().trim();
        String trangThai = (String) cbTrangThai.getSelectedItem();
        
        // Validation
        if (tenKH.isEmpty() || tenKH.equals("Tên khách hàng")) {
            JOptionPane.showMessageDialog(this, 
                "Vui lòng nhập tên khách hàng!", 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (sdt.isEmpty() || sdt.equals("Số điện thoại")) {
            JOptionPane.showMessageDialog(this, 
                "Vui lòng nhập số điện thoại!", 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        double tongTien;
        try {
            tongTien = Double.parseDouble(tongTienStr);
            if (tongTien < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                "Tổng tiền không hợp lệ!", 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Cập nhật object
        currentGiaoDich.setTenKhachHang(tenKH);
        currentGiaoDich.setSDT(sdt);
        currentGiaoDich.setTongTien(tongTien);
        currentGiaoDich.setTrangThai(trangThai);
        
        try {
            boolean success = giaoDichDAO.updateGiaoDich(currentGiaoDich);
            
            if (success) {
                JOptionPane.showMessageDialog(this, 
                    "Cập nhật giao dịch thành công!", 
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
                
                parentPanel.loadDataToTable();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Cập nhật thất bại!", 
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi cơ sở dữ liệu: " + ex.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDelete(ActionEvent e) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc chắn muốn xóa giao dịch " + currentGiaoDich.getMaHD() + " không?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = giaoDichDAO.deleteGiaoDich(currentGiaoDich.getMaHD());
                
                if (success) {
                    JOptionPane.showMessageDialog(this, 
                        "Xóa giao dịch thành công!", 
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    
                    parentPanel.loadDataToTable();
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Xóa thất bại!", 
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, 
                    "Lỗi cơ sở dữ liệu: " + ex.getMessage(), 
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JTextField createStyledTextField(String placeholder, boolean editable) {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(200, 45));
        field.setFont(new Font("SansSerif", Font.PLAIN, 15));
        field.setText(placeholder);
        
        if (!editable) {
            field.setForeground(pinkDark);
            field.setBackground(new Color(255, 250, 252));
            field.setBorder(new RoundedBorder(25, new Color(220, 190, 200)));
        } else {
            field.setForeground(Color.GRAY.brighter());
            field.setBorder(new RoundedBorder(25, new Color(245, 210, 220)));
            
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
        
        field.setEditable(editable);
        return field;
    }

    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 15));
        cb.setBackground(Color.WHITE);
        cb.setBorder(new RoundedBorder(25, new Color(245, 210, 220)));
        cb.setPreferredSize(new Dimension(200, 45));
        return cb;
    }

    private JPanel createComboBoxWrapper(JComboBox<String> comboBox) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setPreferredSize(new Dimension(200, 45));
        wrapper.add(comboBox, BorderLayout.CENTER);
        return wrapper;
    }

    private JButton createRoundedButton(String text, Color bg, Color fg, int w, int h) {
        JButton btn = new RoundedButton(text, bg, fg);
        btn.setPreferredSize(new Dimension(w, h));
        return btn;
    }
}