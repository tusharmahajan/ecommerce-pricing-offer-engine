package com.ecommerce.pricing.offer.strategy;

import com.ecommerce.pricing.model.CartItem;
import com.ecommerce.pricing.offer.Offer;

import java.util.List;

public interface OfferSelectionStrategy {

    Offer selectOffer(CartItem item, List<Offer> validOffers);
}
