package com.warehouse.system.service;

import com.warehouse.system.dto.discount.DiscountRequest;
import com.warehouse.system.entity.Discount;
import com.warehouse.system.entity.Product;
import com.warehouse.system.exception.BadRequestException;
import com.warehouse.system.repository.DiscountRepository;
import com.warehouse.system.repository.ProductRepository;
import com.warehouse.system.service.impl.DiscountServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DiscountServiceImplTest {

    @Mock private DiscountRepository discountRepository;
    @Mock private ProductRepository productRepository;

    @InjectMocks private DiscountServiceImpl discountService;

    @Test
    void calculateDiscountedPrice_ActiveDiscount_ReturnsReducedPrice() {
        Long productId = 1L;
        Product product = Product.builder().id(productId).price(new BigDecimal("100.00")).build();
        Discount discount = Discount.builder().discountPercent(20).build();

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(discountRepository.findActiveDiscount(eq(productId), any(LocalDateTime.class)))
                .thenReturn(Optional.of(discount));

        BigDecimal result = discountService.calculateDiscountedPrice(productId);

        assertEquals(new BigDecimal("80.00"), result);
    }

    @Test
    void calculateDiscountedPrice_NoActiveDiscount_ReturnsOriginalPrice() {
        Long productId = 1L;
        Product product = Product.builder().id(productId).price(new BigDecimal("100.00")).build();

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(discountRepository.findActiveDiscount(eq(productId), any(LocalDateTime.class)))
                .thenReturn(Optional.empty());

        BigDecimal result = discountService.calculateDiscountedPrice(productId);

        assertEquals(new BigDecimal("100.00"), result);
    }

    @Test
    void createDiscount_InvalidPeriodThrowsBadRequest() {
        LocalDateTime now = LocalDateTime.now();
        DiscountRequest request = new DiscountRequest(1L, 20, now, now);

        assertThrows(BadRequestException.class, () -> discountService.create(request));
    }

    @Test
    void createDiscount_OverlappingPeriodThrowsBadRequest() {
        LocalDateTime now = LocalDateTime.now();
        DiscountRequest request = new DiscountRequest(1L, 20, now, now.plusDays(1));
        when(discountRepository.existsOverlappingDiscount(eq(1L), eq(now), eq(now.plusDays(1)), eq(null)))
                .thenReturn(true);

        assertThrows(BadRequestException.class, () -> discountService.create(request));
    }
}
