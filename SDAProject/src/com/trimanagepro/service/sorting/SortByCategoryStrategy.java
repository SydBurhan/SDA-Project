package com.trimanagepro.service.sorting;

import com.trimanagepro.domain.Task;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete Strategy: Sort tasks by Category
 * Order: Alphabetical (case-insensitive), null categories last
 */
public class SortByCategoryStrategy implements TaskSortStrategy {
    
    @Override
    public List<Task> sort(List<Task> tasks) {
        return tasks.stream()
                .sorted(Comparator.comparing(
                        task -> task.getCategory() != null ? task.getCategory() : "",
                        String.CASE_INSENSITIVE_ORDER
                ))
                .collect(Collectors.toList());
    }
}
