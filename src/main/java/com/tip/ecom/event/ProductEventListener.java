package com.tip.ecom.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Observer pattern listener – reacts to product domain events.
 * In production this would trigger notifications, search-index updates, etc.
 */
@Component
@Slf4j
public class ProductEventListener {

    @EventListener
    @Async
    public void onProductCreated(ProductCreatedEvent event) {
        log.info("[EVENT] Product created — id={}, sku={}, name={}",
                event.getProduct().getId(),
                event.getProduct().getSku(),
                event.getProduct().getName());
        // Extension point: send email, update Elasticsearch, push to Kafka, etc.
    }
}
