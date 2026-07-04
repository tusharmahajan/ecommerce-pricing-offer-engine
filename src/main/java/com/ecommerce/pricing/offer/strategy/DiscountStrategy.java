package com.ecommerce.pricing.offer.strategy;

import com.ecommerce.pricing.model.CartItem;

import java.math.BigDecimal;

public interface DiscountStrategy {

    BigDecimal calculateDiscount(CartItem item);
}
