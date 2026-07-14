package com.warehouse.system.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PriceCalculatorTest {

    @Test
    void applyDiscount_ValidDiscount() {
        BigDecimal result = PriceCalculator.applyDiscount(new BigDecimal("100.00"), 20);
        assertThat(result).isEqualByComparingTo(new BigDecimal("80.00"));
    }

    @Test
    void applyDiscount_ZeroPercent_ReturnsOriginal() {
        BigDecimal result = PriceCalculator.applyDiscount(new BigDecimal("99.99"), 0);
        assertThat(result).isEqualByComparingTo(new BigDecimal("99.99"));
    }

    @Test
    void applyDiscount_HundredPercent_ReturnsZero() {
        BigDecimal result = PriceCalculator.applyDiscount(new BigDecimal("50.00"), 100);
        assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void applyDiscount_NullPercent_ReturnsOriginal() {
        BigDecimal result = PriceCalculator.applyDiscount(new BigDecimal("99.99"), null);
        assertThat(result).isEqualByComparingTo(new BigDecimal("99.99"));
    }

    @Test
    void applyDiscount_RoundingHalfUp() {
        BigDecimal result = PriceCalculator.applyDiscount(new BigDecimal("10.00"), 33);
        assertThat(result).isEqualByComparingTo(new BigDecimal("6.70"));
    }
}
