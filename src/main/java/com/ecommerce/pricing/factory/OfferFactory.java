package com.ecommerce.pricing.factory;

import com.ecommerce.pricing.offer.Offer;
import com.ecommerce.pricing.offer.OfferType;
import com.ecommerce.pricing.offer.strategy.FlatDiscountStrategy;
import com.ecommerce.pricing.offer.strategy.PercentageDiscountStrategy;

import java.math.BigDecimal;
import java.util.Set;

public final class OfferFactory {

    private OfferFactory() {}

    public static Offer createPercentageOffer(String offerId, Set<String> productIds, BigDecimal discountPercentage,
                                              int minQuantity, int maxGlobalUses) {
        return new Offer(offerId, OfferType.PERCENTAGE, productIds, minQuantity, maxGlobalUses, new PercentageDiscountStrategy(discountPercentage));
    }


    public static Offer createFlatOffer(String offerId, Set<String> productIds, BigDecimal discountAmount, int minQuantity,
                                        int maxGlobalUses) {
        return new Offer(offerId, OfferType.FLAT, productIds, minQuantity, maxGlobalUses, new FlatDiscountStrategy(discountAmount)
        );
    }
}
