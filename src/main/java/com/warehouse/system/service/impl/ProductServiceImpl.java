package com.warehouse.system.service.impl;

import com.warehouse.system.dto.common.PageResponse;
import com.warehouse.system.dto.product.ProductRequest;
import com.warehouse.system.dto.product.ProductResponse;
import com.warehouse.system.entity.Category;
import com.warehouse.system.entity.Product;
import com.warehouse.system.entity.Discount;
import com.warehouse.system.exception.BadRequestException;
import com.warehouse.system.exception.NotFoundException;
import com.warehouse.system.repository.CategoryRepository;
import com.warehouse.system.repository.ProductRepository;
import com.warehouse.system.repository.DiscountRepository;
import com.warehouse.system.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

import static com.warehouse.system.util.PriceCalculator.applyDiscount;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final DiscountRepository discountRepository;

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request) {
        if (productRepository.existsBySkuIgnoreCase(request.sku())) {
            throw new BadRequestException("Product with SKU already exists: " + request.sku());
        }
        Category category = findCategory(request.categoryId());

        Product product = Product.builder()
                .sku(request.sku())
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .category(category)
                .build();

        return toResponse(productRepository.save(product), null);
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findEntity(id);
        Category category = findCategory(request.categoryId());

        product.setSku(request.sku());
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCategory(category);

        return toResponse(productRepository.save(product), findActiveDiscountPercent(product.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        Product product = findEntity(id);
        return toResponse(product, findActiveDiscountPercent(product.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getAll(Long categoryId, Pageable pageable) {
        Page<Product> page = (categoryId != null)
                ? productRepository.findByCategoryId(categoryId, pageable)
                : productRepository.findAll(pageable);
        Map<Long, Integer> activeDiscounts = findActiveDiscounts(page.getContent());
        return PageResponse.of(page.map(product -> toResponse(product, activeDiscounts.get(product.getId()))));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Product product = findEntity(id);
        productRepository.delete(product);
    }

    private Product findEntity(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found with id: " + id));
    }

    private Category findCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Category not found with id: " + categoryId));
    }

    private ProductResponse toResponse(Product product, Integer discountPercent) {
        return ProductResponse.builder()
                .id(product.getId())
                .sku(product.getSku())
                .name(product.getName())
                .description(product.getDescription())
                .basePrice(product.getPrice())
                .currentPrice(applyDiscount(product.getPrice(), discountPercent))
                .discountPercent(discountPercent)
                .categoryId(product.getCategory().getId())
                .categoryName(product.getCategory().getName())
                .createdAt(product.getCreatedAt())
                .build();
    }

    private Integer findActiveDiscountPercent(Long productId) {
        return discountRepository.findActiveDiscount(productId, LocalDateTime.now())
                .map(Discount::getDiscountPercent)
                .orElse(null);
    }

    private Map<Long, Integer> findActiveDiscounts(Collection<Product> products) {
        if (products.isEmpty()) {
            return Map.of();
        }
        return discountRepository.findActiveDiscounts(
                        products.stream().map(Product::getId).toList(), LocalDateTime.now())
                .stream()
                .collect(Collectors.toMap(discount -> discount.getProduct().getId(), Discount::getDiscountPercent));
    }
}
