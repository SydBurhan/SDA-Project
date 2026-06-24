package com.trimanagepro.service;

import com.trimanagepro.domain.Task;
import com.trimanagepro.domain.TaskStatistics;
import com.trimanagepro.domain.SortOption;

import java.util.List;

/**
 * Main business logic interface for all task operations.
 * Implemented by TaskServiceImpl.
 */
public interface TaskService {

    Task createTask(Task task);
    Task updateTask(Task task);
    void deleteTask(Long taskId);

    Task getTaskById(Long taskId);
    List<Task> getAllTasks();

    List<Task> searchTasks(String query);

    // NEW SORTING
    List<Task> sortTasks(SortOption option);

    Task markCompleted(Long taskId, boolean completed);

    TaskStatistics getStatistics();
}
