/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.*;

public class Trangchu extends JPanel {

    private static final Color PINK_LIGHT = new Color(255, 235, 240);
    private static final Color BUTTON_COLOR = new Color(220, 130, 150);
    private static final Color TEXT_COLOR = new Color(220, 130, 150);

    public Trangchu() {
        super.setLayout(new GridBagLayout());
        super.setBackground(PINK_LIGHT);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(PINK_LIGHT);

        // --- LOGIC TẢI ẢNH LOGO CHO TRANG CHỦ ---
        BufferedImage logoImage = null;
        // Đường dẫn mới: /ui.logo/Logo.png (Vì ui.logo nằm ở gốc Source Packages)
        String imagePath = "/resources/Logo.png";

        try {
            java.net.URL imgURL = getClass().getResource(imagePath);
            if (imgURL != null) {
                logoImage = ImageIO.read(imgURL);
            } else {
                System.err.println("Không tìm thấy file ảnh logo cho Trang Chủ tại: " + imagePath);
            }
        } catch (IOException e) {
            System.err.println("Lỗi đọc file ảnh logo cho Trang Chủ.");
            e.printStackTrace();
        }

        JLabel logoLabel;
        if (logoImage != null) {
            // Tái kích thước ảnh về 100x100 pixel
            Image scaledImg = logoImage.getScaledInstance(200, 200, Image.SCALE_SMOOTH);
            ImageIcon scaledIcon = new ImageIcon(scaledImg);
            logoLabel = new JLabel(scaledIcon);
        } else {
            // Fallback: Sử dụng text "🐾"
            logoLabel = new JLabel("🐾");
            logoLabel.setFont(new Font("Arial", Font.BOLD, 100));
            logoLabel.setForeground(TEXT_COLOR);
            System.err.println("Không thể tải logo cho Trang Chủ, sử dụng biểu tượng mặc định.");
        }

        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(logoLabel);
        content.add(Box.createVerticalStrut(20));

        // 2. Tiêu đề Chào mừng
        JLabel welcomeLabel = new JLabel("Welcome to MLVPET ^^");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 50));
        welcomeLabel.setForeground(TEXT_COLOR);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(welcomeLabel);
        content.add(Box.createVerticalStrut(40));

        // 3. Nút "Tiếp tục"
        JButton continueButton = new JButton("Tiếp tục");
        continueButton.setFont(new Font("Arial", Font.BOLD, 18));
        continueButton.setBackground(BUTTON_COLOR);
        continueButton.setForeground(Color.WHITE);
        continueButton.setPreferredSize(new Dimension(200, 50));
        continueButton.setBorderPainted(false);
        continueButton.setFocusPainted(false);
        continueButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Sự kiện chuyển đến trang Quản lí thú cưng
        continueButton.addActionListener(e -> {
            Window w = SwingUtilities.getWindowAncestor(this);
            if (w instanceof MainFrame mainFrame) {
                mainFrame.showPanel("Quản lí thú cưng");
            }
        });
        content.add(continueButton);

        super.add(content);
    }
}
