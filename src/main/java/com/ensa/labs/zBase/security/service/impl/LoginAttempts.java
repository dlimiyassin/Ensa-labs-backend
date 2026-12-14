package com.ensa.labs.zBase.security.service.impl;

import com.ensa.labs.zBase.security.bean.User;

import java.time.Duration;
import java.time.Instant;

/** Updated under a database row lock. Independent of manual account suspension. */
final class LoginAttempts {
    private static final int LIMIT = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);
    private static final Duration BLOCK = Duration.ofMinutes(15);

    private LoginAttempts() {}

    static boolean blocked(User user, Instant now) {
        return user.getLoginBlockedUntil() != null && now.isBefore(user.getLoginBlockedUntil());
    }

    static void failed(User user, Instant now) {
        if (user.getLoginWindowStart() == null || !now.isBefore(user.getLoginWindowStart().plus(WINDOW))) {
            user.setLoginWindowStart(now);
            user.setFailedLogins(0);
        }
        int count = user.getFailedLogins() + 1;
        user.setFailedLogins(count);
        if (count >= LIMIT) {
            user.setLoginBlockedUntil(now.plus(BLOCK));
        }
    }

    static void clear(User user) {
        user.setFailedLogins(null);
        user.setLoginWindowStart(null);
        user.setLoginBlockedUntil(null);
    }
}
