package ui;

import dao.QuanLiGiaoDichDAO;
import model.QuanLiGiaoDich;

import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;
import javax.swing.plaf.basic.BasicButtonUI;

// --- CÁC IMPORT INNER CLASS TỪ UIHelpers ---
import ui.UIHelpers.RoundedPanel;
import ui.UIHelpers.RoundedBorder;
import ui.UIHelpers.RoundedButton;
import ui.UIHelpers.StatusRenderer;
import ui.UIHelpers.ButtonRenderer; 
import ui.UIHelpers.ButtonEditorGiaoDich; // <--- SỬ DỤNG CLASS ĐÃ TÍCH HỢP
import ui.ThemGiaoDichDialog; // <-- Import cho chức năng Thêm
// --- KẾT THÚC IMPORT CẦN THIẾT ---

public class GiaoDich extends JPanel {

    // Thuộc tính ComboBox lọc
    private JComboBox<String> cbDate;
    private JComboBox<String> cbTotal;
    private JComboBox<String> cbStatus;

    // Thuộc tính UI chung
    private final Color pinkDark = new Color(139, 23, 62);
    private final Color pinkMain = new Color(210, 105, 130);
    private final Color pinkHover = new Color(245, 130, 150); 
    private final Color bg = new Color(250, 241, 245);
    private final Color filterBg = new Color(255, 245, 247);
    private final Color btnBg = new Color(235, 100, 130);

    private JFrame parentFrame; 
    private QuanLiGiaoDichDAO giaoDichDAO;
    public List<QuanLiGiaoDich> danhSachGiaoDich; 
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField search;

