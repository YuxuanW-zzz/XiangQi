package edu.sustech.xiangqi.view;

import edu.sustech.xiangqi.model.Board;

import javax.swing.*;
import java.awt.*;
import java.io.File;


public final class ChessFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final BoardPanel boardPanel;

    public ChessFrame(Board board) {
        super("中国象棋");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        boardPanel = new BoardPanel(board);
        boardPanel.setLayout(null);

        JButton admitDefeatButton = new JButton("admit defeat");
        admitDefeatButton.setBounds(boardPanel.getPreferredSize().width + 10, 50, 150, 30);
        admitDefeatButton.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(this, "Are you sure you want to admit defeat?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                if (board.getStatus() == Board.GameStatus.IN_PROGRESS || board.getStatus() == Board.GameStatus.CHECK) {
                    if (boardPanel.getBoard().isRedTurn()) {
                        JOptionPane.showMessageDialog(this, "Black wins!");
                    } else {
                        JOptionPane.showMessageDialog(this, "Red wins!");
                    }
                    System.exit(0);
                }
            }
        });
        boardPanel.add(admitDefeatButton);
        
        MenuBar settingMenu = new MenuBar();
        setMenuBar(settingMenu);

        Menu archiveMenu = new Menu("存档");
        settingMenu.add(archiveMenu);

        Menu ArchiveandExitMenu = new Menu("保存并退出");
        settingMenu.add(ArchiveandExitMenu);

        Menu readMenu = new Menu("读取存档");
        settingMenu.add(readMenu);

        archiveMenu.addActionListener(e -> {
        });

        readMenu.addActionListener(e -> {

        });

        ArchiveandExitMenu.addActionListener(e -> {

        });

        JLabel label = new JLabel(statusText(board.getStatus()));
        board.addStatusListener(event -> label.setText(statusText(board.getStatus())));
        label.setBounds(boardPanel.getPreferredSize().width + 10, 10, 200, 30);
        boardPanel.add(label);
        setContentPane(boardPanel);
        setSize(1000,1000);
        setResizable(false);
        setLocationRelativeTo(null);

    }

    private static String statusText(Board.GameStatus status) {
        return switch (status) {
            case IN_PROGRESS -> "对局进行中";
            case CHECK -> "将军";
            case RED_WINS -> "红方获胜";
            case BLACK_WINS -> "黑方获胜";
        };
    }

    public BoardPanel getBoardPanel() {
        return boardPanel;
    }
}
