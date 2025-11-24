package ui;

import model.QuanLyPET;
import model.NhaCungCap;
import dao.QuanLyThuCungDAO;
import dao.NhaCungCapDAO;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxRenderer;

// Import các lớp UI Helper từ SuaNCCDialog
import ui.UIHelpers.RoundedButton; // Giả định các lớp này nằm trong UIHelpers hoặc cùng package
import ui.UIHelpers.RoundedPanel;
import ui.UIHelpers.RoundedBorder;


public class SuaThuCungDialog extends JDialog {

    private QuanLyThuCungDAO petDAO;
    private NhaCungCapDAO nccDAO;
    private QuanLyThuCung parentPanel; // Panel chính quản lý thú cưng
    private QuanLyPET currentPet; // Thú cưng đang được sửa

    // Cấu hình màu sắc (Giống hệt SuaNCCDialog)
    private final Color pinkDark = new Color(139, 23, 62);
    private final Color pinkMain = new Color(210, 105, 130);
    private final Color lightPink = new Color(250, 241, 245);
    private final Color primaryBg = new Color(255, 230, 235);
    private final Color btnSaveBg = new Color(240, 130, 160);
    private final Color btnDeleteBg = new Color(175, 45, 45);
    private final Color btnBgHover = new Color(220, 100, 130);
    
    // Hằng số Placeholder
    private final String PH_MA_PET = "Mã Pet";
    private final String PH_TEN_PET = "Tên thú cưng";
    private final String PH_GIONG = "Giống (Tự điền)";
    private final String PH_TEN_NCC = "Tên NCC (Tự điền)";
    private final String PH_GIA_BAN = "Giá bán (VND)";


    // UI Components
    private JTextField txtMaPet; 
    private JTextField txtTenThuCung;
    private JComboBox<String> cbMaNCC; // ComboBox Mã NCC
    private JComboBox<Integer> cbTuoi; // ComboBox Tuổi
    private JComboBox<String> cbTinhTrang; // ComboBox Tình trạng
    private JTextField txtGiaBan;
    private JTextField txtGiong; // Giống (Tự điền từ NCC)
    private JTextField txtTenNCC; // Tên NCC (Tự điền từ NCC)
    
    private List<String> maNCCList; // Danh sách Mã NCC

    // Constructor cho chức năng Sửa
    public SuaThuCungDialog(Frame owner, QuanLyThuCung parentPanel, String maPet) {
        super(owner, "Sửa Thông Tin Thú Cưng", true);
        
        // Khởi tạo DAO
        this.petDAO = parentPanel.getPetDAO(); // Giả định QuanLyThuCung có getter cho petDAO
        this.parentPanel = parentPanel;
        this.nccDAO = new NhaCungCapDAO(); 

        loadMaNhaCungCap(); 
        currentPet = petDAO.getPetById(maPet); // Tải dữ liệu thú cưng
        
        if (currentPet == null) {
            JOptionPane.showMessageDialog(owner, "Không tìm thấy thông tin thú cưng có mã: " + maPet, "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        initUI();
        loadPetDataToForm(currentPet); // Điền dữ liệu vào form
        
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(550, 600); // Kích thước tương đương SuaNCCDialog
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    // PHƯƠNG THỨC TẢI DANH SÁCH MÃ NCC
    private void loadMaNhaCungCap() {
        try {
            List<NhaCungCap> allNcc = nccDAO.getAllNhaCungCap();
            maNCCList = new ArrayList<>();
            maNCCList.add("Chọn Mã NCC"); 
            for (NhaCungCap ncc : allNcc) {
                maNCCList.add(ncc.getMaNCC());
            }
        } catch (SQLException e) {
            Logger.getLogger(SuaThuCungDialog.class.getName()).log(Level.SEVERE, "Lỗi tải Mã NCC", e);
            JOptionPane.showMessageDialog(this, "Không thể tải danh sách Mã Nhà cung cấp.", "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            maNCCList = new ArrayList<>(List.of("Chọn Mã NCC")); 
        }
    }
    
    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(lightPink);

        // --- Header Title (Giống SuaNCCDialog) ---
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 30));
        headerPanel.setBackground(lightPink);

        JLabel title = new JLabel("Sửa Thông Tin Thú Cưng");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(pinkDark);

        RoundedPanel titlePanel = new RoundedPanel(25, primaryBg); 
        titlePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 10));
        titlePanel.add(title);
        titlePanel.setBorder(new EmptyBorder(10, 40, 10, 40));
        titlePanel.setMaximumSize(new Dimension(400, 70));

