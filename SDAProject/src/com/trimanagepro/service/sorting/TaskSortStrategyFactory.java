package com.trimanagepro.service.sorting;

import com.trimanagepro.domain.SortOption;

/**
 * Factory Pattern: Creates appropriate sorting strategy based on SortOption
 * 
 * This factory encapsulates the creation logic for strategy objects,
 * providing a clean separation between strategy selection and usage.
 */
public class TaskSortStrategyFactory {
    
    /**
     * Returns the appropriate sorting strategy for the given option.
     * 
     * @param option The sort option selected by the user
     * @return The corresponding TaskSortStrategy implementation
     */
    public static TaskSortStrategy getStrategy(SortOption option) {
        switch (option) {
            case PRIORITY:
                return new SortByPriorityStrategy();
            
            case DEADLINE:
                return new SortByDeadlineStrategy();
            
            case STATUS:
                return new SortByStatusStrategy();
            
            case CATEGORY:
                return new SortByCategoryStrategy();
            
            case TITLE:
            default:
                return new SortByTitleStrategy();
        }
    }
}
