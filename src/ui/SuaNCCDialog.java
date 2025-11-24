/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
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

public class SuaNCCDialog extends JDialog {

    // 1. Tham chiếu và Cấu hình
    private NCC parentPanel;
    private NhaCungCapDAO nccDAO;
    private NhaCungCap nccToEdit; // Đối tượng Nhà Cung Cấp đang được sửa

    // Cấu hình màu sắc
    private final Color pinkDark = new Color(139, 23, 62);
    private final Color pinkMain = new Color(210, 105, 130);
    private final Color lightPink = new Color(250, 241, 245);
    private final Color primaryBg = new Color(255, 230, 235);
    private final Color btnSaveBg = new Color(240, 130, 160);
    private final Color btnDeleteBg = new Color(175, 45, 45);

    // 2. Các thành phần nhập liệu
    private JTextField txtMaNcc, txtTenNcc, txtSoLuongCungCap, txtGiongCungCap, txtSoDienThoai, txtDiaChi;
    private JComboBox<String> cbTrangThai;

    // Danh sách trạng thái
    private final String TRANG_THAI_ACTIVE = "Đang hợp tác";
    private final String TRANG_THAI_INACTIVE = "Ngừng hợp tác";
    
    // Hằng số Placeholder (TỐI ƯU HÓA)
    private final String PH_MA_NCC = "Mã NCC";
    private final String PH_TEN_NCC = "Tên Nhà Cung Cấp";
    private final String PH_GIONG = "Giống cung cấp";
    private final String PH_SO_LUONG = "Số lượng cung cấp";
    private final String PH_SDT = "Số điện thoại";
    private final String PH_DIA_CHI = "Địa chỉ";

    public SuaNCCDialog(JFrame parentFrame, NCC nccPanel, NhaCungCap nccToEdit) {
        super(parentFrame, "Sửa Thông Tin Nhà Cung Cấp", true);
        this.parentPanel = nccPanel;
        this.nccToEdit = nccToEdit;
        // Khởi tạo DAO (NÊN ĐƯỢC CHUYỂN QUA Dependency Injection nếu ứng dụng lớn hơn)
        this.nccDAO = new NhaCungCapDAO(); 

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(550, 550);
        setLocationRelativeTo(parentFrame);
        setResizable(false);

        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(lightPink);

        contentPane.add(createHeader(), BorderLayout.NORTH);
        contentPane.add(createFormArea(), BorderLayout.CENTER);

        setContentPane(contentPane);

        // Load dữ liệu
        loadNccData();
    }

    // --- Phần tạo UI ---

