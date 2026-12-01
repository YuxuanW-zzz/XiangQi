package edu.sustech.xiangqi.view;

import edu.sustech.xiangqi.model.Board;

import javax.swing.*;

public final class ChessFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final BoardPanel boardPanel;

    public ChessFrame(Board board) {
        super("中国象棋");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        boardPanel = new BoardPanel(board);
        boardPanel.setLayout(null);  // 关键：关闭布局管理器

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
