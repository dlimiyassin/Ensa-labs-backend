package com.ensa.labs.zBase.security.service.impl;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Failed logins per client address, on top of the per-account cooldown ({@link LoginAttempts}).
 * <p>
 * The account cooldown alone lets one client try a common password once on every account (password
 * spraying) without ever locking one. Here a client address that fails {@link #LIMIT} logins within
 * {@link #WINDOW}, on any accounts, is refused for {@link #BLOCK}. Kept in memory: a restart clears it.
 */
@Component
public class LoginRateLimiter {

    static final int LIMIT = 10;
    static final Duration WINDOW = Duration.ofMinutes(15);
    static final Duration BLOCK = Duration.ofMinutes(15);
    /** Above this many tracked addresses, stale entries are dropped. */
    private static final int MAX_TRACKED = 10_000;

    private final Map<String, Entry> entries = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginRateLimiter() {
        this(Clock.systemUTC());
    }

    LoginRateLimiter(Clock clock) {
        this.clock = clock;
    }

    /** True while the address is blocked. */
    public boolean blocked(String address) {
        Entry entry = entries.get(key(address));
        if (entry == null) return false;
        synchronized (entry) {
            return entry.blockedUntil != null && clock.instant().isBefore(entry.blockedUntil);
        }
    }

    /** Records a failed login of that address; blocks it once over the limit. */
    public void failed(String address) {
        Instant now = clock.instant();
        if (entries.size() > MAX_TRACKED) prune(now);
        Entry entry = entries.computeIfAbsent(key(address), k -> new Entry());
        synchronized (entry) {
            while (!entry.failures.isEmpty() && !entry.failures.peekFirst().isAfter(now.minus(WINDOW))) {
                entry.failures.pollFirst();
            }
            entry.failures.addLast(now);
            if (entry.failures.size() >= LIMIT) {
                entry.blockedUntil = now.plus(BLOCK);
                entry.failures.clear();
            }
        }
    }

    private void prune(Instant now) {
        entries.entrySet().removeIf(e -> {
            synchronized (e.getValue()) {
                Entry entry = e.getValue();
                boolean stillBlocked = entry.blockedUntil != null && now.isBefore(entry.blockedUntil);
                boolean recentFailure = !entry.failures.isEmpty() && entry.failures.peekLast().isAfter(now.minus(WINDOW));
                return !stillBlocked && !recentFailure;
            }
        });
    }

    private static String key(String address) {
        return address == null ? "unknown" : address;
    }

    private static final class Entry {
        private final Deque<Instant> failures = new ArrayDeque<>();
        private Instant blockedUntil;
    }
}