        headerPanel.add(titlePanel);
        add(headerPanel, BorderLayout.NORTH);

        // --- Main Content Panel ---
        RoundedPanel formWrapper = new RoundedPanel(25, Color.WHITE);
        formWrapper.setLayout(new BoxLayout(formWrapper, BoxLayout.Y_AXIS));
        formWrapper.setBorder(new EmptyBorder(30, 40, 30, 40));

        // 1. INPUT FIELDS
        JPanel inputGrid = new JPanel(new GridBagLayout());
        inputGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.weightx = 0.5; // Đảm bảo hai cột chia đều chiều rộng

        // --- HÀNG 0 ---
        // 0. Mã Pet (KHÔNG SỬA ĐƯỢC - Cột 0)
        txtMaPet = createStyledTextField(PH_MA_PET, false);
        txtMaPet.setForeground(pinkDark);
        gbc.gridx = 0; gbc.gridy = 0;
        inputGrid.add(txtMaPet, gbc);

        // 1. Tên thú cưng (Cột 1)
        txtTenThuCung = createStyledTextField(PH_TEN_PET, true);
        applyPlaceholderEffect(txtTenThuCung, PH_TEN_PET);
        gbc.gridx = 1; gbc.gridy = 0;
        inputGrid.add(txtTenThuCung, gbc);

        // --- HÀNG 1 ---
        // 2. Mã Nhà cung cấp (ComboBox - Cột 0)
        cbMaNCC = createStyledComboBox(maNCCList.toArray(new String[0]));
        cbMaNCC.addActionListener(e -> updatePetInfoFromNCC()); 
        gbc.gridx = 0; gbc.gridy = 1;
        inputGrid.add(createComboBoxWrapper(cbMaNCC, true), gbc);

        // 3. Tuổi (ComboBox - Cột 1)
        List<Integer> ages = new ArrayList<>();
        ages.add(null); 
        for (int i = 0; i <= 20; i++) ages.add(i);
        cbTuoi = createStyledComboBox(ages.toArray(new Integer[0]));
        cbTuoi.setRenderer(new IntegerPlaceholderRenderer("Chọn Tuổi", Color.GRAY.brighter()));
        cbTuoi.setSelectedIndex(0);
        gbc.gridx = 1; gbc.gridy = 1;
        inputGrid.add(createComboBoxWrapper(cbTuoi, false), gbc);


        // --- HÀNG 2 ---
        // 4. Giống (Tự điền - Cột 0)
        txtGiong = createStyledTextField(PH_GIONG, false);
        txtGiong.setForeground(Color.DARK_GRAY);
        txtGiong.setBorder(new RoundedBorder(25, new Color(230, 230, 230))); // Hơi khác màu
        gbc.gridx = 0; gbc.gridy = 2; 
        inputGrid.add(txtGiong, gbc);

        // 5. Tên Nhà cung cấp (Tự điền - Cột 1)
        txtTenNCC = createStyledTextField(PH_TEN_NCC, false);
        txtTenNCC.setForeground(Color.DARK_GRAY);
        txtTenNCC.setBorder(new RoundedBorder(25, new Color(230, 230, 230)));
        gbc.gridx = 1; gbc.gridy = 2; 
        inputGrid.add(txtTenNCC, gbc);


        // --- HÀNG 3 ---
        // 6. Giá bán (Cột 0)
        txtGiaBan = createStyledTextField(PH_GIA_BAN, true);
        applyPlaceholderEffect(txtGiaBan, PH_GIA_BAN);
        gbc.gridx = 0; gbc.gridy = 3; 
        inputGrid.add(txtGiaBan, gbc);

        // 7. Tình trạng (ComboBox - Cột 1)
        cbTinhTrang = createStyledComboBox(new String[]{"Chọn Tình trạng", "Đã bán", "Chưa bán"});
        gbc.gridx = 1; gbc.gridy = 3;
        inputGrid.add(createComboBoxWrapper(cbTinhTrang, true), gbc);


