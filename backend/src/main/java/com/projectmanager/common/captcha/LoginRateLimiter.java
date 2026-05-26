package com.projectmanager.common.captcha;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginRateLimiter {

    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    private static class Attempt {
        int count;
        long firstAttemptTime;
        Attempt() { this.count = 1; this.firstAttemptTime = System.currentTimeMillis(); }
    }

    public boolean isBlocked(String key) {
        Attempt a = attempts.get(key);
        if (a == null) return false;
        if (System.currentTimeMillis() - a.firstAttemptTime > 15 * 60 * 1000) {
            attempts.remove(key);
            return false;
        }
        return a.count >= 5;
    }

    public void recordAttempt(String key) {
        attempts.compute(key, (k, v) -> {
            if (v == null || System.currentTimeMillis() - v.firstAttemptTime > 15 * 60 * 1000) {
                return new Attempt();
            }
            v.count++;
            return v;
        });
    }

    public void clear(String key) {
        attempts.remove(key);
    }
}