    // Định dạng ngày
    private static final DateTimeFormatter DATE_FORMATTER_VN = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public GiaoDich() {
        this.giaoDichDAO = new QuanLiGiaoDichDAO();
        this.danhSachGiaoDich = new ArrayList<>();
        super.setLayout(new BorderLayout());
        super.setBackground(bg);
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));

        center.add(createTitle());
        center.add(Box.createRigidArea(new Dimension(0, 16)));

        center.add(createFilterPanel());

        center.add(Box.createRigidArea(new Dimension(0, 20)));
        center.add(createTablePanel());
        super.add(center, BorderLayout.CENTER);

        // Khởi tạo dữ liệu sau khi UI đã được render
        SwingUtilities.invokeLater(() -> {
            this.parentFrame = (JFrame) SwingUtilities.getWindowAncestor(GiaoDich.this);
            try {
                loadDataToTable();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                            "Lỗi tải dữ liệu:\n" + e.getMessage() + "\nKiểm tra kết nối DB trong QuanLiGiaoDichDAO.",
                            "Lỗi Khởi Tạo Dữ Liệu", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        });
    }

    // --- LOGIC GỌI DIALOG ---

    /**
     * Mở dialog Thêm Giao Dịch mới.
     */
    private void openAddGiaoDichDialog() {
        if (this.parentFrame == null) {
            this.parentFrame = (JFrame) SwingUtilities.getWindowAncestor(GiaoDich.this);
            if (this.parentFrame == null) {
                JOptionPane.showMessageDialog(GiaoDich.this, "Không tìm thấy cửa sổ chính (JFrame)!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        // **KHỞI TẠO VÀ HIỂN THỊ DIALOG THEM**
        ThemGiaoDichDialog dialog = new ThemGiaoDichDialog(this.parentFrame, GiaoDich.this);
        dialog.setVisible(true);

        try {
            // Tải lại dữ liệu sau khi dialog bị đóng
            loadDataToTable();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải lại dữ liệu sau khi thêm giao dịch.", "Lỗi DB", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // --- LOGIC DỮ LIỆU & LỌC ---

    /**
     * Lấy dữ liệu từ DAO và hiển thị lên JTable.
     */
    public void loadDataToTable() throws SQLException {
        danhSachGiaoDich = giaoDichDAO.getAllGiaoDich();
        reloadTableData(danhSachGiaoDich);
        loadDistinctDatesToComboBox();
    }

    /**
     * Tải lại dữ liệu lên JTable từ một danh sách đã cho.
     */
    public void reloadTableData(List<QuanLiGiaoDich> list) {
        tableModel.setRowCount(0);
        for (QuanLiGiaoDich gd : list) {
            String ngayLapFormatted;
            LocalDate ngayLap = gd.getNgayLap();
            if (ngayLap != null) {
                ngayLapFormatted = ngayLap.format(DATE_FORMATTER_VN);
            } else {
                ngayLapFormatted = "N/A";
            }
            Object[] row = new Object[]{
                gd.getMaHD(),
                ngayLapFormatted,
                gd.getTenKhachHang(),
                gd.getSDT(),
                formatVND(gd.getTongTien()),
                gd.getTrangThai(),
                "Sửa" // GIỮ LẠI CỘT THAO TÁC
            };
            tableModel.addRow(row);
        }
    }

    /**
     * Phương thức thực hiện tìm kiếm.
     */
    public void performSearch(String keyword) {
        String trimmedKeyword = keyword.trim();
        
        if (trimmedKeyword.equals("Tìm kiếm...") || trimmedKeyword.isEmpty()) {
             try {
                 loadDataToTable();
             } catch (SQLException e) {
                 JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + e.getMessage(), "Lỗi DB", JOptionPane.ERROR_MESSAGE);
             }
             return; 
        }

        try {
            danhSachGiaoDich = giaoDichDAO.searchGiaoDich(trimmedKeyword);
            reloadTableData(danhSachGiaoDich);
            
            int count = danhSachGiaoDich.size();
            String message;

            if (count > 0) {
                message = "Đã tìm thấy " + count + " kết quả cho: '" + trimmedKeyword + "'";
                JOptionPane.showMessageDialog(this, message, "Tìm kiếm thành công", JOptionPane.INFORMATION_MESSAGE);
            } else {
                message = "Không tìm thấy kết quả nào cho: '" + trimmedKeyword + "'";
                JOptionPane.showMessageDialog(this, message, "Tìm kiếm hoàn tất", JOptionPane.WARNING_MESSAGE);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tìm kiếm dữ liệu: " + e.getMessage(), "Lỗi DB", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    /**
     * Lọc dữ liệu theo Ngày lập, Tổng tiền và Trạng thái.
     */
    public void performMultiFilter(String dateFilter, String totalFilter, String statusFilter) {
        try {
            List<QuanLiGiaoDich> originalList = giaoDichDAO.getAllGiaoDich();
            List<QuanLiGiaoDich> filteredList = originalList;

            // LỌC THEO NGÀY LẬP
            if (dateFilter != null && !dateFilter.equals("Ngày lập")) {
                LocalDate filterDate = LocalDate.parse(dateFilter, DATE_FORMATTER_VN);
                filteredList = filteredList.stream()
                        .filter(gd -> gd.getNgayLap() != null && gd.getNgayLap().equals(filterDate))
                        .collect(Collectors.toList());
            }

            // LỌC THEO TỔNG TIỀN
            if (totalFilter != null && !totalFilter.equals("Tổng tiền")) {
                filteredList = filteredList.stream()
                        .filter(gd -> {
                            double tongTien = gd.getTongTien();
                            if (totalFilter.equals(">= 5.000.000")) {
                                return tongTien >= 5000000;
                            } else if (totalFilter.equals("<= 5.000.000")) {
                                return tongTien <= 5000000;
                            }
                            return true;
                        })
                        .collect(Collectors.toList());
            }

            // LỌC THEO TRẠNG THÁI
            if (statusFilter != null && !statusFilter.equals("Trạng thái")) {
                filteredList = filteredList.stream()
                        .filter(gd -> gd.getTrangThai() != null && gd.getTrangThai().equalsIgnoreCase(statusFilter))
                        .collect(Collectors.toList());
            }

            this.danhSachGiaoDich = filteredList;
            reloadTableData(filteredList);

            JOptionPane.showMessageDialog(this,
                        "Đã lọc thành công. Tìm thấy " + filteredList.size() + " kết quả.",
                        "Lọc Dữ Liệu", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi lấy dữ liệu gốc để lọc: " + e.getMessage(), "Lỗi DB", JOptionPane.ERROR_MESSAGE);
        } catch (java.time.format.DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Lỗi định dạng ngày khi lọc.", "Lỗi Lọc", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // --- KHỐI UI BUILDER ---

    private JLabel createTitle() {
        JLabel title = createLabel("QUẢN LÍ GIAO DỊCH", 26, pinkDark, true);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        return title;
    }

    private JLabel createLabel(String text, int size, Color fg, boolean bold) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        lbl.setForeground(fg);
        return lbl;
    }

    private JPanel createFilterPanel() {
        RoundedPanel mainFilterArea = new RoundedPanel(15, filterBg);
        mainFilterArea.setLayout(new GridBagLayout());
        mainFilterArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainFilterArea.setMaximumSize(new Dimension(1000, 100));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 1. TÌM KIẾM & THÊM
        JPanel searchPanel = createSearchPanel();
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1.0;
        mainFilterArea.add(searchPanel, gbc);

        Color pinkDarkerHover = new Color(245, 130, 150);
        JButton addBtn = createRoundedButton("Thêm giao dịch", btnBg, Color.WHITE, pinkDarkerHover, Color.WHITE, 150, 40);
        addBtn.addActionListener(e -> openAddGiaoDichDialog());

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.0;
        mainFilterArea.add(addBtn, gbc);

        // 2. COMBOBOX & LỌC
        this.cbDate = createRoundedComboBox(new String[]{"Ngày lập"}, 10, 170, 50);
        this.cbTotal = createRoundedComboBox(new String[]{"Tổng tiền", ">= 5.000.000", "<= 5.000.000"}, 10, 170, 50);
        this.cbStatus = createRoundedComboBox(new String[]{"Trạng thái", "Đã thanh toán", "Chưa thanh toán"}, 10, 170, 50);

        JPanel filterItems = new JPanel(new FlowLayout(FlowLayout.CENTER, 50, 0));
        filterItems.setOpaque(false);
        filterItems.add(this.cbDate);
        filterItems.add(this.cbTotal);
        filterItems.add(this.cbStatus);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 1.0; gbc.anchor = GridBagConstraints.WEST;
        mainFilterArea.add(filterItems, gbc);

        Color lightPinkBg = new Color(255, 230, 235);
        JButton filterBtn = createRoundedButton("Lọc", lightPinkBg, pinkDark, Color.WHITE, pinkDark, 160, 40);

        filterBtn.addActionListener(e -> {
            String dateFilter = (String) this.cbDate.getSelectedItem();
            String totalFilter = (String) this.cbTotal.getSelectedItem();
            String statusFilter = (String) this.cbStatus.getSelectedItem();

            performMultiFilter(dateFilter, totalFilter, statusFilter);
        });

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.0; gbc.anchor = GridBagConstraints.EAST;
        mainFilterArea.add(filterBtn, gbc);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(mainFilterArea, BorderLayout.CENTER);
        wrapper.setAlignmentX(Component.CENTER_ALIGNMENT);
        return wrapper;
    }
    
    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setOpaque(false);
        JLabel searchIcon = createLabel(" 🔍 ", 16, pinkDark, true);

        search = new JTextField();
        search.setText("Tìm kiếm...");
        search.setForeground(Color.GRAY.brighter());

        search.setPreferredSize(new Dimension(300, 40));
        search.setFont(new Font("SansSerif", Font.PLAIN, 15));
        search.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 10));

        search.addActionListener(e -> performSearch(search.getText()));

        search.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (search.getText().equals("Tìm kiếm...")) {
                    search.setText("");
                    search.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (search.getText().isEmpty()) {
                    search.setForeground(Color.GRAY.brighter());
                    search.setText("Tìm kiếm...");
                }
            }
        });

        searchPanel.setBorder(new RoundedBorder(18, new Color(245, 210, 220)));
        searchPanel.add(searchIcon, BorderLayout.WEST);
        searchPanel.add(search, BorderLayout.CENTER);
        return searchPanel;
    }


    private JComboBox<String> createRoundedComboBox(String[] items, int radius, int width, int height) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 15));
        cb.setBackground(Color.WHITE);
        cb.setBorder(new RoundedBorder(radius, new Color(245, 210, 220)));
        cb.setPreferredSize(new Dimension(width, height));
        return cb;
    }

    private JButton createRoundedButton(String text, Color bg, Color fg, Color hoverBg, Color hoverFg, int w, int h) {
        JButton btn = new RoundedButton(text, bg, fg, hoverBg, hoverFg);
        btn.setPreferredSize(new Dimension(w, h));
        return btn;
    }
    
    private JButton createRoundedButton(String text, Color bg, Color fg, int w, int h) {
        JButton btn = new RoundedButton(text, bg, fg);
        btn.setPreferredSize(new Dimension(w, h));
        return btn;
    }

    private JPanel createTablePanel() {
        String[] cols = {"Mã HĐ", "Ngày lập", "Tên khách hàng", "Số điện thoại", "Tổng tiền", "Trạng Thái", "Thao tác"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 6; // Cột Thao tác
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(48);
        table.setFont(new Font("SansSerif", Font.PLAIN, 15));
        table.setShowGrid(true);
        table.setGridColor(new Color(240, 240, 240));
        table.setFillsViewportHeight(true);
        table.setBackground(new Color(255, 250, 252));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 15));
        table.getTableHeader().setBackground(new Color(255, 240, 245));
        table.getTableHeader().setForeground(pinkDark.darker());
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Cấu hình Renderer
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());

        final GiaoDich self = this;
        final int STATUS_COL = 5; // <--- KHAI BÁO CỘT TRẠNG THÁI
        final int ACTION_COL = 6;
        
        // ⭐ BẮT ĐẦU PHẦN SỬA ĐỔI: Cố định và tăng chiều rộng cột TRẠNG THÁI (Index 5)
        TableColumn statusColumn = table.getColumnModel().getColumn(STATUS_COL);
        int fixedStatusWidth = 150; // Tăng chiều rộng lên 180px
        statusColumn.setPreferredWidth(fixedStatusWidth);
        statusColumn.setMinWidth(fixedStatusWidth);
        statusColumn.setMaxWidth(fixedStatusWidth);
        // ⭐ KẾT THÚC CẤU HÌNH CỘT TRẠNG THÁI

        // 1. Cấu hình ButtonRenderer
        ButtonRenderer buttonRenderer = new ButtonRenderer(pinkMain);
        table.getColumnModel().getColumn(ACTION_COL).setCellRenderer(buttonRenderer);
        
        // 2. Cấu hình ButtonEditorGiaoDich (Đã lấy từ UIHelpers)
        table.getColumnModel().getColumn(ACTION_COL).setCellEditor(new ButtonEditorGiaoDich(new JCheckBox(), pinkMain, pinkHover, table, self));
        
        // ⭐ ĐÃ SỬA: Giảm chiều rộng cột THAO TÁC (Sửa) (Index 6)
        int fixedActionWidth = 90; // Giảm chiều rộng xuống 70px
        table.getColumnModel().getColumn(ACTION_COL).setPreferredWidth(fixedActionWidth);
        table.getColumnModel().getColumn(ACTION_COL).setMinWidth(fixedActionWidth);
        table.getColumnModel().getColumn(ACTION_COL).setMaxWidth(fixedActionWidth); 
        // ⭐ KẾT THÚC CẤU HÌNH CỘT THAO TÁC (Sửa)

        // 3. THÊM MouseMotionListener để xử lý hiệu ứng hover
        table.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                
                if (col == ACTION_COL && row >= 0) { 
                    buttonRenderer.setHoveredCell(row, col, pinkHover); 
                    table.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                } else {
                    buttonRenderer.setHoveredCell(-1, -1, pinkHover);
                    table.setCursor(Cursor.getDefaultCursor());
                }
                table.repaint(); 
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1));
        scroll.setPreferredSize(new Dimension(950, 300));
        scroll.getViewport().setBackground(new Color(255, 250, 252));
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.add(scroll);
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        return panel;
    }

    private String formatVND(double n) {
        return NumberFormat.getInstance(new Locale("vi", "VN")).format(n);
    }

    private void loadDistinctDatesToComboBox() {
        try {
            List<String> dates = giaoDichDAO.getDistinctNgayLapFormatted();

            for (ActionListener al : cbDate.getActionListeners()) {
                cbDate.removeActionListener(al);
            }

            DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) cbDate.getModel();
            model.removeAllElements();

            model.addElement("Ngày lập");

            for (String date : dates) {
                model.addElement(date);
            }

            cbDate.setSelectedIndex(0);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách ngày: " + e.getMessage(), "Lỗi DB", JOptionPane.ERROR_MESSAGE);
        }
    }

    String getNgayGiaoDich() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    String getTenKhachHang() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    String getSdtKhachHang() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    String getTrangThai() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    BigDecimal getTongTien() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    void setTongTien(BigDecimal newTotal) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    void setTenKhachHang(String newKhachHang) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    void setSdtKhachHang(String newSDT) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    void setTrangThai(String newTrangThai) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
