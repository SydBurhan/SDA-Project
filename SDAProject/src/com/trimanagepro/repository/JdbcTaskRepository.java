package com.trimanagepro.repository;

import com.trimanagepro.domain.Priority;
import com.trimanagepro.domain.Task;
import com.trimanagepro.domain.TaskStatus;
import com.trimanagepro.persistence.DbConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcTaskRepository implements TaskRepository 
{

    private Connection getConn() throws SQLException {
        return DbConnectionManager.getInstance().getConnection();
    }

    // ============================
    // SAVE
    // ============================
    @Override
    public Task save(Task task) 
    {
        String sql = """
            INSERT INTO tasks (title, description, category, priority, deadline, status, assignee_id, supervisor_id, is_deleted)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) 
        {

            stmt.setString(1, task.getTitle());
            stmt.setString(2, task.getDescription());
            stmt.setString(3, task.getCategory());
            stmt.setString(4, task.getPriority().name());

            if (task.getDeadline() != null)
                stmt.setDate(5, Date.valueOf(task.getDeadline()));
            else
                stmt.setNull(5, Types.DATE);

            stmt.setString(6, task.getStatus().name());
            
            if (task.getAssigneeId() != null) stmt.setLong(7, task.getAssigneeId());
            else stmt.setNull(7, Types.INTEGER);

            if (task.getSupervisorId() != null) stmt.setLong(8, task.getSupervisorId());
            else stmt.setNull(8, Types.INTEGER);

            stmt.setBoolean(9, task.isDeleted());

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) task.setId(rs.getLong(1));

            return task;

        } catch (Exception e) 
        {
            throw new RuntimeException("Error saving task: " + e.getMessage());
        }
    }

    @Override
    public Task update(Task task) {
        String sql = """
            UPDATE tasks
            SET title=?, description=?, category=?, priority=?, deadline=?, status=?, assignee_id=?, supervisor_id=?, is_deleted=?
            WHERE id=?
        """;

        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql)) 
        {

            stmt.setString(1, task.getTitle());
            stmt.setString(2, task.getDescription());
            stmt.setString(3, task.getCategory());
            stmt.setString(4, task.getPriority().name());

            if (task.getDeadline() != null) stmt.setDate(5, Date.valueOf(task.getDeadline()));
            else stmt.setNull(5, Types.DATE);

            stmt.setString(6, task.getStatus().name());

            if (task.getAssigneeId() != null) stmt.setLong(7, task.getAssigneeId());
            else stmt.setNull(7, Types.INTEGER);

            if (task.getSupervisorId() != null) stmt.setLong(8, task.getSupervisorId());
            else stmt.setNull(8, Types.INTEGER);

            stmt.setBoolean(9, task.isDeleted());
            stmt.setLong(10, task.getId());

            stmt.executeUpdate();
            return task;
        }
        catch (Exception e) {
            throw new RuntimeException("Error updating task: " + e.getMessage());
        }
    }

    // ============================
    // DELETE (SOFT DELETE)
    // ============================
    @Override
    public void deleteById(Long id) {
        // Soft delete: set is_deleted = TRUE instead of removing from database
        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(
                     "UPDATE tasks SET is_deleted = TRUE WHERE id=?")) {

            stmt.setLong(1, id);
            stmt.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Error deleting task: " + e.getMessage());
        }
    }

    // ============================
    // FIND BY ID
    // ============================
    @Override
    public Task findById(Long id) {
        String sql = "SELECT * FROM tasks WHERE id=?";

        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) return mapRow(rs);

            return null;

        } catch (Exception e) {
            throw new RuntimeException("Error loading task: " + e.getMessage());
        }
    }

    // ============================
    // FIND ALL (Excludes deleted tasks)
    // ============================
    @Override
    public List<Task> findAll() {
        List<Task> list = new ArrayList<>();

        String sql = "SELECT * FROM tasks WHERE is_deleted = FALSE ORDER BY id DESC";

        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));

        } catch (Exception e) {
            throw new RuntimeException("Error loading tasks: " + e.getMessage());
        }

        return list;
    }

    // ============================
    // SEARCH
    // ============================
    @Override
    public List<Task> search(String query) {
        List<Task> list = new ArrayList<>();
        String like = "%" + query + "%";

        String sql = """
            SELECT *
            FROM tasks
            WHERE (title LIKE ? OR description LIKE ? OR category LIKE ?) AND is_deleted = FALSE
        """;

        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, like);
            stmt.setString(2, like);
            stmt.setString(3, like);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));

            return list;

        } catch (Exception e) {
            throw new RuntimeException("Error searching tasks: " + e.getMessage());
        }
    }

    // ============================
    // FIND BY ASSIGNEE
    // ============================
    @Override
    public List<Task> findByAssignee(Long assigneeId) {
        List<Task> list = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE assignee_id = ? AND is_deleted = FALSE ORDER BY id DESC";

        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, assigneeId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) list.add(mapRow(rs));

        } catch (Exception e) {
            throw new RuntimeException("Error loading assigned tasks: " + e.getMessage());
        }
        return list;
    }

    // ============================
    // FIND BY SUPERVISOR
    // ============================
    @Override
    public List<Task> findBySupervisor(Long supervisorId) {
        List<Task> list = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE supervisor_id = ? AND is_deleted = FALSE ORDER BY id DESC";

        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, supervisorId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) list.add(mapRow(rs));

        } catch (Exception e) {
            throw new RuntimeException("Error loading supervised tasks: " + e.getMessage());
        }
        return list;
    }

    // ============================
    // MAP ROW TO TASK OBJECT
    // ============================
    private Task mapRow(ResultSet rs) throws Exception {
        return new Task(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("category"),
                Priority.valueOf(rs.getString("priority")),
                rs.getDate("deadline") != null
                        ? rs.getDate("deadline").toLocalDate()
                        : null,
                TaskStatus.valueOf(rs.getString("status")),
                rs.getObject("assignee_id") != null ? rs.getLong("assignee_id") : null,
                rs.getObject("supervisor_id") != null ? rs.getLong("supervisor_id") : null,
                rs.getBoolean("is_deleted")
        );
    }
}
