package com.trimanagepro.service;

import com.trimanagepro.domain.Notification;
import com.trimanagepro.domain.Task;
import com.trimanagepro.domain.TaskObserver;
import com.trimanagepro.domain.TaskStatus;
import com.trimanagepro.repository.JdbcNotificationRepository;
import com.trimanagepro.repository.NotificationRepository;

import java.util.List;

/**
 * NotificationService implements the Observer Pattern.
 * It observes task-related events and creates notifications for users.
 */
public class NotificationService implements TaskObserver {
    
    private final NotificationRepository repository;
    
    public NotificationService() {
        this.repository = new JdbcNotificationRepository();
    }
    
    // Constructor for dependency injection (testing)
    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }
    
    // ============================
    // OBSERVER PATTERN METHODS
    // ============================
    
    @Override
    public void onTaskCreated(Task task) {
        // Notify assignee if task is assigned
        if (task.getAssigneeId() != null) {
            String message = "📋 New task assigned to you: \"" + task.getTitle() + "\"";
            createNotification(task.getAssigneeId(), message);
        }
        
        // Notify supervisor
        if (task.getSupervisorId() != null) {
            String message = "📋 New task created: \"" + task.getTitle() + "\"";
            createNotification(task.getSupervisorId(), message);
        }
    }
    
    @Override
    public void onTaskUpdated(Task task, String changeDescription) {
        // Notify assignee of updates
        if (task.getAssigneeId() != null) {
            String message = "✏️ Task updated: \"" + task.getTitle() + "\" - " + changeDescription;
            createNotification(task.getAssigneeId(), message);
        }
        
        // Notify supervisor
        if (task.getSupervisorId() != null) {
            String message = "✏️ Task updated: \"" + task.getTitle() + "\" - " + changeDescription;
            createNotification(task.getSupervisorId(), message);
        }
    }
    
    @Override
    public void onTaskAssigned(Task task, Long assigneeId) {
        String message = "👤 You have been assigned to task: \"" + task.getTitle() + "\"";
        createNotification(assigneeId, message);
    }
    
    @Override
    public void onTaskStatusChanged(Task task, TaskStatus oldStatus, TaskStatus newStatus) {
        // Notify supervisor of status changes
        if (task.getSupervisorId() != null) {
            String message = "🔄 Task status changed: \"" + task.getTitle() + 
                           "\" from " + oldStatus + " to " + newStatus;
            createNotification(task.getSupervisorId(), message);
        }
        
        // Notify assignee
        if (task.getAssigneeId() != null) {
            String message = "🔄 Your task status changed: \"" + task.getTitle() + 
                           "\" is now " + newStatus;
            createNotification(task.getAssigneeId(), message);
        }
    }
    
    // ============================
    // PUBLIC API METHODS
    // ============================
    
    /**
     * Get all notifications for a user
     */
    public List<Notification> getNotifications(Long userId) {
        return repository.findByUserId(userId);
    }
    
    /**
     * Get only unread notifications for a user
     */
    public List<Notification> getUnreadNotifications(Long userId) {
        return repository.findUnreadByUserId(userId);
    }
    
    /**
     * Get count of unread notifications
     */
    public int getUnreadCount(Long userId) {
        return repository.getUnreadCount(userId);
    }
    
    /**
     * Mark a notification as read
     */
    public void markAsRead(Long notificationId) {
        repository.markAsRead(notificationId);
    }
    
    /**
     * Mark all notifications as read for a user
     */
    public void markAllAsRead(Long userId) {
        List<Notification> unread = repository.findUnreadByUserId(userId);
        for (Notification notification : unread) {
            repository.markAsRead(notification.getId());
        }
    }
    
    /**
     * Delete a notification
     */
    public void deleteNotification(Long notificationId) {
        repository.deleteById(notificationId);
    }
    
    // ============================
    // HELPER METHODS
    // ============================
    
    private void createNotification(Long userId, String message) {
        try {
            Notification notification = new Notification(userId, message);
            repository.save(notification);
            System.out.println("✅ Notification created for user " + userId + ": " + message);
        } catch (Exception e) {
            System.err.println("❌ Failed to create notification: " + e.getMessage());
        }
    }
}
