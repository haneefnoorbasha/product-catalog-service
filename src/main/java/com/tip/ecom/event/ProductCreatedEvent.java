package com.tip.ecom.event;

import com.tip.ecom.dto.response.ProductResponse;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Observer pattern – published when a product is successfully created.
 * Any number of listeners can react without coupling to the service.
 */
@Getter
public class ProductCreatedEvent extends ApplicationEvent {

    private final ProductResponse product;

    public ProductCreatedEvent(Object source, ProductResponse product) {
        super(source);
        this.product = product;
    }
}