    private JPanel createHeader() {
        // ... (Giữ nguyên)
        JPanel header = new JPanel();
        header.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 30));
        header.setBackground(lightPink);

        JLabel title = new JLabel("Sửa Thông Tin Nhà Cung Cấp");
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

        // 1. INPUT FIELDS
        JPanel inputGrid = new JPanel(new GridBagLayout());
        inputGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.weightx = 0.5;

        // --- 1. Mã NCC (KHÔNG SỬA ĐƯỢC) ---
        txtMaNcc = createStyledTextField(PH_MA_NCC, false);
        txtMaNcc.setForeground(pinkDark);
        gbc.gridx = 0; gbc.gridy = 0;
        inputGrid.add(txtMaNcc, gbc);

        // --- 2. Tên Nhà Cung Cấp ---
        txtTenNcc = createStyledTextField(PH_TEN_NCC, true);
        applyPlaceholderEffect(txtTenNcc, PH_TEN_NCC); // Áp dụng hiệu ứng placeholder
        gbc.gridx = 1; gbc.gridy = 0;
        inputGrid.add(txtTenNcc, gbc);

        // --- 3. Giống Cung Cấp ---
        txtGiongCungCap = createStyledTextField(PH_GIONG, true);
        applyPlaceholderEffect(txtGiongCungCap, PH_GIONG);
        gbc.gridx = 0; gbc.gridy = 1;
        inputGrid.add(txtGiongCungCap, gbc);

        // --- 4. Số Lượng Cung Cấp ---
        txtSoLuongCungCap = createStyledTextField(PH_SO_LUONG, true);
        applyPlaceholderEffect(txtSoLuongCungCap, PH_SO_LUONG);
        gbc.gridx = 1; gbc.gridy = 1;
        inputGrid.add(txtSoLuongCungCap, gbc);

        // --- 5. Số Điện Thoại ---
        txtSoDienThoai = createStyledTextField(PH_SDT, true);
        applyPlaceholderEffect(txtSoDienThoai, PH_SDT);
        gbc.gridx = 0; gbc.gridy = 2;
        inputGrid.add(txtSoDienThoai, gbc);

        // --- 6. Địa Chỉ ---
        txtDiaChi = createStyledTextField(PH_DIA_CHI, true);
        applyPlaceholderEffect(txtDiaChi, PH_DIA_CHI);
        gbc.gridx = 1; gbc.gridy = 2;
        inputGrid.add(txtDiaChi, gbc);

        // --- 7. Trạng Thái (ComboBox) ---
        cbTrangThai = createStyledComboBox(new String[]{TRANG_THAI_ACTIVE, TRANG_THAI_INACTIVE});
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        inputGrid.add(createComboBoxWrapper(cbTrangThai), gbc);
        gbc.gridwidth = 1; // Reset gridwidth

        // 2. BUTTONS
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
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

    // --- Phương thức tạo UI tùy chỉnh ---

    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setPreferredSize(new Dimension(200, 45));
        comboBox.setFont(new Font("SansSerif", Font.PLAIN, 15));
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(new RoundedBorder(25, new Color(245, 210, 220)));
        return comboBox;
    }

    private JPanel createComboBoxWrapper(JComboBox<String> comboBox) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setPreferredSize(new Dimension(450, 45));

        JPanel innerWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        innerWrapper.setOpaque(false);
        innerWrapper.add(comboBox);

        wrapper.add(innerWrapper, BorderLayout.CENTER);
        return wrapper;
    }

    /**
     * Tách logic placeholder ra khỏi việc tạo field.
     */
    private JTextField createStyledTextField(String placeholder, boolean editable) {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(200, 45));
        field.setFont(new Font("SansSerif", Font.PLAIN, 15));
        field.setText(placeholder); // Luôn đặt placeholder ban đầu

        // Tùy chỉnh màu nền và border
        if (!editable) {
            field.setForeground(pinkDark);
            field.setBackground(new Color(255, 250, 252));
            field.setBorder(new RoundedBorder(25, new Color(220, 190, 200)));
        } else {
            field.setForeground(Color.GRAY.brighter());
            field.setBorder(new RoundedBorder(25, new Color(245, 210, 220)));
        }

        field.setEditable(editable);

        // Đảm bảo có padding bên trong
        field.setBorder(BorderFactory.createCompoundBorder(
            field.getBorder(),
            new EmptyBorder(0, 15, 0, 15)
        ));

        return field;
    }
    
    /**
     * Tối ưu hóa: Phương thức áp dụng hiệu ứng Placeholder riêng biệt.
     */
    private void applyPlaceholderEffect(JTextField field, String placeholder) {
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder) || field.getText().isEmpty()) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty() || field.getText().equals(placeholder)) {
                    field.setForeground(Color.GRAY.brighter());
                    field.setText(placeholder);
                } else {
                    field.setForeground(Color.BLACK);
                }
            }
        });
    }

    private JButton createRoundedButton(String text, Color bg, Color fg, int w, int h) {
        JButton btn = new RoundedButton(text, bg, fg);
        btn.setPreferredSize(new Dimension(w, h));
        return btn;
    }

    // --- Phần Logic Dữ liệu ---

    /**
     * Tải dữ liệu từ đối tượng nccToEdit lên các trường UI
     */
    private void loadNccData() {
        if (nccToEdit == null) return;

        txtMaNcc.setText(nccToEdit.getMaNCC());
        txtTenNcc.setText(nccToEdit.getTenNCC());
        txtGiongCungCap.setText(nccToEdit.getGiongCungCap());
        txtSoLuongCungCap.setText(String.valueOf(nccToEdit.getSoLuongCungCap()));
        txtSoDienThoai.setText(nccToEdit.getSoDienThoai());
        txtDiaChi.setText(nccToEdit.getDiaChi());

        // Thiết lập ComboBox Trạng thái
        String trangThaiStr = nccToEdit.isTrangThai() ? TRANG_THAI_ACTIVE : TRANG_THAI_INACTIVE;
        cbTrangThai.setSelectedItem(trangThaiStr);

        // Đảm bảo chữ đen sau khi load (vì dữ liệu đã có)
        txtTenNcc.setForeground(Color.BLACK);
        txtGiongCungCap.setForeground(Color.BLACK);
        txtSoLuongCungCap.setForeground(Color.BLACK);
        txtSoDienThoai.setForeground(Color.BLACK);
        txtDiaChi.setForeground(Color.BLACK);
    }

    /**
     * Xử lý sự kiện Lưu (Cập nhật)
     */
    private void handleSave(ActionEvent e) {
        // 1. Thu thập và Validate dữ liệu (TỐI ƯU HÓA: Kiểm tra luôn placeholder)
        String maNCC = txtMaNcc.getText().trim();
        String tenNCC = txtTenNcc.getText().trim();
        String giong = txtGiongCungCap.getText().trim();
        String soLuongStr = txtSoLuongCungCap.getText().trim();
        String sdt = txtSoDienThoai.getText().trim();
        String diaChi = txtDiaChi.getText().trim();
        String trangThaiSelected = (String) cbTrangThai.getSelectedItem();

        final boolean trangThai = trangThaiSelected.equals(TRANG_THAI_ACTIVE);

        // Kiểm tra trường bắt buộc (bao gồm cả trường hợp vẫn còn là placeholder)
        if (isPlaceholder(txtTenNcc, PH_TEN_NCC) || isPlaceholder(txtGiongCungCap, PH_GIONG) ||
            isPlaceholder(txtSoLuongCungCap, PH_SO_LUONG) || isPlaceholder(txtSoDienThoai, PH_SDT) ||
            isPlaceholder(txtDiaChi, PH_DIA_CHI)) {
            JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ tất cả thông tin.", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validation Số lượng (TỐI ƯU HÓA: Tách riêng)
        int soLuong;
        try {
            soLuong = Integer.parseInt(soLuongStr);
            if (soLuong < 0) {
                JOptionPane.showMessageDialog(this, "Số lượng cung cấp phải là số nguyên không âm.", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Số lượng cung cấp phải là một số nguyên hợp lệ.", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Validation SĐT (Ví dụ đơn giản: chỉ kiểm tra có phải là số và không rỗng)
        if (!sdt.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Số điện thoại chỉ được chứa ký tự số.", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 2. Tạo đối tượng và gọi DAO
        NhaCungCap nccCapNhat = new NhaCungCap(maNCC, tenNCC, soLuong, giong, sdt, diaChi, trangThai);

        try {
            boolean success = nccDAO.suaNhaCungCap(nccCapNhat);

            if (success) {
                JOptionPane.showMessageDialog(this,
                            "Cập nhật Nhà Cung Cấp " + maNCC + " thành công!",
                            "Thành công", JOptionPane.INFORMATION_MESSAGE);

                // Cập nhật bảng chính
                parentPanel.loadDataToTable();

                // Đóng Dialog
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Cập nhật Nhà Cung Cấp thất bại. Vui lòng kiểm tra dữ liệu.", "Lỗi DB", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi cơ sở dữ liệu khi cập nhật: " + ex.getMessage(), "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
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

    /**
     * Xử lý sự kiện Xóa
     */
    private void handleDelete(ActionEvent e) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc chắn muốn xóa Nhà Cung Cấp " + nccToEdit.getMaNCC() + " không? Hành động này không thể hoàn tác.",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = nccDAO.xoaNhaCungCap(nccToEdit.getMaNCC());

                if (success) {
                    JOptionPane.showMessageDialog(this,
                                "Xóa Nhà Cung Cấp " + nccToEdit.getMaNCC() + " thành công!",
                                "Thành công", JOptionPane.INFORMATION_MESSAGE);

                    // Cập nhật bảng chính
                    parentPanel.loadDataToTable();

                    // Đóng Dialog
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Xóa Nhà Cung Cấp thất bại.", "Lỗi DB", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Lỗi cơ sở dữ liệu khi xóa: " + ex.getMessage(), "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
            }
        }
    }
}


// ==================================================================================
// CÁC LỚP PHỤ TRỢ (HELPER CLASSES) - Giữ nguyên/Tối ưu nhẹ
// ==================================================================================

/**
 * Lớp NCC (Mô phỏng) - Cần thiết để `SuaNCCDialog` biên dịch được.
 */
// class NCC extends JPanel {
//     public void loadDataToTable() {
//         // Logic tải lại dữ liệu bảng (mô phỏng)
//         System.out.println("Reloading NCC table data...");
//     }
// }

/**
 * Lớp NhaCungCapDAO (Mô phỏng) - Cần thiết để `SuaNCCDialog` biên dịch được.
 */
// class NhaCungCapDAO {
//     public boolean suaNhaCungCap(NhaCungCap ncc) throws SQLException {
//         // Logic DAO sửa (mô phỏng thành công)
//         System.out.println("Updating NCC: " + ncc.getMaNCC());
//         return true; 
//     }
//     public boolean xoaNhaCungCap(String maNCC) throws SQLException {
//         // Logic DAO xóa (mô phỏng thành công)
//         System.out.println("Deleting NCC: " + maNCC);
//         return true; 
//     }
// }

/**
 * Lớp NhaCungCap (Mô phỏng) - Cần thiết để `SuaNCCDialog` biên dịch được.
 */
// class NhaCungCap {
//     private String maNCC, tenNCC, giongCungCap, soDienThoai, diaChi;
//     private int soLuongCungCap;
//     private boolean trangThai;
//
//     public NhaCungCap(String maNCC, String tenNCC, int soLuongCungCap, String giongCungCap, String soDienThoai, String diaChi, boolean trangThai) {
//         this.maNCC = maNCC;
//         this.tenNCC = tenNCC;
//         this.soLuongCungCap = soLuongCungCap;
//         this.giongCungCap = giongCungCap;
//         this.soDienThoai = soDienThoai;
//         this.diaChi = diaChi;
//         this.trangThai = trangThai;
//     }
//
//     public String getMaNCC() { return maNCC; }
//     public String getTenNCC() { return tenNCC; }
//     public int getSoLuongCungCap() { return soLuongCungCap; }
//     public String getGiongCungCap() { return giongCungCap; }
//     public String getSoDienThoai() { return soDienThoai; }
//     public String getDiaChi() { return diaChi; }
//     public boolean isTrangThai() { return trangThai; }
// }

// --- RoundedPanel, RoundedButton, RoundedBorder: Giữ nguyên ---
// (Các lớp này được giữ nguyên như trong code gốc của bạn,
// nếu chúng nằm trong một file khác, bạn nên xóa chúng khỏi đây.)
class RoundedPanel extends JPanel { /* ... */
    private int radius;
    private Color bgColor;

    public RoundedPanel(int r, Color bg) {
        this.radius = r;
        this.bgColor = bg;
        setOpaque(false);
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(bgColor);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        super.paintComponent(g);
        g2.dispose();
    }
}

class RoundedButton extends JButton {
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

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), BORDER_RADIUS, BORDER_RADIUS);

        super.paintComponent(g2);
        g2.dispose();
    }
}

class RoundedBorder implements Border {
    private int radius;
    private Color color;
    private final int thickness = 1;

    public RoundedBorder(int r, Color c) {
        this.radius = r;
        this.color = c;
    }

    public Insets getBorderInsets(Component c) {
        return new Insets(thickness, radius + 5, thickness, radius + 5);
    }

    public boolean isBorderOpaque() {
        return false;
    }

    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(thickness));

        g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
        g2.dispose();
    }
}