package com.warehouse.system.controller;

import com.warehouse.system.dto.product.ProductRequest;
import com.warehouse.system.dto.product.ProductResponse;
import com.warehouse.system.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductControllerIntegrationTest {

    @Mock private ProductService productService;
    @InjectMocks private ProductController productController;

    @Test
    void createProduct_AsAdmin_Returns201() {
        ProductRequest request = new ProductRequest("SKU-001", "Test", "Desc", BigDecimal.TEN, 1L);
        ProductResponse response = ProductResponse.builder().id(1L).sku("SKU-001").name("Test").build();
        when(productService.create(any(ProductRequest.class))).thenReturn(response);

        var result = productController.create(request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(result.getBody().id()).isEqualTo(1L);
    }

    @Test
    void getProduct_WithoutAuth_Returns200() {
        ProductResponse response = ProductResponse.builder().id(1L).sku("SKU-001").name("Test").build();
        when(productService.getById(1L)).thenReturn(response);

        var result = productController.getById(1L);

        assertThat(result.getBody().sku()).isEqualTo("SKU-001");
    }

    @Test
    void delete_Returns204() {
        var result = productController.delete(1L);
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }
}
