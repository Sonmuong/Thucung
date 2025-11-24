package ui;

import dao.NhaCungCapDAO;
import model.NhaCungCap;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.util.List;
import java.util.ArrayList;
import java.sql.SQLException;
import java.util.stream.Collectors;
import java.util.Optional;
import ui.SuaNCCDialog;
import ui.ThemNCCDialog;
// Import UIHelpers để sử dụng các class phụ trợ (ví dụ: StatusRenderer, RoundedButton)
import ui.UIHelpers; 

public class NCC extends JPanel { // Lớp UI NCC

    // --- THUỘC TÍNH MÀU SẮC & CÁC HẰNG SỐ ---
    private final Color PINK_DARK = new Color(139, 23, 62);
    private final Color PINK_MAIN = new Color(210, 105, 130);
    private final Color BG_LIGHT = new Color(250, 241, 245);
    private final Color FILTER_BG = new Color(255, 245, 247);
    private final Color BTN_ACCENT = new Color(235, 100, 130);
    private final Color TABLE_BG_LIGHT_PINK = new Color(255, 250, 252); 
    private final Color HOVER_COLOR = PINK_MAIN.darker(); // Màu hover cho nút Sửa

    // --- THUỘC TÍNH DỮ LIỆU & UI ---
    private NhaCungCapDAO nhaCungCapDAO;
    public List<NhaCungCap> danhSachNCC; // Danh sách đang được hiển thị/lọc
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField search;
    
    // Thuộc tính UI chính
    private JComboBox<String> cbDiaChi;
    private JComboBox<String> cbStatus;
    private JComboBox<String> cbGiong;
    
    // Tham chiếu đến JFrame cha (cần thiết cho dialog)
    private JFrame parentFrame; 

