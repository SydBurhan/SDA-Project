package com.trimanagepro.service.sorting;

import com.trimanagepro.domain.Task;
import java.util.List;

/**
 * Strategy Pattern Interface for Task Sorting
 * 
 * This interface defines the contract for all sorting strategies.
 * Each concrete implementation provides a different sorting algorithm.
 */
public interface TaskSortStrategy {
    
    /**
     * Sorts a list of tasks according to the specific strategy.
     * 
     * @param tasks The list of tasks to sort
     * @return A new sorted list of tasks
     */
    List<Task> sort(List<Task> tasks);
}
