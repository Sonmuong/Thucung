package ui;

import dao.NhaCungCapDAO;
import model.NhaCungCap;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

/**
 * Dialog để thêm Nhà Cung Cấp mới.
 * Chứa các lớp Helper UI (RoundedPanel, RoundedButton, RoundedBorder)
 * dưới dạng Inner Class.
 */
public class ThemNCCDialog extends JDialog {

    // 1. Tham chiếu và Cấu hình
    private NCC parentPanel; // Đây là tham chiếu đến lớp NCC (Panel chính)
    private NhaCungCapDAO nccDAO;
    
    // Cấu hình màu sắc
    private final Color pinkDark = new Color(139, 23, 62);
    private final Color pinkMain = new Color(210, 105, 130);
    private final Color lightPink = new Color(250, 241, 245);
    private final Color primaryBg = new Color(255, 230, 235);
    private final Color btnSaveBg = new Color(240, 130, 160);
    private final Color FIELD_BG_NON_EDITABLE = new Color(255, 250, 252);
    
    // Hằng số Placeholder
    private final String PH_TEN_NCC = "Tên NCC";
    private final String PH_GIONG = "Giống cung cấp";
    private final String PH_SO_LUONG = "Số lượng CC";
    private final String PH_SDT = "Số điện thoại";
    private final String PH_DIA_CHI = "Địa chỉ";
    private final String TRANG_THAI_DEFAULT = "Đang hợp tác";

    // 2. Các thành phần nhập liệu
    private JTextField txtTenNcc, txtSoLuongCungCap, txtGiongCungCap, txtSoDienThoai, txtDiaChi;
    private JTextField txtTrangThaiMacDinh;
    
