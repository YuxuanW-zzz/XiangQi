package edu.sustech.xiangqi;
import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.view.ChessFrame;
import edu.sustech.xiangqi.view.LoadFileFrame;
import edu.sustech.xiangqi.view.StyledButton;
import edu.sustech.xiangqi.sound.*;

import javax.swing.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Color;
// 程序入口
public class Main {
    private static final Image BACKGROUND = loadImage("asset/background.png");
    private static final Image BACKGROUND1 = loadImage("asset/background1.png");

    private static Image loadImage(String path) {
        try {
            return ImageIO.read(new File(path));
        } catch (IOException e) {
            System.err.println("背景图加载失败: " + path + " -> " + e.getMessage());
            return null;
        }
    }

    private static class BackgroundPanel extends JPanel {
        private final Image background;

        public BackgroundPanel(Image background) {
            setLayout(null);
            this.background = background;
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (background != null) {
                g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }
        final SoundManager soundmanager = SoundManager.getInstance();
        soundmanager.loadSound("st-ed", "asset/xq-sounds/gong-game-start-end.wav");
        soundmanager.loadSound("move", "asset/xq-sounds/move.wav");
        soundmanager.loadSound("capture", "asset/xq-sounds/capture.wav");
        soundmanager.loadSound("select", "asset/select.WAV");
        soundmanager.loadBGM("asset\\bgm.wav");
        soundmanager.setBGMVolume(1.0f);
        soundmanager.playBGM();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // 创建登录和注册界面
                JFrame beginFrame = new JFrame("欢迎");
                BackgroundPanel beginPanel = new BackgroundPanel(BACKGROUND1);
                beginFrame.setContentPane(beginPanel);
                JFrame loginFrame = new JFrame("登录");
                BackgroundPanel loginPanel = new BackgroundPanel(BACKGROUND);
                loginFrame.setContentPane(loginPanel);
                JFrame registerFrame = new JFrame("注册");
                BackgroundPanel registerPanel = new BackgroundPanel(BACKGROUND);
                registerFrame.setContentPane(registerPanel);
                JFrame visitorloginFrame = new JFrame("游客登陆");
                BackgroundPanel visitorloginPanel = new BackgroundPanel(BACKGROUND);
                visitorloginFrame.setContentPane(visitorloginPanel);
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
                JButton login = new StyledButton("Login");
                JButton register = new StyledButton("Register");
                JButton visitorlogin = new StyledButton("Visitor Login");
                JButton confirmLogin = new StyledButton("Confirm");
                JButton confirmRegister = new StyledButton("Confirm");
                JButton confirmVisitor = new StyledButton("Confirm");
                confirmLogin.setBounds(350, 300, 100, 30);
                confirmRegister.setBounds(350, 300, 100, 30);
                confirmVisitor.setBounds(350 ,300 ,100 , 30);
                register.setBounds(250, 200, 200, 30);
                login.setBounds(250, 300, 200, 30);
                visitorlogin.setBounds(250, 400, 200, 30);
                loginPanel.add(confirmLogin);
                registerPanel.add(confirmRegister);
                visitorloginPanel.add(confirmVisitor);

                beginPanel.add(login);
                beginPanel.add(register);
                beginPanel.add(visitorlogin);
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
                usernameLoginLabel.setForeground(Color.WHITE);
                passwordLoginLabel.setForeground(Color.WHITE);
                usernameRegisterLabel.setForeground(Color.WHITE);
                passwordRegisterLabel.setForeground(Color.WHITE);
               
                usernameLoginField.setBounds(100, 100, 200, 30);
                passwordLoginField.setBounds(100, 150, 200, 30);
                usernameRegisterField.setBounds(100, 100, 200, 30);
                passwordRegisterField.setBounds(100, 150, 200, 30);
                usernameLoginLabel.setBounds(20, 100, 80, 30);
                passwordLoginLabel.setBounds(20, 150, 80, 30);
                usernameRegisterLabel.setBounds(20, 100, 80, 30);
                passwordRegisterLabel.setBounds(20, 150, 80, 30);

                loginPanel.add(usernameLoginLabel);
                loginPanel.add(passwordLoginLabel);
                loginPanel.add(usernameLoginField);
                loginPanel.add(passwordLoginField);
                loginPanel.add(confirmLogin);

                registerPanel.add(usernameRegisterLabel);
                registerPanel.add(passwordRegisterLabel);
                registerPanel.add(usernameRegisterField);
                registerPanel.add(passwordRegisterField);
                registerPanel.add(confirmRegister);

                login.addActionListener(e ->{
                    soundmanager.playSound("select");
                    loginFrame.setVisible(true);
                } );
                register.addActionListener(e ->{
                    soundmanager.playSound("select");
                    registerFrame.setVisible(true);
                } );
                visitorlogin.addActionListener(e ->{
                    soundmanager.playSound("select");
                    visitorloginFrame.setVisible(true);
                } );
                confirmLogin.addActionListener(e -> {
                    try {
                        soundmanager.playSound("select");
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
                    soundmanager.playSound("select");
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
                    soundmanager.playSound("select");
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
