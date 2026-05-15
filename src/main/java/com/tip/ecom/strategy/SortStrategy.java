package com.tip.ecom.strategy;

import org.springframework.data.domain.Sort;

/**
 * Strategy pattern – defines the contract for all sort strategies.
 * Each concrete implementation encapsulates a specific sorting algorithm
 * (field + direction) without exposing that logic to callers.
 */
public interface SortStrategy {

    /** Unique key used to look up this strategy (e.g. "price_asc"). */
    String getStrategyName();

    /** Builds the {@link Sort} object applied to paginated JPA queries. */
    Sort buildSort();
}
