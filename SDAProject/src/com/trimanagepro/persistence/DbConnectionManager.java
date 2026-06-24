package com.trimanagepro.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnectionManager {

    private static DbConnectionManager instance;

    private final String url;
    private final String user;
    private final String pass;

    private DbConnectionManager(String url, String user, String pass) {
        this.url = url;
        this.user = user;
        this.pass = pass;
    }

    // Called once from AppContext
    public static void init(String url, String user, String pass) {
        if (instance == null) {
            instance = new DbConnectionManager(url, user, pass);
        }
    }

    public static DbConnectionManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException(
                "DbConnectionManager not initialized. Call init() first."
            );
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, pass);
    }
}
