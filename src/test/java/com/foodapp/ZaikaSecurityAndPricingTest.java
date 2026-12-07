package com.foodapp;

import com.foodapp.catalog.dto.CatalogDtos.PriceBreakdownDto;
import com.foodapp.catalog.entity.CatalogCoupon;
import com.foodapp.catalog.service.PriceCalculator;
import com.foodapp.security.CryptoUtil;
import com.foodapp.security.TotpUtil;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.OptionalLong;

import static org.junit.jupiter.api.Assertions.*;

class ZaikaSecurityAndPricingTest {

    @Test
    void otpGenerationAndConstantTimeHmacVerification() {
        String otp = CryptoUtil.generateSixDigitOtp();
        assertEquals(6, otp.length());
        assertTrue(otp.matches("\\d{6}"));

        String secret = "test-otp-hmac-secret";
        String hash = CryptoUtil.hmacSha256(otp, secret);
        assertTrue(CryptoUtil.constantTimeEquals(hash, CryptoUtil.hmacSha256(otp, secret)));
        assertFalse(CryptoUtil.constantTimeEquals(hash, CryptoUtil.hmacSha256("000001", secret)));
    }

    @Test
    void totpVerificationSupportsTimeWindowAndRejectsReplay() {
        String secret = TotpUtil.generateBase32Secret();
        byte[] key = TotpUtil.base32Decode(secret);
        long nowSeconds = Instant.now().getEpochSecond();
        long currentStep = nowSeconds / 30;

        String code = TotpUtil.generateCodeForStep(key, currentStep);
        OptionalLong firstMatch = TotpUtil.verifyCode(secret, code, nowSeconds, null);
        assertTrue(firstMatch.isPresent());
        assertEquals(currentStep, firstMatch.getAsLong());

        // Replay with same step must be rejected
        OptionalLong replayMatch = TotpUtil.verifyCode(secret, code, nowSeconds, currentStep);
        assertTrue(replayMatch.isEmpty());

        // Previous step (-1) within +/-1 window is accepted when not yet used
        String prevCode = TotpUtil.generateCodeForStep(key, currentStep - 1);
        assertTrue(TotpUtil.verifyCode(secret, prevCode, nowSeconds, null).isPresent());
    }

    @Test
    void aesGcmEncryptsAndDecryptsTotpSecret() {
        String keyB64 = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";
        String rawSecret = TotpUtil.generateBase32Secret();
        String encrypted = CryptoUtil.encryptAesGcm(rawSecret, keyB64);
        assertNotEquals(rawSecret, encrypted);
        assertEquals(rawSecret, CryptoUtil.decryptAesGcm(encrypted, keyB64));
    }

    @Test
    void priceCalculatorComputesGstDeliveryAndCouponServerSide() {
        CatalogCoupon coupon = new CatalogCoupon();
        ReflectionTestUtils.setField(coupon, "code", "ZAIKA20");
        ReflectionTestUtils.setField(coupon, "discountType", "PERCENT");
        ReflectionTestUtils.setField(coupon, "discountValue", new BigDecimal("20.00"));
        ReflectionTestUtils.setField(coupon, "minOrderAmount", new BigDecimal("399.00"));
        ReflectionTestUtils.setField(coupon, "maxDiscount", new BigDecimal("150.00"));
        ReflectionTestUtils.setField(coupon, "active", true);

        PriceBreakdownDto res = PriceCalculator.calculate(new BigDecimal("500.00"), coupon);
        assertEquals(new BigDecimal("500.00"), res.subtotal());
        assertEquals(new BigDecimal("100.00"), res.discountAmount());
        assertEquals(new BigDecimal("20.00"), res.gstAmount()); // 5% of 400
        assertEquals(new BigDecimal("40.00"), res.deliveryFee()); // under 599
        assertEquals(new BigDecimal("460.00"), res.totalAmount());

        // Free delivery at 599+
        PriceBreakdownDto freeDel = PriceCalculator.calculate(new BigDecimal("600.00"), null);
        assertEquals(new BigDecimal("0.00"), freeDel.deliveryFee());
        assertEquals(new BigDecimal("630.00"), freeDel.totalAmount());
    }
}
