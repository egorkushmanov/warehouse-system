package com.warehouse.system.controller;

import com.warehouse.system.dto.warehouse.WarehouseRequest;
import com.warehouse.system.dto.warehouse.WarehouseResponse;
import com.warehouse.system.service.WarehouseService;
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
class WarehouseControllerTest {

    @Mock private WarehouseService warehouseService;
    @InjectMocks private WarehouseController warehouseController;

    @Test
    void getAll() {
        when(warehouseService.getAll()).thenReturn(List.of());
        var response = warehouseController.getAll();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void getById() {
        when(warehouseService.getById(1L)).thenReturn(WarehouseResponse.builder().id(1L).name("Main").build());
        var response = warehouseController.getById(1L);
        assertThat(response.getBody().id()).isEqualTo(1L);
    }

    @Test
    void create() {
        WarehouseRequest request = new WarehouseRequest("New", "Address");
        WarehouseResponse resp = WarehouseResponse.builder().id(1L).name("New").build();
        when(warehouseService.create(request)).thenReturn(resp);
        var response = warehouseController.create(request);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().name()).isEqualTo("New");
    }

    @Test
    void update() {
        WarehouseRequest request = new WarehouseRequest("Updated", "Addr");
        WarehouseResponse resp = WarehouseResponse.builder().id(1L).name("Updated").build();
        when(warehouseService.update(1L, request)).thenReturn(resp);
        var response = warehouseController.update(1L, request);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void delete() {
        var response = warehouseController.delete(1L);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }
}