    public NCC(JFrame parentFrame) {
        this.parentFrame = parentFrame;
        this.nhaCungCapDAO = new NhaCungCapDAO();
        this.danhSachNCC = new ArrayList<>();
        
        super.setLayout(new BorderLayout());
        super.setBackground(BG_LIGHT);
        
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

        // Khởi tạo và tải dữ liệu 
        SwingUtilities.invokeLater(() -> {
            try {
                // Tải dữ liệu chính
                loadDataToTable();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                                "LỖI DB: Không thể tải dữ liệu ban đầu.\nChi tiết: " + e.getMessage(),
                                "Lỗi Kết Nối CSDL", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                                "LỖI UI: Lỗi xảy ra khi khởi tạo giao diện.\nChi tiết: " + e.getMessage(),
                                "Lỗi Khởi Tạo", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        });
    }
    
    // Sửa constructor mặc định thành có tham số JFrame
    public NCC() {
        this(null);
    }


    // ----------------------------------------------------------------------
    // PHƯƠNG THỨC XỬ LÝ DỮ LIỆU & LẮNG NGHE
    // ----------------------------------------------------------------------

    /**
     * Mở dialog Thêm Nhà Cung Cấp mới.
     */
    private void openAddNCCDialog() {
        // Cập nhật JFrame cha nếu cần thiết
        if (this.parentFrame == null) {
            this.parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        }
        
        try {
            // GỌI DIALOG THÊM (ĐÃ BỎ COMMENT)
            ThemNCCDialog dialog = new ThemNCCDialog(this.parentFrame, this); 
            dialog.setVisible(true);

            // TẢI LẠI DỮ LIỆU SAU KHI THÊM
            loadDataToTable();
            
        } catch (SQLException e) {
             JOptionPane.showMessageDialog(this,
                            "LỖI DB: Không thể tải lại dữ liệu sau khi thêm NCC.",
                            "Lỗi Tải Dữ Liệu", JOptionPane.ERROR_MESSAGE);
             e.printStackTrace();
        } catch (Exception e) {
             JOptionPane.showMessageDialog(this,
                            "LỖI HỆ THỐNG: Lỗi khi mở form Thêm NCC.\nChi tiết: " + e.getMessage(),
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
             e.printStackTrace();
        }
    }
    
    /**
     * Tải dữ liệu gốc từ DB và refresh các ComboBox.
     */
    public void loadDataToTable() throws SQLException {
        // Luôn tải dữ liệu gốc từ DB
        danhSachNCC = nhaCungCapDAO.getAllNhaCungCap(); 
        reloadTableData(danhSachNCC);
        
        // Load ComboBoxes (đã sửa để xử lý SQLException)
        loadDistinctDataToComboBoxes();
    }

    /**
     * Cập nhật dữ liệu hiển thị trên JTable.
     */
    public void reloadTableData(List<NhaCungCap> list) {
        tableModel.setRowCount(0);
        for (NhaCungCap ncc : list) {
            String trangThaiText = ncc.isTrangThai() ? "Đang Hợp Tác" : "Ngừng Hợp Tác";
            
            // Lấy Tên Giống và chuẩn hóa
            // ⭐ ĐÃ SỬA LỖI: Thay thế getTenGiong() bằng getGiongCungCap()
            String giongDisplay = (ncc.getGiongCungCap() != null && !ncc.getGiongCungCap().trim().isEmpty()) 
                                 ? ncc.getGiongCungCap().trim() 
                                 : "N/A"; 
                                 
            Object[] row = new Object[]{
                ncc.getMaNCC(),
                ncc.getTenNCC(),
                ncc.getSoDienThoai(),
                ncc.getDiaChi(),
                giongDisplay, 
                ncc.getSoLuongCungCap(),
                trangThaiText,
                "Sửa" // Nút thao tác
            };
            tableModel.addRow(row);
        }
    }

    /**
     * Tìm kiếm nhà cung cấp theo từ khóa (Mã, Tên, SĐT, Địa chỉ).
     */
    public void performSearch(String keyword) {
        String trimmedKeyword = keyword.trim();
        
        if (trimmedKeyword.equals("Tìm kiếm...") || trimmedKeyword.isEmpty()) {
            try {
                loadDataToTable(); // Tải lại toàn bộ dữ liệu
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + e.getMessage(), "Lỗi DB", JOptionPane.ERROR_MESSAGE);
            }
            return; 
        }

        try {
            // Tìm kiếm trong CSDL
            List<NhaCungCap> danhSachKetQua = nhaCungCapDAO.searchNhaCungCap(trimmedKeyword);
            this.danhSachNCC = danhSachKetQua; // Cập nhật danh sách đang hiển thị
            reloadTableData(danhSachKetQua);
            
            // HIỂN THỊ CỬA SỔ THÔNG BÁO KẾT QUẢ TÌM KIẾM
            int count = danhSachKetQua.size();
            String message;

            if (count > 0) {
                message = "Đã tìm thấy " + count + " kết quả cho: '" + trimmedKeyword + "'";
                
                // Hiển thị thông báo (Icon Information)
                JOptionPane.showMessageDialog(
                    this,
                    message,
                    "Tìm kiếm thành công", 
                    JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                message = "Không tìm thấy kết quả nào cho: '" + trimmedKeyword + "'";
                
                // Hiển thị thông báo (Icon Warning)
                JOptionPane.showMessageDialog(
                    this,
                    message,
                    "Tìm kiếm hoàn tất", 
                    JOptionPane.WARNING_MESSAGE
                );
            }
            // END OF THÔNG BÁO
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tìm kiếm dữ liệu: " + e.getMessage(), "Lỗi DB", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    /**
     * Lọc dữ liệu theo nhiều tiêu chí (Địa chỉ, Trạng thái, Giống).
     */
    public void performMultiFilter(String diaChiFilter, String statusFilter, String giongFilter) {
        try {
            // Luôn bắt đầu từ danh sách gốc để đảm bảo không bị mất dữ liệu
            List<NhaCungCap> originalList = nhaCungCapDAO.getAllNhaCungCap();
            List<NhaCungCap> filteredList = originalList;
            
            // 1. LỌC THEO ĐỊA CHỈ
            if (isFilterSelected(diaChiFilter, "Địa chỉ")) {
                final String filter = diaChiFilter.trim();
                     filteredList = filteredList.stream()
                               .filter(ncc -> ncc.getDiaChi() != null && ncc.getDiaChi().trim().equalsIgnoreCase(filter))
                               .collect(Collectors.toList());
            }

            // 2. LỌC THEO GIỐNG CUNG CẤP
            if (isFilterSelected(giongFilter, "Giống")) {
                final String filter = giongFilter.trim();
                     filteredList = filteredList.stream()
                               .filter(ncc -> {
                                    // ⭐ ĐÃ SỬA LỖI: Thay thế getTenGiong() bằng getGiongCungCap()
                                    String tenGiong = ncc.getGiongCungCap() != null ? ncc.getGiongCungCap().trim() : "";
                                    
                                    if (filter.equals("Không rõ")) {
                                        // Kiểm tra Giống rỗng, null, hoặc N/A
                                        return tenGiong.isEmpty() || tenGiong.equalsIgnoreCase("N/A");
                                    }
                                    
                                    return tenGiong.equalsIgnoreCase(filter);
                               })
                               .collect(Collectors.toList());
            }

            // 3. LỌC THEO TRẠNG THÁI
            if (isFilterSelected(statusFilter, "Trạng thái")) {
                boolean targetStatus = statusFilter.equals("Đang Hợp Tác");
                filteredList = filteredList.stream()
                               .filter(ncc -> ncc.isTrangThai() == targetStatus)
                               .collect(Collectors.toList());
            }

            this.danhSachNCC = filteredList; // Cập nhật danh sách đang hiển thị
            reloadTableData(filteredList);
            
            // THÔNG BÁO KẾT QUẢ LỌC
            int count = filteredList.size();
            String message = "Đã lọc thành công. Tìm thấy " + count + " kết quả.";
            JOptionPane.showMessageDialog(
                this,
                message,
                "Lọc Dữ Liệu", 
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi lấy dữ liệu gốc để lọc: " + e.getMessage(), "Lỗi DB", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean isFilterSelected(String filterValue, String defaultValue) {
        return filterValue != null && !filterValue.equals(defaultValue);
    }

    /**
     * Tải các giá trị Địa chỉ và Giống duy nhất vào ComboBox.
     * Đã thêm try-catch để xử lý SQLException từ DAO.
     */
    private void loadDistinctDataToComboBoxes() {
        try {
            // ⭐ ĐOẠN CODE BỊ LỖI ĐÃ ĐƯỢC BỌC TRONG TRY-CATCH
            List<String> diaChi = nhaCungCapDAO.getDistinctDiaChi();
            List<String> giong = nhaCungCapDAO.getDistinctTenGiong();
            
            // Địa chỉ
            updateComboBox(cbDiaChi, "Địa chỉ", diaChi);
            // Giống
            updateComboBox(cbGiong, "Giống", giong);
            // Thêm "Không rõ" cho Giống
            ((DefaultComboBoxModel<String>) cbGiong.getModel()).addElement("Không rõ");
            
        } catch (SQLException e) {
            System.err.println("Lỗi DB khi tải dữ liệu phân biệt cho ComboBox: " + e.getMessage());
            // Hiển thị thông báo lỗi cho người dùng (tùy chọn)
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu lọc: " + e.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateComboBox(JComboBox<String> comboBox, String defaultItem, List<String> items) {
        DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) comboBox.getModel();
        model.removeAllElements();
        model.addElement(defaultItem);
        
        if (items != null) {
            for (String item : items) {
                if(item != null && !item.trim().isEmpty()) {
                    model.addElement(item.trim());
                }
            }
        }
        comboBox.setSelectedIndex(0);
    }

    // ----------------------------------------------------------------------
    // PHƯƠNG THỨC TẠO UI 
    // ----------------------------------------------------------------------
    
    private JLabel createTitle() {
        JLabel title = createLabel("QUẢN LÍ NHÀ CUNG CẤP", 26, PINK_DARK, true);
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
        // Sử dụng RoundedPanel từ UIHelper
        UIHelpers.RoundedPanel mainFilterArea = new UIHelpers.RoundedPanel(15, FILTER_BG);
        mainFilterArea.setLayout(new GridBagLayout());
        mainFilterArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainFilterArea.setMaximumSize(new Dimension(1000, 150)); 
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.NONE; 
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // --- HÀNG 1 (gridy=0): TÌM KIẾM VÀ THÊM NCC ---
        
        // 1. Panel Tìm kiếm
        JPanel searchPanel = createSearchPanel(); 
        
        gbc.gridx = 0; gbc.gridy = 0; 
        gbc.weightx = 1.0; 
        gbc.anchor = GridBagConstraints.WEST; 
        gbc.fill = GridBagConstraints.HORIZONTAL; // Kéo dài thanh tìm kiếm
        mainFilterArea.add(searchPanel, gbc);
        gbc.fill = GridBagConstraints.NONE; 

        
        // 2. Nút Thêm nhà cung cấp 
        // Sử dụng RoundedButton từ UIHelper
        JButton addBtn = createRoundedButton("Thêm NCC", BTN_ACCENT, Color.WHITE, 160, 40); 
        addBtn.addActionListener(e -> openAddNCCDialog());
        
        gbc.gridx = 1; gbc.gridy = 0; 
        gbc.weightx = 0.0; 
        gbc.anchor = GridBagConstraints.EAST; 
        mainFilterArea.add(addBtn, gbc);
        
        // --- HÀNG NGĂN CÁCH ---
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        mainFilterArea.add(Box.createRigidArea(new Dimension(0, 0)), gbc);
        
        // --- HÀNG 2 (gridy=2): 3 COMBOBOX VÀ NÚT LỌC ---
        
        // 1. Định nghĩa các ComboBox 
        this.cbDiaChi = createRoundedComboBox(new String[]{"Địa chỉ"}, 10, 170, 50);
        this.cbGiong = createRoundedComboBox(new String[]{"Giống"}, 10, 170, 50);
        this.cbStatus = createRoundedComboBox(new String[]{"Trạng thái", "Đang Hợp Tác", "Ngừng Hợp Tác"}, 10, 170, 50);

        // 2. Panel chứa 3 ComboBox
        JPanel filterItems = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 0)); 
        filterItems.setOpaque(false);
        filterItems.add(this.cbDiaChi);
        filterItems.add(this.cbGiong);
        filterItems.add(this.cbStatus);
        
        // 3. Nút Lọc
        // Sử dụng RoundedButton từ UIHelper
        JButton filterBtn = createRoundedButton("Lọc", new Color(255, 230, 235), PINK_DARK, 160, 40); 
        filterBtn.addActionListener(e -> {
            String diaChiFilter = (String) this.cbDiaChi.getSelectedItem();
            String giongFilter = (String) this.cbGiong.getSelectedItem();
            String statusFilter = (String) this.cbStatus.getSelectedItem();

            performMultiFilter(diaChiFilter, statusFilter, giongFilter);
        });
        
        // 4. Đặt ComboBox Panel vào ô 0 
        gbc.gridx = 0; gbc.gridy = 2; 
        gbc.weightx = 1.0; 
        gbc.anchor = GridBagConstraints.CENTER; 
        mainFilterArea.add(filterItems, gbc);
        
        // 5. Đặt Nút Lọc vào ô 1 
        gbc.gridx = 1; gbc.gridy = 2; 
        gbc.weightx = 0.0; 
        gbc.anchor = GridBagConstraints.EAST; 
        mainFilterArea.add(filterBtn, gbc);

        // --- HÀNG NGĂN CÁCH KẾT THÚC KHUNG LỌC ---
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        mainFilterArea.add(Box.createRigidArea(new Dimension(0, 5)), gbc);


        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(mainFilterArea, BorderLayout.CENTER);
        wrapper.setAlignmentX(Component.CENTER_ALIGNMENT);
        return wrapper;
    }
    
    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setOpaque(false);
        JLabel searchIcon = createLabel(" 🔍 ", 16, PINK_DARK, true); // Thay emoji cho đẹp hơn

        search = new JTextField();
        search.setText("Tìm kiếm...");
        search.setForeground(Color.GRAY.brighter());

        search.setPreferredSize(new Dimension(300, 40));
        search.setFont(new Font("SansSerif", Font.PLAIN, 15));
        search.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 10));

        // Kích hoạt tìm kiếm khi nhấn ENTER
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

        // Sử dụng RoundedBorder từ UIHelper
        searchPanel.setBorder(new UIHelpers.RoundedBorder(18, new Color(245, 210, 220)));
        searchPanel.add(searchIcon, BorderLayout.WEST);
        searchPanel.add(search, BorderLayout.CENTER);
        return searchPanel;
    }


    private JComboBox<String> createRoundedComboBox(String[] items, int radius, int width, int height) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 15));
        cb.setBackground(Color.WHITE);
        // Sử dụng RoundedBorder từ UIHelper
        cb.setBorder(new UIHelpers.RoundedBorder(radius, new Color(245, 210, 220)));
        cb.setPreferredSize(new Dimension(width, height));
        return cb;
    }

    private JButton createRoundedButton(String text, Color bg, Color fg, int w, int h) {
        // Sử dụng RoundedButton từ UIHelper
        JButton btn = new UIHelpers.RoundedButton(text, bg, fg);
        btn.setPreferredSize(new Dimension(w, h));
        return btn;
    }

    private JPanel createTablePanel() {
        final String[] cols = {"Mã NCC", "Tên NCC", "Số điện thoại", "Địa chỉ", "Giống", "Số lượng cung cấp", "Trạng Thái", "Thao tác"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 7;
            }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 5) return Integer.class;
                return super.getColumnClass(columnIndex);
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(48);
        table.setFont(new Font("SansSerif", Font.PLAIN, 15));
        
        table.setBackground(TABLE_BG_LIGHT_PINK); 
        table.setGridColor(new Color(240, 240, 240)); 
        
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 15));
        header.setBackground(new Color(255, 240, 245));
        header.setForeground(PINK_DARK.darker());
        header.setPreferredSize(new Dimension(0, 40));


        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        
        final int STATUS_COL = 6; // Cột Trạng Thái
        final int ACTION_COL = 7; // Cột Thao tác
        
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer); 
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer); 
        // Sử dụng StatusRenderer từ UIHelper
        table.getColumnModel().getColumn(STATUS_COL).setCellRenderer(new UIHelpers.StatusRenderer()); 

        // Cấu hình chiều rộng cho cột Trạng Thái (Đã điều chỉnh)
        TableColumn statusColumn = table.getColumnModel().getColumn(STATUS_COL);
        int fixedStatusWidth = 150; // Đã tăng lên 180px
        statusColumn.setPreferredWidth(fixedStatusWidth);
        statusColumn.setMinWidth(fixedStatusWidth);
        statusColumn.setMaxWidth(fixedStatusWidth);
        
        // Cột Thao tác
        // Sử dụng ButtonRenderer từ UIHelper
        UIHelpers.ButtonRenderer buttonRenderer = new UIHelpers.ButtonRenderer(PINK_MAIN);
        table.getColumnModel().getColumn(ACTION_COL).setCellRenderer(buttonRenderer);
        
        // Sử dụng ButtonEditorNCC
        table.getColumnModel().getColumn(ACTION_COL).setCellEditor(new ButtonEditorNCC(new JCheckBox(), PINK_MAIN, HOVER_COLOR, table, this)); 
        
        // Cấu hình chiều rộng cho cột Thao tác (Đã điều chỉnh)
        int fixedActionWidth = 90; // Đã giảm xuống 70px
        table.getColumnModel().getColumn(ACTION_COL).setPreferredWidth(fixedActionWidth);
        table.getColumnModel().getColumn(ACTION_COL).setMinWidth(fixedActionWidth);
        table.getColumnModel().getColumn(ACTION_COL).setMaxWidth(fixedActionWidth);

        // THÊM MouseMotionListener để xử lý hiệu ứng hover cho nút "Sửa"
        table.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                
                if (col == ACTION_COL && row >= 0) { 
                    buttonRenderer.setHoveredCell(row, col, HOVER_COLOR); 
                    table.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                } else {
                    buttonRenderer.setHoveredCell(-1, -1, HOVER_COLOR);
                    table.setCursor(Cursor.getDefaultCursor());
                }
                table.repaint(); 
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1));
        scroll.setPreferredSize(new Dimension(950, 300));
        
        scroll.getViewport().setBackground(TABLE_BG_LIGHT_PINK); 
        
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.add(scroll);
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        return panel;
    }
}


