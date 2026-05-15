package com.tip.ecom.strategy.impl;

import com.tip.ecom.constants.AppConstants;
import com.tip.ecom.strategy.SortStrategy;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class PriceAscSortStrategy implements SortStrategy {

    @Override
    public String getStrategyName() {
        return AppConstants.SORT_PRICE_ASC;
    }

    @Override
    public Sort buildSort() {
        return Sort.by(Sort.Direction.ASC, "price");
    }
}
