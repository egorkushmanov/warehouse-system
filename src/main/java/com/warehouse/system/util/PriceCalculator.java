package com.warehouse.system.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class PriceCalculator {

    private PriceCalculator() {
    }

    public static BigDecimal applyDiscount(BigDecimal basePrice, Integer discountPercent) {
        if (discountPercent == null) {
            return basePrice;
        }
        BigDecimal multiplier = BigDecimal.valueOf(100 - discountPercent)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return basePrice.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }
}
