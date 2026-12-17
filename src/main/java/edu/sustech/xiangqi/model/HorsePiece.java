package edu.sustech.xiangqi.model;

public class HorsePiece extends Piece {
    public HorsePiece(boolean isRed) {
        super(isRed ? "马" : "马", isRed);
    }
    @Override 
    public String getstatu(){
        return this.isRed() ? "HR" : "HB";
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        int dr = toRow - fromRow;
        int dc = toCol - fromCol;
        if (Math.abs(dr) * Math.abs(dc) != 2) return false;
        // 整数除法让短边的偏移为 0，长边指向马腿。
        return board.getPieceAt(fromRow + dr / 2, fromCol + dc / 2) == null;
    }
}
