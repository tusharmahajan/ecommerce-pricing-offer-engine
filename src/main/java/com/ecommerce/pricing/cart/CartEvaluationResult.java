package com.ecommerce.pricing.cart;

import java.math.BigDecimal;
import java.util.List;

public final class CartEvaluationResult {

    private final String cartId;
    private final List<LineItemResult> lineResults;
    private final BigDecimal totalBase;
    private final BigDecimal totalDiscount;
    private final BigDecimal finalAmount;

    public CartEvaluationResult(String cartId,
                                List<LineItemResult> lineResults,
                                BigDecimal totalBase,
                                BigDecimal totalDiscount,
                                BigDecimal finalAmount) {
        this.cartId = cartId;
        this.lineResults = List.copyOf(lineResults);
        this.totalBase = totalBase;
        this.totalDiscount = totalDiscount;
        this.finalAmount = finalAmount;
    }

    public List<LineItemResult> getLineResults() {
        return lineResults;
    }

    public String printResult() {
        StringBuilder sb = new StringBuilder();
        sb.append("Evaluation for ").append(cartId).append(":\n");

        for (LineItemResult line : lineResults) {
            sb.append("  ")
              .append(line.getProductId())
              .append(": Qty ").append(line.getQuantity())
              .append(". Base = ").append(money(line.getBaseValue()))
              .append(". Valid Offers: ")
              .append(formatValidOffers(line))
              .append(". ");

            if (line.getAppliedOffer() != null) {
                sb.append("Best Offer Applied: ")
                  .append(line.getAppliedOffer().getId())
                  .append(". ");
            }

            sb.append("Discount = ").append(money(line.getDiscount()))
              .append(". Final = ").append(money(line.getFinalValue()))
              .append(".\n");
        }

        sb.append(" Cart Total: Base = ").append(money(totalBase))
          .append(". Total Discount = ").append(money(totalDiscount))
          .append(". Final Amount To Pay = ").append(money(finalAmount))
          .append(".");

        return sb.toString();
    }

    private String formatValidOffers(LineItemResult line) {
        if (line.getValidOffers().isEmpty()) {
            return "None";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < line.getValidOffers().size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(line.getValidOffers().get(i).getId());
        }
        return sb.toString();
    }

    private String money(BigDecimal value) {
        BigDecimal stripped = value.stripTrailingZeros();
        if (stripped.scale() <= 0) {
            return stripped.toBigInteger().toString();
        }
        return stripped.toPlainString();
    }
}
