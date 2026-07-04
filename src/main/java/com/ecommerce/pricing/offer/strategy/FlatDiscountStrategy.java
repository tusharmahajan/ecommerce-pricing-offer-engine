package com.ecommerce.pricing.offer.strategy;

import com.ecommerce.pricing.exception.ValidationException;
import com.ecommerce.pricing.model.CartItem;

import java.math.BigDecimal;

public final class FlatDiscountStrategy implements DiscountStrategy {

    private final BigDecimal amountPerUnit;

    public FlatDiscountStrategy(BigDecimal amountPerUnit) {
        if (amountPerUnit == null || amountPerUnit.signum() < 0) {
            throw new ValidationException("Flat discount amount must be >= 0");
        }
        this.amountPerUnit = amountPerUnit;
    }

    @Override
    public BigDecimal calculateDiscount(CartItem item) {
        BigDecimal rawDiscount = amountPerUnit
                .multiply(BigDecimal.valueOf(item.getQuantity()));

        BigDecimal lineBase = item.getLineBaseValue();
        return rawDiscount.min(lineBase);
    }
}
