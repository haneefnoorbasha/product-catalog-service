package com.tip.ecom;

import com.tip.ecom.dto.request.ProductRequest;
import com.tip.ecom.dto.response.ProductResponse;
import com.tip.ecom.exception.DuplicateSkuException;
import com.tip.ecom.exception.ProductNotFoundException;
import com.tip.ecom.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ProductCatalogServiceApplicationTests {

    @Autowired
    private ProductService productService;

    @Test
    void contextLoads() {
    }

    @Test
    void createProduct_success() {
        ProductRequest req = buildRequest("Test Widget", "TST-001");
        ProductResponse res = productService.createProduct(req);

        assertThat(res.getId()).isNotNull();
        assertThat(res.getName()).isEqualTo("Test Widget");
        assertThat(res.getSku()).isEqualTo("TST-001");
        assertThat(res.getCreatedAt()).isNotNull();
    }

    @Test
    void createProduct_duplicateSku_throwsException() {
        productService.createProduct(buildRequest("Widget A", "DUP-SKU"));
        assertThatThrownBy(() -> productService.createProduct(buildRequest("Widget B", "DUP-SKU")))
                .isInstanceOf(DuplicateSkuException.class);
    }

    @Test
    void getProductById_notFound_throwsException() {
        assertThatThrownBy(() -> productService.getProductById(99999L))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void deleteProduct_thenGetById_throwsException() {
        ProductResponse created = productService.createProduct(buildRequest("Temp", "TMP-DEL"));
        productService.deleteProduct(created.getId());
        assertThatThrownBy(() -> productService.getProductById(created.getId()))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void getAllProducts_returnsPaginatedResult() {
        var paged = productService.getAllProducts(0, 5, "name_asc");
        assertThat(paged).isNotNull();
        assertThat(paged.getSize()).isEqualTo(5);
    }

    private ProductRequest buildRequest(String name, String sku) {
        return ProductRequest.builder()
                .name(name)
                .sku(sku)
                .description("Test product")
                .price(new BigDecimal("9.99"))
                .stockQuantity(10)
                .category("Test")
                .build();
    }
}
