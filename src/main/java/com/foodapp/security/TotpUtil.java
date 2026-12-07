package com.foodapp.security;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.OptionalLong;

public final class TotpUtil {

    private static final String BASE32_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
    private static final int SECRET_BYTES = 20; // 160-bit secret
    private static final int PERIOD_SECONDS = 30;
    private static final int DIGITS = 6;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private TotpUtil() {}

    public static String generateBase32Secret() {
        byte[] bytes = new byte[SECRET_BYTES];
        SECURE_RANDOM.nextBytes(bytes);
        return base32Encode(bytes);
    }

    public static String buildOtpAuthUri(String issuer, String email, String base32Secret) {
        String encIssuer = URLEncoder.encode(issuer, StandardCharsets.UTF_8).replace("+", "%20");
        String encEmail = URLEncoder.encode(email, StandardCharsets.UTF_8).replace("+", "%20");
        return String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s&algorithm=SHA1&digits=%d&period=%d",
                encIssuer, encEmail, base32Secret, encIssuer, DIGITS, PERIOD_SECONDS);
    }

    /**
     * Verifies a 6-digit TOTP code within +/- 1 time-step (30s) window.
     * Returns the matched time-step index if valid (for replay protection), or empty if invalid.
     */
    public static OptionalLong verifyCode(String base32Secret, String code, long epochSeconds, Long lastUsedStep) {
        if (code == null || !code.matches("\\d{6}")) {
            return OptionalLong.empty();
        }
        long currentStep = epochSeconds / PERIOD_SECONDS;
        byte[] key = base32Decode(base32Secret);

        for (long offset = -1; offset <= 1; offset++) {
            long step = currentStep + offset;
            if (lastUsedStep != null && step <= lastUsedStep) {
                continue;
            }
            String expected = generateCodeForStep(key, step);
            if (CryptoUtil.constantTimeEquals(expected, code)) {
                return OptionalLong.of(step);
            }
        }
        return OptionalLong.empty();
    }

    public static String generateCodeForStep(byte[] key, long step) {
        try {
            byte[] data = ByteBuffer.allocate(8).putLong(step).array();
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
            byte[] hash = mac.doFinal(data);

            int offset = hash[hash.length - 1] & 0x0F;
            int binary = ((hash[offset] & 0x7F) << 24)
                    | ((hash[offset + 1] & 0xFF) << 16)
                    | ((hash[offset + 2] & 0xFF) << 8)
                    | (hash[offset + 3] & 0xFF);
            int otp = binary % 1_000_000;
            return String.format("%06d", otp);
        } catch (Exception e) {
            throw new IllegalStateException("TOTP generation failed", e);
        }
    }

    public static String base32Encode(byte[] data) {
        StringBuilder sb = new StringBuilder((data.length * 8 + 4) / 5);
        int buffer = data[0];
        int next = 1;
        int bitsLeft = 8;
        while (bitsLeft > 0 || next < data.length) {
            if (bitsLeft < 5) {
                if (next < data.length) {
                    buffer <<= 8;
                    buffer |= (data[next++] & 0xFF);
                    bitsLeft += 8;
                } else {
                    int pad = 5 - bitsLeft;
                    buffer <<= pad;
                    bitsLeft += pad;
                }
            }
            int idx = 0x1F & (buffer >> (bitsLeft - 5));
            bitsLeft -= 5;
            sb.append(BASE32_ALPHABET.charAt(idx));
        }
        return sb.toString();
    }

    public static byte[] base32Decode(String base32) {
        String clean = base32.trim().replaceAll("=", "").toUpperCase();
        byte[] out = new byte[clean.length() * 5 / 8];
        int buffer = 0;
        int bitsLeft = 0;
        int count = 0;
        for (char c : clean.toCharArray()) {
            int val = BASE32_ALPHABET.indexOf(c);
            if (val < 0) throw new IllegalArgumentException("Invalid Base32 char");
            buffer <<= 5;
            buffer |= (val & 0x1F);
            bitsLeft += 5;
            if (bitsLeft >= 8) {
                out[count++] = (byte) ((buffer >> (bitsLeft - 8)) & 0xFF);
                bitsLeft -= 8;
            }
        }
        return out;
    }
}
