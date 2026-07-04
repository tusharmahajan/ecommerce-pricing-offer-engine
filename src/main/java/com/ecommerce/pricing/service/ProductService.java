package com.ecommerce.pricing.service;

import com.ecommerce.pricing.exception.NotFoundException;
import com.ecommerce.pricing.exception.ValidationException;
import com.ecommerce.pricing.model.Product;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ProductService {

    private final Map<String, Product> products = new ConcurrentHashMap<>();

    public Product addProduct(String productId, BigDecimal basePrice) {
        Product product = new Product(productId, basePrice);
        Product existing = products.putIfAbsent(productId, product);
        if (existing != null) {
            throw new ValidationException("Product already exists: " + productId);
        }
        return product;
    }

    public Product getProduct(String productId) {
        Product product = products.get(productId);
        if (product == null) {
            throw new NotFoundException("Product not found: " + productId);
        }
        return product;
    }
}
