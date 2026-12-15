package com.ensa.labs.zBase.security.service.impl;

import org.springframework.security.authentication.BadCredentialsException;

import java.time.Duration;
import java.time.Instant;

/**
 * Login refused because the account is blocked after too many failed attempts (see {@link LoginAttempts}).
 * A {@link BadCredentialsException}, so the failed attempt that caused it is still saved; answered with
 * 423 and the time left (GlobalExceptionHandler).
 */
public class AccountBlockedException extends BadCredentialsException {

    private final long minutesLeft;

    public AccountBlockedException(Instant blockedUntil, Instant now) {
        super("Account temporarily blocked");
        long seconds = Math.max(0, Duration.between(now, blockedUntil).getSeconds());
        this.minutesLeft = Math.max(1, (seconds + 59) / 60);
    }

    public long getMinutesLeft() {
        return minutesLeft;
    }

    /** What the login page shows. */
    public String userMessage() {
        return "Vous êtes bloqué, revenez dans " + minutesLeft + " min.";
    }
}
