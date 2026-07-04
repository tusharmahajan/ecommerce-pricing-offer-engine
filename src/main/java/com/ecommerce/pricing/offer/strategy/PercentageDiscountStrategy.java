package com.ecommerce.pricing.offer.strategy;

import com.ecommerce.pricing.exception.ValidationException;
import com.ecommerce.pricing.model.CartItem;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class PercentageDiscountStrategy implements DiscountStrategy {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private final BigDecimal percentage;

    public PercentageDiscountStrategy(BigDecimal percentage) {
        if (percentage == null || percentage.signum() < 0 || percentage.compareTo(HUNDRED) > 0) {
            throw new ValidationException("Discount percentage must be between 0 and 100");
        }
        this.percentage = percentage;
    }

    @Override
    public BigDecimal calculateDiscount(CartItem item) {
        BigDecimal lineBase = item.getLineBaseValue();
        return lineBase.multiply(percentage).divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }
}
