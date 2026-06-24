package com.trimanagepro.repository;

import com.trimanagepro.domain.Task;

import java.util.List;

/**
 * Repository abstraction for CRUD operations on tasks.
 * UI and service layers know NOTHING about the database.
 */
public interface TaskRepository {

    Task save(Task task);                 // INSERT
    Task update(Task task);               // UPDATE
    void deleteById(Long id);             // DELETE

    Task findById(Long id);               // SELECT
    List<Task> findAll();                 // SELECT *
    List<Task> search(String query);      // WHERE title/category LIKE ?
    
    List<Task> findByAssignee(Long assigneeId);
    List<Task> findBySupervisor(Long supervisorId);
}
