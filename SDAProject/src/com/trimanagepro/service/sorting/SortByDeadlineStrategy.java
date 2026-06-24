package com.trimanagepro.service.sorting;

import com.trimanagepro.domain.Task;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete Strategy: Sort tasks by Deadline
 * Order: Soonest deadline first, null deadlines last
 */
public class SortByDeadlineStrategy implements TaskSortStrategy {
    
    @Override
    public List<Task> sort(List<Task> tasks) {
        return tasks.stream()
                .sorted(Comparator.comparing(
                        Task::getDeadline,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ))
                .collect(Collectors.toList());
    }
}
