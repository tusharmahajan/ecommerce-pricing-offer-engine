package com.ecommerce.pricing.offer.strategy;

import com.ecommerce.pricing.model.CartItem;
import com.ecommerce.pricing.offer.Offer;

import java.math.BigDecimal;
import java.util.List;

public final class BestSingleOfferStrategy implements OfferSelectionStrategy {

    @Override
    public Offer selectOffer(CartItem item, List<Offer> validOffers) {
        Offer best = null;
        BigDecimal bestDiscount = BigDecimal.valueOf(-1);

        for (Offer offer : validOffers) {
            BigDecimal discount = offer.calculateDiscount(item);
            if (discount.compareTo(bestDiscount) > 0) {
                bestDiscount = discount;
                best = offer;
            }
        }
        return best;
    }
}
