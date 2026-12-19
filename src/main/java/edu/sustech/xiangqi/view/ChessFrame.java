package edu.sustech.xiangqi.view;

import edu.sustech.xiangqi.controller.ChessController;
import edu.sustech.xiangqi.ai.Difficulty;
import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.sound.SoundManager;
import edu.sustech.xiangqi.sound.*;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class ChessFrame extends JFrame {
    private final SoundManager soundmanager = SoundManager.getInstance();
    private static final long serialVersionUID = 1L;

    private final BoardPanel boardPanel;

    // 侧边栏统一配色和字体
    private static final Color SIDEBAR_TEXT = new Color(70, 45, 20); // 深棕色
    private static final Color SIDEBAR_STATUS = new Color(150, 40, 40); // 状态提示红色
    private static final Font SIDEBAR_FONT = new Font("Microsoft YaHei", Font.PLAIN, 15);
    private static final Font SIDEBAR_TITLE_FONT = new Font("Microsoft YaHei", Font.BOLD, 16);
    private static final int SIDEBAR_WIDTH = 240; // 侧边栏统一宽度

    // 统一设置侧边栏标签的字体和颜色
    private static void styleSidebarLabel(JLabel label, boolean title) {
        label.setFont(title ? SIDEBAR_TITLE_FONT : SIDEBAR_FONT);
        label.setForeground(SIDEBAR_TEXT);
    }

    public ChessFrame(Board board) {
        super("中国象棋");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        boardPanel = new BoardPanel(board);
        boardPanel.setLayout(null);
        ChessController controller = new ChessController(board, boardPanel);
        boardPanel.addMouseListener(controller);

        int side = boardPanel.getPreferredSize().width + 10;
        JLabel modeLabel = new JLabel("对战模式");
        // 统一标题标签样式
        styleSidebarLabel(modeLabel, true);
        modeLabel.setBounds(side, 305, SIDEBAR_WIDTH, 22);
        boardPanel.add(modeLabel);
        JComboBox<String> mode = new JComboBox<>(new String[]{
                "本地双人", "人机对战 · 简单", "人机对战 · 普通", "人机对战 · 困难"
        });
        // 统一下拉框字体和文字颜色
        mode.setFont(SIDEBAR_FONT);
        mode.setForeground(SIDEBAR_TEXT);
        mode.setBounds(side, 330, SIDEBAR_WIDTH, 32);
        boardPanel.add(mode);
        JLabel sideLabel = new JLabel();
        // 统一标签样式
        styleSidebarLabel(sideLabel, false);
        sideLabel.setBounds(side, 370, SIDEBAR_WIDTH, 22);
        boardPanel.add(sideLabel);

        JButton admitDefeatButton = new StyledButton("admit defeat");
        JButton drawButton = new StyledButton("draw");
        JButton restartButton = new StyledButton("restart");
        // 统一侧边栏按钮的 x 坐标、宽度和纵向间距
        restartButton.setBounds(side, 260, SIDEBAR_WIDTH, 32);
        restartButton.addActionListener(e -> {
            soundmanager.playSound("select");
            int result = JOptionPane.showConfirmDialog(this, "Are you sure you want to restart the game?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                board.reset();
            }
        });
        boardPanel.add(restartButton);

        drawButton.setBounds(side, 140, SIDEBAR_WIDTH, 32);
        drawButton.addActionListener(e -> {
            soundmanager.playSound("select");
            if (mode.getSelectedIndex() != 0) {
                if (JOptionPane.showConfirmDialog(this, "确认以和棋结束本局？", "和棋",
                        JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    board.setStatus(Board.GameStatus.DRAW);
                }
                return;
            }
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
        admitDefeatButton.setBounds(side, 180, SIDEBAR_WIDTH, 32);
        admitDefeatButton.addActionListener(e -> {
            soundmanager.playSound("select");
            int result = JOptionPane.showConfirmDialog(this, "Are you sure you want to admit defeat?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                if (board.isPlaying()) {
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

        JButton takeBackButton = new StyledButton("take back a move");
        takeBackButton.setBounds(side, 220, SIDEBAR_WIDTH, 32);
        takeBackButton.addActionListener(e -> {
            soundmanager.playSound("select");
            if (!controller.takeBack()) {
                JOptionPane.showMessageDialog(this, "This is the initial state!");
            }
            boardPanel.repaint();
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
        saveItem.addActionListener(e ->{
            soundmanager.playSound("select");
            saveGame(board);
        } );
        exitItem.addActionListener(e -> {
            soundmanager.playSound("select");
            if (saveGame(board)) {
                System.exit(0);
            }
        });
        loadItem.addActionListener(e -> {
            soundmanager.playSound("select");
            String path = LoadFileFrame.showOpenDialog(board.user.getUsername());
            if (path != null) {
                boolean loaded = board.loadGame(Path.of(path));
                JOptionPane.showMessageDialog(this, loaded ? "导入成功" : "存档无效或无法读取");
            }
        });

        JLabel statuslabel = new JLabel(statusText(board));
        // 状态标签统一字体，并用红色突出显示
        styleSidebarLabel(statuslabel, false);
        statuslabel.setForeground(SIDEBAR_STATUS);

        JLabel lastMoveLabel = new JLabel("Last Move: " + board.getLastMove());
        // 统一标签样式和列宽
        styleSidebarLabel(lastMoveLabel, false);
        lastMoveLabel.setBounds(side, 100, SIDEBAR_WIDTH, 24);
        boardPanel.add(lastMoveLabel);

        JLabel turnLabel = new JLabel();
        JLabel userLabel = new JLabel("User: " + board.user.getUsername());
        // 统一顶部标签样式和列宽，避免与状态标签重叠
        styleSidebarLabel(userLabel, false);
        userLabel.setBounds(side, 10, SIDEBAR_WIDTH, 24);
        boardPanel.add(userLabel);
        styleSidebarLabel(turnLabel, false);
        turnLabel.setBounds(side, 70, SIDEBAR_WIDTH, 24);
        boardPanel.add(turnLabel);
        Runnable refreshTurn = () -> {
            boolean computer = controller.computerTurn();
            turnLabel.setText(computer ? "黑方回合 · 电脑思考中…" : turnText(board));
            admitDefeatButton.setEnabled(board.isPlaying() && !computer);
            drawButton.setEnabled(board.isPlaying() && !computer);
        };
        mode.addActionListener(event -> {
            Difficulty difficulty = switch (mode.getSelectedIndex()) {
                case 1 -> Difficulty.EASY;
                case 2 -> Difficulty.NORMAL;
                case 3 -> Difficulty.HARD;
                default -> null;
            };
            controller.setDifficulty(difficulty);
            sideLabel.setText(difficulty == null ? "" : "你执红方，电脑执黑方");
            refreshTurn.run();
        });
        refreshTurn.run();
        board.addStatusListener(event -> {
            refreshTurn.run();
            boardPanel.repaint();
            statuslabel.setText(statusText(board));
            if (!board.isPlaying()) {
                int result = JOptionPane.showConfirmDialog(this, statusText(board) + " Do you want to start a new game?", "Game Over", JOptionPane.YES_NO_OPTION);
                if (result == JOptionPane.YES_OPTION) {
                    board.reset();
                }
            }
        });

        board.addTurnListener(event -> {
            boardPanel.repaint();
            refreshTurn.run();
            lastMoveLabel.setText("Last Move: " + board.getLastMove());
        });

        JLabel volumeLabel = new JLabel("音量");
        // 统一音量标签样式和列宽
        styleSidebarLabel(volumeLabel, true);
        volumeLabel.setBounds(side, 405, SIDEBAR_WIDTH, 22);
        boardPanel.add(volumeLabel);
        //新增音量滑块
        soundmanager.setBGMVolume(0.3f);
        JSlider volumeSlider = new JSlider(0, 100, 50);
        // 滑块统一宽度，背景透明以融入侧边栏
        volumeSlider.setBounds(side, 430, SIDEBAR_WIDTH, 30);
        volumeSlider.setOpaque(false);
        volumeSlider.addChangeListener(e -> {
            SoundManager.getInstance().setBGMVolume(volumeSlider.getValue() / 100f);
        });
        boardPanel.add(volumeSlider);
        
        // 状态标签放在用户信息下方，统一列宽
        statuslabel.setBounds(side, 40, SIDEBAR_WIDTH, 24);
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
        if (!board.isPlaying()) return "对局结束";
        return board.isRedTurn() ? "红方回合" : "黑方回合";
    }   

    public BoardPanel getBoardPanel() {
        return boardPanel;
    }
}
