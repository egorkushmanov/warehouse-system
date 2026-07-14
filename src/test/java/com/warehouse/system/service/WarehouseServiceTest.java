package com.warehouse.system.service;

import com.warehouse.system.dto.warehouse.WarehouseRequest;
import com.warehouse.system.dto.warehouse.WarehouseResponse;
import com.warehouse.system.entity.Warehouse;
import com.warehouse.system.exception.BadRequestException;
import com.warehouse.system.exception.NotFoundException;
import com.warehouse.system.repository.WarehouseRepository;
import com.warehouse.system.service.impl.WarehouseServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WarehouseServiceTest {

    @Mock private WarehouseRepository warehouseRepository;

    @InjectMocks private WarehouseServiceImpl warehouseService;

    @Test
    void create_Success() {
        WarehouseRequest request = new WarehouseRequest("Main Warehouse", "123 Main St");
        when(warehouseRepository.existsByNameIgnoreCase("Main Warehouse")).thenReturn(false);
        when(warehouseRepository.save(any(Warehouse.class))).thenAnswer(inv -> {
            Warehouse w = inv.getArgument(0);
            w.setId(1L);
            return w;
        });

        WarehouseResponse response = warehouseService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Main Warehouse");
    }

    @Test
    void create_DuplicateName_ThrowsBadRequest() {
        WarehouseRequest request = new WarehouseRequest("Main", "Address");
        when(warehouseRepository.existsByNameIgnoreCase("Main")).thenReturn(true);

        assertThatThrownBy(() -> warehouseService.create(request))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void getById_Success() {
        Warehouse warehouse = Warehouse.builder().id(1L).name("Main").address("Addr").build();
        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(warehouse));

        WarehouseResponse response = warehouseService.getById(1L);

        assertThat(response.name()).isEqualTo("Main");
    }

    @Test
    void getById_ThrowsNotFound() {
        when(warehouseRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> warehouseService.getById(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getAll_ReturnsList() {
        when(warehouseRepository.findAll()).thenReturn(List.of(
                Warehouse.builder().id(1L).name("WH1").build(),
                Warehouse.builder().id(2L).name("WH2").build()
        ));

        List<WarehouseResponse> result = warehouseService.getAll();

        assertThat(result).hasSize(2);
    }

    @Test
    void update_Success() {
        Warehouse warehouse = Warehouse.builder().id(1L).name("Old").address("Old addr").build();
        WarehouseRequest request = new WarehouseRequest("New", "New addr");
        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(warehouse));
        when(warehouseRepository.save(any(Warehouse.class))).thenAnswer(inv -> inv.getArgument(0));

        WarehouseResponse response = warehouseService.update(1L, request);

        assertThat(response.name()).isEqualTo("New");
    }

    @Test
    void delete_Success() {
        Warehouse warehouse = Warehouse.builder().id(1L).build();
        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(warehouse));

        warehouseService.delete(1L);

        verify(warehouseRepository).delete(warehouse);
    }

    @Test
    void delete_ThrowsNotFound() {
        when(warehouseRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> warehouseService.delete(99L))
                .isInstanceOf(NotFoundException.class);
    }
}
