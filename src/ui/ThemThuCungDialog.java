package ui;

import model.QuanLyPET;
import model.NhaCungCap;
import dao.QuanLyThuCungDAO;
import dao.NhaCungCapDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.plaf.basic.BasicComboBoxRenderer;

// Bổ sung các Import từ UIHelpers để sử dụng các lớp tùy chỉnh
import ui.UIHelpers.RoundedButton;
import ui.UIHelpers.RoundedPanel;
import ui.UIHelpers.RoundedBorder;


public class ThemThuCungDialog extends JDialog {

    private QuanLyThuCungDAO petDAO;
    private NhaCungCapDAO nccDAO;
    private QuanLyThuCung parentPanel;
    private boolean addedSuccessfully = false;

    // UI Components
    private JTextField txtTenThuCung;
    private JComboBox<String> cbMaNCC;
    private JComboBox<Integer> cbTuoi;
    private JComboBox<String> cbTinhTrang;
    private JTextField txtGiaBan;
    private JTextField txtGiong; 
    private JTextField txtTenNCC; 
    
    private List<String> maNCCList;
    
    // Màu sắc theme
    private final Color pinkDarkText = new Color(139, 23, 62);
    private final Color btnBg = new Color(235, 100, 130);
    private final Color btnBgDark = new Color(200, 80, 110);
    private final Color LIGHT_BACKGROUND = new Color(255, 235, 240);

    public ThemThuCungDialog(Frame owner, boolean modal, QuanLyThuCung parentPanel) {
        super(owner, "Thêm thú cưng mới", modal);
        
        // Khởi tạo DAO
        this.petDAO = parentPanel.getPetDAO();
        this.parentPanel = parentPanel;
        this.nccDAO = new NhaCungCapDAO(); 

        loadMaNhaCungCap(); 
        initUI();
        
        pack();
        setLocationRelativeTo(owner);
        setMinimumSize(new Dimension(650, 600)); 
    }

    // Bổ sung: Getter cho cờ thêm thành công
    public boolean isAddedSuccessfully() {
        return addedSuccessfully;
    }

    // PHƯƠNG THỨC TẢI DANH SÁCH MÃ NCC
    private void loadMaNhaCungCap() {
        try {
            // Lấy tất cả NCC
            List<NhaCungCap> allNcc = nccDAO.getAllNhaCungCap();
            maNCCList = new ArrayList<>();
            maNCCList.add("Chọn Mã NCC"); // Placeholder
            for (NhaCungCap ncc : allNcc) {
                maNCCList.add(ncc.getMaNCC());
            }
        } catch (SQLException e) {
            Logger.getLogger(ThemThuCungDialog.class.getName()).log(Level.SEVERE, "Lỗi tải Mã NCC", e);
            JOptionPane.showMessageDialog(this, "Không thể tải danh sách Mã Nhà cung cấp.", "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            maNCCList = new ArrayList<>(List.of("Chọn Mã NCC")); 
        }
    }
    
    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(LIGHT_BACKGROUND);

        // --- Header Title ---
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(LIGHT_BACKGROUND);
        JLabel title = createLabel("Thêm thú cưng", 22, pinkDarkText, true);
        title.setBorder(new EmptyBorder(20, 0, 20, 0));
        headerPanel.add(title);
        add(headerPanel, BorderLayout.NORTH);

        // --- Main Content Panel ---
        RoundedPanel contentPanel = new RoundedPanel(25, Color.WHITE);
        contentPanel.setLayout(new GridBagLayout());
        contentPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 5, 10, 5);

        // 1. Tên thú cưng (HÀNG 1, Kéo dài 3 cột)
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3;
        txtTenThuCung = createRoundedTextField("Tên thú cưng");
        contentPanel.add(txtTenThuCung, gbc);

        // --- HÀNG 2: Mã NCC, Tuổi, Tình trạng (Mỗi trường 1 cột) ---
        
        // 2. Mã Nhà cung cấp
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        cbMaNCC = createRoundedComboBox(maNCCList.toArray(new String[0]), 180, 45);
        cbMaNCC.addActionListener(e -> updatePetInfoFromNCC()); 
        contentPanel.add(cbMaNCC, gbc);

        // 3. Tuổi
        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 1;
        List<Integer> ages = new ArrayList<>();
        ages.add(null); 
        for (int i = 0; i <= 20; i++) ages.add(i);

        cbTuoi = createRoundedComboBox(ages.toArray(new Integer[0]), 180, 45);
        cbTuoi.setRenderer(new IntegerPlaceholderRenderer("Chọn Tuổi"));
        cbTuoi.setSelectedIndex(0);

        contentPanel.add(cbTuoi, gbc);

        // 4. Tình trạng
        gbc.gridx = 2; gbc.gridy = 1; gbc.gridwidth = 1;
        cbTinhTrang = createRoundedComboBox(new String[]{"Chọn Tình trạng", "Đã bán", "Chưa bán"}, 180, 45);
        contentPanel.add(cbTinhTrang, gbc);


