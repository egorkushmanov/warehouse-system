package com.warehouse.system.service;

import com.warehouse.system.dto.common.PageResponse;
import com.warehouse.system.dto.product.ProductRequest;
import com.warehouse.system.dto.product.ProductResponse;
import org.springframework.data.domain.Pageable;

public interface ProductService {
    ProductResponse create(ProductRequest request);
    ProductResponse update(Long id, ProductRequest request);
    ProductResponse getById(Long id);
    PageResponse<ProductResponse> getAll(Long categoryId, Pageable pageable);
    void delete(Long id);
}
