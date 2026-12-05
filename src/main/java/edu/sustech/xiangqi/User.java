package edu.sustech.xiangqi;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class User {
    private String username;
    private String password;
    private int gamenum;
    public ArrayList<String> games = new ArrayList<>();
    public String getUsername(){
        return username;
    }
    public String getPassword(){
        return password;
    }
    public int getGamenum(){
        return this.gamenum;
    }
    public void setGamenum(){
        this.gamenum += 1;return;
    }
    public User(String username , String password){
        this.username = username;
        this.password = password;
        File dir = new File("usergames", this.getUsername());
        if (!dir.exists() && !dir.mkdirs()) {
            System.err.println("创建目录失败: " + dir.getAbsolutePath());
            return;
        }
        String[] filenames = dir.list();
        for(String f : filenames){
            games.add(f);
        }
    }
    public boolean checkLogin(String username, String password) throws IOException {
        File file = new File("user.txt");
        if (!file.exists()) {
            return false;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String nameLine = reader.readLine();
            while (nameLine != null) {
                String passwordLine = reader.readLine();
                if (("name:" + username).equals(nameLine)
                        && ("password:" + password).equals(passwordLine)) {
                    return true;
                }
                nameLine = reader.readLine();
            }
        }
        return false;
    }
    public boolean checkexist() throws IOException{
        File file = new File("user.txt");
        if (!file.exists()) {
            return false;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String nameLine = reader.readLine();
            while (nameLine != null) {
                reader.readLine();
                if (("name:" + this.username).equals(nameLine)) {
                    return true;
                }
                nameLine = reader.readLine();
            }
        }
        return false;
    }
}