        // --------------------------------------------------------------------------------
        // --- HÀNG 3: Tên NCC (Tự điền), Giống (Tự điền), Giá bán (Mỗi trường 1 cột) ---
        // --------------------------------------------------------------------------------
        
        // 5. Tên Nhà cung cấp (Tự động điền)
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1; 
        txtTenNCC = createRoundedTextField("Tên Nhà cung cấp (Tự điền)");
        txtTenNCC.setEditable(false);
        txtTenNCC.setForeground(pinkDarkText);
        txtTenNCC.setBorder(new RoundedBorder(18, new Color(230, 230, 230)));
        contentPanel.add(txtTenNCC, gbc);

        // 6. Giống (Tự động điền)
        gbc.gridx = 1; gbc.gridy = 2; gbc.gridwidth = 1; 
        txtGiong = createRoundedTextField("Giống (Tự động điền)");
        txtGiong.setEditable(false);
        txtGiong.setForeground(pinkDarkText);
        txtGiong.setBorder(new RoundedBorder(18, new Color(230, 230, 230))); 
        contentPanel.add(txtGiong, gbc);
        
        // 7. Giá bán (VND)
        gbc.gridx = 2; gbc.gridy = 2; gbc.gridwidth = 1; 
        txtGiaBan = createRoundedTextField("Giá bán (VND)");
        contentPanel.add(txtGiaBan, gbc);


        // --- Buttons (HÀNG 4) ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        buttonPanel.setOpaque(false);

        JButton btnSave = createRoundedButton("Lưu", btnBg, Color.WHITE, 120, 45);
        btnSave.addActionListener(e -> handleSavePet());
        buttonPanel.add(btnSave);

        JButton btnCancel = createRoundedButton("Hủy", new Color(255, 230, 235), pinkDarkText, 120, 45);
        btnCancel.addActionListener(e -> dispose());
        buttonPanel.add(btnCancel);

        // Đặt ở Hàng 4, Kéo dài 3 cột
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 3; 
        gbc.anchor = GridBagConstraints.CENTER;
        contentPanel.add(buttonPanel, gbc);

