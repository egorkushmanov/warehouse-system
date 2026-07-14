package com.warehouse.system.service.impl;

import com.warehouse.system.dto.discount.DiscountRequest;
import com.warehouse.system.dto.discount.DiscountResponse;
import com.warehouse.system.entity.Discount;
import com.warehouse.system.entity.Product;
import com.warehouse.system.exception.BadRequestException;
import com.warehouse.system.exception.NotFoundException;
import com.warehouse.system.repository.DiscountRepository;
import com.warehouse.system.repository.ProductRepository;
import com.warehouse.system.service.DiscountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.warehouse.system.util.PriceCalculator.applyDiscount;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiscountServiceImpl implements DiscountService {

    private final DiscountRepository discountRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional
    public DiscountResponse create(DiscountRequest request) {
        log.info("Creating new discount for product: {}", request.productId());
        validatePeriod(request);
        ensureNoOverlap(request, null);
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new NotFoundException("Product not found: " + request.productId()));

        Discount discount = Discount.builder()
                .product(product)
                .discountPercent(request.discountPercent())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .build();
        
        Discount saved = discountRepository.save(discount);
        log.info("Discount created with ID: {}", saved.getId());
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public DiscountResponse update(Long id, DiscountRequest request) {
        Discount discount = findEntity(id);
        validatePeriod(request);
        ensureNoOverlap(request, id);
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new NotFoundException("Product not found: " + request.productId()));

        discount.setProduct(product);
        discount.setDiscountPercent(request.discountPercent());
        discount.setStartDate(request.startDate());
        discount.setEndDate(request.endDate());
        return mapToResponse(discountRepository.save(discount));
    }

    @Override
    @Transactional(readOnly = true)
    public DiscountResponse getById(Long id) {
        return mapToResponse(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiscountResponse> getAll() {
        log.info("Fetching all discounts");
        return discountRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Deleting discount with ID: {}", id);
        discountRepository.delete(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateDiscountedPrice(Long productId) {
        log.info("Calculating discounted price for product: {}", productId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product not found: " + productId));

        return discountRepository.findActiveDiscount(productId, LocalDateTime.now())
                .map(discount -> {
                    BigDecimal discountedPrice = applyDiscount(product.getPrice(), discount.getDiscountPercent());
                    log.info("Active discount found: {}%. New price: {}", discount.getDiscountPercent(), discountedPrice);
                    return discountedPrice;
                })
                .orElseGet(() -> {
                    log.info("No active discount found. Returning original price: {}", product.getPrice());
                    return product.getPrice();
                });
    }

    private DiscountResponse mapToResponse(Discount discount) {
        return DiscountResponse.builder()
                .id(discount.getId())
                .productId(discount.getProduct().getId())
                .productName(discount.getProduct().getName())
                .discountPercent(discount.getDiscountPercent())
                .startDate(discount.getStartDate())
                .endDate(discount.getEndDate())
                .build();
    }

    private void validatePeriod(DiscountRequest request) {
        if (!request.endDate().isAfter(request.startDate())) {
            throw new BadRequestException("Discount end date must be after start date");
        }
    }

    private void ensureNoOverlap(DiscountRequest request, Long excludeId) {
        if (discountRepository.existsOverlappingDiscount(
                request.productId(), request.startDate(), request.endDate(), excludeId)) {
            throw new BadRequestException("Discount period overlaps an existing discount for this product");
        }
    }

    private Discount findEntity(Long id) {
        return discountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Discount not found: " + id));
    }
}
