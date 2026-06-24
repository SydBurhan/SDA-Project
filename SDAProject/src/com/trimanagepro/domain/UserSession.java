package com.trimanagepro.domain;

public class UserSession {
    private static UserSession instance;
    private User currentUser;

    private UserSession() {}

    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    public void login(User user) {
        this.currentUser = user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    public boolean isAdmin() {
        return isLoggedIn() && currentUser.getRole() == UserRole.ADMIN;
    }

    public boolean isSupervisor() {
        return isLoggedIn() && currentUser.getRole() == UserRole.SUPERVISOR;
    }

    public boolean isEmployee() {
        return isLoggedIn() && currentUser.getRole() == UserRole.EMPLOYEE;
    }
}
