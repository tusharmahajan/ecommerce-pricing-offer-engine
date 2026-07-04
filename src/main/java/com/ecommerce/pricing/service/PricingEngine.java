package com.ecommerce.pricing.service;

import com.ecommerce.pricing.cart.Cart;
import com.ecommerce.pricing.cart.CartEvaluationResult;
import com.ecommerce.pricing.cart.LineItemResult;
import com.ecommerce.pricing.exception.NotFoundException;
import com.ecommerce.pricing.exception.ValidationException;
import com.ecommerce.pricing.model.CartItem;
import com.ecommerce.pricing.model.Product;
import com.ecommerce.pricing.offer.Offer;
import com.ecommerce.pricing.offer.strategy.BestSingleOfferStrategy;
import com.ecommerce.pricing.offer.strategy.OfferSelectionStrategy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class PricingEngine {

    private final ProductService productService;
    private final OfferService offerService;

    private final Map<String, Cart> carts = new ConcurrentHashMap<>();

    private final OfferSelectionStrategy offerSelectionStrategy;

    public PricingEngine() {
        this.productService = new ProductService();
        this.offerService = new OfferService();
        this.offerSelectionStrategy = new BestSingleOfferStrategy();
    }

    public void addProduct(String productId, BigDecimal basePrice) {
        productService.addProduct(productId, basePrice);
    }

    public void createPercentageOffer(String offerId, Set<String> productIds, BigDecimal discountPercentage,
                                       int minQuantity, int maxGlobalUses) {
        validateOfferProducts(productIds);
        offerService.createPercentageOffer(offerId, productIds, discountPercentage, minQuantity, maxGlobalUses);
    }

    public void createFlatOffer(String offerId, Set<String> productIds, BigDecimal discountAmount, int minQuantity, int maxGlobalUses) {
        validateOfferProducts(productIds);
        offerService.createFlatOffer(offerId, productIds, discountAmount, minQuantity, maxGlobalUses);
    }

    private void validateOfferProducts(Set<String> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            throw new ValidationException("Offer must reference at least one product");
        }
        for (String pid : productIds) {
            productService.getProduct(pid);
        }
    }

    public void createCart(String cartId) {
        Cart cart = new Cart(cartId);
        Cart existing = carts.putIfAbsent(cartId, cart);
        if (existing != null) {
            throw new ValidationException("Cart already exists: " + cartId);
        }
    }

    public void addToCart(String cartId, String productId, int quantity) {
        Cart cart = getCart(cartId);
        Product product = productService.getProduct(productId);
        cart.addItem(product, quantity);
    }

    private Cart getCart(String cartId) {
        Cart cart = carts.get(cartId);
        if (cart == null) {
            throw new NotFoundException("Cart not found: " + cartId);
        }
        return cart;
    }

    public CartEvaluationResult evaluateCart(String cartId) {
        Cart cart = getCart(cartId);
        return computeEvaluation(cart);
    }


    private CartEvaluationResult computeEvaluation(Cart cart) {
        List<LineItemResult> lineResults = new ArrayList<>();
        BigDecimal totalBase = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;

        for (CartItem item : cart.getItems()) {
            BigDecimal base = item.getLineBaseValue();

            List<Offer> validOffers = offerService.findValidOffers(item);
            Offer best = offerSelectionStrategy.selectOffer(item, validOffers);

            BigDecimal discount = (best == null) ? BigDecimal.ZERO : best.calculateDiscount(item);

            BigDecimal finalValue = base.subtract(discount);

            lineResults.add(new LineItemResult(item.getProduct().getId(), item.getQuantity(),
                    base, validOffers, best, discount, finalValue));

            totalBase = totalBase.add(base);
            totalDiscount = totalDiscount.add(discount);
        }

        BigDecimal finalAmount = totalBase.subtract(totalDiscount);
        return new CartEvaluationResult(cart.getCartId(), lineResults, totalBase, totalDiscount, finalAmount);
    }


    public void checkoutCart(String cartId) {
        Cart cart = getCart(cartId);

        CartEvaluationResult evaluation = computeEvaluation(cart);

        List<Offer> intendedOffers = new ArrayList<>();
        for (LineItemResult line : evaluation.getLineResults()) {
            Offer applied = line.getAppliedOffer();
            if (applied != null && !intendedOffers.contains(applied)) {
                intendedOffers.add(applied);
            }
        }

        List<Offer> reserved = new ArrayList<>();
        boolean allReserved = true;
        for (Offer offer : intendedOffers) {
            if (offer.isValidConsumption()) {
                reserved.add(offer);
            } else {
                allReserved = false;
                break;
            }
        }

        if (allReserved) {
            return;
        }

        rollback(reserved);
    }

    private void rollback(List<Offer> reserved) {
        for (Offer offer : reserved) {
            offer.releaseConsumption();
        }
    }
}
