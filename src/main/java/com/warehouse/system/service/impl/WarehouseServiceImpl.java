package com.warehouse.system.service.impl;

import com.warehouse.system.dto.warehouse.WarehouseRequest;
import com.warehouse.system.dto.warehouse.WarehouseResponse;
import com.warehouse.system.entity.Warehouse;
import com.warehouse.system.exception.BadRequestException;
import com.warehouse.system.exception.NotFoundException;
import com.warehouse.system.repository.WarehouseRepository;
import com.warehouse.system.service.WarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WarehouseServiceImpl implements WarehouseService {

    private final WarehouseRepository warehouseRepository;

    @Override
    @Transactional
    public WarehouseResponse create(WarehouseRequest request) {
        if (warehouseRepository.existsByNameIgnoreCase(request.name())) {
            throw new BadRequestException("Warehouse already exists: " + request.name());
        }
        Warehouse warehouse = Warehouse.builder()
                .name(request.name())
                .address(request.address())
                .build();
        return toResponse(warehouseRepository.save(warehouse));
    }

    @Override
    @Transactional
    public WarehouseResponse update(Long id, WarehouseRequest request) {
        Warehouse warehouse = findEntity(id);
        warehouse.setName(request.name());
        warehouse.setAddress(request.address());
        return toResponse(warehouseRepository.save(warehouse));
    }

    @Override
    @Transactional(readOnly = true)
    public WarehouseResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<WarehouseResponse> getAll() {
        return warehouseRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Warehouse warehouse = findEntity(id);
        warehouseRepository.delete(warehouse);
    }

    private Warehouse findEntity(Long id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Warehouse not found with id: " + id));
    }

    private WarehouseResponse toResponse(Warehouse warehouse) {
        return WarehouseResponse.builder()
                .id(warehouse.getId())
                .name(warehouse.getName())
                .address(warehouse.getAddress())
                .build();
    }
}
