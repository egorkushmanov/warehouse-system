package com.warehouse.system.service;

import com.warehouse.system.dto.common.PageResponse;
import com.warehouse.system.dto.product.ProductRequest;
import com.warehouse.system.dto.product.ProductResponse;
import com.warehouse.system.entity.Category;
import com.warehouse.system.entity.Discount;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.mockito.ArgumentMatchers;

@ExtendWith(MockitoExtension.class)
class ProductServiceExtendedTest {

    @Mock private ProductRepository productRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private DiscountRepository discountRepository;

    @InjectMocks private ProductServiceImpl productService;

    private Category category;
    private Product product;
    private ProductRequest request;

    @BeforeEach
    void setUp() {
        category = Category.builder().id(1L).name("Electronics").build();
        product = Product.builder()
                .id(1L).sku("SKU-100").name("Mouse").description("Desc")
                .price(new BigDecimal("19.99")).category(category)
                .createdAt(LocalDateTime.now()).build();
        request = new ProductRequest("SKU-200", "Keyboard", "KB Desc", new BigDecimal("29.99"), 1L);
    }

    @Test
    void update_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductResponse response = productService.update(1L, request);

        assertThat(response.name()).isEqualTo("Keyboard");
        assertThat(response.sku()).isEqualTo("SKU-200");
    }

    @Test
    void update_ProductNotFound_ThrowsNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService.update(99L, request))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void delete_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        productService.delete(1L);
        verify(productRepository).delete(product);
    }

    @Test
    void delete_NotFound_ThrowsNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService.delete(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getAll_WithoutCategory() {
        PageRequest pageable = PageRequest.of(0, 20);
        when(productRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(product)));
        when(discountRepository.findActiveDiscounts(anyList(), any(LocalDateTime.class))).thenReturn(List.of());

        PageResponse<ProductResponse> result = productService.getAll(null, pageable);

        assertThat(result.content()).hasSize(1);
        assertThat(result.content().get(0).sku()).isEqualTo("SKU-100");
    }

    @Test
    void getAll_WithCategory() {
        PageRequest pageable = PageRequest.of(0, 20);
        when(productRepository.findByCategoryId(1L, pageable)).thenReturn(new PageImpl<>(List.of(product)));
        when(discountRepository.findActiveDiscounts(anyList(), any(LocalDateTime.class))).thenReturn(List.of());

        PageResponse<ProductResponse> result = productService.getAll(1L, pageable);

        assertThat(result.content()).hasSize(1);
        assertThat(result.content().get(0).categoryName()).isEqualTo("Electronics");
    }

    @Test
    void getById_WithActiveDiscount() {
        Discount discount = Discount.builder().discountPercent(10).product(product).build();
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(discountRepository.findActiveDiscount(eq(1L), any(LocalDateTime.class))).thenReturn(Optional.of(discount));

        ProductResponse response = productService.getById(1L);

        assertThat(response.discountPercent()).isEqualTo(10);
        assertThat(response.currentPrice()).isEqualByComparingTo(new BigDecimal("17.99"));
    }

    @Test
    void getById_NoDiscount() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(discountRepository.findActiveDiscount(eq(1L), any(LocalDateTime.class))).thenReturn(Optional.empty());

        ProductResponse response = productService.getById(1L);

        assertThat(response.discountPercent()).isNull();
        assertThat(response.currentPrice()).isEqualByComparingTo(new BigDecimal("19.99"));
    }

    @Test
    void create_WithSkuAlreadyExists_ThrowsBadRequest() {
        when(productRepository.existsBySkuIgnoreCase("SKU-200")).thenReturn(true);
        assertThatThrownBy(() -> productService.create(request))
                .isInstanceOf(BadRequestException.class);
    }
}
