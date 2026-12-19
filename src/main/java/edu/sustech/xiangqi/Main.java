package edu.sustech.xiangqi;
import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.view.ChessFrame;
import edu.sustech.xiangqi.view.LoadFileFrame;
import edu.sustech.xiangqi.sound.*;

import javax.swing.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

// 程序入口
public class Main {
    public static void main(String[] args) {
        final SoundManager soundmanager = SoundManager.getInstance();
        soundmanager.loadSound("st-ed", "asset/xq-sounds/gong-game-start-end.wav");
        soundmanager.loadSound("move", "asset/xq-sounds/move.wav");
        soundmanager.loadSound("capture", "asset/xq-sounds/capture.wav");
        soundmanager.loadSound("select", "asset/select.WAV");
        soundmanager.loadBGM("asset\\bgm.wav");
        soundmanager.playBGM();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // 创建登录和注册界面
                JFrame beginFrame = new JFrame("欢迎");
                JFrame loginFrame = new JFrame("登录");
                JFrame registerFrame = new JFrame("注册");
                JFrame visitorloginFrame = new JFrame("游客登陆");
                beginFrame.setSize(800, 600);
                beginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                beginFrame.setLayout(null);
                loginFrame.setSize(800, 600);
                loginFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                loginFrame.setLayout(null);
                registerFrame.setSize(800, 600);
                registerFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                registerFrame.setLayout(null);
                visitorloginFrame.setSize(800 , 600);
                visitorloginFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                visitorloginFrame.setLayout(null);

                // 创建按钮
                JButton login = new JButton("Login");
                JButton register = new JButton("Register");
                JButton visitorlogin = new JButton("Visitor Login");
                JButton confirmLogin = new JButton("Confirm");
                JButton confirmRegister = new JButton("Confirm");
                JButton confirmVisitor = new JButton("Confirm");
                confirmLogin.setBounds(350, 300, 100, 30);
                confirmRegister.setBounds(350, 300, 100, 30);
                confirmVisitor.setBounds(350 ,300 ,100 , 30);
                register.setBounds(250, 200, 200, 30);
                login.setBounds(250, 300, 200, 30);
                visitorlogin.setBounds(250, 400, 200, 30);
                loginFrame.add(confirmLogin);
                registerFrame.add(confirmRegister);
                visitorloginFrame.add(confirmVisitor);

                beginFrame.add(login);
                beginFrame.add(register);
                beginFrame.add(visitorlogin);
                beginFrame.setVisible(true);

                // 创建标签和文本框
                JLabel usernameLoginLabel = new JLabel("用户名：");
                JLabel passwordLoginLabel = new JLabel("密码：");
                JLabel usernameRegisterLabel = new JLabel("用户名：");
                JLabel passwordRegisterLabel = new JLabel("密码：");
                JTextField usernameLoginField = new JTextField();
                JTextField passwordLoginField = new JTextField();
                JTextField usernameRegisterField = new JTextField();
                JTextField passwordRegisterField = new JTextField();
               
                usernameLoginField.setBounds(100, 100, 200, 30);
                passwordLoginField.setBounds(100, 150, 200, 30);
                usernameRegisterField.setBounds(100, 100, 200, 30);
                passwordRegisterField.setBounds(100, 150, 200, 30);
                usernameLoginLabel.setBounds(20, 100, 80, 30);
                passwordLoginLabel.setBounds(20, 150, 80, 30);
                usernameRegisterLabel.setBounds(20, 100, 80, 30);
                passwordRegisterLabel.setBounds(20, 150, 80, 30);

                loginFrame.add(usernameLoginLabel);
                loginFrame.add(passwordLoginLabel);
                loginFrame.add(usernameLoginField);
                loginFrame.add(passwordLoginField);
                loginFrame.add(confirmLogin);

                registerFrame.add(usernameRegisterLabel);
                registerFrame.add(passwordRegisterLabel);
                registerFrame.add(usernameRegisterField);
                registerFrame.add(passwordRegisterField);
                registerFrame.add(confirmRegister);

                login.addActionListener(e -> loginFrame.setVisible(true));
                register.addActionListener(e -> registerFrame.setVisible(true));
                visitorlogin.addActionListener(e -> visitorloginFrame.setVisible(true));
                confirmLogin.addActionListener(e -> {
                    try {
                        User user = new User(usernameLoginField.getText() , passwordLoginField.getText());
                        if (!user.checkLogin(user.getUsername() , user.getPassword())) {
                            JOptionPane.showMessageDialog(loginFrame, "用户名或密码错误，请先注册或重新输入");
                            return;
                        }
                        
                        String[] options = {"Load Existing Game", "Start New Game"};

                        int choice = JOptionPane.showOptionDialog(loginFrame, "请选择游戏方式", "登录成功", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
                        
                        Board board;
                        if (choice == 1) {
                            board = new Board(user);
                        } else if (choice == 0) {
                            String path = LoadFileFrame.showOpenDialog(user.getUsername());
                            if (path == null) {
                                return;
                            }
                            String file = new File(path).getName();
                            board = new Board(user, file.substring(0, file.length() - 4));
                            if (board.getStatus() == null) {
                                JOptionPane.showMessageDialog(loginFrame, "存档无效或无法读取");
                                return;
                            }
                        } else {
                            return;
                        }

                        ChessFrame frame = new ChessFrame(board);
                        frame.setVisible(true);
                        loginFrame.dispose();
                        beginFrame.dispose();
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(loginFrame, "读取用户文件失败：" + ex.getMessage());
                    }
                });
                confirmRegister.addActionListener(e -> {
                    User newuser = new User(usernameRegisterField.getText() , passwordRegisterField.getText());
                    try (BufferedWriter writer = new BufferedWriter(new FileWriter("user.txt", true))) {
                        if(newuser.checkexist()){
                            JOptionPane.showMessageDialog(registerFrame, "用户已存在！");
                        }else{
                            writer.write("name:" + newuser.getUsername() + "\npassword:"
                                + newuser.getPassword() + "\n");
                            writer.flush();
                            JOptionPane.showMessageDialog(registerFrame, "注册成功，请登录");
                            registerFrame.dispose();
                        }
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(registerFrame, "保存用户文件失败：" + ex.getMessage());
                    }
                });
                confirmVisitor.addActionListener(e -> {
                    User user = new User("visitor" , "");
                    Board board = new Board(user);
                    ChessFrame frame = new ChessFrame(board);
                    frame.setVisible(true);
                    visitorloginFrame.dispose();
                    beginFrame.dispose();
                });
            }
        });
    }
}
