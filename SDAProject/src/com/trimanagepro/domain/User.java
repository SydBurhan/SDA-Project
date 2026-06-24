package com.trimanagepro.domain;

public class User {
    private Long id;
    private String username;
    private String password;
    private UserRole role;
    private String avatarPath;

    public User(Long id, String username, String password, UserRole role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.avatarPath = null; // Default to null
    }

    public User(Long id, String username, String password, UserRole role, String avatarPath) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.avatarPath = avatarPath;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }

    public String getAvatarPath() { return avatarPath; }
    public void setAvatarPath(String avatarPath) { this.avatarPath = avatarPath; }
}
