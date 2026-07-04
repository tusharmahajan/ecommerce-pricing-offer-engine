package com.ecommerce.pricing.cart;

import com.ecommerce.pricing.offer.Offer;

import java.math.BigDecimal;
import java.util.List;

public final class LineItemResult {

    private final String productId;
    private final int quantity;
    private final BigDecimal baseValue;
    private final List<Offer> validOffers;
    private final Offer appliedOffer;
    private final BigDecimal discount;
    private final BigDecimal finalValue;

    public LineItemResult(String productId, int quantity, BigDecimal baseValue, List<Offer> validOffers, Offer appliedOffer, BigDecimal discount, BigDecimal finalValue) {
        this.productId = productId;
        this.quantity = quantity;
        this.baseValue = baseValue;
        this.validOffers = List.copyOf(validOffers);
        this.appliedOffer = appliedOffer;
        this.discount = discount;
        this.finalValue = finalValue;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getBaseValue() {
        return baseValue;
    }

    public List<Offer> getValidOffers() {
        return validOffers;
    }

    public Offer getAppliedOffer() {
        return appliedOffer;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public BigDecimal getFinalValue() {
        return finalValue;
    }
}
