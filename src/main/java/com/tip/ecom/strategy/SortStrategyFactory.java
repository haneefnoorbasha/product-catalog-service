package com.tip.ecom.strategy;

import com.tip.ecom.constants.AppConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Factory for SortStrategy instances.
 * Spring auto-injects all {@link SortStrategy} beans; they are indexed by
 * their strategy name so lookup is O(1). Unknown names fall back to the
 * default (name_asc) and are logged for observability.
 */
@Component
@Slf4j
public class SortStrategyFactory {

    private final Map<String, SortStrategy> strategyMap;
    private final SortStrategy defaultStrategy;

    public SortStrategyFactory(List<SortStrategy> strategies) {
        this.strategyMap = strategies.stream()
                .collect(Collectors.toMap(SortStrategy::getStrategyName, Function.identity()));
        this.defaultStrategy = this.strategyMap.get(AppConstants.SORT_NAME_ASC);
        log.info("SortStrategyFactory registered {} strategies: {}",
                strategyMap.size(), strategyMap.keySet());
    }

    public SortStrategy getStrategy(String name) {
        SortStrategy strategy = strategyMap.get(name);
        if (strategy == null) {
            log.warn("Unknown sort strategy '{}', falling back to default '{}'",
                    name, AppConstants.SORT_NAME_ASC);
            return defaultStrategy;
        }
        return strategy;
    }
}
