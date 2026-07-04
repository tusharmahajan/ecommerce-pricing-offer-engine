import com.ecommerce.pricing.cart.CartEvaluationResult;
import com.ecommerce.pricing.service.PricingEngine;

import java.math.BigDecimal;
import java.util.Set;


public class PricingEngineDemo {

    public static void main(String[] args) {
        PricingEngine engine = new PricingEngine();

        engine.addProduct("Shirt", BigDecimal.valueOf(1000));
        engine.addProduct("Shoes", BigDecimal.valueOf(2000));
        engine.addProduct("Socks", BigDecimal.valueOf(500));


        engine.createPercentageOffer("OFFER1", Set.of("Shirt", "Socks"), BigDecimal.valueOf(10), 2, 2);
        engine.createFlatOffer("OFFER2", Set.of("Shoes"), BigDecimal.valueOf(300), 1, 5);
        engine.createPercentageOffer("OFFER3", Set.of("Shoes"), BigDecimal.valueOf(20), 2, 1);

        //cart-1
        engine.createCart("Cart1");
        engine.addToCart("Cart1", "Shirt", 2);
        engine.addToCart("Cart1", "Shoes", 2);

        CartEvaluationResult eval1 = engine.evaluateCart("Cart1");
        System.out.println(eval1.printResult());


        engine.checkoutCart("Cart1");
        System.out.println("Checked out Cart1. OFFER1 has 1 use left, OFFER3 has 0 uses left.");

        // cart-2, offer 3 is exhausted, fallback to offer-2
        engine.createCart("Cart2");
        engine.addToCart("Cart2", "Shirt", 2);
        engine.addToCart("Cart2", "Shoes", 2);

        CartEvaluationResult eval2 = engine.evaluateCart("Cart2");
        System.out.println(eval2.printResult());

        engine.checkoutCart("Cart2");
        System.out.println("Checked out Cart2. OFFER1 has 0 uses left.");

        // cart-3 offer-1 is exhausted, socks get no offer
        engine.createCart("Cart3");
        engine.addToCart("Cart3", "Socks", 3);

        CartEvaluationResult eval3 = engine.evaluateCart("Cart3");
        System.out.println(eval3.printResult());

    }
}
