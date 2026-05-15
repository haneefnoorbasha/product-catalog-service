package com.tip.ecom.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
@Schema(description = "Request payload for creating a new product")
public class ProductRequest {

    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Schema(description = "Product display name", example = "Wireless Headphones Pro")
    String name;

    @NotBlank(message = "SKU is required")
    @Size(min = 3, max = 50, message = "SKU must be between 3 and 50 characters")
    @Pattern(regexp = "^[A-Z0-9\\-]+$", message = "SKU must contain only uppercase letters, digits, and hyphens")
    @Schema(description = "Stock Keeping Unit – unique product identifier", example = "WHP-2024-BLK")
    String sku;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    @Schema(description = "Product description", example = "Premium noise-cancelling wireless headphones")
    String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    @Digits(integer = 8, fraction = 2, message = "Price format invalid (max 8 integer, 2 decimal digits)")
    @Schema(description = "Product price in USD", example = "129.99")
    BigDecimal price;

    @NotNull(message = "Stock quantity is required")
    @Min(value = 0, message = "Stock quantity cannot be negative")
    @Schema(description = "Available stock quantity", example = "50")
    Integer stockQuantity;

    @NotBlank(message = "Category is required")
    @Size(min = 2, max = 50, message = "Category must be between 2 and 50 characters")
    @Schema(description = "Product category", example = "Electronics")
    String category;
}
