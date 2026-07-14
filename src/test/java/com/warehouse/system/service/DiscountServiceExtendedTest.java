package com.warehouse.system.service;

import com.warehouse.system.dto.discount.DiscountRequest;
import com.warehouse.system.dto.discount.DiscountResponse;
import com.warehouse.system.entity.Discount;
import com.warehouse.system.entity.Product;
import com.warehouse.system.exception.BadRequestException;
import com.warehouse.system.exception.NotFoundException;
import com.warehouse.system.repository.DiscountRepository;
import com.warehouse.system.repository.ProductRepository;
import com.warehouse.system.service.impl.DiscountServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DiscountServiceExtendedTest {

    @Mock private DiscountRepository discountRepository;
    @Mock private ProductRepository productRepository;

    @InjectMocks private DiscountServiceImpl discountService;

    @Test
    void getAll_ReturnsList() {
        Product product = Product.builder().id(1L).name("Test").build();
        Discount discount = Discount.builder().id(1L).product(product).discountPercent(10).build();
        when(discountRepository.findAll()).thenReturn(List.of(discount));

        List<DiscountResponse> result = discountService.getAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).productName()).isEqualTo("Test");
    }

    @Test
    void getById_Success() {
        Product product = Product.builder().id(1L).name("Test").build();
        Discount discount = Discount.builder().id(1L).product(product).discountPercent(15).build();
        when(discountRepository.findById(1L)).thenReturn(Optional.of(discount));

        DiscountResponse response = discountService.getById(1L);

        assertThat(response.discountPercent()).isEqualTo(15);
    }

    @Test
    void getById_NotFound_ThrowsNotFound() {
        when(discountRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> discountService.getById(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void update_Success() {
        LocalDateTime now = LocalDateTime.now();
        DiscountRequest request = new DiscountRequest(1L, 25, now, now.plusDays(5));
        Product product = Product.builder().id(1L).name("Test").build();
        Discount discount = Discount.builder().id(1L).product(product).discountPercent(10).build();
        when(discountRepository.findById(1L)).thenReturn(Optional.of(discount));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(discountRepository.save(any(Discount.class))).thenAnswer(inv -> inv.getArgument(0));

        DiscountResponse response = discountService.update(1L, request);

        assertThat(response.discountPercent()).isEqualTo(25);
    }

    @Test
    void update_NotFound_ThrowsNotFound() {
        LocalDateTime now = LocalDateTime.now();
        DiscountRequest request = new DiscountRequest(1L, 25, now, now.plusDays(5));
        when(discountRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> discountService.update(99L, request))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void delete_Success() {
        Product product = Product.builder().id(1L).name("Test").build();
        Discount discount = Discount.builder().id(1L).product(product).build();
        when(discountRepository.findById(1L)).thenReturn(Optional.of(discount));

        discountService.delete(1L);

        verify(discountRepository).delete(discount);
    }

    @Test
    void delete_NotFound_ThrowsNotFound() {
        when(discountRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> discountService.delete(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void create_Success() {
        LocalDateTime now = LocalDateTime.now();
        DiscountRequest request = new DiscountRequest(1L, 20, now, now.plusDays(10));
        Product product = Product.builder().id(1L).name("Test").build();
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(discountRepository.save(any(Discount.class))).thenAnswer(inv -> {
            Discount d = inv.getArgument(0);
            d.setId(1L);
            return d;
        });

        DiscountResponse response = discountService.create(request);

        assertThat(response.discountPercent()).isEqualTo(20);
        assertThat(response.productName()).isEqualTo("Test");
    }

    @Test
    void create_ProductNotFound_ThrowsNotFound() {
        LocalDateTime now = LocalDateTime.now();
        DiscountRequest request = new DiscountRequest(99L, 20, now, now.plusDays(10));
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> discountService.create(request))
                .isInstanceOf(NotFoundException.class);
    }
}
