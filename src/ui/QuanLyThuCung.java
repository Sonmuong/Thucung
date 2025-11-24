package ui;

import dao.QuanLyThuCungDAO;
import model.QuanLyPET;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.text.NumberFormat;
import java.sql.SQLException; // Cần import để xử lý ngoại lệ từ DAO
import java.util.List;
import java.util.Locale;
import java.util.ArrayList; // Cần import để thao tác với List

// Import tất cả các lớp UI tùy chỉnh từ UIHelpers
import ui.UIHelpers.RoundedButton;
import ui.UIHelpers.RoundedPanel;
import ui.UIHelpers.RoundedBorder;
import ui.UIHelpers.StatusRenderer;
import ui.UIHelpers.ButtonRenderer;
import ui.ThemThuCungDialog;
import ui.SuaThuCungDialog; 

public class QuanLyThuCung extends JPanel { // Tên lớp UI

    // --- Thuộc tính DAO và UI ---
    private QuanLyThuCungDAO petDAO;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> cbSpecies, cbStatus, cbPrice;
    
    // Màu sắc theme
    private final Color PINK_DARK = new Color(204, 51, 102);
    private final Color PRIMARY_PINK = new Color(248, 200, 216);
    private final Color LIGHT_BACKGROUND = new Color(255, 235, 240);
    private final Color pinkDarkText = new Color(139, 23, 62);
    private final Color btnBg = new Color(235, 100, 130);
    private final Color btnBgDark = new Color(200, 80, 110);
    private final Color filterBg = new Color(255, 245, 247);

    public QuanLyThuCung() {
        petDAO = new QuanLyThuCungDAO(); // Khởi tạo DAO

        super.setLayout(new BorderLayout());
        super.setBackground(LIGHT_BACKGROUND);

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
        
        loadDataToTable(petDAO.getAllPets()); // Tải dữ liệu ban đầu
    }
    
    // Bổ sung: Getter cho DAO
    public QuanLyThuCungDAO getPetDAO() {
        return petDAO;
    }
    
    // Bổ sung: Phương thức tìm kiếm JFrame cha an toàn
    private JFrame getTopLevelFrame() {
        // Sử dụng SwingUtilities.getWindowAncestor để tìm Frame cha
        return (JFrame) SwingUtilities.getWindowAncestor(this);
    }
    
    // --- Các phương thức hỗ trợ UI ---

    private JLabel createTitle() {
        JLabel title = createLabel("QUẢN LÝ THÚ CƯNG", 26, pinkDarkText, true);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        return title;
    }

