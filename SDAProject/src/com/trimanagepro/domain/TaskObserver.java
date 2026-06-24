package com.trimanagepro.domain;

/**
 * Observer interface for Task-related events.
 * Implements the Observer Pattern for notifications.
 */
public interface TaskObserver {
    /**
     * Called when a new task is created
     */
    void onTaskCreated(Task task);
    
    /**
     * Called when a task is updated
     */
    void onTaskUpdated(Task task, String changeDescription);
    
    /**
     * Called when a task is assigned to a user
     */
    void onTaskAssigned(Task task, Long assigneeId);
    
    /**
     * Called when a task status changes
     */
    void onTaskStatusChanged(Task task, TaskStatus oldStatus, TaskStatus newStatus);
}
