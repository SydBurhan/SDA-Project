package com.trimanagepro.service.sorting;

import com.trimanagepro.domain.Task;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete Strategy: Sort tasks by Priority
 * Order: HIGH → MEDIUM → LOW
 */
public class SortByPriorityStrategy implements TaskSortStrategy {
    
    @Override
    public List<Task> sort(List<Task> tasks) {
        return tasks.stream()
                .sorted(Comparator.comparing(task -> task.getPriority().ordinal()))
                .collect(Collectors.toList());
    }
}
