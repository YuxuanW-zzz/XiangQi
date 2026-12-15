package edu.sustech.xiangqi.model;

import edu.sustech.xiangqi.User;
import edu.sustech.xiangqi.controller.ChessController;
import edu.sustech.xiangqi.view.ChessFrame;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;

// 保存棋盘数据，并统一检查和执行移动

public class Board {
    // 定义棋盘大小
    public User user;
    public String name;
    public static final int ROWS = 10;
    public static final int COLS = 9;

    // 存储棋子位置
    private final Piece[][] pieces = new Piece[ROWS][COLS];
    private boolean redTurn = true;

    private String lastMove = "暂无";
    public String getLastMove() {
    return lastMove;
    }

    public enum GameStatus { IN_PROGRESS, CHECK, 
        RED_WINS_CHECKMATE, BLACK_WINS_CHECKMATE, 
        RED_WINS_STALEMATE, BLACK_WINS_STALEMATE,
    RED_WINS, BLACK_WINS, DRAW }

    private GameStatus status;
    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);

    public Board(User user){
        this.user = user;
        name = "temp";
        // String Filename = "usergames/" + user.getUsername() + "/" + name + ".txt";
        // List<String> list = readFile(Filename);
        // if(!list.isEmpty()){
        //     int result = JOptionPane.showConfirmDialog(null , "是否恢复到上次退出时状态", "Game Over", JOptionPane.YES_NO_OPTION);
        //     if (result == JOptionPane.YES_OPTION) {
        //         initializePieces(false);
        //     }else{
        //         initializePieces(true);
        //     }
        // }else{
        //     initializePieces(true);
        // }
        initializePieces(true);
        
    }
    public Board(User user , String gamename) {
        this.user = user;
        name = gamename;
        initializePieces(false);
        name = "temp";
    }
    public void reset() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                pieces[row][col] = null;
            }
        }
        redTurn = true;
        initializePieces(true);
    }

    public boolean isRedTurn() {
        return redTurn;
    }

    public void setStatus(GameStatus status) {
        GameStatus previousStatus = this.status;
        this.status = status;
        changes.firePropertyChange("status", previousStatus, status);
    } 

    public GameStatus getStatus() {
        return status;
    }

    public void addStatusListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener("status", listener);
    }

    public void addTurnListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener("turn", listener);
    }

    public boolean initializePieces(boolean temp) {
        if(temp){
            pieces[9][3] = new AdvisorPiece(true);
            pieces[9][4] = new GeneralPiece(true);
            pieces[9][5] = new AdvisorPiece(true);
            pieces[9][1] = new HorsePiece(true);
            pieces[9][7] = new HorsePiece(true);
            pieces[9][0] = new CarPiece(true);
            pieces[9][8] = new CarPiece(true);
            pieces[7][1] = new PaoPiece(true);
            pieces[7][7] = new PaoPiece(true);
            pieces[9][2] = new XiangPiece(true);
            pieces[9][6] = new XiangPiece(true);
            pieces[6][0] = new BingPiece(true);
            pieces[6][2] = new BingPiece(true);
            pieces[6][4] = new BingPiece(true);
            pieces[6][6] = new BingPiece(true);
            pieces[6][8] = new BingPiece(true);

            pieces[0][3] = new AdvisorPiece(false);
            pieces[0][4] = new GeneralPiece(false);
            pieces[0][5] = new AdvisorPiece(false);
            pieces[0][1] = new HorsePiece(false);
            pieces[0][7] = new HorsePiece(false);
            pieces[0][0] = new CarPiece(false);
            pieces[0][8] = new CarPiece(false);
            pieces[2][1] = new PaoPiece(false);
            pieces[2][7] = new PaoPiece(false);
            pieces[0][2] = new XiangPiece(false);
            pieces[0][6] = new XiangPiece(false);
            pieces[3][0] = new BingPiece(false);
            pieces[3][2] = new BingPiece(false);
            pieces[3][4] = new BingPiece(false);
            pieces[3][6] = new BingPiece(false);
            pieces[3][8] = new BingPiece(false);
            writeFile("usergames/" + user.getUsername() + "/" + name + ".txt", getStatusString(), false);
            updateStatus();
            back();
            redTurn = true;
            return true;
        }
        String Filename = "usergames/" + user.getUsername() + "/" + name + ".txt";
        List<String> list = readFile(Filename);
        if (list == null || list.isEmpty() || list.size() % 11 != 0) {
            return false;
        }
        for(int j = 0; j < list.size();j++){
            if(j % 11 == 0){
                if(!(list.get(j).equals("1") || list.get(j).equals("0"))){
                    return false;
                }else{
                    continue;
                }
            }
            String s = list.get(j);
            if(s.length() != 18){
                return false;
            }
            for(int i = 0; i < 9;i++){
                if(s.substring(i * 2 + 1, i * 2 + 2).equals("N")){
                    if(!s.substring(i * 2, i * 2 + 1).equals("N")){
                        return false;
                    }
                }else if(s.substring(i * 2 + 1, i * 2 + 2).equals("R") || s.substring(i * 2 + 1, i * 2 + 2).equals("B")){
                    switch (s.substring(i * 2, i * 2 + 1)) {
                        case "A":
                        case "B":
                        case "C":
                        case "G":
                        case "H":
                        case "P":
                        case "X":
                            break;
                        default:
                            return false;
                    }
                }else{
                    return false;
                }
            }
        }
        for(int i = 0;i <= 9;i++){
            pieces[9 - i] = translate(list.get(list.size()- i - 1));
        }
        updateStatus();
        back();
        if(list.get(list.size() - 11).equals("1")){
            redTurn = true;
        }else{
            redTurn = false;
        }
        writeFile("usergames/" + user.getUsername() + "/" + "temp" + ".txt", list, false);
        changes.firePropertyChange("turn", !redTurn, redTurn);
        return true;
        
    }
    public List<String> getStatusString(){
        String line;
        List<String> out = new ArrayList<>();
        if(redTurn){
            out.add("1");
        }else{
            out.add("0");
        }
        for(int i = 0;i <= 9 ; i++){
            line = "";
            for(int j = 0;j <= 8 ; j++){
                if(pieces[i][j] == null){
                    line += "NN";
                }else{
                    line += pieces[i][j].getstatu();
                }
            }
            out.add(line);
        }
        return out;
    }

    public boolean isInside(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }

    public Piece getPieceAt(int row, int col) {
        if (!isInside(row, col)) {
            return null;
        }
        return pieces[row][col];
    }

    public boolean tryMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (status == GameStatus.DRAW || status == GameStatus.RED_WINS || status == GameStatus.BLACK_WINS) {
            return false;
        }
        if (status == GameStatus.RED_WINS_CHECKMATE || status == GameStatus.BLACK_WINS_CHECKMATE || status == GameStatus.RED_WINS_STALEMATE || status == GameStatus.BLACK_WINS_STALEMATE) {
            return false;
        }
        if (!isInside(fromRow, fromCol) || !isInside(toRow, toCol)) {
            return false;
        }
        if (fromRow == toRow && fromCol == toCol) {
            return false;
        }

        Piece piece = getPieceAt(fromRow, fromCol);
        Piece target = getPieceAt(toRow, toCol);
        if (piece == null || piece.isRed() != redTurn) {
            return false;
        }

        if (!moveIfLegal(piece, fromRow, fromCol, toRow, toCol, true)) {
            return false;
        }

        lastMove = String.format("%s %s (%d,%d) → (%d,%d)",
        piece.isRed() ? "红方" : "黑方",
        piece.getName(),
        fromRow, fromCol, toRow, toCol);

        if (target != null) {
            lastMove += " (吃子)";
        }

        boolean previousTurn = redTurn;
        redTurn = !redTurn;
        changes.firePropertyChange("turn", previousTurn, redTurn);
        updateStatus();
        return true;
    }

    private boolean moveIfLegal(Piece piece, int fromRow, int fromCol,
                                int toRow, int toCol, boolean commit) {
        Piece target = pieces[toRow][toCol];
        if (target != null && target.isRed() == piece.isRed()) {
            return false;
        }

        if (!piece.canMove(this, fromRow, fromCol, toRow, toCol)) {
            return false;
        }

        pieces[fromRow][fromCol] = null;
        pieces[toRow][toCol] = piece;
        boolean legal = isGeneralSafe(redTurn);
        if (!legal || !commit) {
            pieces[fromRow][fromCol] = piece;
            pieces[toRow][toCol] = target;
        }
        return legal;
    }


    private boolean hasLegalMove() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Piece piece = pieces[row][col];
                if (piece == null || piece.isRed() != redTurn) {
                    continue;
                }
                for (int toRow = 0; toRow < ROWS; toRow++) {
                    for (int toCol = 0; toCol < COLS; toCol++) {
                        if (moveIfLegal(piece, row, col, toRow, toCol, false)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private boolean isGeneralSafe(boolean red) {
        int palaceStart = red ? 7 : 0;
        for (int row = palaceStart; row < palaceStart + 3; row++) {
            for (int col = 3; col <= 5; col++) {
                Piece piece = pieces[row][col];
                if (piece instanceof GeneralPiece && piece.isRed() == red) {
                    return !areGeneralsFacing(red, row, col) && !isGeneralAttacked(red, row, col);
                }
            }
        }
        return false;
    }

    private boolean areGeneralsFacing(boolean red, int generalRow, int generalCol) {
        int step = red ? -1 : 1;
        for (int row = generalRow + step; row >= 0 && row < ROWS; row += step) {
            Piece piece = pieces[row][generalCol];
            if (piece != null) {
                return piece instanceof GeneralPiece && piece.isRed() != red;
            }
        }
        return false;
    }

    private boolean isGeneralAttacked(boolean red, int generalRow, int generalCol) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Piece attacker = pieces[row][col];
                if (attacker == null || attacker.isRed() == red) {
                    continue;
                }
                if (attacker.canMove(this, row, col, generalRow, generalCol)) {
                    return true;
                }
            }
        }
        return false;
    }

    //悔棋
    public boolean back(){
        String Filename = "usergames/" + user.getUsername() + "/" + name + ".txt";
        List<String> list = readFile(Filename);
        if (list == null || list.isEmpty() || list.size() == 11) {
            return false;
        }
        list.subList(list.size() - 11, list.size()).clear();
        writeFile(Filename, list , false);
        for(int i = 0;i <= 9;i++){
            pieces[9 - i] = translate(list.get(list.size()- i - 1));
        }
        if(list.get(list.size() - 11).equals("1")){
            redTurn = true;
        }else{
            redTurn = false;
        }
        changes.firePropertyChange("turn", !redTurn, redTurn);
        return true;
    }
    private void updateStatus(){
        GameStatus previousStatus = status;
        if (!hasLegalMove() && !isGeneralSafe(redTurn)) {
            status = redTurn ? GameStatus.BLACK_WINS_CHECKMATE : GameStatus.RED_WINS_CHECKMATE;
        } else if (!hasLegalMove() && isGeneralSafe(redTurn)) {
            status = redTurn ? GameStatus.BLACK_WINS_STALEMATE : GameStatus.RED_WINS_STALEMATE;
        } else {
            status = isGeneralSafe(redTurn) ? GameStatus.IN_PROGRESS : GameStatus.CHECK;
        }
        String Filename = "usergames/" + user.getUsername() + "/" + name + ".txt";
        writeFile(Filename, getStatusString(), true);
        changes.firePropertyChange("status", previousStatus, status);
    }
    public  static List<String> readFile(String FILE_PATH) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return lines;
    }

    public  static void writeFile(String FILE_PATH , List<String> lines , Boolean cover) {
        // 注意：这里使用了 OutputStreamWriter 并指定 UTF-8 编码，防止中文乱码
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(FILE_PATH , cover))) {
            
            for (String line : lines) {
                if (line != null) { // 空指针保护
                    writer.write(line);
                    writer.newLine(); // 写入系统相关的换行符
                }
            }
            writer.flush(); 
            
        } catch (IOException e) {
            System.err.println("写入文件时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
    public static Piece[] translate(String st){
        Piece[] p = new Piece[9];
        for(int i = 0;i <= 8;i++){
            switch (st.substring(i * 2 , i * 2 + 1)) {
                case "A":
                    if(st.substring(i * 2 + 1 , i * 2 + 2).equals("R")){
                        p[i] = new AdvisorPiece(true);
                    }else{
                        p[i] = new AdvisorPiece(false);
                    }
                    break;
                case "B":
                    if(st.substring(i * 2 + 1 , i * 2 + 2).equals("R")){
                        p[i] = new BingPiece(true);
                    }else{
                        p[i] = new BingPiece(false);
                    }
                    break;
                case "C":
                    if(st.substring(i * 2 + 1 , i * 2 + 2).equals("R")){
                        p[i] = new CarPiece(true);
                    }else{
                        p[i] = new CarPiece(false);
                    }
                    break;
                case "G":
                    if(st.substring(i * 2 + 1 , i * 2 + 2).equals("R")){
                        p[i] = new GeneralPiece(true);
                    }else{
                        p[i] = new GeneralPiece(false);
                    }
                    break;
                case "H":
                    if(st.substring(i * 2 + 1 , i * 2 + 2).equals("R")){
                        p[i] = new HorsePiece(true);
                    }else{
                        p[i] = new HorsePiece(false);
                    }
                    break;
                case "P":
                    if(st.substring(i * 2 + 1 , i * 2 + 2).equals("R")){
                        p[i] = new PaoPiece(true);
                    }else{
                        p[i] = new PaoPiece(false);
                    }
                    break;
                case "X":
                    if(st.substring(i * 2 + 1 , i * 2 + 2).equals("R")){
                        p[i] = new XiangPiece(true);
                    }else{
                        p[i] = new XiangPiece(false);
                    }
                    break;
                default:
                    p[i] = null;
                    break;
            }
            
        }
        return p;
    }
}
