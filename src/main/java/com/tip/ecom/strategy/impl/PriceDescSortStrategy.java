package com.tip.ecom.strategy.impl;

import com.tip.ecom.constants.AppConstants;
import com.tip.ecom.strategy.SortStrategy;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class PriceDescSortStrategy implements SortStrategy {

    @Override
    public String getStrategyName() {
        return AppConstants.SORT_PRICE_DESC;
    }

    @Override
    public Sort buildSort() {
        return Sort.by(Sort.Direction.DESC, "price");
    }
}
