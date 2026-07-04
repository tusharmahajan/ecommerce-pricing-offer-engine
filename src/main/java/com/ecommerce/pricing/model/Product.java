package com.ecommerce.pricing.model;

import com.ecommerce.pricing.exception.ValidationException;

import java.math.BigDecimal;
import java.util.Objects;


public final class Product {

    private final String id;
    private final BigDecimal basePrice;

    public Product(String id, BigDecimal basePrice) {
        if (id == null || id.isBlank()) {
            throw new ValidationException("Product id must not be blank");
        }
        if (basePrice == null || basePrice.signum() < 0) {
            // signum() < 0 means the number is negative
            throw new ValidationException("Product base price must be >= 0 for id: " + id);
        }
        this.id = id;
        this.basePrice = basePrice;
    }

    public String getId() {
        return id;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Product{id='" + id + "', basePrice=" + basePrice + "}";
    }
}
