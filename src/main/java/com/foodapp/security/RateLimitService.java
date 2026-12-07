package com.foodapp.security;

import com.foodapp.common.exception.BadRequestException;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitService {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    private final Map<String, FailureState> failures = new ConcurrentHashMap<>();

    public void checkRateLimit(String key, int capacity, Duration period) {
        Bucket bucket = buckets.computeIfAbsent(key, k ->
                Bucket.builder()
                        .addLimit(Bandwidth.builder().capacity(capacity).refillGreedy(capacity, period).build())
                        .build()
        );
        if (!bucket.tryConsume(1)) {
            throw new BadRequestException("Too many requests. Please wait a moment before trying again.");
        }
    }

    public void checkLockout(String key) {
        FailureState state = failures.get(key);
        if (state != null && state.lockedUntil != null && Instant.now().isBefore(state.lockedUntil)) {
            throw new BadRequestException("Account temporarily locked due to repeated failed attempts. Try again later.");
        }
    }

    public void recordFailure(String key) {
        failures.compute(key, (k, existing) -> {
            FailureState st = existing == null ? new FailureState() : existing;
            st.count++;
            if (st.count >= 5) {
                long lockMinutes = Math.min(30, (long) Math.pow(2, st.count - 5));
                st.lockedUntil = Instant.now().plusSeconds(lockMinutes * 60);
            }
            return st;
        });
    }

    public void clearFailures(String key) {
        failures.remove(key);
    }

    private static class FailureState {
        int count = 0;
        Instant lockedUntil;
    }
}
