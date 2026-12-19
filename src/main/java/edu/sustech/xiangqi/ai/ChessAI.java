package edu.sustech.xiangqi.ai;

import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.model.GeneralPiece;
import edu.sustech.xiangqi.model.Piece;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CancellationException;

public final class ChessAI {
    private static final int INF = 2 * Evaluator.WIN;
    private static final int EXTRA_PLIES = 4;
    // 以未过河的兵为 100 分。避免无效调动，但保留必要的战术选择。
    private static final int GENERAL_MOVE_COST = 26;
    private static final int REVERSE_COST = 36;
    private static final int REPEAT_COST = 90;
    private final Board board;
    private long deadline;

    // 在界面线程创建副本。搜索不接触真实对局、存档或监听器。
    public ChessAI(Board live) {
        board = live.copyForSearch();
    }

    public Move findBestMove(Difficulty difficulty) {
        return search(difficulty.depth, difficulty.millis);
    }

    public Move findBestMove(int depth) {
        return search(depth, 0);
    }

    // 迭代加深。时间用完只采用最后一次完整搜索的结果。
    private Move search(int depth, int millis) {
        if (depth < 1) throw new IllegalArgumentException("至少搜索一层");
        if (!board.isPlaying()) return null;
        List<Move> moves = orderedMoves(false);
        if (moves.size() <= 1) return moves.isEmpty() ? null : moves.get(0);
        long end = System.nanoTime() + millis * 1_000_000L;
        Move best = null;
        for (int d = 1; d <= depth; d++) {
            deadline = d == 1 || millis == 0 ? 0 : end;
            try {
                best = root(moves, d);
            } catch (SearchTimeout timeout) {
                break;
            }
            moves.remove(best);
            moves.add(0, best);
        }
        return best;
    }

    private Move root(List<Move> moves, int depth) {
        int best = -INF;
        Move choice = null;
        boolean inCheck = board.getStatus() == Board.GameStatus.CHECK;
        for (Move move : moves) {
            boolean quiet = board.getPieceAt(move.toRow(), move.toCol()) == null;
            boolean general = board.getPieceAt(move.fromRow(), move.fromCol()) instanceof GeneralPiece;
            int cost = !inCheck && quiet && general ? GENERAL_MOVE_COST : 0;
            if (!inCheck && board.reversesPreviousMove(move)) cost += REVERSE_COST;

            Board.Undo undo = board.makeMove(move);
            int score;
            try {
                // 吃子后不会回到旧局面。终局按胜负评分，重复代价封顶以免白白送子。
                if (!board.isPlaying()) cost = 0;
                else if (quiet) cost += REPEAT_COST * Math.min(2, board.previousOccurrences());
                // 分数扣减后，子树的剪枝边界也必须平移。
                score = -negamax(depth - 1, -INF, -best - cost, 1) - cost;
            } finally {
                board.undoMove(undo);
            }
            if (score > best) {
                best = score;
                choice = move;
            }
            if (best == Evaluator.WIN - 1) break;
        }
        return choice;
    }

    // Minimax 的对称写法，每层从当前行棋方看分数，换手时取反。
    private int negamax(int depth, int alpha, int beta, int ply) {
        if (Thread.currentThread().isInterrupted()) throw new CancellationException();
        if (deadline != 0 && System.nanoTime() - deadline >= 0) throw new SearchTimeout();
        if (!board.isPlaying()) {
            int score = relativeScore();
            return score == 0 ? 0 : score - Integer.signum(score) * ply;
        }
        if (depth <= -EXTRA_PLIES) return relativeScore();

        // 静态搜索：截断在吃子途中会高估白吃的机会。被将军时不能选择停手。
        boolean capturesOnly = depth <= 0 && board.getStatus() != Board.GameStatus.CHECK;
        int best = -INF;
        if (capturesOnly) {
            best = relativeScore();
            if (best >= beta) return best;
            alpha = Math.max(alpha, best);
        }
        for (Move move : orderedMoves(capturesOnly)) {
            Board.Undo undo = board.makeMove(move);
            int score;
            try {
                score = -negamax(depth - 1, -beta, -alpha, ply + 1);// 递归调用换手，分数取反
            } finally {
                board.undoMove(undo);
            }
            best = Math.max(best, score);
            alpha = Math.max(alpha, best);
            if (alpha >= beta) break;
        }
        return best;
    }

    private int relativeScore() {
        int score = Evaluator.evaluate(board);
        return board.isRedTurn() ? -score : score;
    }

    private List<Move> orderedMoves(boolean capturesOnly) {
        List<Move> moves = board.legalMoves(capturesOnly);
        moves.sort(Comparator.comparingInt(this::priority).reversed());
        return moves;
    }

    private int priority(Move m) {
        Piece moving = board.getPieceAt(m.fromRow(), m.fromCol());
        Piece target = board.getPieceAt(m.toRow(), m.toCol());
        if (target != null) return 1000 + 10 * Evaluator.material(target) - Evaluator.material(moving);
        return Evaluator.placement(moving, m.toRow(), m.toCol())
                - Evaluator.placement(moving, m.fromRow(), m.fromCol());
    }

    private static final class SearchTimeout extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
