package com.ecommerce.pricing.model;

import com.ecommerce.pricing.exception.ValidationException;

import java.math.BigDecimal;

public final class CartItem {

    private final Product product;
    private final int quantity;

    public CartItem(Product product, int quantity) {
        if (product == null) {
            throw new ValidationException("CartItem product must not be null");
        }
        if (quantity <= 0) {
            throw new ValidationException("CartItem quantity must be > 0 for product: " + product.getId());
        }
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getLineBaseValue() {
        return product.getBasePrice().multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public String toString() {
        return "CartItem{product=" + product.getId() + ", quantity=" + quantity + "}";
    }
}
