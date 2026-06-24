package com.trimanagepro.domain;

import java.time.LocalDate;

public class Task {

    private Long id;
    private String title;
    private String description;
    private String category;     
    private Priority priority;
    private LocalDate deadline;
    private TaskStatus status;

    private Long assigneeId;
    private Long supervisorId;
    private boolean isDeleted;

    public Task(Long id,
                String title,
                String description,
                String category,
                Priority priority,
                LocalDate deadline,
                TaskStatus status,
                Long assigneeId,
                Long supervisorId,
                boolean isDeleted) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.deadline = deadline;
        this.status = status;
        this.assigneeId = assigneeId;
        this.supervisorId = supervisorId;
        this.isDeleted = isDeleted;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    // ✅ Missing before
    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    // ✅ Missing before
    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String c) {
        this.category = c;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority p) {
        this.priority = p;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate d) {
        this.deadline = d;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public Long getAssigneeId() { return assigneeId; }
    public void setAssigneeId(Long assigneeId) { this.assigneeId = assigneeId; }

    public Long getSupervisorId() { return supervisorId; }
    public void setSupervisorId(Long supervisorId) { this.supervisorId = supervisorId; }

    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean deleted) { isDeleted = deleted; }
}
