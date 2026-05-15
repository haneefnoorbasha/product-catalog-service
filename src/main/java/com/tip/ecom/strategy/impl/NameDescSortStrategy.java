package com.tip.ecom.strategy.impl;

import com.tip.ecom.constants.AppConstants;
import com.tip.ecom.strategy.SortStrategy;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class NameDescSortStrategy implements SortStrategy {

    @Override
    public String getStrategyName() {
        return AppConstants.SORT_NAME_DESC;
    }

    @Override
    public Sort buildSort() {
        return Sort.by(Sort.Direction.DESC, "name");
    }
}
