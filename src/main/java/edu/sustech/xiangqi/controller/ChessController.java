package edu.sustech.xiangqi.controller;

import edu.sustech.xiangqi.ai.ChessAI;
import edu.sustech.xiangqi.ai.Difficulty;
import edu.sustech.xiangqi.ai.Move;
import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.sound.SoundManager;
import edu.sustech.xiangqi.view.BoardPanel;
import edu.sustech.xiangqi.sound.*;

import javax.swing.*;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.HierarchyEvent;
import java.util.concurrent.ExecutionException;

// 处理点击和选中状态
public final class ChessController extends MouseAdapter {
    private final Board board;
    private final BoardPanel boardPanel;

    // 默认 -1 没有选中任何棋子
    private int selectedRow = -1;
    private int selectedCol = -1;
    private Difficulty difficulty; // null 表示本地双人
    private SwingWorker<Move, Void> worker;
    private final SoundManager soundmanager = SoundManager.getInstance();

    public ChessController(Board board, BoardPanel boardPanel) {
        this.board = board;
        this.boardPanel = boardPanel;
        // 走棋、悔棋、读档或对局结束后，旧局面的落点提示失效。
        board.addTurnListener(event -> positionChanged());
        board.addStatusListener(event -> {
            if (!board.isPlaying()) positionChanged();
        });
        boardPanel.addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) positionChanged();
        });
    }

    public void setDifficulty(Difficulty mode) {
        difficulty = mode;
        positionChanged();
    }

    public boolean takeBack() {
        // 电脑已经回应时一起撤销两步，否则只撤销玩家刚走的一步。
        return board.back(difficulty != null && board.isRedTurn() ? 2 : 1);
    }

    public boolean computerTurn() {
        return difficulty != null && !board.isRedTurn() && board.isPlaying();
    }

    private void positionChanged() {
        clearSelection();
        if (worker != null) {
            worker.cancel(true);
            worker = null;
        }
        if (!computerTurn() || !boardPanel.isShowing()) return;

        ChessAI ai = new ChessAI(board);
        Difficulty level = difficulty;
        worker = new SwingWorker<>() {
            @Override
            protected Move doInBackground() {
                Move move = ai.findBestMove(level);

                // 计算完之后停顿一下再落子
                try {
                    Thread.sleep(800); // 毫秒，你想要多久就改多久
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return null; // 被取消（玩家悔棋/切难度/新开一局）时直接放弃这步
                }
                return move;
            }

            @Override
            protected void done() {
                if (worker != this) return; // 已经切换对手、悔棋或读档
                worker = null;
                if (isCancelled() || !computerTurn() || !boardPanel.isShowing()) return;
                try {
                    Move m = get();
                    if (m != null) board.tryMove(m.fromRow(), m.fromCol(), m.toRow(), m.toCol());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    JOptionPane.showMessageDialog(boardPanel, "搜索失败：" + ex.getCause());
                }
            }
        };
        worker.execute();
    }

    @Override
    public void mouseClicked(MouseEvent event) {
        if (computerTurn() || !SwingUtilities.isLeftMouseButton(event)) {
            return;
        }

        Point position = boardPanel.getIntersectionAt(event.getX(), event.getY());
        if (position != null) {
            handleClick(position.y, position.x);
        }else{
            clearSelection();
        }
    }

    private void handleClick(int row, int col) {
        if (row == selectedRow && col == selectedCol) {
            clearSelection();
            return;
        }

        if (board.canSelect(row, col)) {
            select(row, col);
            return;
        }

        if (selectedRow != -1 && !board.tryMove(selectedRow, selectedCol, row, col)) {
            clearSelection();
        }
    }

    private void select(int row, int col) {
        selectedRow = row;
        selectedCol = col;
        boardPanel.showSelection(row, col);
        soundmanager.playSound("select");
    }

    private void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
        boardPanel.showSelection(-1, -1);
    }
}
