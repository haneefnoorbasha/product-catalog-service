package com.tip.ecom.service.impl;

import com.tip.ecom.dto.request.ProductRequest;
import com.tip.ecom.dto.request.ProductUpdateRequest;
import com.tip.ecom.dto.response.PagedResponse;
import com.tip.ecom.dto.response.ProductResponse;
import com.tip.ecom.entity.Product;
import com.tip.ecom.event.ProductCreatedEvent;
import com.tip.ecom.exception.DuplicateSkuException;
import com.tip.ecom.exception.ProductNotFoundException;
import com.tip.ecom.mapper.ProductMapper;
import com.tip.ecom.repository.ProductRepository;
import com.tip.ecom.service.ProductService;
import com.tip.ecom.strategy.SortStrategyFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository     productRepository;
    private final ProductMapper         productMapper;
    private final SortStrategyFactory   sortStrategyFactory;
    private final ApplicationEventPublisher eventPublisher;

    // ── Write operations ──────────────────────────────────────────────────────

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        log.debug("Creating product with SKU: {}", request.getSku());

        if (productRepository.existsBySku(request.getSku())) {
            throw new DuplicateSkuException(request.getSku());
        }

        Product product  = productMapper.toEntity(request);
        Product saved    = productRepository.save(product);
        ProductResponse response = productMapper.toResponse(saved);

        // Observer pattern: notify listeners asynchronously
        eventPublisher.publishEvent(new ProductCreatedEvent(this, response));

        log.info("Product created — id={}, sku={}", saved.getId(), saved.getSku());
        return response;
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductUpdateRequest request) {
        log.debug("Updating product id={}", id);

        Product product = findProductOrThrow(id);
        productMapper.updateEntityFromRequest(request, product);
        Product updated = productRepository.save(product);

        log.info("Product updated — id={}", updated.getId());
        return productMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        log.debug("Deleting product id={}", id);
        Product product = findProductOrThrow(id);
        productRepository.delete(product);
        log.info("Product deleted — id={}", id);
    }

    // ── Read operations ───────────────────────────────────────────────────────

    @Override
    public ProductResponse getProductById(Long id) {
        log.debug("Fetching product id={}", id);
        return productMapper.toResponse(findProductOrThrow(id));
    }

    @Override
    public ProductResponse getProductBySku(String sku) {
        log.debug("Fetching product sku={}", sku);
        return productRepository.findBySku(sku)
                .map(productMapper::toResponse)
                .orElseThrow(() -> new ProductNotFoundException("sku", sku));
    }

    @Override
    public PagedResponse<ProductResponse> getAllProducts(int page, int size, String sortBy) {
        log.debug("Fetching all products — page={}, size={}, sort={}", page, size, sortBy);
        Pageable pageable = buildPageable(page, size, sortBy);
        Page<ProductResponse> pageResult = productRepository
                .findAll(pageable)
                .map(productMapper::toResponse);
        return PagedResponse.of(pageResult);
    }

    @Override
    public PagedResponse<ProductResponse> getProductsByCategory(
            String category, int page, int size, String sortBy) {
        log.debug("Fetching products by category='{}' — page={}, size={}, sort={}",
                category, page, size, sortBy);
        Pageable pageable = buildPageable(page, size, sortBy);
        Page<ProductResponse> pageResult = productRepository
                .findByCategoryIgnoreCase(category, pageable)
                .map(productMapper::toResponse);
        return PagedResponse.of(pageResult);
    }

    @Override
    public PagedResponse<ProductResponse> searchByName(
            String name, int page, int size, String sortBy) {
        log.debug("Searching products by name='{}' — page={}, size={}, sort={}", name, page, size, sortBy);
        Pageable pageable = buildPageable(page, size, sortBy);
        Page<ProductResponse> pageResult = productRepository
                .findByNameContainingIgnoreCase(name, pageable)
                .map(productMapper::toResponse);
        return PagedResponse.of(pageResult);
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private Pageable buildPageable(int page, int size, String sortBy) {
        return PageRequest.of(page, size, sortStrategyFactory.getStrategy(sortBy).buildSort());
    }
}
