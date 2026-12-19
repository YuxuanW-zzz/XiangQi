package edu.sustech.xiangqi.ai;

import edu.sustech.xiangqi.model.*;

public final class Evaluator {
    static final int WIN = 1_000_000;
    private static final int[][] RAYS = {{-1, 0}, {1, 0}, {0, 1}, {0, -1}};

    private Evaluator() {}

    // 黑方为正分，红方为负分。
    public static int evaluate(Board board) {
        return switch (board.getStatus()) {
            case BLACK_WINS, BLACK_WINS_CHECKMATE, BLACK_WINS_STALEMATE -> WIN;
            case RED_WINS, RED_WINS_CHECKMATE, RED_WINS_STALEMATE -> -WIN;
            case DRAW -> 0;
            case IN_PROGRESS, CHECK -> position(board);
        };
    }

    private static int position(Board board) {
        int score = 0;
        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                Piece p = board.getPieceAt(r, c);
                if (p == null) continue;
                int value = material(p) + placement(p, r, c);
                if (p instanceof CarPiece || p instanceof PaoPiece) {
                    value += mobility(board, r, c, p instanceof CarPiece);
                }
                score += p.isRed() ? -value : value;
            }
        }
        return score;
    }

    // 棋子的价值主要由棋子类型决定
    static int material(Piece p) {
        if (p instanceof CarPiece) return 900;
        if (p instanceof PaoPiece) return 450;
        if (p instanceof HorsePiece) return 410;
        if (p instanceof AdvisorPiece || p instanceof XiangPiece) return 200;
        if (p instanceof BingPiece) return 100;
        return 0;
    }

    // 棋子的位置价值
    // advance对称
    static int placement(Piece p, int row, int col) {
        int advance = p.isRed() ? 9 - row : row;
        int center = 4 - Math.abs(col - 4);
        if (p instanceof GeneralPiece) return -20 * advance - 10 * (4 - center);
        if (p instanceof HorsePiece) {
            return 6 * center + 5 * Math.min(advance, 5) - 9 * Math.max(0, advance - 7);
        }
        if (p instanceof CarPiece) return 3 * center + 3 * Math.min(advance, 6);
        if (p instanceof PaoPiece) return 4 * center - 3 * Math.abs(advance - 3);
        if (p instanceof BingPiece) {
            if (advance < 5) return (advance - 3) * 9 + center;
            return 60 + 10 * center + 10 * (advance - 5) - (advance == 9 ? 45 : 0);
        }
        if (p instanceof XiangPiece && col == 4) return 10;
        if (p instanceof AdvisorPiece && col == 4) return 6;
        return 0;
    }

    // 棋子的机动性价值，主要是车和炮的机动性
    private static int mobility(Board board, int row, int col, boolean rook) {
        int empty = 0;
        for (int[] ray : RAYS) {
            int r = row + ray[0], c = col + ray[1];
            while (board.isInside(r, c) && board.getPieceAt(r, c) == null) {
                empty++;
                r += ray[0];
                c += ray[1];
            }
        }
        return empty * (rook ? 4 : 2);
    }
}
