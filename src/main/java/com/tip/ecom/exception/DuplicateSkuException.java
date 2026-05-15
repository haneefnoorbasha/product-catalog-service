package com.tip.ecom.exception;

public class DuplicateSkuException extends BusinessException {

    public DuplicateSkuException(String sku) {
        super(ErrorCode.DUPLICATE_SKU, "A product with SKU '" + sku + "' already exists");
    }
}