    private JLabel createLabel(String text, int size, Color fg, boolean bold) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        lbl.setForeground(fg);
        return lbl;
    }
    
    // SỬ DỤNG LỚP RoundedButton ĐƯỢC IMPORT TỪ UIHelpers
    private JButton createRoundedButton(String text, Color bg, Color fg, int w, int h) {
        JButton btn = new RoundedButton(text, bg, fg); 
        btn.setPreferredSize(new Dimension(w, h));
        
        Color originalBg = bg;
        btn.addMouseListener(new MouseListener() {
            @Override public void mouseClicked(MouseEvent e) {}
            @Override public void mousePressed(MouseEvent e) {}
            @Override public void mouseReleased(MouseEvent e) {}
            
            @Override
            public void mouseEntered(MouseEvent e) {
                   if (originalBg.equals(btnBg)) btn.setBackground(btnBgDark); 
            }
            @Override
            public void mouseExited(MouseEvent e) {
                   btn.setBackground(originalBg);
            }
        });
        
        return btn;
    }

    // --- Phương thức tạo Filter Panel ---
    private JPanel createFilterPanel() {
        // SỬ DỤNG LỚP RoundedPanel ĐƯỢC IMPORT TỪ UIHelpers
        RoundedPanel mainFilterArea = new RoundedPanel(15, filterBg);
        mainFilterArea.setLayout(new GridBagLayout());
        mainFilterArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainFilterArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Search Field
        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setOpaque(false);
        JLabel searchIcon = createLabel(" 🔍 ", 16, pinkDarkText, true);
        searchField = new JTextField("Tìm kiếm..."); // Gán vào thuộc tính
        searchField.setPreferredSize(new Dimension(300, 100));
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        
        searchField.setForeground(Color.GRAY);
        
        // SỬ DỤNG LỚP RoundedBorder ĐƯỢC IMPORT TỪ UIHelpers
        searchField.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 10));
        searchPanel.setBorder(new RoundedBorder(18, new Color(245, 210, 220))); // Dùng RoundedBorder
        searchPanel.add(searchIcon, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        
        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals("Tìm kiếm...")) {
                    searchField.setText("");
                    searchField.setForeground(Color.BLACK); // Đổi màu chữ khi bắt đầu nhập
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("Tìm kiếm...");
                    searchField.setForeground(Color.GRAY); // Trả lại màu chữ placeholder
                }
            }
        });

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1.0;
        mainFilterArea.add(searchPanel, gbc);

        // Add Pet Button (Thêm thú cưng)
        JButton addBtn = createRoundedButton("Thêm thú cưng", btnBg, Color.WHITE, 150, 70);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.0;
        mainFilterArea.add(addBtn, gbc);
        
        // XỬ LÝ SỰ KIỆN CHO NÚT THÊM
        addBtn.addActionListener(e -> handleAddPet());

        // ⭐ ĐIỂM SỬA ĐỔI CHÍNH: LỌC DANH SÁCH GIỐNG TỪ DAO ⭐
        String[] speciesArray;
        try {
            // 1. Lấy danh sách giống từ DAO (đã sửa đổi trong file DAO trước đó)
            List<String> distinctSpecies = petDAO.getDistinctSpecies();
            
            // 2. Chuẩn bị mảng dữ liệu cho ComboBox: Thêm giá trị mặc định đầu tiên
            List<String> cbItems = new ArrayList<>();
            cbItems.add("Giống"); // Giá trị mặc định
            cbItems.addAll(distinctSpecies);

            // 3. Chuyển List thành Array
            speciesArray = cbItems.toArray(new String[0]);
            
        } catch (SQLException e) {
            System.err.println("Lỗi tải danh sách giống từ CSDL: " + e.getMessage());
            // Dùng danh sách mặc định nếu có lỗi kết nối hoặc truy vấn
            speciesArray = new String[]{"Giống","Lỗi tải dữ liệu"};
        }

        // Filter Combobox (Theo ảnh mẫu)
        // DÙNG speciesArray VỪA KHỞI TẠO
        cbSpecies = createRoundedComboBox(speciesArray, 10, 170, 50);
        cbStatus = createRoundedComboBox(new String[]{"Tình trạng","Đã bán","Chưa bán"}, 10, 170, 50);
        cbPrice = createRoundedComboBox(new String[]{"Giá bán (VND)",">= 5.000.000","<= 5.000.000"}, 10, 170, 50);

        JPanel filterItems = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        filterItems.setOpaque(false);
        filterItems.add(cbSpecies); filterItems.add(cbStatus); filterItems.add(cbPrice);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 1.0; gbc.anchor = GridBagConstraints.WEST;
        mainFilterArea.add(filterItems, gbc);

        // Filter Button
        JButton filterBtn = createRoundedButton("Lọc", new Color(255, 230, 235), pinkDarkText, 80, 40);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.0; gbc.anchor = GridBagConstraints.EAST;
        mainFilterArea.add(filterBtn, gbc);
        
        // ⭐ XỬ LÝ SỰ KIỆN ĐÃ TÁCH BIỆT: GỌI HÀM RIÊNG
        filterBtn.addActionListener(e -> handleFilterClick());
        searchField.addActionListener(e -> handleSearchEnter());

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(mainFilterArea, BorderLayout.CENTER);
        wrapper.setAlignmentX(Component.CENTER_ALIGNMENT);
        return wrapper;
    }
    
    // --- Phương thức tạo Table Panel ---
    private JPanel createTablePanel() {
        // CỘT THỨ 4 LÀ NHÀ CUNG CẤP (Index 4)
        String[] cols = {"Mã Pet","Tên thú cưng","Giống","Tuổi","Nhà cung cấp","Giá bán (VND)","Tình trạng","Thao tác"};
        
        // SỬ DỤNG DỮ LIỆU RỖNG BAN ĐẦU
        tableModel = new DefaultTableModel(new Object[][]{}, cols) {
            @Override
            public boolean isCellEditable(int row, int col) { return col==7; }  
        };

        table = new JTable(tableModel);
        table.setRowHeight(48);
        table.setFont(new Font("SansSerif", Font.PLAIN, 15));
        table.setShowGrid(true);
        table.setGridColor(new Color(240,240,240));
        table.setFillsViewportHeight(true);
        table.setBackground(new Color(255,250,252));

        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD,15));
        table.getTableHeader().setBackground(PRIMARY_PINK);
        table.getTableHeader().setForeground(pinkDarkText);
        table.getTableHeader().setPreferredSize(new Dimension(0,40));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer); 
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer); 
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer); 
        
        // SỬ DỤNG LỚP StatusRenderer ĐƯỢC IMPORT TỪ UIHelpers
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusRenderer()); 

        // SỬ DỤNG LỚP ButtonRenderer ĐƯỢC IMPORT TỪ UIHelpers
        table.getColumnModel().getColumn(7).setCellRenderer(new ButtonRenderer(btnBg));
        
        // Lấy JFrame cha an toàn hơn khi component đã được hiển thị (hoặc null nếu chưa)
        JFrame parentFrame = getTopLevelFrame();
        // SỬ DỤNG LỚP PetButtonEditor (Định nghĩa lại ở cuối file này)
        table.getColumnModel().getColumn(7).setCellEditor(new PetButtonEditor(new JCheckBox(), parentFrame, btnBg, this));
        table.getColumnModel().getColumn(7).setPreferredWidth(50);
        table.getColumnModel().getColumn(6).setPreferredWidth(110);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(230,230,230),1));
        scroll.setPreferredSize(new Dimension(950,380));
        scroll.getViewport().setBackground(new Color(255,250,252));

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.add(scroll);
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        return panel;
    }

    private JComboBox<String> createRoundedComboBox(String[] items, int radius, int width, int height) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 15));
        cb.setBackground(Color.WHITE);
        // SỬ DỤNG LỚP RoundedBorder ĐƯỢC IMPORT TỪ UIHelpers
        cb.setBorder(new RoundedBorder(radius, new Color(245, 210, 220)));
        cb.setPreferredSize(new Dimension(width, height));
        return cb;
    }

    private String formatVND(long n) {
        return NumberFormat.getInstance(new Locale("vi","VN")).format(n);
    }
    
    // ======================================================================
    // LOGIC XỬ LÝ DỮ LIỆU VÀ SỰ KIỆN (ĐÃ SỬA ĐỔI)
    // ======================================================================
    
    /** Cập nhật bảng với danh sách thú cưng mới */
    public void loadDataToTable(List<QuanLyPET> pets) {
        tableModel.setRowCount(0); // Xóa dữ liệu cũ
        if (pets != null) {
            for (QuanLyPET pet : pets) {
                Object[] row = new Object[] {
                    pet.getMaPet(),
                    pet.getTenPet(),
                    pet.getGiong(),
                    pet.getTuoi(),
                    // Lấy Tên Nhà Cung Cấp
                    pet.getTenNhaCungCap(), 
                    formatVND(pet.getGiaBan()),
                    pet.getTinhTrang(),
                    "Sửa" // Luôn hiển thị nút Sửa/Thao tác
                };
                tableModel.addRow(row);
            }
        }
    }

    /** ⭐️ PHƯƠNG THỨC MỚI: Ép buộc JTable Model cập nhật và vẽ lại UI */
    public void refreshTable() {
        if (tableModel != null) {
            // Lệnh này thông báo cho JTable rằng dữ liệu đã thay đổi hoàn toàn
            tableModel.fireTableDataChanged(); 
            table.revalidate();
            table.repaint();
        }
    }
    
    /** 🔄 Xử lý sự kiện cho nút Thêm thú cưng */
    private void handleAddPet() {
        // 1. Lấy JFrame cha của panel hiện tại
        JFrame parentFrame = getTopLevelFrame();

        // 2. Mở dialog thêm thú cưng THỰC TẾ
        ThemThuCungDialog addPetDialog = new ThemThuCungDialog(parentFrame, true, this);
        addPetDialog.setVisible(true); // Hiển thị dialog
    }
    
    /** ⭐️ PHƯƠNG THỨC HỖ TRỢ: Thực hiện Tìm kiếm & Lọc (Không có thông báo) */
    public List<QuanLyPET> applyFilterAndSearch() {
        // 1. Lấy từ khóa và chuẩn hóa nó
        String keyword = searchField.getText().trim();
        if (keyword.equalsIgnoreCase("Tìm kiếm...") && searchField.getForeground().equals(Color.GRAY)) {
            keyword = null;  
        } else if (keyword.isEmpty()) {
            keyword = null;
        }

        // 2. Lấy giá trị từ ComboBox (tiêu chí LỌC)
        // Đã sửa lỗi logic: Lấy item nếu index > 0 (tức là không phải "Giống", "Tình trạng", "Giá bán")
        String species = cbSpecies.getSelectedIndex() > 0 ? (String) cbSpecies.getSelectedItem() : null;
        String status = cbStatus.getSelectedIndex() > 0 ? (String) cbStatus.getSelectedItem() : null;
        String priceRange = cbPrice.getSelectedIndex() > 0 ? (String) cbPrice.getSelectedItem() : null;

        // 3. GỌI PHƯƠNG THỨC LỌC TRONG DAO
        List<QuanLyPET> filteredList = petDAO.filterAndSearchPets(keyword, species, status, priceRange);
        
        // 4. CẬP NHẬT BẢNG VỚI DANH SÁCH ĐÃ LỌC
        loadDataToTable(filteredList);
        
        return filteredList;
    }


    /** ⭐️ PHƯƠNG THỨC MỚI: Xử lý sự kiện Enter/Nút Tìm kiếm và hiển thị thông báo cụ thể. */
    private void handleSearchEnter() {
        List<QuanLyPET> result = applyFilterAndSearch();
        
        int count = result != null ? result.size() : 0;
        
        // Lấy keyword sau khi đã chuẩn hóa (để hiển thị trong thông báo)
        String keyword = searchField.getText().trim();
        if (keyword.equalsIgnoreCase("Tìm kiếm...") || keyword.isEmpty() || searchField.getForeground().equals(Color.GRAY)) {
            keyword = null;
        }
        
        // 5. HIỂN THỊ THÔNG BÁO TÌM KIẾM CỤ THỂ
        showSearchSuccessMessage(count, keyword);
    }
    
    /** ⭐️ PHƯƠNG THỨC MỚI: Xử lý sự kiện nút Lọc và hiển thị thông báo chung. */
    private void handleFilterClick() {
        List<QuanLyPET> result = applyFilterAndSearch();
        
        int count = result != null ? result.size() : 0;
        
        // Hiển thị thông báo chung cho hành động Lọc
        Component parentComponent = SwingUtilities.getWindowAncestor(this); 
        JOptionPane.showMessageDialog(
            parentComponent, 
            "Đã lọc dữ liệu thành công. Tìm thấy " + count + " kết quả.", 
            "Lọc Dữ Liệu", 
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    /** ⭐️ PHƯƠNG THỨC MỚI: Hiển thị cửa sổ thông báo kết quả tìm kiếm */
    private void showSearchSuccessMessage(int count, String keyword) {
        Component parentComponent = SwingUtilities.getWindowAncestor(this); 
        
        String message = "Đã tìm thấy " + count + " kết quả";
        if (keyword != null && !keyword.isEmpty()) {
            message += " cho '" + keyword + "'";
        }
        message += ".";

        JOptionPane.showMessageDialog(
            parentComponent, 
            message, 
            "Tìm kiếm thành công", 
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    /** ⭐️ ĐÃ SỬA: Xử lý sự kiện cho nút Sửa trong bảng */
    public void handleEditPet(String maPet) {
        QuanLyPET pet = petDAO.getPetById(maPet);
        if (pet != null) {
            JFrame parentFrame = getTopLevelFrame();
            
            // KHỞI TẠO VÀ HIỂN THỊ SuaThuCungDialog
            SuaThuCungDialog editPetDialog = new SuaThuCungDialog(parentFrame, this, maPet);
            editPetDialog.setVisible(true);
            
            // Giữ lại việc cập nhật bảng phòng trường hợp dialog đóng mà không tự cập nhật
            loadDataToTable(petDAO.getAllPets()); 
            refreshTable(); 
        } else {
            // Xử lý nếu không tìm thấy Pet theo mã
            JFrame parentFrame = getTopLevelFrame();
            if (parentFrame != null) {
                 JOptionPane.showMessageDialog(
                     parentFrame, 
                     "Không tìm thấy thú cưng có mã: " + maPet + " để sửa.", 
                     "Lỗi Dữ Liệu", 
                     JOptionPane.ERROR_MESSAGE
                 );
            }
        }
    }
}

/* ---------------------------------------------------------------------------------- */
/* ---------- ĐỊNH NGHĨA LẠI LỚP EDITOR (VÌ NÓ PHỤ THUỘC VÀO QuanLyThuCung) ---------- */
/* ---------------------------------------------------------------------------------- */

class PetButtonEditor extends DefaultCellEditor {
    protected JButton button;  
    private String label;  
    private boolean isPushed;  
    private JFrame parent;  
    private JTable table;
    private QuanLyThuCung petManagerPanel;  
    
    public PetButtonEditor(JCheckBox cb, JFrame parent, Color color, QuanLyThuCung panel){  
        super(cb);  
        this.parent=parent;
        this.petManagerPanel = panel;  
        
        // SỬ DỤNG RoundedButton. paintComponent tùy chỉnh đã được chuyển sang ButtonRenderer
        // Dùng lại ButtonRenderer để có hiệu ứng bo góc
        button = new UIHelpers.ButtonRenderer(color);  
        ((JButton)button).setText("Sửa");  
        
        button.addActionListener(e -> fireEditingStopped());
    }
    
    @Override
    public Component getTableCellEditorComponent(JTable table,Object value,boolean isSelected,int row,int column){
        this.table = table;
        label = (value==null?"":value.toString());  
        ((JButton)button).setText(label);  
        isPushed=true;  
        return button;
    }
    
    @Override
    public Object getCellEditorValue(){
        if(isPushed){
            if (table != null && petManagerPanel != null) {
                String maPet = (String) table.getModel().getValueAt(table.getEditingRow(), 0);
                // ⭐️ GỌI PHƯƠNG THỨC XỬ LÝ THỰC TẾ
                petManagerPanel.handleEditPet(maPet);  
            } else if (parent != null) {
                 String maPet = (String) table.getModel().getValueAt(table.getEditingRow(), 0);
                 JOptionPane.showMessageDialog(parent,"Đã bấm nút '"+label+"' cho Pet: "+maPet+".","Thao tác (Fallback)",JOptionPane.INFORMATION_MESSAGE);
            }
        }
        isPushed=false;  
        return label;
    }
    
    @Override
    public boolean stopCellEditing(){isPushed=false; return super.stopCellEditing();}
    
}