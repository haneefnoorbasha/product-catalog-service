package com.tip.ecom.mapper;

import com.tip.ecom.dto.request.ProductRequest;
import com.tip.ecom.dto.request.ProductUpdateRequest;
import com.tip.ecom.dto.response.ProductResponse;
import com.tip.ecom.entity.Product;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper/Transformer pattern — centralises all conversions between the
 * persistence entity and the inbound/outbound DTOs.
 *
 * Keeps entity, request, and response models fully decoupled from each other.
 */
@Component
public class ProductMapper {

    public Product toEntity(ProductRequest request) {
        return Product.builder()
                .name(request.getName())
                .sku(request.getSku())
                .description(request.getDescription())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .category(request.getCategory())
                .build();
    }

    public ProductResponse toResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .sku(product.getSku())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .category(product.getCategory())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    public List<ProductResponse> toResponseList(List<Product> products) {
        return products.stream().map(this::toResponse).toList();
    }

    /**
     * Partial update — only non-null fields from the request overwrite the entity.
     * Implements the same null-safe merge behaviour as MapStruct's
     * {@code NullValuePropertyMappingStrategy.IGNORE}.
     */
    public void updateEntityFromRequest(ProductUpdateRequest request, Product product) {
        if (request.getName()          != null) product.setName(request.getName());
        if (request.getDescription()   != null) product.setDescription(request.getDescription());
        if (request.getPrice()         != null) product.setPrice(request.getPrice());
        if (request.getStockQuantity() != null) product.setStockQuantity(request.getStockQuantity());
        if (request.getCategory()      != null) product.setCategory(request.getCategory());
    }
}
