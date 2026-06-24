package com.trimanagepro.service.sorting;

import com.trimanagepro.domain.Task;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete Strategy: Sort tasks by Title
 * Order: Alphabetical (case-insensitive)
 */
public class SortByTitleStrategy implements TaskSortStrategy {
    
    @Override
    public List<Task> sort(List<Task> tasks) {
        return tasks.stream()
                .sorted(Comparator.comparing(
                        Task::getTitle,
                        String.CASE_INSENSITIVE_ORDER
                ))
                .collect(Collectors.toList());
    }
}
