package com.warehouse.system.service;

import com.warehouse.system.dto.discount.DiscountRequest;
import com.warehouse.system.dto.discount.DiscountResponse;
import java.math.BigDecimal;
import java.util.List;

public interface DiscountService {
    DiscountResponse create(DiscountRequest request);
    DiscountResponse update(Long id, DiscountRequest request);
    DiscountResponse getById(Long id);
    List<DiscountResponse> getAll();
    void delete(Long id);
    BigDecimal calculateDiscountedPrice(Long productId);
}