        add(new JScrollPane(contentPanel), BorderLayout.CENTER);
    }

    // --- LOGIC TỰ ĐỘNG ĐIỀN DỮ LIỆU ---

    private void updatePetInfoFromNCC() {
        String selectedMaNCC = (String) cbMaNCC.getSelectedItem();

        // Kiểm tra placeholder
        if (selectedMaNCC == null || selectedMaNCC.equals("Chọn Mã NCC")) {
            txtGiong.setText("Giống");
            txtTenNCC.setText("Tên Nhà cung cấp");
            return;
        }

        try {
            // Dùng NhaCungCapDAO để lấy thông tin chi tiết
            NhaCungCap ncc = nccDAO.getNhaCungCapByMa(selectedMaNCC);
            
            if (ncc != null) {
                // Tự động điền Giống và Tên NCC
                txtGiong.setText(ncc.getGiongCungCap());
                txtTenNCC.setText(ncc.getTenNCC());
            } else {
                // Xử lý trường hợp không tìm thấy (dữ liệu CSDL bị lỗi)
                txtGiong.setText("Giống không xác định");
                txtTenNCC.setText("Tên NCC không xác định");
                JOptionPane.showMessageDialog(this, "Không tìm thấy thông tin Nhà cung cấp: " + selectedMaNCC, "Lỗi Dữ liệu", JOptionPane.WARNING_MESSAGE);
            }
            
        } catch (SQLException e) {
            Logger.getLogger(ThemThuCungDialog.class.getName()).log(Level.SEVERE, "Lỗi truy vấn NCC", e);
            txtGiong.setText("Lỗi CSDL");
            txtTenNCC.setText("Lỗi CSDL");
            JOptionPane.showMessageDialog(this, "Lỗi cơ sở dữ liệu khi tra cứu Nhà cung cấp.", "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- Handle Save Pet (LOGIC LƯU DỮ LIỆU) ---
    private void handleSavePet() {
        String tenThuCung = txtTenThuCung.getText().trim();
        
        // Dữ liệu mới
        String maNhaCungCap = (String) cbMaNCC.getSelectedItem();
        String giong = txtGiong.getText().trim(); 
        String tenNhaCungCap = txtTenNCC.getText().trim(); // Cần lấy tên NCC để validate
        
        Integer tuoi = (Integer) cbTuoi.getSelectedItem();
        String tinhTrang = (String) cbTinhTrang.getSelectedItem();
        String giaBanStr = txtGiaBan.getText().trim().replace(".", "").replace(",", "").replace(" VND", "");
        
        // 1. Validate input
        if (tenThuCung.isEmpty() || tenThuCung.equals("Tên thú cưng")) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập **Tên thú cưng**.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (maNhaCungCap == null || maNhaCungCap.equals("Chọn Mã NCC")) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn **Mã Nhà cung cấp**.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Validate Giống và Tên NCC (sau khi tự điền)
        if (giong.isEmpty() || giong.contains("Tự động điền") || giong.equals("Giống không xác định") || giong.equals("Lỗi CSDL")) {
            JOptionPane.showMessageDialog(this, "**Thông tin Giống** không hợp lệ. Vui lòng chọn lại Mã Nhà cung cấp.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
           if (tenNhaCungCap.isEmpty() || tenNhaCungCap.contains("Tự điền") || tenNhaCungCap.equals("Tên NCC không xác định") || tenNhaCungCap.equals("Lỗi CSDL")) {
               JOptionPane.showMessageDialog(this, "**Tên Nhà cung cấp** không hợp lệ. Vui lòng chọn lại Mã Nhà cung cấp.", "Lỗi", JOptionPane.ERROR_MESSAGE);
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

        long giaBan;
        try {
            giaBan = Long.parseLong(giaBanStr);
            if (giaBan < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "**Giá bán** không hợp lệ. Vui lòng nhập số dương.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 2. Tạo đối tượng QuanLyPET
        QuanLyPET newPet = new QuanLyPET();
        
        // Lấy MaPet mới nhất
        try {
            newPet.setMaPet(petDAO.generateNewMaPet());
        } catch (SQLException ex) {
            Logger.getLogger(ThemThuCungDialog.class.getName()).log(Level.SEVERE, "Lỗi sinh mã PET", ex);
            JOptionPane.showMessageDialog(this, "Lỗi hệ thống khi sinh mã thú cưng mới.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        newPet.setTenPet(tenThuCung);
        newPet.setGiong(giong); 
        newPet.setTuoi(tuoi);
        newPet.setMaNhaCungCap(maNhaCungCap); 
        newPet.setTenNhaCungCap(tenNhaCungCap);
        newPet.setGiaBan(giaBan);
        newPet.setTinhTrang(tinhTrang);

        // 3. Gọi DAO để thêm vào CSDL
        try {
            boolean success = petDAO.addPet(newPet);
            if (success) {
                addedSuccessfully = true;
                JOptionPane.showMessageDialog(this, "Thêm thú cưng **" + newPet.getTenPet() + "** (Mã: " + newPet.getMaPet() + ") thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                
                // ⭐️ SỬA ĐỔI: 
                // 1. Tải lại dữ liệu vào Model
                parentPanel.loadDataToTable(parentPanel.getPetDAO().getAllPets()); 
                
                // 2. KÍCH HOẠT VẼ LẠI BẢNG (Chìa khóa giải quyết lỗi cập nhật UI bị trễ)
                parentPanel.refreshTable();
                
                dispose(); 
            } else {
                JOptionPane.showMessageDialog(this, "Thêm thú cưng thất bại.", "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            Logger.getLogger(ThemThuCungDialog.class.getName()).log(Level.SEVERE, "Lỗi SQL khi thêm thú cưng", e);
            JOptionPane.showMessageDialog(this, "Lỗi cơ sở dữ liệu: " + e.getMessage(), "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // --- Helper methods for UI components ---
    private JLabel createLabel(String text, int size, Color fg, boolean bold) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        lbl.setForeground(fg);
        return lbl;
    }

    private JButton createRoundedButton(String text, Color bg, Color fg, int w, int h) {
        JButton btn = new RoundedButton(text, bg, fg);
        btn.setPreferredSize(new Dimension(w, h));
        btn.addMouseListener(new MouseAdapter() {
            private Color originalBg = bg;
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

    private JTextField createRoundedTextField(String placeholder) {
        JTextField textField = new JTextField(placeholder);
        textField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        textField.setForeground(Color.GRAY);
        textField.setBorder(new RoundedBorder(18, new Color(230, 230, 230)));
        textField.setPreferredSize(new Dimension(200, 50));

        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (textField.getText().equals(placeholder)) {
                    textField.setText("");
                    textField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (textField.getText().isEmpty() || textField.getText().equals(placeholder)) {
                    textField.setText(placeholder);
                    textField.setForeground(Color.GRAY);
                }
            }
        });
        return textField;
    }

    private JComboBox<String> createRoundedComboBox(String[] items, int width, int height) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 15));
        cb.setBackground(Color.WHITE);
        cb.setBorder(new RoundedBorder(18, new Color(230, 230, 230)));
        cb.setPreferredSize(new Dimension(width, height));
        return cb;
    }

    private JComboBox<Integer> createRoundedComboBox(Integer[] items, int width, int height) {
        JComboBox<Integer> cb = new JComboBox<>(items);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 15));
        cb.setBackground(Color.WHITE);
        cb.setBorder(new RoundedBorder(18, new Color(230, 230, 230)));
        cb.setPreferredSize(new Dimension(width, height));
        return cb;
    }

    // Renderer cho ComboBox Tuổi (xử lý giá trị null)
    private class IntegerPlaceholderRenderer extends BasicComboBoxRenderer {
        private String placeholder;
        public IntegerPlaceholderRenderer(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value == null) {
                setText(placeholder);
                setForeground(Color.GRAY);
            } else {
                setText(value.toString());
                setForeground(Color.BLACK);
            }
            return this;
        }
    }
}