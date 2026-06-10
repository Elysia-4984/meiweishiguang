package com.example.foodorderapp;

public class User {
    private int id;
    private String username;
    private String password;
    private String avatarPath;

    public User(int id, String username, String password, String avatarPath) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.avatarPath = avatarPath;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getAvatarPath() { return avatarPath; }
    public void setAvatarPath(String avatarPath) { this.avatarPath = avatarPath; }
}