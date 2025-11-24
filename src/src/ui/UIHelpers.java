// ⭐ THAY THẾ lớp ButtonEditorGiaoDich trong UIHelpers.java

public static class ButtonEditorGiaoDich extends DefaultCellEditor {

    protected JButton button;
    private String label;
    private boolean isPushed;
    private JTable table;
    private ui.GiaoDich giaoDichPanel; 
    private final int BORDER_RADIUS = 10;
    private final Color normalBg;
    private final Color hoverBg;
    private static final Color BORDER_COLOR = new Color(255, 230, 235); 

    public ButtonEditorGiaoDich(JCheckBox cb, Color normalColor, Color hoverColor, JTable table, ui.GiaoDich giaoDichPanel) {
        super(cb);
        this.table = table;
        this.giaoDichPanel = giaoDichPanel;
        this.normalBg = normalColor;
        this.hoverBg = hoverColor;

        button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), BORDER_RADIUS, BORDER_RADIUS));
                
                g2.setColor(BORDER_COLOR); 
                g2.setStroke(new BasicStroke(2)); 
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, BORDER_RADIUS, BORDER_RADIUS));
                
                g2.dispose();
                super.paintComponent(g); 
            }
            
            @Override
            public void updateUI() {
                super.updateUI();
                setUI(new BasicButtonUI());
            }
        };
        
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

        button.setOpaque(false);
        button.setBorder(new EmptyBorder(0, 0, 0, 0));
        button.setPreferredSize(new Dimension(70, 32));
        button.setBackground(normalBg);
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
        button.setBackground(normalBg);
        isPushed = true;
        return button;
    }

    @Override
    public Object getCellEditorValue() {
        if (isPushed) {
            Component dialogParent = table.getTopLevelAncestor();
            int selectedRow = table.getEditingRow();
            String maHD = (String) table.getModel().getValueAt(selectedRow, 0);

            // ⭐ MỞ DIALOG SỬA GIAO DỊCH
            if (dialogParent instanceof JFrame) {
                JFrame parentFrame = (JFrame) dialogParent;
                ui.SuaGiaoDichDialog dialog = new ui.SuaGiaoDichDialog(parentFrame, giaoDichPanel, maHD);
                dialog.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(dialogParent,
                    "Không thể mở dialog sửa giao dịch.",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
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