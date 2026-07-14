package com.warehouse.system.service;

import com.warehouse.system.dto.product.ProductRequest;
import com.warehouse.system.dto.product.ProductResponse;
import com.warehouse.system.entity.Category;
import com.warehouse.system.entity.Product;
import com.warehouse.system.exception.BadRequestException;
import com.warehouse.system.exception.NotFoundException;
import com.warehouse.system.repository.CategoryRepository;
import com.warehouse.system.repository.DiscountRepository;
import com.warehouse.system.repository.ProductRepository;
import com.warehouse.system.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private DiscountRepository discountRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Category category;
    private ProductRequest request;

    @BeforeEach
    void setUp() {
        category = Category.builder().id(1L).name("Electronics").build();
        request = new ProductRequest("SKU-100", "Wireless mouse", "Description", BigDecimal.valueOf(19.99), 1L);
    }

    @Test
    void createsProductSuccessfully() {
        when(productRepository.existsBySkuIgnoreCase("SKU-100")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        ProductResponse response = productService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.sku()).isEqualTo("SKU-100");
        assertThat(response.categoryName()).isEqualTo("Electronics");
    }

    @Test
    void throwsWhenSkuAlreadyExists() {
        when(productRepository.existsBySkuIgnoreCase("SKU-100")).thenReturn(true);

        assertThatThrownBy(() -> productService.create(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("SKU-100");

        verify(productRepository, org.mockito.Mockito.never()).save(any());
    }

    @Test
    void throwsWhenCategoryNotFound() {
        when(productRepository.existsBySkuIgnoreCase("SKU-100")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.create(request))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void throwsWhenProductNotFoundById() {
        when(productRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getById(42L))
                .isInstanceOf(NotFoundException.class);
    }
}
