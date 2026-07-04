package com.ecommerce.pricing.offer;

import com.ecommerce.pricing.exception.ValidationException;
import com.ecommerce.pricing.model.CartItem;
import com.ecommerce.pricing.offer.strategy.DiscountStrategy;

import java.math.BigDecimal;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public final class Offer {

    private final String id;
    private final OfferType type;
    private final Set<String> applicableProductIds;
    private final int minQuantity;
    private final DiscountStrategy discountStrategy;

    private final AtomicInteger remainingGlobalUses;

    public Offer(String id, OfferType type, Set<String> applicableProductIds, int minQuantity, int maxGlobalUses, DiscountStrategy discountStrategy) {

        if (id == null || id.isBlank()) {
            throw new ValidationException("Offer id must not be blank");
        }
        if (type == null) {
            throw new ValidationException("Offer type must not be null for offer: " + id);
        }
        if (applicableProductIds == null || applicableProductIds.isEmpty()) {
            throw new ValidationException("Offer must map to at least one product id: " + id);
        }
        if (minQuantity <= 0) {
            throw new ValidationException("Offer minQuantity must be > 0 for offer: " + id);
        }
        if (maxGlobalUses <= 0) {
            throw new ValidationException("Offer maxGlobalUses must be > 0 for offer: " + id);
        }
        if (discountStrategy == null) {
            throw new ValidationException("Offer discountStrategy must not be null for offer: " + id);
        }

        this.id = id;
        this.type = type;
        this.applicableProductIds = applicableProductIds;
        this.minQuantity = minQuantity;
        this.discountStrategy = discountStrategy;
        this.remainingGlobalUses = new AtomicInteger(maxGlobalUses);
    }

    public String getId() {
        return id;
    }

    public boolean isValidFor(CartItem item) {
        return applicableProductIds.contains(item.getProduct().getId()) && item.getQuantity() >= minQuantity && remainingGlobalUses.get() > 0;
    }

    public BigDecimal calculateDiscount(CartItem item) {
        return discountStrategy.calculateDiscount(item);
    }


    public boolean isValidConsumption() {
        while (true) {
            int current = remainingGlobalUses.get();
            if (current <= 0) {
                return false;
            }
            if (remainingGlobalUses.compareAndSet(current, current - 1)) {
                return true;
            }
        }
    }


    public void releaseConsumption() {
        remainingGlobalUses.incrementAndGet();
    }

    @Override
    public String toString() {
        return "Offer{id='" + id + "', type=" + type + ", remainingGlobalUses=" + remainingGlobalUses.get() + "}";
    }
}
