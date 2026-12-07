package com.foodapp.catalog.service;

import com.foodapp.catalog.dto.CatalogDtos.PriceBreakdownDto;
import com.foodapp.catalog.entity.CatalogCoupon;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public final class PriceCalculator {

    private static final BigDecimal GST_RATE = new BigDecimal("0.05");
    private static final BigDecimal FREE_DELIVERY_THRESHOLD = new BigDecimal("599.00");
    private static final BigDecimal STANDARD_DELIVERY_FEE = new BigDecimal("40.00");

    private PriceCalculator() {}

    public static PriceBreakdownDto calculate(BigDecimal subtotal, CatalogCoupon coupon) {
        BigDecimal safeSubtotal = subtotal.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        BigDecimal discount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        String appliedCode = null;

        if (coupon != null && coupon.isActive()
                && (coupon.getExpiresAt() == null || coupon.getExpiresAt().isAfter(LocalDateTime.now()))
                && safeSubtotal.compareTo(coupon.getMinOrderAmount()) >= 0) {
            appliedCode = coupon.getCode();
            if ("PERCENT".equalsIgnoreCase(coupon.getDiscountType())) {
                discount = safeSubtotal.multiply(coupon.getDiscountValue())
                        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            } else {
                discount = coupon.getDiscountValue().setScale(2, RoundingMode.HALF_UP);
            }
            if (coupon.getMaxDiscount() != null && discount.compareTo(coupon.getMaxDiscount()) > 0) {
                discount = coupon.getMaxDiscount().setScale(2, RoundingMode.HALF_UP);
            }
            if (discount.compareTo(safeSubtotal) > 0) {
                discount = safeSubtotal;
            }
        }

        BigDecimal discountedSubtotal = safeSubtotal.subtract(discount);
        BigDecimal gst = discountedSubtotal.multiply(GST_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal deliveryFee = safeSubtotal.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : (safeSubtotal.compareTo(FREE_DELIVERY_THRESHOLD) >= 0
                    ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                    : STANDARD_DELIVERY_FEE);

        BigDecimal total = discountedSubtotal.add(gst).add(deliveryFee).setScale(2, RoundingMode.HALF_UP);
        return new PriceBreakdownDto(safeSubtotal, gst, deliveryFee, discount, total, appliedCode);
    }
}
