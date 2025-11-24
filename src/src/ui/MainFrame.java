/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.*;

public class MainFrame extends JFrame {

    private JPanel contentPanel;
    private JPanel menuPanel;
    private String currentPanelName = "Trang chủ";

    // Màu sắc
    private static final Color PINK_DARK = new Color(230, 180, 190);
    private static final Color PINK_LIGHT = new Color(255, 235, 240);
    private static final Color TEXT_NORMAL = Color.BLACK;
    private static final Color TEXT_HOVER = Color.WHITE;
    private static final Color TEXT_ACTIVE = Color.WHITE;
    private static final Color LOGO_BG_COLOR = new Color(200, 100, 120);

    public MainFrame() {
        super.setTitle("Hệ thống Quản lý Thú Cưng");
        super.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        super.setLayout(new BorderLayout());

        createMenuBar();

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(PINK_LIGHT);
        super.add(contentPanel, BorderLayout.CENTER);

        // Bắt đầu ứng dụng bằng cách hiển thị Trang chủ (để ẩn menu)
        showPanel("Trang chủ");

        super.setSize(1200, 750);
        super.setLocationRelativeTo(null);
    }

    private String getCurrentPanelName() {
        return currentPanelName;
    }

    private void createMenuBar() {
        menuPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 15));
        menuPanel.setBackground(PINK_DARK);

        // --- LOGIC TẢI ẢNH LOGO (Vị trí: /resources/Logo.png) ---
        BufferedImage originalImage = null;
        String path = "/resources/Logo.png";

        try {
            java.net.URL imgURL = getClass().getResource(path);

            if (imgURL != null) {
                originalImage = ImageIO.read(imgURL);
            } else {
                System.err.println("Không tìm thấy file ảnh: " + path + ". Dùng biểu tượng mặc định.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        JButton logoButton;

        // Cấu hình Kích thước Logo
        final int ICON_SIZE = 98;
        final int BUTTON_SIZE = 60;

        if (originalImage != null) {
            // Tái kích thước ảnh
            Image scaledImg = originalImage.getScaledInstance(ICON_SIZE, ICON_SIZE, Image.SCALE_SMOOTH);
            ImageIcon scaledIcon = new ImageIcon(scaledImg);

            // SỬ DỤNG CircularButton VÀ MÀU NỀN
            logoButton = new CircularButton(scaledIcon, PINK_DARK);

            // Thiết lập kích thước nút
            logoButton.setPreferredSize(new Dimension(BUTTON_SIZE, BUTTON_SIZE));
            logoButton.setText(null);

        } else {
            // Fallback: Sử dụng text "🐾" nếu không tìm thấy ảnh
            logoButton = new JButton("🐾");
            logoButton.setFont(new Font("Arial", Font.BOLD, 24));
            logoButton.setBackground(PINK_DARK);
            logoButton.setOpaque(true);
            logoButton.setBorderPainted(false);
            logoButton.setPreferredSize(new Dimension(50, 50));
        }

        // --- CẤU HÌNH NÚT LOGO ---
        // Nút logo đã có chức năng quay về Trang chủ.
        logoButton.setForeground(Color.WHITE);

        // Gán sự kiện cho nút logo: Chuyển về Trang chủ
        logoButton.addActionListener(e -> showPanel("Trang chủ"));
        menuPanel.add(logoButton);

        // --- TẠO CÁC NÚT MENU CHỨC NĂNG ---
        String[] menuItems = {"Quản lí thú cưng", "Quản lí giao dịch", "Nhà cung cấp", "Doanh thu"};

        for (String item : menuItems) {
            JButton btn = new JButton(item);
            btn.setFont(new Font("Arial", Font.BOLD, 18));
            btn.setBackground(PINK_DARK);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);

            btn.setForeground(TEXT_NORMAL);

            if (item.equals(currentPanelName)) {
                btn.setForeground(TEXT_ACTIVE);
            }

            // Hiệu ứng Hover
            btn.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    btn.setForeground(TEXT_HOVER);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (btn.getText().equals(getCurrentPanelName())) {
                        btn.setForeground(TEXT_ACTIVE);
                    } else {
                        btn.setForeground(TEXT_NORMAL);
                    }
                }
            });

            btn.addActionListener(e -> showPanel(item));
            menuPanel.add(btn);
        }

        super.add(menuPanel, BorderLayout.NORTH);
    }
