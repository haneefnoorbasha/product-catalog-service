package com.tip.ecom.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Value
@Builder
@Schema(description = "Product data returned in API responses")
public class ProductResponse {

    @Schema(description = "Unique product identifier", example = "1")
    Long id;

    @Schema(description = "Product display name", example = "Wireless Headphones Pro")
    String name;

    @Schema(description = "Stock Keeping Unit", example = "WHP-2024-BLK")
    String sku;

    @Schema(description = "Product description")
    String description;

    @Schema(description = "Price in USD", example = "129.99")
    BigDecimal price;

    @Schema(description = "Available stock", example = "50")
    Integer stockQuantity;

    @Schema(description = "Product category", example = "Electronics")
    String category;

    @Schema(description = "Record creation timestamp")
    LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    LocalDateTime updatedAt;
}
