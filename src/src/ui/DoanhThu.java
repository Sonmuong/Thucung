package ui;

import dao.QuanLiGiaoDichDAO; 
import model.QuanLiGiaoDich;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.sql.SQLException;
// =========================================================================
// ⭐ ĐÃ THÊM: Import UIHelpers để sử dụng các thành phần tùy chỉnh
// =========================================================================
import ui.UIHelpers; 

public class DoanhThu extends JPanel { 
    
    // --- Thuộc tính DAO và UI ---
    private QuanLiGiaoDichDAO giaoDichDAO; 
    
    private final Color pinkDark = new Color(139, 23, 62);
    private final Color pinkMain = new Color(210, 105, 130);
    private final Color bg = new Color(250, 241, 245);
    private final Color statCardBg = new Color(255, 230, 235);
    
    // Đã thay đổi kiểu dữ liệu thành JTextField để dễ dàng thao tác với text
    private JTextField dateField1; 
    private JTextField dateField2; 
    private DefaultTableModel tableModel; 
    
    public DoanhThu() {
        giaoDichDAO = new QuanLiGiaoDichDAO(); 
        
        super.setLayout(new BorderLayout());
        super.setBackground(bg); 

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));

        center.add(createTitle());
        center.add(Box.createRigidArea(new Dimension(0, 16)));
        center.add(createFilterAndStatPanel());
        center.add(Box.createRigidArea(new Dimension(0, 20)));
        center.add(createTablePanel());

        super.add(center, BorderLayout.CENTER);
        
        // Tải dữ liệu ban đầu
        try {
            List<QuanLiGiaoDich> allGiaoDich = giaoDichDAO.getAllGiaoDich();
            loadDataToTable(convertGiaoDichToTableData(allGiaoDich));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu ban đầu: " + e.getMessage(), "Lỗi DB", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private JFrame getTopLevelFrame() {
        return (JFrame) SwingUtilities.getWindowAncestor(this);
    }
    
    private JLabel createTitle() {
        JLabel title = createLabel("DOANH THU", 26, pinkDark, true);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        return title;
    }

    private JLabel createLabel(String text, int size, Color fg, boolean bold) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        lbl.setForeground(fg);
        return lbl;
    }
    
    private JButton createRoundedButton(String text, Color bg, Color fg, int w, int h) {
        // ⭐ SỬA: Dùng UIHelpers.RoundedButton
        JButton btn = new UIHelpers.RoundedButton(text, bg, fg); 
        btn.setPreferredSize(new Dimension(w, h));
        return btn;
    }

    private JPanel createFilterAndStatPanel() {
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setOpaque(false);
        container.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- HÀNG 1: LỌC THEO NGÀY ---
        JPanel filterPanel = new JPanel(new GridBagLayout());
        filterPanel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 10, 0, 10);
        
        // ⭐ SỬA: Dùng createDateField()
        dateField1 = createDateField("Ngày Bắt Đầu (dd/MM/yyyy)"); 
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1.0; 
        filterPanel.add(dateField1, gbc);
        
        // ⭐ SỬA: Dùng createDateField()
        dateField2 = createDateField("Ngày Kết Thúc (dd/MM/yyyy)"); 
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        filterPanel.add(dateField2, gbc);

        // Nút Lọc
        JButton filterBtn = createRoundedButton("Lọc", pinkMain, Color.WHITE, 80, 40); 
        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0.0;
        filterPanel.add(filterBtn, gbc);
        
        filterBtn.addActionListener(e -> handleFilter());

        filterPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, filterPanel.getPreferredSize().height));
        
        // --- HÀNG 2: THẺ THỐNG KÊ (Dữ liệu mẫu) ---
        JPanel statPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        statPanel.setOpaque(false);
        statPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        // ⭐ SỬA: Dùng UIHelpers.StatCard
        // Lưu ý: Tôi giả định StatCard của bạn cũng đã được chuyển vào UIHelpers.java
        statPanel.add(new UIHelpers.StatCard("Tổng doanh thu", "---", statCardBg, pinkDark, pinkDark));
        statPanel.add(new UIHelpers.StatCard("Tổng số thú bán ra", "---", statCardBg, pinkDark, pinkDark));
        statPanel.add(new UIHelpers.StatCard("Trung bình / Hóa đơn", "---", statCardBg, pinkDark, pinkDark));

        container.add(filterPanel);
        container.add(statPanel);
        return container;
    }

    /** * PHƯƠNG THỨC ĐƯỢC CẬP NHẬT: 
     * - Sử dụng UIHelpers.PlaceholderTextField để thêm gợi ý.
     * - Tăng chiều cao lên 48px.
     */
    private JTextField createDateField(String placeholder) {
        // ⭐ SỬA: Thay thế PlaceholderTextField bằng UIHelpers.PlaceholderTextField
        UIHelpers.PlaceholderTextField field = new UIHelpers.PlaceholderTextField(placeholder); 
        
        // Tăng chiều cao (48px)
        field.setPreferredSize(new Dimension(150, 48)); 
        field.setFont(new Font("SansSerif", Font.PLAIN, 15));
        field.setHorizontalAlignment(SwingConstants.CENTER);
        field.setBackground(Color.WHITE);
        // ⭐ SỬA: Dùng UIHelpers.RoundedBorder
        field.setBorder(new UIHelpers.RoundedBorder(18, new Color(230, 230, 230)));
        return field;
    }

    private JPanel createTablePanel() {
        String[] cols = {"Mã HĐ","Ngày Lập","Số thú bán ra","Tổng tiền (VND)","Thao tác"};
        
        tableModel = new DefaultTableModel(new Object[][]{}, cols) {
            public boolean isCellEditable(int row, int col) { return col==4; }  
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(48);
        table.setFont(new Font("SansSerif", Font.PLAIN, 15));
        table.setShowGrid(true);
        table.setGridColor(new Color(240,240,240));
        table.setFillsViewportHeight(true);
        table.setBackground(new Color(255,250,252));

        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD,15));
        table.getTableHeader().setBackground(new Color(255,240,245));
        table.getTableHeader().setForeground(pinkDark.darker());
        table.getTableHeader().setPreferredSize(new Dimension(0,40));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer); 
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer); 
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer); 
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer); 

        // Cột Thao tác
        // ⭐ SỬA: Dùng UIHelpers.ButtonRenderer
        table.getColumnModel().getColumn(4).setCellRenderer(new UIHelpers.ButtonRenderer(pinkMain));
        
        JFrame parentFrame = getTopLevelFrame();
        // ⭐ SỬA: Dùng UIHelpers.ButtonEditorGiaoDich (được tạo ra trong UIHelpers)
        // Lưu ý: Cần truyền tham chiếu của DoanhThu (this) nếu editor cần tương tác với panel cha.
        // Tuy nhiên, vì DoanhThuButtonEditor gốc không cần tham chiếu của DoanhThu, tôi dùng lại cấu trúc cũ.
        table.getColumnModel().getColumn(4).setCellEditor(new DoanhThuButtonEditor(new JCheckBox(), parentFrame, pinkMain)); 
        table.getColumnModel().getColumn(4).setPreferredWidth(80);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(230,230,230),1));
        scroll.setPreferredSize(new Dimension(1050,380));
        scroll.getViewport().setBackground(new Color(255,250,252));

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.add(scroll);
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        return panel;
    }

    private String formatVND(double n) {
        return NumberFormat.getInstance(new Locale("vi","VN")).format((long)n);
    }
    
    private List<Object[]> convertGiaoDichToTableData(List<QuanLiGiaoDich> giaoDichList) {
        List<Object[]> data = new ArrayList<>();
        int soThuBanRaDemo = 1; 

        if (giaoDichList != null) {
            for (QuanLiGiaoDich gd : giaoDichList) {
                String ngayLapStr = gd.getNgayLap() != null ? gd.getNgayLap().format(QuanLiGiaoDichDAO.DATE_FORMATTER_VN) : "N/A";
                
                String tongTienStr = formatVND(gd.getTongTien());
                
                Object[] row = {
                    gd.getMaHD(),
                    ngayLapStr,
                    soThuBanRaDemo, 
                    tongTienStr,
                    "Xem"
                };
                data.add(row);
            }
        }
        return data;
    }
    
    public void loadDataToTable(List<Object[]> tableData) {
        tableModel.setRowCount(0); 
        if (tableData != null) {
            for (Object[] row : tableData) {
                tableModel.addRow(row);
            }
        }
    }
    
    private void handleFilter() {
        String startDate = dateField1.getText().trim();
        String endDate = dateField2.getText().trim();
        
        // getText() của UIHelpers.PlaceholderTextField đã được sửa để trả về rỗng nếu là placeholder
        // nên logic này đã hoạt động chính xác.

        try {
            List<QuanLiGiaoDich> filteredGiaoDichList = giaoDichDAO.filterGiaoDichByDateRange(startDate, endDate);
            
            List<Object[]> dataForTable = convertGiaoDichToTableData(filteredGiaoDichList);
            loadDataToTable(dataForTable);
            
            // Hiển thị thông báo kết quả
            int count = filteredGiaoDichList != null ? filteredGiaoDichList.size() : 0;
            JFrame parentFrame = getTopLevelFrame();
            
            String dateInfo = (startDate.isEmpty() && endDate.isEmpty()) 
                            ? "tất cả các ngày" 
                            : "từ " + startDate + " đến " + endDate;
                            
            if (parentFrame != null) {
                     JOptionPane.showMessageDialog(
                        parentFrame, 
                        "Đã lọc thành công. Tìm thấy " + count + " hóa đơn " + dateInfo + ".", 
                        "Lọc Doanh Thu", 
                        JOptionPane.INFORMATION_MESSAGE
                    );
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(getTopLevelFrame(), "Lỗi khi lọc dữ liệu: " + e.getMessage(), "Lỗi Cơ Sở Dữ Liệu", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// =========================================================================
// ⭐ ĐÃ GIỮ LẠI DoanhThuButtonEditor (Không chuyển sang UIHelpers để tránh lỗi tham chiếu)
//    LƯU Ý: Nếu bạn muốn sử dụng lại lớp này ở nơi khác, hãy chuyển nó sang UIHelpers
//    và đổi tên thành ButtonEditorDoanhThu chẳng hạn, và sửa lại tham chiếu ở trên.
//    Hiện tại, tôi giữ lại đây vì nó là lớp cụ thể liên quan đến table của DoanhThu
// =========================================================================

class DoanhThuButtonEditor extends DefaultCellEditor {
    protected JButton button; private String label; private boolean isPushed; private JFrame parent; private JTable table;
    private static final Color BORDER_COLOR = new Color(255, 230, 235); 
    private static final int BORDER_RADIUS = 18; 

    public DoanhThuButtonEditor(JCheckBox cb, JFrame parent, Color color){
        super(cb); 
        this.parent=parent; 
        
        button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setColor(getBackground()); 
                g2.fillRoundRect(0,0,getWidth(),getHeight(),BORDER_RADIUS,BORDER_RADIUS);
                
                g2.setColor(BORDER_COLOR); 
                g2.setStroke(new BasicStroke(2)); 
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, BORDER_RADIUS, BORDER_RADIUS);
                
                super.paintComponent(g2); 
                g2.dispose();
            }
        };
        
        button.setOpaque(true); 
        button.setBorder(new EmptyBorder(8,10,8,10)); 
        button.setPreferredSize(new Dimension(70,32));
        button.setBackground(color); 
        button.setForeground(Color.WHITE); 
        button.setFocusPainted(false); 
        button.setFont(new Font("SansSerif",Font.BOLD,14));
        button.addActionListener(e -> fireEditingStopped());
    }
    
    @Override
    public Component getTableCellEditorComponent(JTable table,Object value,boolean isSelected,int row,int column){
        this.table = table;
        label = (value==null?"":value.toString()); button.setText(label); isPushed=true; return button;
    }
    
    @Override
    public Object getCellEditorValue(){
        if(isPushed){
            if (table != null && parent != null) {
                String maHD = (String) table.getModel().getValueAt(table.getEditingRow(), 0);
                JOptionPane.showMessageDialog(parent,"Đã bấm nút '"+label+"' cho Hóa Đơn: "+maHD+". Mở form chi tiết hóa đơn (mô phỏng).","Thao tác",JOptionPane.INFORMATION_MESSAGE);
            }
        }
        isPushed=false; return label;
    }
    @Override
    public boolean stopCellEditing(){isPushed=false; return super.stopCellEditing();}
}

// =========================================================================
// ⭐ ĐÃ XÓA TOÀN BỘ CÁC LỚP BÊN DƯỚI (PlaceholderTextField, RoundedPanel, RoundedButton, 
// RoundedBorder, StatCard, ButtonRenderer) VÌ CHÚNG ĐÃ ĐƯỢC CHUYỂN SANG UIHelpers.java
// =========================================================================