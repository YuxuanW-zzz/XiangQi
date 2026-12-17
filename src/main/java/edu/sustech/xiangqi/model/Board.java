package edu.sustech.xiangqi.model;

import edu.sustech.xiangqi.User;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// 保存棋盘数据，并统一检查和执行移动

public class Board {
    // 定义棋盘大小
    public User user;
    public String name;
    public static final int ROWS = 10;
    public static final int COLS = 9;
    public record Position(int row, int col) {}
    private static final int POSITION_LINES = ROWS + 1; // 行棋方和十行棋盘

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
            redTurn = true;
            lastMove = "暂无";
            savePosition(false);
            changes.firePropertyChange("turn", null, redTurn);
            updateStatus();
            return true;
        }
        return loadGame(Path.of("usergames", user.getUsername(), name + ".txt"));
    }

    public Path historyPath() {
        return Path.of("usergames", user.getUsername(), "temp.txt");
    }

    public boolean loadGame(Path source) {
        try {
            List<String> lines = Files.readAllLines(source);
            List<String> history = parseHistory(lines);
            if (history.isEmpty()) {
                return false;
            }
            // 只更新当前对局的临时文件，保留原存档。
            boolean converted = history.size() != lines.size();
            if (converted || !source.toAbsolutePath().normalize().equals(historyPath().toAbsolutePath().normalize())) {
                Files.write(historyPath(), history);
            }
            restorePosition(history, "暂无");
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    private List<String> parseHistory(List<String> lines) {
        if (lines.isEmpty()) {
            return List.of();
        }
        // 旧版每个局面只有十行，按红方先行、双方交替补上行棋方。
        boolean legacy = lines.get(0).length() == COLS * 2;
        int size = legacy ? ROWS : POSITION_LINES;
        if (lines.size() % size != 0) {
            return List.of();
        }
        List<String> history = legacy ? new ArrayList<>() : lines;
        for (int start = 0; start < lines.size(); start += size) {
            if (legacy) {
                history.add((start / ROWS) % 2 == 0 ? "1" : "0");
            } else if (!lines.get(start).matches("[01]")) {
                return List.of();
            }
            for (int i = start + size - ROWS; i < start + size; i++) {
                String row = lines.get(i);
                if (!row.matches("(NN|[ABCGHPX][RB]){9}")) {
                    return List.of();
                }
                if (legacy) {
                    history.add(row);
                }
            }
        }
        return history;
    }

    private void restorePosition(List<String> history, String moveText) {
        int start = history.size() - POSITION_LINES;
        redTurn = history.get(start).equals("1");
        for (int row = 0; row < ROWS; row++) {
            pieces[row] = translate(history.get(start + 1 + row));
        }
        lastMove = moveText;
        changes.firePropertyChange("turn", !redTurn, redTurn);
        updateStatus();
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

    public boolean canSelect(int row, int col) {
        Piece piece = getPieceAt(row, col);
        return (status == GameStatus.IN_PROGRESS || status == GameStatus.CHECK)
                && piece != null && piece.isRed() == redTurn;
    }

    public List<Position> getLegalDestinations(int fromRow, int fromCol) {
        if (!canSelect(fromRow, fromCol)) {
            return List.of();
        }
        Piece piece = pieces[fromRow][fromCol];
        List<Position> destinations = new ArrayList<>();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                // 只试走，检查将帅安全后还原局面。
                if (moveIfLegal(piece, fromRow, fromCol, row, col, false)) {
                    destinations.add(new Position(row, col));
                }
            }
        }
        return destinations;
    }

    public boolean tryMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (!canSelect(fromRow, fromCol) || !isInside(toRow, toCol)) {
            return false;
        }

        Piece piece = getPieceAt(fromRow, fromCol);
        Piece target = getPieceAt(toRow, toCol);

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
        savePosition(true);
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
    public boolean back() {
        try {
            List<String> history = parseHistory(Files.readAllLines(historyPath()));
            if (history.size() < 2 * POSITION_LINES) {
                return false;
            }
            history = history.subList(0, history.size() - POSITION_LINES);
            Files.write(historyPath(), history);
            restorePosition(history, "悔棋");
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    private void savePosition(boolean appendHistory) {
        writeFile(historyPath().toString(), getStatusString(), appendHistory);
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
