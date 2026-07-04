package com.ecommerce.pricing.service;

import com.ecommerce.pricing.exception.ValidationException;
import com.ecommerce.pricing.factory.OfferFactory;
import com.ecommerce.pricing.model.CartItem;
import com.ecommerce.pricing.offer.Offer;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;


public final class OfferService {

    // offerId -> Offer
    private final Map<String, Offer> offers = new ConcurrentHashMap<>();

    public void createPercentageOffer(String offerId, Set<String> productIds, BigDecimal discountPercentage,
                                       int minQuantity, int maxGlobalUses) {
        Offer offer = OfferFactory.createPercentageOffer(offerId, productIds, discountPercentage, minQuantity, maxGlobalUses);
        addToOfferMap(offer);
    }

    public void createFlatOffer(String offerId, Set<String> productIds, BigDecimal discountAmount,
                                 int minQuantity, int maxGlobalUses) {
        Offer offer = OfferFactory.createFlatOffer(offerId, productIds, discountAmount, minQuantity, maxGlobalUses);
        addToOfferMap(offer);
    }

    private void addToOfferMap(Offer offer) {
        Offer existing = offers.putIfAbsent(offer.getId(), offer);
        if (existing != null) {
            throw new ValidationException("Offer already exists: " + offer.getId());
        }
    }

    public List<Offer> findValidOffers(CartItem item) {
        List<Offer> valid = new ArrayList<>();
        for (Offer offer : offers.values()) {
            if (offer.isValidFor(item)) {
                valid.add(offer);
            }
        }
        return valid;
    }
}
