package com.trimanagepro.service;

import com.trimanagepro.domain.Task;
import com.trimanagepro.domain.TaskStatistics;
import com.trimanagepro.domain.TaskStatus;
import com.trimanagepro.domain.SortOption;
import com.trimanagepro.domain.TaskObserver;
import com.trimanagepro.repository.TaskRepository;

import com.trimanagepro.domain.UserSession;
import com.trimanagepro.domain.UserRole;
import com.trimanagepro.service.sorting.TaskSortStrategy;
import com.trimanagepro.service.sorting.TaskSortStrategyFactory;

import java.util.ArrayList;
import java.util.List;

public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final ValidationService validationService;
    private final List<TaskObserver> observers;

    public TaskServiceImpl(TaskRepository taskRepository,
                           ValidationService validationService) {
        this.taskRepository = taskRepository;
        this.validationService = validationService;
        this.observers = new ArrayList<>();
        
        // Register NotificationService as an observer
        this.observers.add(new NotificationService());
    }

    @Override
    public Task createTask(Task task) {
        UserSession session = UserSession.getInstance();
        if (session.isEmployee()) {
            throw new SecurityException("Employees cannot create tasks.");
        }
        
        if (session.isSupervisor()) {
            task.setSupervisorId(session.getCurrentUser().getId());
        }

        ValidationResult result = validationService.validateTask(task);
        if (!result.isValid()) {
            throw new IllegalArgumentException(result.getMessage());
        }
        
        Task savedTask = taskRepository.save(task);
        
        // Notify observers
        notifyTaskCreated(savedTask);
        
        return savedTask;
    }

    @Override
    public Task updateTask(Task task) {
        UserSession session = UserSession.getInstance();
        
        // Get existing task to track changes
        Task existing = taskRepository.findById(task.getId());
        TaskStatus oldStatus = existing != null ? existing.getStatus() : null;
        
        // Employee restriction: Can only update status
        if (session.isEmployee()) {
            if (existing != null && !existing.getAssigneeId().equals(session.getCurrentUser().getId())) {
                 throw new SecurityException("Cannot edit tasks assigned to others.");
            }
        }

        ValidationResult result = validationService.validateTask(task);
        if (!result.isValid()) {
            throw new IllegalArgumentException(result.getMessage());
        }
        
        Task updatedTask = taskRepository.update(task);
        
        // Notify observers of update
        notifyTaskUpdated(updatedTask, "Task details updated");
        
        // Notify if status changed
        if (oldStatus != null && !oldStatus.equals(updatedTask.getStatus())) {
            notifyTaskStatusChanged(updatedTask, oldStatus, updatedTask.getStatus());
        }
        
        return updatedTask;
    }

    @Override
    public void deleteTask(Long taskId) {
        if (UserSession.getInstance().isEmployee()) {
            throw new SecurityException("Employees cannot delete tasks.");
        }
        taskRepository.deleteById(taskId);
    }

    @Override
    public Task getTaskById(Long taskId) {
        return taskRepository.findById(taskId);
    }

    @Override
    public List<Task> getAllTasks() {
        UserSession session = UserSession.getInstance();
        if (!session.isLoggedIn()) return List.of();

        if (session.isEmployee()) {
            return taskRepository.findByAssignee(session.getCurrentUser().getId());
        } else if (session.isSupervisor()) {
            return taskRepository.findBySupervisor(session.getCurrentUser().getId());
        } else {
            return taskRepository.findAll(); // Admin sees all
        }
    }

    @Override
    public List<Task> searchTasks(String query) {
        if (query == null || query.isBlank()) return getAllTasks();
        return taskRepository.search(query);
    }

    // ==========================================
    // 🔥 STRATEGY PATTERN SORTING SYSTEM
    // ==========================================
    @Override
    public List<Task> sortTasks(SortOption option) {
        List<Task> tasks = getAllTasks();
        TaskSortStrategy strategy = TaskSortStrategyFactory.getStrategy(option);
        return strategy.sort(tasks);
    }
    
    public List<Task> sortTasks(TaskSortStrategy strategy) {
        List<Task> tasks = getAllTasks();
        return strategy.sort(tasks);
    }

    @Override
    public Task markCompleted(Long taskId, boolean completed) {
        Task task = taskRepository.findById(taskId);
        if (task == null) {
            throw new IllegalArgumentException("Task not found with id " + taskId);
        }
        
        TaskStatus oldStatus = task.getStatus();
        task.setStatus(completed ? TaskStatus.COMPLETED : TaskStatus.PENDING);
        Task updatedTask = taskRepository.update(task);
        
        // Notify status change
        notifyTaskStatusChanged(updatedTask, oldStatus, updatedTask.getStatus());
        
        return updatedTask;
    }

    @Override
    public TaskStatistics getStatistics() {
        List<Task> tasks = getAllTasks();
        int total = tasks.size();
        int completed = (int) tasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.COMPLETED)
                .count();
        return new TaskStatistics(total, completed, total - completed);
    }
    
    // ============================
    // OBSERVER PATTERN - NOTIFICATION METHODS
    // ============================
    
    private void notifyTaskCreated(Task task) {
        for (TaskObserver observer : observers) {
            try {
                observer.onTaskCreated(task);
            } catch (Exception e) {
                System.err.println("Error notifying observer: " + e.getMessage());
            }
        }
    }
    
    private void notifyTaskUpdated(Task task, String changeDescription) {
        for (TaskObserver observer : observers) {
            try {
                observer.onTaskUpdated(task, changeDescription);
            } catch (Exception e) {
                System.err.println("Error notifying observer: " + e.getMessage());
            }
        }
    }
    
    private void notifyTaskAssigned(Task task, Long assigneeId) {
        for (TaskObserver observer : observers) {
            try {
                observer.onTaskAssigned(task, assigneeId);
            } catch (Exception e) {
                System.err.println("Error notifying observer: " + e.getMessage());
            }
        }
    }
    
    private void notifyTaskStatusChanged(Task task, TaskStatus oldStatus, TaskStatus newStatus) {
        for (TaskObserver observer : observers) {
            try {
                observer.onTaskStatusChanged(task, oldStatus, newStatus);
            } catch (Exception e) {
                System.err.println("Error notifying observer: " + e.getMessage());
            }
        }
    }
}
