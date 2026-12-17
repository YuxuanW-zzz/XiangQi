package edu.sustech.xiangqi.view;

import edu.sustech.xiangqi.controller.ChessController;
import edu.sustech.xiangqi.model.Board;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class ChessFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final BoardPanel boardPanel;
    public ChessFrame(Board board) {
        super("中国象棋");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        boardPanel = new BoardPanel(board);
        boardPanel.setLayout(null);

        JButton admitDefeatButton = new JButton("admit defeat");
        JButton drawButton = new JButton("draw");
        JButton restartButton = new JButton("restart");
        restartButton.setBounds(boardPanel.getPreferredSize().width + 10, 250, 150, 30);
        restartButton.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(this, "Are you sure you want to restart the game?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                Board newBoard = new Board(board.user);
                ChessFrame newFrame = new ChessFrame(newBoard);
                ChessController controller = new ChessController(newBoard, newFrame.getBoardPanel());
                newFrame.getBoardPanel().addMouseListener(controller);
                newFrame.setVisible(true);
                this.dispose();
            }
        });
        boardPanel.add(restartButton);

        drawButton.setBounds(boardPanel.getPreferredSize().width + 10, 100, 150, 30);
        drawButton.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(this, "Are you sure you want to offer a draw?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                int response = JOptionPane.showConfirmDialog(this, "Does the opponent accept the draw?", "Draw Offer", JOptionPane.YES_NO_OPTION);
                if (response == JOptionPane.YES_OPTION) {
                    JOptionPane.showMessageDialog(this, "The game is a draw!");
                    boardPanel.getBoard().setStatus(Board.GameStatus.DRAW);
                } else {
                    JOptionPane.showMessageDialog(this, "The opponent rejected the draw offer.");
                }
            }
        });
        admitDefeatButton.setBounds(boardPanel.getPreferredSize().width + 10, 150, 150, 30);
        admitDefeatButton.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(this, "Are you sure you want to admit defeat?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                if (board.getStatus() == Board.GameStatus.IN_PROGRESS || board.getStatus() == Board.GameStatus.CHECK) {
                    if (boardPanel.getBoard().isRedTurn()) {
                        JOptionPane.showMessageDialog(this, "Black wins!");
                        boardPanel.getBoard().setStatus(Board.GameStatus.BLACK_WINS);
                    } else {
                        JOptionPane.showMessageDialog(this, "Red wins!");
                        boardPanel.getBoard().setStatus(Board.GameStatus.RED_WINS);
                    }
                }
            }
        });
        boardPanel.add(admitDefeatButton);
        boardPanel.add(drawButton);

        JButton takeBackButton = new JButton("take back a move");
        takeBackButton.setBounds(boardPanel.getPreferredSize().width + 10, 200, 150, 30);
        takeBackButton.addActionListener(e -> {
            if(!board.back()){
                JOptionPane.showMessageDialog(this, "This is the initial state!");
            }
            boardPanel.repaint();
            //
        });
        boardPanel.add(takeBackButton); 

        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("settings");
        JMenuItem saveItem = new JMenuItem("save");
        JMenuItem loadItem = new JMenuItem("load");
        JMenuItem exitItem = new JMenuItem("save and exit");
        for (JMenuItem item : new JMenuItem[]{fileMenu, saveItem, loadItem, exitItem}) {
            Font font = item.getFont();
            item.setFont(font.deriveFont(font.getSize2D() + 2f));
        }
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
        saveItem.addActionListener(e -> saveGame(board));
        exitItem.addActionListener(e -> {
            if (saveGame(board)) {
                System.exit(0);
            }
        });
        loadItem.addActionListener(e -> {
            String path = LoadFileFrame.showOpenDialog(board.user.getUsername());
            if (path != null) {
                boolean loaded = board.loadGame(Path.of(path));
                JOptionPane.showMessageDialog(this, loaded ? "导入成功" : "存档无效或无法读取");
            }
        });

        JLabel statuslabel = new JLabel(statusText(board));
        JLabel lastMoveLabel = new JLabel("Last Move: " + board.getLastMove());
        lastMoveLabel.setBounds(boardPanel.getPreferredSize().width + 10, 70, 300, 30);
        boardPanel.add(lastMoveLabel);

        JLabel turnLabel = new JLabel(turnText(board));
        JLabel userLabel = new JLabel("User: " + board.user.getUsername());
        userLabel.setBounds(boardPanel.getPreferredSize().width + 10, 0, 200, 30);
        boardPanel.add(userLabel);
        turnLabel.setBounds(boardPanel.getPreferredSize().width + 10, 40, 200, 30);
        boardPanel.add(turnLabel);
        board.addStatusListener(event -> {
            boardPanel.repaint();
            statuslabel.setText(statusText(board));
            if (board.getStatus() == Board.GameStatus.RED_WINS || board.getStatus() == Board.GameStatus.BLACK_WINS || board.getStatus() == Board.GameStatus.RED_WINS_CHECKMATE || board.getStatus() == Board.GameStatus.BLACK_WINS_CHECKMATE || board.getStatus() == Board.GameStatus.RED_WINS_STALEMATE || board.getStatus() == Board.GameStatus.BLACK_WINS_STALEMATE || board.getStatus() == Board.GameStatus.DRAW) {
                int result = JOptionPane.showConfirmDialog(this, statusText(board) + " Do you want to start a new game?", "Game Over", JOptionPane.YES_NO_OPTION);
                if (result == JOptionPane.YES_OPTION) {
                    Board newBoard = new Board(board.user);
                    ChessFrame newFrame = new ChessFrame(newBoard);
                    ChessController controller = new ChessController(newBoard, newFrame.getBoardPanel());
                    newFrame.getBoardPanel().addMouseListener(controller);
                    newFrame.setVisible(true);
                    this.dispose();
                }
            }
        });
        
        board.addTurnListener(event -> {
            boardPanel.repaint();
            turnLabel.setText(turnText(board));
            lastMoveLabel.setText("Last Move: " + board.getLastMove());
        });
        
        statuslabel.setBounds(boardPanel.getPreferredSize().width + 10, 20, 200, 30);
        boardPanel.add(statuslabel);
        setContentPane(boardPanel);
        setSize(1000,1000);
        setResizable(false);
        setLocationRelativeTo(null);

    }

    private boolean saveGame(Board board) {
        if (board.user.getUsername().equals("visitor")) {
            JOptionPane.showMessageDialog(this, "抱歉，游客登录模式下无法保存。");
            return false;
        }
        String path = SaveFileFrame.showSaveDialog(board.user.getUsername());
        if (path == null) {
            return false;
        }
        if (!path.endsWith(".txt")) {
            path += ".txt";
        }
        try {
            Files.copy(board.historyPath(), Path.of(path), StandardCopyOption.REPLACE_EXISTING);
            JOptionPane.showMessageDialog(this, "保存成功！");
            return true;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "保存失败：" + ex.getMessage());
            return false;
        }
    }

    private static String statusText(Board board) {
        return switch (board.getStatus()) {
            case IN_PROGRESS -> "对局进行中";
            case CHECK -> "将军";
            case RED_WINS -> "黑方认输";
            case BLACK_WINS -> "红方认输";
            case RED_WINS_CHECKMATE -> "红方胜利（将杀）";
            case BLACK_WINS_CHECKMATE -> "黑方胜利（将杀）";
            case RED_WINS_STALEMATE -> "红方胜利（困毙）";
            case BLACK_WINS_STALEMATE -> "黑方胜利（困毙）";
            case DRAW -> "和棋";
        };
    }

    private static String turnText(Board board) {
        return board.isRedTurn() ? "红方回合" : "黑方回合";
    }   

    public BoardPanel getBoardPanel() {
        return boardPanel;
    }
}
