package com.tip.ecom.controller;

import com.tip.ecom.constants.AppConstants;
import com.tip.ecom.dto.request.ProductRequest;
import com.tip.ecom.dto.request.ProductUpdateRequest;
import com.tip.ecom.dto.response.ApiResponse;
import com.tip.ecom.dto.response.PagedResponse;
import com.tip.ecom.dto.response.ProductResponse;
import com.tip.ecom.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(AppConstants.PRODUCTS_PATH)
@Validated
@Slf4j
@RequiredArgsConstructor
@Tag(name = "Products", description = "CRUD and search operations for the product catalog")
public class ProductController {

    private final ProductService productService;

    // ── Create ────────────────────────────────────────────────────────────────

    @PostMapping
    @Operation(summary = "Create product", description = "Adds a new product to the catalog. SKU must be unique.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Product created"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "SKU already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Validation failed")
    })
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody ProductRequest request) {
        log.info("POST /products — name={}, sku={}", request.getName(), request.getSku());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(productService.createProduct(request)));
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Product found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Not found")
    })
    public ResponseEntity<ApiResponse<ProductResponse>> getById(
            @PathVariable @Positive(message = "ID must be a positive number") Long id) {
        log.info("GET /products/{}", id);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.PRODUCT_FETCHED,
                productService.getProductById(id)));
    }

    @GetMapping("/sku/{sku}")
    @Operation(summary = "Get product by SKU")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Product found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Not found")
    })
    public ResponseEntity<ApiResponse<ProductResponse>> getBySku(
            @PathVariable @NotBlank(message = "SKU must not be blank") String sku) {
        log.info("GET /products/sku/{}", sku);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.PRODUCT_FETCHED,
                productService.getProductBySku(sku)));
    }

    @GetMapping
    @Operation(summary = "List all products (paginated)",
               description = "Returns a paginated, sorted list of all products. " +
                             "Supported sortBy values: name_asc, name_desc, price_asc, price_desc, newest, oldest.")
    public ResponseEntity<ApiResponse<PagedResponse<ProductResponse>>> getAll(
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") @Min(0) int page,

            @Parameter(description = "Page size (1–100)")
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,

            @Parameter(description = "Sort strategy key")
            @RequestParam(defaultValue = AppConstants.SORT_NAME_ASC) String sortBy) {
        log.info("GET /products — page={}, size={}, sortBy={}", page, size, sortBy);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.PRODUCTS_FETCHED,
                productService.getAllProducts(page, size, sortBy)));
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "List products by category (paginated)")
    public ResponseEntity<ApiResponse<PagedResponse<ProductResponse>>> getByCategory(
            @PathVariable @NotBlank String category,
            @RequestParam(defaultValue = "0")  @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = AppConstants.SORT_NAME_ASC) String sortBy) {
        log.info("GET /products/category/{} — page={}, size={}, sortBy={}", category, page, size, sortBy);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.PRODUCTS_FETCHED,
                productService.getProductsByCategory(category, page, size, sortBy)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search products by name (paginated)")
    public ResponseEntity<ApiResponse<PagedResponse<ProductResponse>>> search(
            @Parameter(description = "Partial product name to search", required = true)
            @RequestParam @NotBlank(message = "Search name must not be blank") String name,
            @RequestParam(defaultValue = "0")  @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = AppConstants.SORT_NAME_ASC) String sortBy) {
        log.info("GET /products/search?name={}", name);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.PRODUCTS_FETCHED,
                productService.searchByName(name, page, size, sortBy)));
    }

    // ── Update ────────────────────────────────────────────────────────────────

    @PutMapping("/{id}")
    @Operation(summary = "Update product", description = "Partial update — only supplied fields are changed.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Product updated"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Validation failed")
    })
    public ResponseEntity<ApiResponse<ProductResponse>> update(
            @PathVariable @Positive Long id,
            @Valid @RequestBody ProductUpdateRequest request) {
        log.info("PUT /products/{}", id);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.PRODUCT_UPDATED,
                productService.updateProduct(id, request)));
    }

    // ── Delete ────────────────────────────────────────────────────────────────

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Product deleted"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Not found")
    })
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable @Positive Long id) {
        log.info("DELETE /products/{}", id);
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.noContent(AppConstants.PRODUCT_DELETED));
    }
}
