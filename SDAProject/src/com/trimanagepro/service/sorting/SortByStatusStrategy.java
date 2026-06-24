package com.trimanagepro.service.sorting;

import com.trimanagepro.domain.Task;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete Strategy: Sort tasks by Status
 * Order: PENDING → IN_PROGRESS → COMPLETED
 */
public class SortByStatusStrategy implements TaskSortStrategy {
    
    @Override
    public List<Task> sort(List<Task> tasks) {
        return tasks.stream()
                .sorted(Comparator.comparing(task -> task.getStatus().ordinal()))
                .collect(Collectors.toList());
    }
}
