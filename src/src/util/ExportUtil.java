package util;

import model.QuanLyPET;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Tiện ích xuất dữ liệu ra file CSV/Excel
 */
public class ExportUtil {
    
    /**
     * Xuất danh sách thú cưng đã bán ra file CSV
     * @param soldPets Danh sách thú đã bán
     * @param parentComponent Component cha để hiển thị dialog
     */
    public static void exportSoldPetsToCSV(List<QuanLyPET> soldPets, java.awt.Component parentComponent) {
        
        if (soldPets == null || soldPets.isEmpty()) {
            JOptionPane.showMessageDialog(parentComponent, 
                "Không có dữ liệu thú cưng đã bán để xuất!", 
                "Thông báo", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Tạo file chooser
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Lưu danh sách thú đã bán");
        
        // Đặt tên file mặc định
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String defaultFileName = "ThuCung_DaBan_" + timestamp + ".csv";
        fileChooser.setSelectedFile(new File(defaultFileName));
        
        // Filter chỉ cho phép file CSV
        FileNameExtensionFilter filter = new FileNameExtensionFilter("CSV Files (*.csv)", "csv");
        fileChooser.setFileFilter(filter);
        
        // Hiển thị dialog
        int userSelection = fileChooser.showSaveDialog(parentComponent);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            
            // Đảm bảo file có đuôi .csv
            if (!fileToSave.getName().toLowerCase().endsWith(".csv")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".csv");
            }
            
            try {
                writeCSV(soldPets, fileToSave);
                
                // Thông báo thành công
                int openFile = JOptionPane.showConfirmDialog(
                    parentComponent,
                    "Xuất file thành công!\nĐường dẫn: " + fileToSave.getAbsolutePath() + 
                    "\n\nBạn có muốn mở file ngay không?",
                    "Thành công",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE
                );
                
                if (openFile == JOptionPane.YES_OPTION) {
                    openFile(fileToSave);
                }
                
            } catch (IOException e) {
                JOptionPane.showMessageDialog(parentComponent, 
                    "Lỗi khi xuất file: " + e.getMessage(), 
                    "Lỗi", 
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Ghi dữ liệu ra file CSV
     */
    private static void writeCSV(List<QuanLyPET> pets, File file) throws IOException {
        try (FileWriter writer = new FileWriter(file, java.nio.charset.StandardCharsets.UTF_8)) {
            
            // Ghi BOM cho UTF-8 (để Excel đọc được tiếng Việt)
            writer.write('\ufeff');
            
            // Ghi header
            writer.append("Mã Pet,Tên thú cưng,Giống,Tuổi,Mã NCC,Tên NCC,Giá bán (VND),Tình trạng\n");
            
            // Ghi dữ liệu
            for (QuanLyPET pet : pets) {
                writer.append(escapeCSV(pet.getMaPet())).append(",");
                writer.append(escapeCSV(pet.getTenPet())).append(",");
                writer.append(escapeCSV(pet.getGiong())).append(",");
                writer.append(String.valueOf(pet.getTuoi())).append(",");
                writer.append(escapeCSV(pet.getMaNhaCungCap())).append(",");
                writer.append(escapeCSV(pet.getTenNhaCungCap())).append(",");
                writer.append(String.valueOf(pet.getGiaBan())).append(",");
                writer.append(escapeCSV(pet.getTinhTrang())).append("\n");
            }
            
            writer.flush();
        }
    }
    
    /**
     * Escape các ký tự đặc biệt trong CSV
     */
    private static String escapeCSV(String value) {
        if (value == null) {
            return "";
        }
        
        // Nếu có dấu phấy, dấu ngoặc kép, hoặc xuống dòng -> bọc trong dấu ngoặc kép
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            value = value.replace("\"", "\"\""); // Escape dấu ngoặc kép
            return "\"" + value + "\"";
        }
        
        return value;
    }
    
    /**
     * Mở file bằng ứng dụng mặc định của hệ thống
     */
    private static void openFile(File file) {
        try {
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().open(file);
            }
        } catch (IOException e) {
            System.err.println("Không thể mở file: " + e.getMessage());
        }
    }
    
    /**
     * Xuất tất cả thú cưng (không chỉ đã bán)
     */
    public static void exportAllPetsToCSV(List<QuanLyPET> allPets, java.awt.Component parentComponent) {
        
        if (allPets == null || allPets.isEmpty()) {
            JOptionPane.showMessageDialog(parentComponent, 
                "Không có dữ liệu thú cưng để xuất!", 
                "Thông báo", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Lưu danh sách tất cả thú cưng");
        
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String defaultFileName = "TatCa_ThuCung_" + timestamp + ".csv";
        fileChooser.setSelectedFile(new File(defaultFileName));
        
        FileNameExtensionFilter filter = new FileNameExtensionFilter("CSV Files (*.csv)", "csv");
        fileChooser.setFileFilter(filter);
        
        int userSelection = fileChooser.showSaveDialog(parentComponent);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            
            if (!fileToSave.getName().toLowerCase().endsWith(".csv")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".csv");
            }
            
            try {
                writeCSV(allPets, fileToSave);
                
                int openFile = JOptionPane.showConfirmDialog(
                    parentComponent,
                    "Xuất file thành công!\nĐường dẫn: " + fileToSave.getAbsolutePath() + 
                    "\n\nBạn có muốn mở file ngay không?",
                    "Thành công",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE
                );
                
                if (openFile == JOptionPane.YES_OPTION) {
                    openFile(fileToSave);
                }
                
            } catch (IOException e) {
                JOptionPane.showMessageDialog(parentComponent, 
                    "Lỗi khi xuất file: " + e.getMessage(), 
                    "Lỗi", 
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
}