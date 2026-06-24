package com.trimanagepro.repository;

import com.trimanagepro.domain.Notification;
import com.trimanagepro.persistence.DbConnectionManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JdbcNotificationRepository implements NotificationRepository {

    private Connection getConn() throws SQLException {
        return DbConnectionManager.getInstance().getConnection();
    }

    @Override
    public Notification save(Notification notification) {
        String sql = "INSERT INTO notifications (user_id, message, is_read, created_at) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, notification.getUserId());
            stmt.setString(2, notification.getMessage());
            stmt.setBoolean(3, notification.isRead());
            stmt.setTimestamp(4, Timestamp.valueOf(notification.getCreatedAt()));
            
            stmt.executeUpdate();
            
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                notification.setId(rs.getLong(1));
            }
            
            return notification;
        } catch (SQLException e) {
            throw new RuntimeException("Error saving notification: " + e.getMessage());
        }
    }

    @Override
    public List<Notification> findByUserId(Long userId) {
        List<Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC";
        
        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                notifications.add(mapRow(rs));
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Error finding notifications: " + e.getMessage());
        }
        
        return notifications;
    }

    @Override
    public List<Notification> findUnreadByUserId(Long userId) {
        List<Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE user_id = ? AND is_read = FALSE ORDER BY created_at DESC";
        
        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                notifications.add(mapRow(rs));
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Error finding unread notifications: " + e.getMessage());
        }
        
        return notifications;
    }

    @Override
    public void markAsRead(Long notificationId) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE id = ?";
        
        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, notificationId);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            throw new RuntimeException("Error marking notification as read: " + e.getMessage());
        }
    }

    @Override
    public int getUnreadCount(Long userId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = FALSE";
        
        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error getting unread count: " + e.getMessage());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM notifications WHERE id = ?";
        
        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting notification: " + e.getMessage());
        }
    }

    private Notification mapRow(ResultSet rs) throws SQLException {
        Timestamp timestamp = rs.getTimestamp("created_at");
        LocalDateTime createdAt = timestamp != null ? timestamp.toLocalDateTime() : LocalDateTime.now();
        
        return new Notification(
                rs.getLong("id"),
                rs.getLong("user_id"),
                rs.getString("message"),
                rs.getBoolean("is_read"),
                createdAt
        );
    }
}
