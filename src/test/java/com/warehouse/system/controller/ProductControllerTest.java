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
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    @Test
    void createProduct() {
        ProductRequest request = new ProductRequest("SKU-100", "Wireless mouse", "Description", BigDecimal.valueOf(19.99), 1L);
        ProductResponse response = ProductResponse.builder().id(1L).sku("SKU-100").build();

        when(productService.create(request)).thenReturn(response);

        ResponseEntity<ProductResponse> result = productController.create(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(1L, result.getBody().id());
    }
}
