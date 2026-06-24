package com.trimanagepro.repository;

import com.trimanagepro.domain.Notification;
import java.util.List;

public interface NotificationRepository {
    /**
     * Save a new notification
     */
    Notification save(Notification notification);
    
    /**
     * Find all notifications for a specific user
     */
    List<Notification> findByUserId(Long userId);
    
    /**
     * Find only unread notifications for a user
     */
    List<Notification> findUnreadByUserId(Long userId);
    
    /**
     * Mark a notification as read
     */
    void markAsRead(Long notificationId);
    
    /**
     * Get count of unread notifications for a user
     */
    int getUnreadCount(Long userId);
    
    /**
     * Delete a notification
     */
    void deleteById(Long id);
}
