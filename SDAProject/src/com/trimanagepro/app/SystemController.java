package com.trimanagepro.app;

import com.trimanagepro.domain.Priority;
import com.trimanagepro.domain.SortOption;
import com.trimanagepro.domain.Task;
import com.trimanagepro.domain.TaskStatistics;
import com.trimanagepro.domain.TaskStatus;
import com.trimanagepro.service.TaskService;

import java.time.LocalDate;
import java.util.List;

public class SystemController {

    private final TaskService service;

    // ==========================
    // Settings (Theme, Font Size)
    // ==========================

    private String theme = "Light";     
    private boolean notifications = true;
    private double fontSize = 14;

    public SystemController(TaskService service) {
        this.service = service;
    }

    // ==========================
    // TASK OPERATIONS
    // ==========================

    // Create task from Task object
    public Task createTask(Task task) {
        return service.createTask(task);
    }

    // Create task from fields — NOW USING category as STRING
    public Task createTask(String title,
                           String description,
                           String category,
                           Priority priority,
                           LocalDate deadline) {

        Task t = new Task(
                null,
                title,
                description,
                category,     // <-- string category
                priority,
                deadline,
                TaskStatus.PENDING
        );

        return service.createTask(t);
    }

    public List<Task> getAllTasks() {
        return service.getAllTasks();
    }

    public Task getTaskById(Long id) {
        return service.getTaskById(id);
    }

    public Task updateTask(Task task) {
        return service.updateTask(task);
    }

    public void deleteTask(Long id) {
        service.deleteTask(id);
    }

    public Task markTaskCompleted(Long id, boolean completed) {
        return service.markCompleted(id, completed);
    }

    public List<Task> searchTasks(String query) {
        return service.searchTasks(query);
    }

    // NOW USES SortOption (not SortCriteria)
    public List<Task> sortTasks(SortOption option) {
        return service.sortTasks(option);
    }

    public TaskStatistics getTaskStatistics() {
        return service.getStatistics();
    }

    // ==========================
    // SETTINGS
    // ==========================

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public String getTheme() {
        return theme;
    }

    public void setNotifications(boolean enabled) {
        this.notifications = enabled;
    }

    public boolean getNotifications() {
        return notifications;
    }

    public void setFontSize(double size) {
        this.fontSize = size;
    }

    public double getFontSize() {
        return fontSize;
    }

    public void resetSettings() {
        this.theme = "Light";
        this.notifications = true;
        this.fontSize = 14;
    }
}
