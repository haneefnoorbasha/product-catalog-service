package com.tip.ecom.service;

import com.tip.ecom.dto.request.ProductRequest;
import com.tip.ecom.dto.request.ProductUpdateRequest;
import com.tip.ecom.dto.response.PagedResponse;
import com.tip.ecom.dto.response.ProductResponse;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    ProductResponse getProductById(Long id);

    ProductResponse getProductBySku(String sku);

    ProductResponse updateProduct(Long id, ProductUpdateRequest request);

    void deleteProduct(Long id);

    PagedResponse<ProductResponse> getAllProducts(int page, int size, String sortBy);

    PagedResponse<ProductResponse> getProductsByCategory(String category, int page, int size, String sortBy);

    PagedResponse<ProductResponse> searchByName(String name, int page, int size, String sortBy);
}
