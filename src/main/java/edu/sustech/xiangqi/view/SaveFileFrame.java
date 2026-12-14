package edu.sustech.xiangqi.view;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import javax.swing.JFileChooser;

public class SaveFileFrame {

    // public static void main(String[] args) {
    //     // 模拟一些要保存的数据
    //     List<String> data = List.of("第一行数据", "第二行数据", "测试内容");

    //     // 1. 调用保存对话框
    //     String filePath = showSaveDialog();

    //     if (filePath != null) {
    //         System.out.println("用户选择的路径: " + filePath);
    //         // 2. 执行写入操作
    //         saveDataToFile(filePath, data);
    //     } else {
    //         System.out.println("用户取消了保存操作。");
    //     }
    // }

    /**
     * 显示系统原生的“保存文件”对话框
     * @return 选中的文件绝对路径，如果取消则返回 null
     */
    public static String showSaveDialog(String username) {
        // 创建文件选择器
        JFileChooser fileChooser = new JFileChooser();
        
        // 设置当前目录（可选，默认是用户主目录）
        String rootDir = System.getProperty("user.dir");
        String Path = rootDir + "\\usergames\\" + username;
        fileChooser.setCurrentDirectory(new File(Path));
        
        // 设置对话框标题
        fileChooser.setDialogTitle("保存数据文件");
        
        // 【关键】设置为保存模式
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        
        // 设置文件过滤器（例如只允许 .txt 或 .csv）
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("文本文件 (*.txt)", "txt"));
        
        // 设置默认文件名
        fileChooser.setSelectedFile(new File("my_data.txt"));

        // 显示对话框
        int userSelection = fileChooser.showSaveDialog(null);

        // 判断用户操作
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            return fileToSave.getAbsolutePath();
        }
        
        return null; // 用户点击了取消或关闭
    }
    public static void saveDataToFile(String path, List<String> lines) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
            System.out.println("文件保存成功！");
        } catch (IOException e) {
            System.err.println("保存失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}