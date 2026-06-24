package com.trimanagepro.domain;

/**
 * Simple DTO (Data Transfer Object) that holds
 * statistics about the tasks in the system.
 */
public class TaskStatistics {

    private int totalTasks;
    private int completedTasks;
    private int pendingTasks;

    public TaskStatistics(int totalTasks, int completedTasks, int pendingTasks) {
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
        this.pendingTasks = pendingTasks;
    }

    public int getTotalTasks() {
        return totalTasks;
    }

    public int getCompletedTasks() {
        return completedTasks;
    }

    public int getPendingTasks() {
        return pendingTasks;
    }

    /**
     * Returns a value between 0 and 1.
     * Example: 0.75 = 75% tasks completed.
     */
    public double getCompletionRatio() {
        if (totalTasks == 0) {
            return 0.0;
        }
        return (double) completedTasks / totalTasks;
    }

    @Override
    public String toString() {
        return "TaskStatistics{" +
                "totalTasks=" + totalTasks +
                ", completedTasks=" + completedTasks +
                ", pendingTasks=" + pendingTasks +
                ", completionRatio=" + getCompletionRatio() +
                '}';
    }
}
