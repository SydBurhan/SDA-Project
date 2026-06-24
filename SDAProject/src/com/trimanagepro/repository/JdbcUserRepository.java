package com.trimanagepro.repository;

import com.trimanagepro.domain.User;
import com.trimanagepro.domain.UserRole;
import com.trimanagepro.persistence.DbConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcUserRepository implements UserRepository {

    private Connection getConn() throws SQLException {
        return DbConnectionManager.getInstance().getConnection();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Error finding user: " + e.getMessage());
        }
    }

    @Override
    public User save(User user) {
        String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole().name());
            
            stmt.executeUpdate();
            
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                user.setId(rs.getLong(1));
            }
            return user;
        } catch (SQLException e) {
            throw new RuntimeException("Error saving user: " + e.getMessage());
        }
    }

    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";
        try (Connection conn = getConn();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                users.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all users: " + e.getMessage());
        }
        return users;
    }

    @Override
    public List<User> findByRole(String role) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ?";
        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, role);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                users.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding users by role: " + e.getMessage());
        }
        return users;
    }

    @Override
    public void deleteUser(Long userId) {
        // First, handle foreign key constraints by setting tasks to unassigned
        String updateTasksSql = "UPDATE tasks SET assignee_id = NULL WHERE assignee_id = ?";
        String deleteUserSql = "DELETE FROM users WHERE user_id = ?";
        
        try (Connection conn = getConn()) {
            // Update tasks first
            try (PreparedStatement stmt = conn.prepareStatement(updateTasksSql)) {
                stmt.setLong(1, userId);
                stmt.executeUpdate();
            }
            
            // Then delete user
            try (PreparedStatement stmt = conn.prepareStatement(deleteUserSql)) {
                stmt.setLong(1, userId);
                int rowsAffected = stmt.executeUpdate();
                
                if (rowsAffected == 0) {
                    throw new RuntimeException("User not found with ID: " + userId);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting user: " + e.getMessage(), e);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
            rs.getLong("user_id"),
            rs.getString("username"),
            rs.getString("password"),
            UserRole.valueOf(rs.getString("role")),
            rs.getString("avatar_path")
        );
    }
}