    /**
     * Constructor chính của Dialog
     * @param parentFrame Frame cha
     * @param nccPanel Panel NCC chính cần cập nhật sau khi thêm
     */
    public ThemNCCDialog(JFrame parentFrame, NCC nccPanel) {
        super(parentFrame, "Thêm NCC", true);
        this.parentPanel = nccPanel;
        // Khởi tạo DAO
        this.nccDAO = new NhaCungCapDAO();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(550, 480);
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

        JLabel title = new JLabel("Thêm Nhà Cung Cấp");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(pinkDark);

        // Sử dụng inner class RoundedPanel
        RoundedPanel titlePanel = new RoundedPanel(25, primaryBg);
        titlePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 10));
        titlePanel.add(title);
        titlePanel.setBorder(new EmptyBorder(10, 40, 10, 40));
        titlePanel.setMaximumSize(new Dimension(300, 70));

        header.add(titlePanel);
        return header;
    }

    private JPanel createFormArea() {
        // Sử dụng inner class RoundedPanel
        RoundedPanel formWrapper = new RoundedPanel(25, Color.WHITE);
        formWrapper.setLayout(new BoxLayout(formWrapper, BoxLayout.Y_AXIS));
        formWrapper.setBorder(new EmptyBorder(30, 40, 30, 40));

        // 1. INPUT FIELDS
        JPanel inputGrid = new JPanel(new GridBagLayout());
        inputGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.weightx = 0.5;

        // --- 1. Tên Nhà Cung Cấp ---
        txtTenNcc = createStyledTextField(PH_TEN_NCC, true);
        applyPlaceholderEffect(txtTenNcc, PH_TEN_NCC);
        gbc.gridx = 0; gbc.gridy = 0;
        inputGrid.add(txtTenNcc, gbc);

        // --- 2. Số Điện Thoại ---
        txtSoDienThoai = createStyledTextField(PH_SDT, true);
        applyPlaceholderEffect(txtSoDienThoai, PH_SDT);
        gbc.gridx = 1; gbc.gridy = 0;
        inputGrid.add(txtSoDienThoai, gbc);
        
        // --- 3. Địa Chỉ ---
        txtDiaChi = createStyledTextField(PH_DIA_CHI, true);
        applyPlaceholderEffect(txtDiaChi, PH_DIA_CHI);
        gbc.gridx = 0; gbc.gridy = 1;
        inputGrid.add(txtDiaChi, gbc);

        // --- 4. Giống Cung Cấp ---
        txtGiongCungCap = createStyledTextField(PH_GIONG, true);
        applyPlaceholderEffect(txtGiongCungCap, PH_GIONG);
        gbc.gridx = 1; gbc.gridy = 1;
        inputGrid.add(txtGiongCungCap, gbc);

        // --- 5. Số Lượng Cung Cấp ---
        txtSoLuongCungCap = createStyledTextField(PH_SO_LUONG, true);
        applyPlaceholderEffect(txtSoLuongCungCap, PH_SO_LUONG);
        gbc.gridx = 0; gbc.gridy = 2;
        inputGrid.add(txtSoLuongCungCap, gbc);
        
        // --- 6. Trạng Thái (Read-only) ---
        txtTrangThaiMacDinh = createStyledTextField(TRANG_THAI_DEFAULT, false);
        txtTrangThaiMacDinh.setForeground(pinkDark);
        txtTrangThaiMacDinh.setBackground(FIELD_BG_NON_EDITABLE);
        gbc.gridx = 1; gbc.gridy = 2;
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

        formWrapper.add(inputGrid);
        formWrapper.add(buttonPanel);

        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerWrapper.setBackground(lightPink);
        centerWrapper.add(formWrapper);
        return centerWrapper;
    }

    // --- Phương thức tạo UI tùy chỉnh ---
    
    /**
     * Tạo JTextField với style và border bo tròn.
     */
    private JTextField createStyledTextField(String placeholder, boolean editable) {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(200, 45));
        field.setFont(new Font("SansSerif", Font.PLAIN, 15));
        field.setText(placeholder);
        
        Color borderColor = editable ? new Color(245, 210, 220) : new Color(220, 190, 200);

        if (editable) {
            field.setForeground(Color.GRAY.brighter());
        }
        
        // Sử dụng inner class RoundedBorder
        field.setBorder(new RoundedBorder(25, borderColor));
        field.setEditable(editable);
        
        // Đảm bảo có padding bên trong
        field.setBorder(BorderFactory.createCompoundBorder(
            field.getBorder(),
            new EmptyBorder(0, 15, 0, 15)
        ));
        
        return field;
    }
    
    /**
     * Áp dụng hiệu ứng Placeholder (text mờ khi mất focus).
     */
    private void applyPlaceholderEffect(JTextField field, String placeholder) {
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
                } else {
                    field.setForeground(Color.BLACK);
                }
            }
        });
    }

    /**
     * Tạo JButton bo tròn.
     */
    private JButton createRoundedButton(String text, Color bg, Color fg, int w, int h) {
        // Sử dụng inner class RoundedButton
        JButton btn = new RoundedButton(text, bg, fg);
        btn.setPreferredSize(new Dimension(w, h));
        return btn;
    }

    // --- Phần Logic Xử lý Dữ liệu ---

    private void handleSave(ActionEvent e) {
        // 1. Thu thập và Validate dữ liệu
        String tenNCC = txtTenNcc.getText().trim();
        String giong = txtGiongCungCap.getText().trim();
        String soLuongStr = txtSoLuongCungCap.getText().trim();
        String sdt = txtSoDienThoai.getText().trim();
        String diaChi = txtDiaChi.getText().trim();
        
        final boolean trangThai = true; // Luôn là Đang Hợp Tác khi thêm mới
        String maNCC;

        // Kiểm tra placeholder và trường bắt buộc
        if (isPlaceholder(txtTenNcc, PH_TEN_NCC) || isPlaceholder(txtGiongCungCap, PH_GIONG) ||
            isPlaceholder(txtSoLuongCungCap, PH_SO_LUONG) || isPlaceholder(txtSoDienThoai, PH_SDT) ||
            isPlaceholder(txtDiaChi, PH_DIA_CHI)) {
            JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ tất cả thông tin.", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Validation Số lượng
        int soLuong;
        try {
            soLuong = Integer.parseInt(soLuongStr);
            if (soLuong < 0) {
                JOptionPane.showMessageDialog(this, "Số lượng cung cấp phải là số nguyên không âm.", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Số lượng cung cấp phải là một số nguyên.", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Validation Số điện thoại
        if (!sdt.matches("\\d{8,15}")) {
            JOptionPane.showMessageDialog(this, "Số điện thoại không hợp lệ (chỉ được chứa số, 8-15 ký tự).", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 2. Sinh Mã NCC mới ngay trước khi lưu
        try {
            maNCC = nccDAO.generateNewMaNCC();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Không thể sinh Mã NCC mới. Lỗi CSDL: " + ex.getMessage(), "Lỗi Hệ thống", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
            return;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi khi sinh Mã NCC tự động: " + ex.getMessage(), "Lỗi Hệ thống", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
            return;
        }
        
        // 3. Tạo đối tượng và gọi DAO
        NhaCungCap nccMoi = new NhaCungCap(maNCC, tenNCC, soLuong, giong, sdt, diaChi, trangThai);

        try {
            boolean success = nccDAO.themNhaCungCap(nccMoi);

            if (success) {
                JOptionPane.showMessageDialog(this,
                                        "Thêm Nhà Cung Cấp thành công!\nMã NCC được cấp: " + maNCC,
                                        "Thành công", JOptionPane.INFORMATION_MESSAGE);

                // Cập nhật bảng chính
                parentPanel.loadDataToTable();

                // Đóng Dialog
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Thêm Nhà Cung Cấp thất bại. Vui lòng kiểm tra dữ liệu.", "Lỗi DB", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi cơ sở dữ liệu: " + ex.getMessage(), "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    /**
     * Phương thức kiểm tra xem trường nhập liệu có đang ở trạng thái placeholder không.
     */
    private boolean isPlaceholder(JTextField field, String placeholder) {
        String text = field.getText().trim();
        return text.isEmpty() || text.equals(placeholder);
    }
    
    // =========================================================================
    // KHU VỰC CÁC LỚP HELPER UI LỒNG NHAU (INNER CLASSES)
    // =========================================================================

    /**
     * Lớp JPanle tùy chỉnh để vẽ nền bo tròn.
     */
    private static class RoundedPanel extends JPanel {
        private int radius;
        private Color bgColor;

        public RoundedPanel(int r, Color bg) {
            this.radius = r;
            this.bgColor = bg;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Lớp JButton tùy chỉnh để tạo nút bo tròn. (ĐÃ SỬA LỖI VẼ TEXT)
     */
    private static class RoundedButton extends JButton {
        private Color bgColor, fgColor;
        private final int BORDER_RADIUS = 20;

        public RoundedButton(String text, Color bg, Color fg) {
            super(text);
            this.bgColor = bg;
            this.fgColor = fg;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(fgColor);
            setFont(new Font("SansSerif", Font.BOLD, 15));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBackground(bgColor);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), BORDER_RADIUS, BORDER_RADIUS);

            g2.dispose();
            // LỖI ĐÃ SỬA: Gọi Graphics g gốc để vẽ chữ lên nền bo tròn
            super.paintComponent(g); 
        }
    }

    /**
     * Lớp Border tùy chỉnh để tạo viền bo tròn cho JTextField.
     */
    private static class RoundedBorder implements Border {
        private int radius;
        private Color color;
        private final int thickness = 1;

        public RoundedBorder(int r, Color c) {
            this.radius = r;
            this.color = c;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness, radius + 5, thickness, radius + 5);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));

            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }
    }
}