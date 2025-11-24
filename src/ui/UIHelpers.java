package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.event.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.border.EmptyBorder;
import model.QuanLiGiaoDich; 
import java.util.List; 
// *** GIẢ ĐỊNH ui.GiaoDich CÓ TỒN TẠI VÀ LÀ CLASS THẬT SỰ CẦN THAM CHIẾU ***

public class UIHelpers {
    
    // Màu sắc chung
    private static final Color PINK_DARK = new Color(139, 23, 62); // Màu chữ hồng đậm
    private static final Color PINK_LIGHT_BG = new Color(255, 230, 235); // Màu nền/khung hồng nhạt
    
    // --- 1. RoundedPanel: Panel bo góc ---
    public static class RoundedPanel extends JPanel {
        private int cornerRadius;
        private Color bgColor;

        public RoundedPanel(int radius, Color bgColor) {
            super();
            this.cornerRadius = radius;
            this.bgColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius));
            
            g2.dispose();
            super.paintComponent(g);
        }
    }
    
    // --- 2. RoundedBorder: Border bo góc ---
    public static class RoundedBorder extends AbstractBorder {
        private int radius;
        private Color color;

        public RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.draw(new RoundRectangle2D.Float(x, y, width - 1, height - 1, radius, radius));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(this.radius / 2 + 2, this.radius / 2 + 2, this.radius / 2 + 2, this.radius / 2 + 2);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.left = insets.right = insets.bottom = insets.top = this.radius / 2 + 2;
            return insets;
        }
    }
    
    // --- 3. StatusRenderer: Custom Cell Renderer cho cột Trạng Thái ---
    public static class StatusRenderer extends DefaultTableCellRenderer {
        private final Border statusBorder;
        private final JPanel panel;
        private final GridBagConstraints gbc;
        private final JPanel wrapper;
        
        private static final int OUTSIDE_PADDING = 5;
        private static final Dimension FIXED_LABEL_SIZE = new Dimension(120, 25); 

        public StatusRenderer() {
            panel = new JPanel(new BorderLayout());
            panel.setOpaque(true);
            panel.setBackground(PINK_LIGHT_BG);
            panel.setForeground(PINK_DARK);
            panel.setFont(getFont().deriveFont(Font.BOLD, 12f));
            
            statusBorder = new RoundedBorder(10, PINK_LIGHT_BG.darker());
            panel.setBorder(statusBorder);

            wrapper = new JPanel(new GridBagLayout());
            wrapper.setOpaque(true);
            wrapper.setBorder(new EmptyBorder(OUTSIDE_PADDING, OUTSIDE_PADDING, OUTSIDE_PADDING, OUTSIDE_PADDING));
            
            gbc = new GridBagConstraints();
            gbc.insets = new Insets(0, 0, 0, 0);
            gbc.fill = GridBagConstraints.NONE;
            gbc.anchor = GridBagConstraints.CENTER;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String status = (value != null) ? value.toString() : "";
            
            JLabel statusLabel = new JLabel(status, SwingConstants.CENTER);
            statusLabel.setForeground(PINK_DARK);
            statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD, 12f));
            
            panel.removeAll();
            statusLabel.setBorder(new EmptyBorder(4, 8, 4, 8)); 
            
            statusLabel.setPreferredSize(FIXED_LABEL_SIZE);
            statusLabel.setMinimumSize(FIXED_LABEL_SIZE);
            
            panel.add(statusLabel, BorderLayout.CENTER);
            panel.revalidate();
            panel.repaint();

            panel.setPreferredSize(null);
            panel.setMinimumSize(null);
            panel.setMaximumSize(null);

            wrapper.removeAll();
            wrapper.add(panel, gbc);
            
            if (isSelected) {
                wrapper.setBackground(table.getSelectionBackground());
                panel.setBackground(PINK_LIGHT_BG);
            } else {
                wrapper.setBackground(table.getBackground());
            }
            
            return wrapper;
        }
    }

    // --- 4. RoundedButton: Nút bấm bo góc có hiệu ứng Hover tùy chỉnh ---
    public static class RoundedButton extends JButton {
        private Color normalBg;
        private Color normalFg;
        private Color hoverBg;
        private Color hoverFg;
        private final int BORDER_RADIUS = 15;

        public RoundedButton(String text, Color bg, Color fg, Color hoverBg, Color hoverFg) {
            super(text);
            this.normalBg = bg;
            this.normalFg = fg;
            this.hoverBg = hoverBg;
            this.hoverFg = hoverFg;
            
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            
            setBackground(normalBg);
            setForeground(normalFg);
            setFont(getFont().deriveFont(Font.BOLD, 15f));
            
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setBackground(hoverBg);
                    setForeground(hoverFg);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setBackground(normalBg);
                    setForeground(normalFg);
                }
            });
        }
        
        public RoundedButton(String text, Color bg, Color fg) {
            this(text, bg, fg, bg.brighter(), fg); 
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, BORDER_RADIUS, BORDER_RADIUS));
            
            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        protected void paintBorder(Graphics g) {
            // Không vẽ border mặc định
        }
    }
    
    // --- 5. ButtonRenderer: Renderer cho cột nút "Sửa/Xem" ---
    public static class ButtonRenderer extends JButton implements TableCellRenderer {
        private final int BORDER_RADIUS = 10;
        private int hoveredRow = -1;
        private int hoveredCol = -1;
        private Color hoverColor;
        private Color normalColor;
        private static final Color BORDER_COLOR = new Color(255, 230, 235); 
    
        public ButtonRenderer(Color normalColor) {
            this.normalColor = normalColor;
            this.hoverColor = normalColor.darker(); 
            
            setOpaque(false);
            setFont(getFont().deriveFont(Font.BOLD, 14f));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setPreferredSize(new Dimension(70, 32));
        }

        public ButtonRenderer(Color normalColor, Color hoverColor) {
            this(normalColor);
            this.hoverColor = hoverColor;
        }

        public void setHoveredCell(int row, int col, Color hoverColor) {
            this.hoveredRow = row;
            this.hoveredCol = col;
            this.hoverColor = hoverColor;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            
            if (row == hoveredRow && column == hoveredCol) {
                setBackground(hoverColor);
            } else if (isSelected) {
                setBackground(normalColor); 
            } else {
                setBackground(normalColor);
            }

            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, BORDER_RADIUS, BORDER_RADIUS));
            
            // Vẽ viền (tham khảo từ code DoanhThu.java gốc)
            g2.setColor(BORDER_COLOR); 
            g2.setStroke(new BasicStroke(2)); 
            g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, BORDER_RADIUS, BORDER_RADIUS));
            
            // Vẽ chữ
            g2.setColor(getForeground());
            FontMetrics fm = g2.getFontMetrics();
            String text = getText();
            int x = (getWidth() - fm.stringWidth(text)) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(text, x, y);

            g2.dispose();
        }
    }
    
    // --- 6. ButtonEditorGiaoDich: Cell Editor cho cột nút "Sửa" ---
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
                    
                    // Vẽ viền (thêm vào)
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

                JOptionPane.showMessageDialog(dialogParent,
                             "Chức năng SỬA cho mã HĐ: " + maHD + " hiện đang được phát triển.",
                             "Chức Năng Chưa Hoàn Thiện", JOptionPane.INFORMATION_MESSAGE);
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
    
    // --- 7. PlaceholderTextField: TextField có gợi ý ---
    public static class PlaceholderTextField extends JTextField {
        private String placeholder;
        private Color placeholderColor = Color.GRAY; 
        private Color normalTextColor = Color.BLACK;

        public PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
            // ⭐ SỬA LỖI: Bỏ super. trong constructor và sử dụng các phương thức kế thừa
            setText(placeholder);
            setForeground(placeholderColor);
            
            this.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    // ⭐ SỬA LỖI: Gọi getText() để kiểm tra giá trị hiện tại (đã được getText() override để loại bỏ placeholder)
                    if (PlaceholderTextField.super.getText().equals(placeholder)) {
                        PlaceholderTextField.super.setText("");
                        PlaceholderTextField.super.setForeground(normalTextColor);
                    }
                }
                @Override
                public void focusLost(FocusEvent e) {
                    // ⭐ SỬA LỖI: Bỏ super. và sử dụng getText() đã được override.
                    if (getText().isEmpty()) {
                        PlaceholderTextField.super.setText(placeholder);
                        PlaceholderTextField.super.setForeground(placeholderColor); 
                    }
                }
            });
        }
        
        // Override getText() để trả về chuỗi rỗng nếu đang hiển thị placeholder
        @Override
        public String getText() {
            // GIỮ NGUYÊN: Dùng super.getText() để lấy text gốc của JTextField
            String text = super.getText(); 
            if (text.equals(placeholder)) {
                return ""; // Quan trọng: Trả về rỗng khi đang là gợi ý
            }
            return text;
        }
        
        // Override setText() để luôn thiết lập màu chữ bình thường trừ khi nó là placeholder
        @Override
        public void setText(String t) {
            if (t != null && !t.equals(placeholder)) {
                super.setForeground(normalTextColor);
            }
            super.setText(t);
        }
        
        // Thêm logic để theo dõi màu chữ bình thường (nếu cần)
        @Override
        public void setForeground(Color fg) {
            if (!fg.equals(placeholderColor)) {
                this.normalTextColor = fg;
            }
            super.setForeground(fg);
        }
    }
    // =========================================================================
    // ⭐ Lớp StatCard
    // =========================================================================
    public static class StatCard extends RoundedPanel {
        public StatCard(String title, String value, Color bg, Color titleColor, Color valueColor) {
            super(15, bg);
            setLayout(new BorderLayout(0, 5));
            setPreferredSize(new Dimension(280, 100));
            setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            JLabel titleLabel = new JLabel(title, SwingConstants.LEFT);
            titleLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
            titleLabel.setForeground(titleColor);

            JLabel valueLabel = new JLabel(value, SwingConstants.LEFT);
            valueLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
            valueLabel.setForeground(valueColor);
            
            JPanel content = new JPanel(new GridLayout(2, 1));
            content.setOpaque(false);
            content.add(titleLabel);
            content.add(valueLabel);

            add(content, BorderLayout.CENTER);
        }
    }
}