// --- Phương thức showPanel, updateMenuColors và createPlaceholderPanel không thay đổi ---

    public void showPanel(String panelName) {
        contentPanel.removeAll();

        currentPanelName = panelName;

        // --- LOGIC ẨN/HIỆN THANH MENU ---
        if (menuPanel != null) {
            if (panelName.equals("Trang chủ")) {
                // Ẩn thanh menu khi ở trang chủ
                if (menuPanel.isVisible()) {
                    super.remove(menuPanel);
                    menuPanel.setVisible(false);
                }
            } else {
                // Hiện thanh menu cho các trang chức năng khác
                if (!menuPanel.isVisible()) {
                    // Cần phải add lại vào JFrame trước khi hiển thị
                    super.add(menuPanel, BorderLayout.NORTH);
                    menuPanel.setVisible(true);
                }
            }
        }
        // ---------------------------------

        JPanel newPanel = null;

        switch (panelName) {
            case "Trang chủ":
                // Giả sử bạn có class Trangchu
                newPanel = new Trangchu();
                break;

            case "Quản lí giao dịch":
                // Giả sử bạn có class GiaoDich
                newPanel = new ui.GiaoDich();
                break;
            case "Quản lí thú cưng":
                newPanel = new QuanLyThuCung();
                break;
            case "Nhà cung cấp":
                newPanel = new NCC();
                break;
            case "Doanh thu":
                newPanel = new DoanhThu();
                break;

            default:
                newPanel = createPlaceholderPanel("Chọn một chức năng");
                break;
        }

        // Đảm bảo newPanel không null
        if (newPanel != null) {
            contentPanel.add(newPanel, BorderLayout.CENTER);
        } else {
            contentPanel.add(createPlaceholderPanel("Lỗi tải trang: " + panelName), BorderLayout.CENTER);
        }

        // Chỉ cập nhật màu menu nếu menu đang hiển thị
        if (menuPanel != null && menuPanel.isVisible()) {
            updateMenuColors(panelName);
        }

        contentPanel.revalidate();
        contentPanel.repaint();
        super.revalidate();
        super.repaint();
    }

    private void updateMenuColors(String activePanelName) {
        // Chỉ duyệt qua các nút menu, bỏ qua nút logo
        for (Component comp : menuPanel.getComponents()) {
            if (comp instanceof JButton btn) {
                // Nút logo không có text, các nút menu có text
                if (btn.getText() == null || btn.getText().isEmpty()) {
                    continue;
                }

                if (btn.getText().equals(activePanelName)) {
                    btn.setForeground(TEXT_ACTIVE);
                } else {
                    btn.setForeground(TEXT_NORMAL);
                }
            }
        }
    }

    private JPanel createPlaceholderPanel(String title) {
        JPanel panel = new JPanel(new GridBagLayout());
        JLabel label = new JLabel("--- Trang " + title + " sẽ được tạo ở đây ---", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.ITALIC, 20));
        panel.setBackground(PINK_LIGHT);
        panel.add(label);
        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}

// ----------------------------------------------------------------------------------
// ---------- LỚP TÙY CHỈNH CHO NÚT HÌNH TRÒN (ĐÃ FIX) ----------
// ----------------------------------------------------------------------------------
class CircularButton extends JButton {

    private Color backgroundColor;

    // Constructor để thiết lập Icon và Màu nền
    public CircularButton(Icon icon, Color bgColor) {
        super(icon);
        this.backgroundColor = bgColor;
        setOpaque(false); // Quan trọng: Tắt chế độ vẽ nền mặc định của Swing
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Tính toán kích thước và vị trí để vẽ hình tròn
        int diameter = Math.min(getWidth(), getHeight());
        int x = (getWidth() - diameter) / 2;
        int y = (getHeight() - diameter) / 2;

        // VẼ NỀN HÌNH TRÒN
        g2.setColor(backgroundColor);
        g2.fillOval(x, y, diameter, diameter);

        // VẼ ICON LÊN TRÊN HÌNH TRÒN (Tự vẽ Icon)
        if (getIcon() != null) {
            Icon icon = getIcon();
            // Tính toán vị trí để icon nằm giữa hình tròn
            int iconX = x + (diameter - icon.getIconWidth()) / 2;
            int iconY = y + (diameter - icon.getIconHeight()) / 2;
            icon.paintIcon(this, g2, iconX, iconY);
        }

        // Không gọi super.paintComponent(g2)
        g2.dispose();
    }

    // Đảm bảo sự kiện click chỉ kích hoạt trong khu vực hình tròn
    @Override
    public boolean contains(int x, int y) {
        int diameter = Math.min(getWidth(), getHeight());
        int radius = diameter / 2;
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;

        // Công thức tính khoảng cách
        return (Math.pow(x - centerX, 2) + Math.pow(y - centerY, 2)) <= Math.pow(radius, 2);
    }
}