// ==================================================================================
// LỚP PHỤ TRỢ RIÊNG BIỆT CHO BẢNG NCC (ButtonEditorNCC)
// ==================================================================================

class ButtonEditorNCC extends DefaultCellEditor {

    protected JButton button;
    private String label;
    private boolean isPushed;
    private JTable table;
    private NCC nhaCungCapPanel; // Tham chiếu đến Panel NCC
    private final int BORDER_RADIUS = 10;
    private final Color normalBg;
    private final Color hoverBg;

    public ButtonEditorNCC(JCheckBox cb, Color normalColor, Color hoverColor, JTable table, NCC nhaCungCapPanel) {
        super(cb);
        this.table = table;
        this.nhaCungCapPanel = nhaCungCapPanel; // Gán tham chiếu
        this.normalBg = normalColor;
        this.hoverBg = hoverColor;

        button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), BORDER_RADIUS, BORDER_RADIUS);
                g2.dispose();
                super.paintComponent(g); // Vẽ chữ lên trên nền
            }
        };

        // THÊM XỬ LÝ HOVER
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverBg);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(normalBg);
            }
        });


        button.setOpaque(false); // Quan trọng
        button.setBorder(new EmptyBorder(0, 0, 0, 0)); // Bỏ border mặc định
        button.setPreferredSize(new Dimension(70, 32));
        button.setBackground(normalBg); // Dùng normalBg khởi tạo
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.addActionListener(e -> fireEditingStopped()); 
        ((JComponent) getComponent()).setBorder(null);
        ((JComponent) getComponent()).setOpaque(false);
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        label = (value == null ? "" : value.toString());
        button.setText(label);
        button.setBackground(normalBg); // Đảm bảo bắt đầu bằng màu normal
        isPushed = true;
        return button;
    }

    @Override
    public Object getCellEditorValue() {
        if (isPushed) {
            Component dialogParent = table.getTopLevelAncestor();
            int selectedRow = table.getEditingRow();
            
            // Lấy mã NCC từ dòng được click
            String maNCC = (String) table.getModel().getValueAt(selectedRow, 0);

            // Tìm đối tượng NCC đầy đủ trong danh sách đang hiển thị
            Optional<NhaCungCap> selectedNCC = nhaCungCapPanel.danhSachNCC.stream()
                           .filter(ncc -> ncc.getMaNCC().equals(maNCC))
                           .findFirst();

            if (selectedNCC.isPresent()) {
                try {
                    // TÌM FRAME CHÍNH
                    JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(table);
                    
                    // GỌI DIALOG SỬA (ĐÃ BỎ COMMENT)
                    SuaNCCDialog suaDialog = new SuaNCCDialog(frame, nhaCungCapPanel, selectedNCC.get());
                    suaDialog.setVisible(true);
                    
                    // Tải lại dữ liệu sau khi sửa/xóa thành công (ĐÃ BỎ COMMENT)
                    nhaCungCapPanel.loadDataToTable();
                    
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(dialogParent,
                                         "Lỗi: Không thể mở form Sửa. Chi tiết: " + e.getMessage(),
                                         "Lỗi Hệ Thống", JOptionPane.ERROR_MESSAGE);
                    e.printStackTrace();
                }
            } else {
                 JOptionPane.showMessageDialog(dialogParent,
                                         "Lỗi: Không tìm thấy dữ liệu Nhà Cung Cấp chi tiết cho mã: " + maNCC,
                                         "Lỗi Dữ Liệu", JOptionPane.ERROR_MESSAGE);
            }
        }
        isPushed = false;
        return label;
    }

    @Override
    public boolean stopCellEditing() {
        isPushed = false;
        return super.stopCellEditing();
    }
}