        // 2. BUTTONS (Hàng 4)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
        buttonPanel.setOpaque(false);

        JButton btnSave = createRoundedButton("Lưu", btnSaveBg, Color.WHITE, 120, 50);
        btnSave.addActionListener(this::handleUpdatePet);

        JButton btnDelete = createRoundedButton("Xóa", btnDeleteBg, Color.WHITE, 120, 50);
        btnDelete.addActionListener(this::handleDeletePet);

        JButton btnCancel = createRoundedButton("Hủy", pinkMain, Color.WHITE, 120, 50);
        btnCancel.addActionListener(e -> dispose());

        buttonPanel.add(btnSave);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnCancel);
        
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2; // Kéo dài 2 cột
        gbc.anchor = GridBagConstraints.CENTER;
        inputGrid.add(buttonPanel, gbc);


        formWrapper.add(inputGrid);

        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerWrapper.setBackground(lightPink);
        centerWrapper.add(formWrapper);
        
        add(centerWrapper, BorderLayout.CENTER);
    }
    
    // --- PHƯƠNG THỨC ĐIỀN DỮ LIỆU CŨ VÀO FORM ---
    private void loadPetDataToForm(QuanLyPET pet) {
        if (pet == null) return;
        
        txtMaPet.setText(pet.getMaPet());
        
        // Tên thú cưng
        txtTenThuCung.setText(pet.getTenPet());
        txtTenThuCung.setForeground(Color.BLACK); 

        // Set ComboBox Mã NCC
        if (maNCCList.contains(pet.getMaNhaCungCap())) {
            cbMaNCC.setSelectedItem(pet.getMaNhaCungCap());
        } else {
             cbMaNCC.setSelectedIndex(0);
        }
        
        // Set ComboBox Tuổi 
        cbTuoi.setSelectedItem(pet.getTuoi());
        if (pet.getTuoi() == null) {
             cbTuoi.setSelectedIndex(0); 
        } else {
             cbTuoi.setSelectedItem(pet.getTuoi());
        }

        // Set ComboBox Tình trạng
        cbTinhTrang.setSelectedItem(pet.getTinhTrang());
        
        // Gọi lại update để điền Giống và Tên NCC
        updatePetInfoFromNCC();
        
        // Set Giá bán 
        txtGiaBan.setText(String.valueOf(pet.getGiaBan()));
        txtGiaBan.setForeground(Color.BLACK); 
    }

    // --- LOGIC TỰ ĐỘNG ĐIỀN DỮ LIỆU ---

    private void updatePetInfoFromNCC() {
        String selectedMaNCC = (String) cbMaNCC.getSelectedItem();

        if (selectedMaNCC == null || selectedMaNCC.equals("Chọn Mã NCC")) {
            txtGiong.setText(PH_GIONG);
            txtTenNCC.setText(PH_TEN_NCC);
            return;
        }

        try {
            NhaCungCap ncc = nccDAO.getNhaCungCapByMa(selectedMaNCC);
            
            if (ncc != null) {
                txtGiong.setText(ncc.getGiongCungCap());
                txtTenNCC.setText(ncc.getTenNCC());
            } else {
                txtGiong.setText("Giống không xác định");
                txtTenNCC.setText("Tên NCC không xác định");
            }
            
        } catch (SQLException e) {
            Logger.getLogger(SuaThuCungDialog.class.getName()).log(Level.SEVERE, "Lỗi truy vấn NCC", e);
            txtGiong.setText("Lỗi CSDL");
            txtTenNCC.setText("Lỗi CSDL");
        }
    }

    // --- Handle Update Pet (LOGIC SỬA DỮ LIỆU) ---
    private void handleUpdatePet(ActionEvent e) {
        if (currentPet == null) {
            JOptionPane.showMessageDialog(this, "Không có dữ liệu thú cưng để sửa.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String tenThuCung = txtTenThuCung.getText().trim();
        String maNhaCungCap = (String) cbMaNCC.getSelectedItem();
        String giong = txtGiong.getText().trim(); 
        String tenNhaCungCap = txtTenNCC.getText().trim();
        Integer tuoi = (Integer) cbTuoi.getSelectedItem();
        String tinhTrang = (String) cbTinhTrang.getSelectedItem();
        String giaBanStr = txtGiaBan.getText().trim().replace(".", "").replace(",", "").replace(" VND", "");
        
        // 1. Validate input (Sử dụng isPlaceholder)
        if (isPlaceholder(txtTenThuCung, PH_TEN_PET)) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập **Tên thú cưng**.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (maNhaCungCap == null || maNhaCungCap.equals("Chọn Mã NCC")) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn **Mã Nhà cung cấp**.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Kiểm tra trường tự điền
        if (giong.contains("Tự điền") || giong.contains("không xác định") || giong.contains("Lỗi CSDL")) {
            JOptionPane.showMessageDialog(this, "**Thông tin Giống** không hợp lệ. Vui lòng kiểm tra Mã NCC.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (tenNhaCungCap.contains("Tự điền") || tenNhaCungCap.contains("không xác định") || tenNhaCungCap.contains("Lỗi CSDL")) {
            JOptionPane.showMessageDialog(this, "**Tên Nhà cung cấp** không hợp lệ. Vui lòng kiểm tra Mã NCC.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (tuoi == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn **Tuổi**.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (tinhTrang == null || tinhTrang.equals("Chọn Tình trạng")) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn **Tình trạng**.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (isPlaceholder(txtGiaBan, PH_GIA_BAN)) {
             JOptionPane.showMessageDialog(this, "Vui lòng nhập **Giá bán**.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        long giaBan;
        try {
            giaBan = Long.parseLong(giaBanStr);
            if (giaBan < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "**Giá bán** không hợp lệ. Vui lòng nhập số dương.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 2. Cập nhật đối tượng và gọi DAO
        currentPet.setTenPet(tenThuCung);
        currentPet.setGiong(giong); 
        currentPet.setTuoi(tuoi);
        currentPet.setMaNhaCungCap(maNhaCungCap); 
        currentPet.setTenNhaCungCap(tenNhaCungCap);
        currentPet.setGiaBan(giaBan);
        currentPet.setTinhTrang(tinhTrang);

        try {
            boolean success = petDAO.updatePet(currentPet); 
            if (success) {
                JOptionPane.showMessageDialog(this, "Cập nhật thông tin thú cưng **" + currentPet.getTenPet() + "** thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                
                // Cập nhật lại bảng chính (Giả định QuanLyThuCung có loadDataToTable)
                parentPanel.loadDataToTable(petDAO.getAllPets()); 
                parentPanel.refreshTable(); // Giả định có phương thức refreshTable
                
                dispose(); 
            } else {
                JOptionPane.showMessageDialog(this, "Cập nhật thông tin thú cưng thất bại.", "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            Logger.getLogger(SuaThuCungDialog.class.getName()).log(Level.SEVERE, "Lỗi SQL khi cập nhật thú cưng", ex);
            JOptionPane.showMessageDialog(this, "Lỗi cơ sở dữ liệu: " + ex.getMessage(), "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // --- Handle Delete Pet (LOGIC XÓA DỮ LIỆU) ---
    private void handleDeletePet(ActionEvent e) {
        if (currentPet == null) {
            JOptionPane.showMessageDialog(this, "Không có dữ liệu thú cưng để xóa.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Bạn có chắc chắn muốn XÓA thú cưng **" + currentPet.getTenPet() + "** (Mã: " + currentPet.getMaPet() + ") không?", 
            "Xác nhận Xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = petDAO.deletePet(currentPet.getMaPet()); 
                if (success) {
                    JOptionPane.showMessageDialog(this, "Xóa thú cưng **" + currentPet.getTenPet() + "** thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    
                    // Cập nhật lại bảng chính
                    parentPanel.loadDataToTable(petDAO.getAllPets()); 
                    parentPanel.refreshTable();
                    
                    dispose(); 
                } else {
                    JOptionPane.showMessageDialog(this, "Xóa thú cưng thất bại.", "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                Logger.getLogger(SuaThuCungDialog.class.getName()).log(Level.SEVERE, "Lỗi SQL khi xóa thú cưng", ex);
                JOptionPane.showMessageDialog(this, "Lỗi cơ sở dữ liệu: " + ex.getMessage(), "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // --- HELPER METHODS (Đã sửa chiều rộng ưu tiên và lỗi ComboBox) ---
    
    private boolean isPlaceholder(JTextField field, String placeholder) {
        String text = field.getText().trim();
        return text.isEmpty() || text.equals(placeholder);
    }
    
    private JTextField createStyledTextField(String placeholder, boolean editable) {
        JTextField field = new JTextField();
        // ⭐️ SỬA: Chiều rộng 0 để GridBagLayout (với weightx=0.5) kiểm soát việc kéo giãn
        field.setPreferredSize(new Dimension(0, 50)); 
        field.setFont(new Font("SansSerif", Font.PLAIN, 15));
        field.setText(placeholder); 

        Color borderColor = editable ? new Color(245, 210, 220) : new Color(220, 190, 200);
        Color bgColor = editable ? Color.WHITE : new Color(255, 250, 252);
        Color fgColor = editable ? Color.GRAY.brighter() : pinkDark;

        field.setForeground(fgColor);
        field.setBackground(bgColor);
        field.setBorder(new RoundedBorder(25, borderColor));

        field.setEditable(editable);

        field.setBorder(BorderFactory.createCompoundBorder(
            field.getBorder(),
            new EmptyBorder(0, 15, 0, 15)
        ));

        return field;
    }
    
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

    private <T> JComboBox<T> createStyledComboBox(T[] items) {
        JComboBox<T> comboBox = new JComboBox<>(items);
        // ⭐️ SỬA: Khôi phục chiều rộng ưu tiên là 200 để ComboBox hiển thị nội dung
        comboBox.setPreferredSize(new Dimension(200, 50)); 
        comboBox.setFont(new Font("SansSerif", Font.PLAIN, 15));
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(new RoundedBorder(25, new Color(245, 210, 220)));
        
        // Thêm lề (padding) cho JComboBox
        comboBox.setBorder(BorderFactory.createCompoundBorder(
            comboBox.getBorder(),
            new EmptyBorder(0, 10, 0, 10) // Lề ngang 10px
        ));
        
        return comboBox;
    }
    
    // Wrapper cho ComboBox để có chiều rộng và lề giống TextField
    private JPanel createComboBoxWrapper(JComboBox<?> comboBox, boolean isStringCombo) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        
        // ⭐️ SỬA: Loại bỏ setPreferredSize trên wrapper để GridBagLayout kiểm soát việc kéo giãn
        // và thêm ComboBox vào CENTER để nó kéo giãn
        wrapper.add(comboBox, BorderLayout.CENTER);
        
        return wrapper;
    }

    private JButton createRoundedButton(String text, Color bg, Color fg, int w, int h) {
        JButton btn = new RoundedButton(text, bg, fg);
        btn.setPreferredSize(new Dimension(w, h));
        btn.setFont(new Font("SansSerif", Font.BOLD, 15));
         btn.addMouseListener(new MouseAdapter() {
            private Color originalBg = bg;
            @Override
            public void mouseEntered(MouseEvent e) {
                if (originalBg.equals(btnSaveBg) || originalBg.equals(pinkMain)) {
                    btn.setBackground(btnBgHover); 
                } else if (originalBg.equals(btnDeleteBg)) {
                    btn.setBackground(btnDeleteBg.darker());
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(originalBg);
            }
        });
        return btn;
    }

    // Renderer cho ComboBox Tuổi (xử lý giá trị null)
    private class IntegerPlaceholderRenderer extends BasicComboBoxRenderer {
        private String placeholder;
        private Color placeholderColor;
        
        public IntegerPlaceholderRenderer(String placeholder, Color placeholderColor) {
            this.placeholder = placeholder;
            this.placeholderColor = placeholderColor;
        }

        @Override
        public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value == null) {
                setText(placeholder);
                setForeground(placeholderColor);
            } else {
                setText(value.toString());
                setForeground(Color.BLACK);
            }
            return this;
        }
    }

    // ==================================================================================
    // CÁC LỚP PHỤ TRỢ (HELPER CLASSES) - Giả định đã được import hoặc định nghĩa
    // ==================================================================================
}