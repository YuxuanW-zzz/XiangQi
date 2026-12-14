package edu.sustech.xiangqi.view;
import javax.swing.*;
import java.io.File;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LoadFileFrame {

    // public static void main(String[] args) {
    //     // 1. 调用打开文件对话框
    //     String filePath = showOpenDialog();

    //     if (filePath != null) {
    //         System.out.println("用户选择的文件路径: " + filePath);
            
    //         // 2. 读取文件内容
    //         List<String> content = readFileContent(filePath);
            
    //         if (content != null) {
    //             // 3. 显示读取到的内容（这里简单打印前几行）
    //             StringBuilder sb = new StringBuilder("文件内容预览:\n");
    //             int limit = Math.min(content.size(), 10); // 只显示前10行
    //             for (int i = 0; i < limit; i++) {
    //                 sb.append(content.get(i)).append("\n");
    //             }
    //             if (content.size() > 10) {
    //                 sb.append("... (共 " + content.size() + " 行)");
    //             }
                
    //             JOptionPane.showMessageDialog(null, sb.toString(), "读取成功", JOptionPane.INFORMATION_MESSAGE);
    //         }
    //     } else {
    //         System.out.println("用户取消了选择");
    //     }
    // }

    /**
     * 显示打开文件对话框
     */
    private static String showOpenDialog(String username) {
        JFileChooser fileChooser = new JFileChooser();
        
        // 设置当前目录
        String rootDir = System.getProperty("user.dir");
        String Path = rootDir + "/usergames/" + username;
        fileChooser.setCurrentDirectory(new File(Path));
        
        // 设置文件过滤器：只允许选择 .txt 文件
        // 这会让用户在界面上只能看到 .txt 文件，除非他手动切换过滤器
        javax.swing.filechooser.FileNameExtensionFilter filter = 
            new javax.swing.filechooser.FileNameExtensionFilter("文本文件 (*.txt)", "txt");
        fileChooser.addChoosableFileFilter(filter);
        fileChooser.setFileFilter(filter); // 设为默认选中

        // 【关键】使用 showOpenDialog 而不是 showSaveDialog
        int userSelection = fileChooser.showOpenDialog(null);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            
            // 基本校验：确保文件存在且可读
            if (!selectedFile.exists()) {
                JOptionPane.showMessageDialog(null, "错误：文件不存在！", "错误", JOptionPane.ERROR_MESSAGE);
                return null;
            }
            
            return selectedFile.getAbsolutePath();
        }
        
        return null;
    }

    /**
     * 读取文件内容为 List<String>
     */
    private static List<String> readFileContent(String filePath) {
        List<String> lines = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "读取文件失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return null;
        }
        
        return lines;
    }
}