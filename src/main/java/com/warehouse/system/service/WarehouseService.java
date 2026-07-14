package com.warehouse.system.service;

import com.warehouse.system.dto.warehouse.WarehouseRequest;
import com.warehouse.system.dto.warehouse.WarehouseResponse;

import java.util.List;

public interface WarehouseService {
    WarehouseResponse create(WarehouseRequest request);
    WarehouseResponse update(Long id, WarehouseRequest request);
    WarehouseResponse getById(Long id);
    List<WarehouseResponse> getAll();
    void delete(Long id);
}
