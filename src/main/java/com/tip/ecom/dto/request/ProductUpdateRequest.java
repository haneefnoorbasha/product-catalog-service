package com.tip.ecom.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
@Schema(description = "Request payload for updating an existing product (all fields optional)")
public class ProductUpdateRequest {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Schema(description = "Updated product name", example = "Wireless Headphones Pro Max")
    String name;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    @Schema(description = "Updated description")
    String description;

    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    @Digits(integer = 8, fraction = 2, message = "Price format invalid")
    @Schema(description = "Updated price", example = "149.99")
    BigDecimal price;

    @Min(value = 0, message = "Stock quantity cannot be negative")
    @Schema(description = "Updated stock quantity", example = "75")
    Integer stockQuantity;

    @Size(min = 2, max = 50, message = "Category must be between 2 and 50 characters")
    @Schema(description = "Updated category", example = "Audio Equipment")
    String category;
}
