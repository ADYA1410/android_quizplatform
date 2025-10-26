package com.example.quizplatform.models;

public class User {
    private String userId;
    private String email;
    private String password;
    private String name;
    private String userType; // "student" or "professor"

    public User() {}

    public User(String userId, String email, String password, String name, String userType) {
        this.userId = userId;
        this.email = email;
        this.password = password;
        this.name = name;
        this.userType = userType;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }
}