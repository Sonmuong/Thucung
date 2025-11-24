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

import ui.UIHelpers; 

interface GiaoDichActionListener {
    void onDelete(String maHD);
}

public class DoanhThu extends JPanel implements GiaoDichActionListener { 
    
    // --- Thuộc tính DAO và UI ---
    private QuanLiGiaoDichDAO giaoDichDAO; 
    
    private final Color pinkDark = new Color(139, 23, 62);
    private final Color pinkMain = new Color(210, 105, 130);
    private final Color bg = new Color(250, 241, 245);
    private final Color statCardBg = new Color(255, 230, 235);
    
    private JTextField dateField1; 
    private JTextField dateField2; 
    private DefaultTableModel tableModel; 
    
    private UIHelpers.StatCard totalRevenueCard;
    private UIHelpers.StatCard totalPetsSoldCard;
    private UIHelpers.StatCard averageRevenueCard;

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
        loadInitialData();
    }
    
    private void loadInitialData() {
        try {
            List<QuanLiGiaoDich> allGiaoDich = giaoDichDAO.getAllGiaoDich();
            // Cập nhật thống kê ban đầu
            updateStatCards(allGiaoDich); 
            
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
        // Dùng UIHelpers.RoundedButton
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
        
        // Dùng createDateField()
        dateField1 = createDateField("Ngày Bắt Đầu (dd/MM/yyyy)"); 
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1.0; 
        filterPanel.add(dateField1, gbc);
        
        // Dùng createDateField()
        dateField2 = createDateField("Ngày Kết Thúc (dd/MM/yyyy)"); 
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        filterPanel.add(dateField2, gbc);

        // Nút Lọc
        JButton filterBtn = createRoundedButton("Lọc", pinkMain, Color.WHITE, 80, 40); 
        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0.0;
        filterPanel.add(filterBtn, gbc);
        
        filterBtn.addActionListener(e -> handleFilter());

        filterPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, filterPanel.getPreferredSize().height));
        
        // --- HÀNG 2: THẺ THỐNG KÊ ---
        JPanel statPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        statPanel.setOpaque(false);
        statPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        totalRevenueCard = new UIHelpers.StatCard("Tổng doanh thu", "---", statCardBg, pinkDark, pinkDark);
        totalPetsSoldCard = new UIHelpers.StatCard("Tổng số thú bán ra", "---", statCardBg, pinkDark, pinkDark);
        averageRevenueCard = new UIHelpers.StatCard("Trung bình / Hóa đơn", "---", statCardBg, pinkDark, pinkDark);
        
        statPanel.add(totalRevenueCard);
        statPanel.add(totalPetsSoldCard);
        statPanel.add(averageRevenueCard);

        container.add(filterPanel);
        container.add(statPanel);
        return container;
    }

    private JTextField createDateField(String placeholder) {
        UIHelpers.PlaceholderTextField field = new UIHelpers.PlaceholderTextField(placeholder); 
        
        field.setPreferredSize(new Dimension(150, 48)); 
        field.setFont(new Font("SansSerif", Font.PLAIN, 15));
        field.setHorizontalAlignment(SwingConstants.CENTER);
        field.setBackground(Color.WHITE);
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
        table.getColumnModel().getColumn(4).setCellRenderer(new UIHelpers.ButtonRenderer(pinkMain));
        
        JFrame parentFrame = getTopLevelFrame();
        // ⭐ SỬA: Truyền 'this' (DoanhThu, là GiaoDichActionListener) vào ButtonEditor
        table.getColumnModel().getColumn(4).setCellEditor(new DoanhThuButtonEditor(new JCheckBox(), parentFrame, pinkMain, this)); 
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
                // Kiểm tra null trước khi format
                String ngayLapStr = gd.getNgayLap() != null ? gd.getNgayLap().format(QuanLiGiaoDichDAO.DATE_FORMATTER_VN) : "N/A";
                
                String tongTienStr = formatVND(gd.getTongTien());
                
                Object[] row = {
                    gd.getMaHD(),
                    ngayLapStr,
                    soThuBanRaDemo, 
                    tongTienStr,
                    "Xóa" // Hiện tại nút chỉ là nút Xóa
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
    
    private void updateStatCards(List<QuanLiGiaoDich> giaoDichList) {
        if (giaoDichList == null || giaoDichList.isEmpty()) {
            totalRevenueCard.setValue("0 VND");
            totalPetsSoldCard.setValue("0");
            averageRevenueCard.setValue("0 VND");
            return;
        }

        double totalRevenue = 0;
        int totalPetsSold = 0;
        int soHoaDon = giaoDichList.size();
        
        int soThuBanRaMoiHoaDon = 1; 

        for (QuanLiGiaoDich gd : giaoDichList) {
            totalRevenue += gd.getTongTien();
            totalPetsSold += soThuBanRaMoiHoaDon; 
        }

        double averageRevenue = totalRevenue / soHoaDon;

        // Cập nhật giao diện bằng các thuộc tính đã lưu
        totalRevenueCard.setValue(formatVND(totalRevenue) + " VND");
        totalPetsSoldCard.setValue(String.valueOf(totalPetsSold));
        averageRevenueCard.setValue(formatVND(averageRevenue) + " VND");
    }
    
    private void handleFilter() {
        String startDate = dateField1.getText().trim();
        String endDate = dateField2.getText().trim();
        
        try {
            List<QuanLiGiaoDich> filteredGiaoDichList = giaoDichDAO.filterGiaoDichByDateRange(startDate, endDate);
            
            updateStatCards(filteredGiaoDichList); 
            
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
    
    // ⭐ 2. TRIỂN KHAI PHƯƠNG THỨC XÓA TỪ INTERFACE GiaoDichActionListener
    @Override
    public void onDelete(String maHD) {
        // Hỏi xác nhận trước khi xóa
        int confirm = JOptionPane.showConfirmDialog(
            getTopLevelFrame(),
            "Bạn có chắc chắn muốn xóa Hóa đơn " + maHD + "?\nHành động này không thể hoàn tác.",
            "Xác nhận Xóa",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Gọi DAO để xóa
                if (giaoDichDAO.deleteGiaoDich(maHD)) { 
                    JOptionPane.showMessageDialog(getTopLevelFrame(), "Xóa hóa đơn " + maHD + " thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    
                    // Tải lại dữ liệu sau khi xóa
                    handleFilter(); 
                    
                } else {
                    JOptionPane.showMessageDialog(getTopLevelFrame(), "Xóa hóa đơn " + maHD + " thất bại (Không tìm thấy hoặc lỗi hệ thống).", "Lỗi Xóa", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException e) {
                // Xử lý lỗi khóa ngoại hoặc lỗi DB khác
                String errorMessage = "Lỗi Cơ Sở Dữ Liệu khi xóa: " + e.getMessage();
                if (e.getMessage() != null && e.getMessage().contains("FOREIGN KEY")) {
                    errorMessage = "Không thể xóa hóa đơn này vì có dữ liệu liên quan (ràng buộc khóa ngoại).";
                }
                JOptionPane.showMessageDialog(getTopLevelFrame(), errorMessage, "Lỗi DB", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

// ⭐ 3. CLASS BUTTON EDITOR ĐÃ CẬP NHẬT
class DoanhThuButtonEditor extends DefaultCellEditor {
    protected JButton button; 
    private String label; 
    private boolean isPushed; 
    private JFrame parent; 
    private JTable table;
    // THÊM: Biến lưu tham chiếu đến listener
    private GiaoDichActionListener listener; 
    
    private static final Color BORDER_COLOR = new Color(255, 230, 235); 
    private static final int BORDER_RADIUS = 18; 

    // SỬA CONSTRUCTOR: Thêm GiaoDichActionListener listener
    public DoanhThuButtonEditor(JCheckBox cb, JFrame parent, Color color, GiaoDichActionListener listener){
        super(cb); 
        this.parent = parent; 
        this.listener = listener; // Lưu tham chiếu listener
        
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
            if (table != null && listener != null) {
                String maHD = (String) table.getModel().getValueAt(table.getEditingRow(), 0);
                
                // GỌI CALLBACK: Nếu nhãn là "Xóa", gọi phương thức onDelete
                if (label.equals("Xóa")) {
                    listener.onDelete(maHD);
                } 
                else {
                    // Xử lý các nút khác (ví dụ: "Xem chi tiết")
                    JOptionPane.showMessageDialog(parent,"Đã bấm nút '"+label+"' cho Hóa Đơn: "+maHD+". Mở form chi tiết hóa đơn (mô phỏng).","Thao tác",JOptionPane.INFORMATION_MESSAGE);
                }
            }
        }
        isPushed=false; return label;
    }
    @Override
    public boolean stopCellEditing(){isPushed=false; return super.stopCellEditing();}
}