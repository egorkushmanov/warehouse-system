package com.warehouse.system.controller;

import com.warehouse.system.dto.discount.DiscountRequest;
import com.warehouse.system.dto.discount.DiscountResponse;
import com.warehouse.system.service.DiscountService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DiscountControllerTest {

    @Mock private DiscountService discountService;
    @InjectMocks private DiscountController discountController;

    @Test
    void getAll() {
        when(discountService.getAll()).thenReturn(List.of());
        var response = discountController.getAll();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void getById() {
        when(discountService.getById(1L)).thenReturn(DiscountResponse.builder().id(1L).build());
        var response = discountController.getById(1L);
        assertThat(response.getBody().id()).isEqualTo(1L);
    }

    @Test
    void create() {
        DiscountRequest request = new DiscountRequest(1L, 10, null, null);
        DiscountResponse resp = DiscountResponse.builder().id(1L).discountPercent(10).build();
        when(discountService.create(request)).thenReturn(resp);
        var response = discountController.create(request);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    @Test
    void update() {
        DiscountRequest request = new DiscountRequest(1L, 20, null, null);
        DiscountResponse resp = DiscountResponse.builder().id(1L).discountPercent(20).build();
        when(discountService.update(1L, request)).thenReturn(resp);
        var response = discountController.update(1L, request);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void delete() {
        var response = discountController.delete(1L);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }
}
