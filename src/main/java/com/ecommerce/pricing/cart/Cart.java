package com.ecommerce.pricing.cart;

import com.ecommerce.pricing.exception.ValidationException;
import com.ecommerce.pricing.model.CartItem;
import com.ecommerce.pricing.model.Product;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public final class Cart {

    private final String cartId;
    // productId -> CartItem
    private final Map<String, CartItem> items = new ConcurrentHashMap<>();

    public Cart(String cartId) {
        if (cartId == null || cartId.isBlank()) {
            throw new ValidationException("Cart id must not be blank");
        }
        this.cartId = cartId;
    }

    public String getCartId() {
        return cartId;
    }

    public void addItem(Product product, int quantity) {
        if (product == null) {
            throw new ValidationException("Cannot add null product to cart " + cartId);
        }
        if (quantity <= 0) {
            throw new ValidationException("Quantity must be > 0 when adding to cart " + cartId);
        }
        items.merge(product.getId(), new CartItem(product, quantity), (existing, added) -> new CartItem(product, existing.getQuantity() + added.getQuantity()));
    }

    public Collection<CartItem> getItems() {
        return items.values();
    }

    @Override
    public String toString() {
        return "Cart{cartId='" + cartId + "', items=" + items.values() + "}";
    }
}
