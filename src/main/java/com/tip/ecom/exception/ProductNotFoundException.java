package com.tip.ecom.exception;

public class ProductNotFoundException extends BusinessException {

    public ProductNotFoundException(Long id) {
        super(ErrorCode.PRODUCT_NOT_FOUND, "Product not found with id: " + id);
    }

    public ProductNotFoundException(String field, String value) {
        super(ErrorCode.PRODUCT_NOT_FOUND, "Product not found with " + field + ": " + value);
    }
}
