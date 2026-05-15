package com.tip.ecom.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    PRODUCT_NOT_FOUND("PRODUCT_001", "Product not found",          HttpStatus.NOT_FOUND),
    DUPLICATE_SKU    ("PRODUCT_002", "SKU already exists",         HttpStatus.CONFLICT),
    INVALID_REQUEST  ("PRODUCT_003", "Invalid request payload",    HttpStatus.BAD_REQUEST),
    VALIDATION_FAILED("PRODUCT_004", "Request validation failed",  HttpStatus.UNPROCESSABLE_ENTITY),
    INTERNAL_ERROR   ("SYSTEM_001",  "An unexpected error occurred", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String code;
    private final String defaultMessage;
    private final HttpStatus httpStatus;
}
