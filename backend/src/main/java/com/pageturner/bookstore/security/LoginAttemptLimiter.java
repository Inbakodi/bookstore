package com.pageturner.bookstore.security;

import com.pageturner.bookstore.exception.TooManyLoginAttemptsException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Slows down password guessing: after {@code maxFailures} failed sign-ins within {@code window} for the same
 * email + client address, that pair is locked for {@code lockout}. Unknown emails are counted exactly like
 * known ones, so the lock does not reveal which accounts exist. Keying on email AND address means an attacker
 * cannot lock a victim out from another machine.
 *
 * State is in memory: it resets on restart and is not shared between several server instances (use a shared
 * store such as Redis if the API is scaled out). The address is the TCP peer; behind a reverse proxy configure
 * Spring's forward-headers support so it is the real client and not the proxy.
 */
@Component
public class LoginAttemptLimiter {

    private static final int SWEEP_THRESHOLD = 10_000;

    private final Clock clock;
    private final int maxFailures;
    private final Duration window;
    private final Duration lockout;
    private final ConcurrentMap<String, Entry> entries = new ConcurrentHashMap<>();

    @Autowired
    public LoginAttemptLimiter(Clock clock,
                               @Value("${app.login.max-failures:5}") int maxFailures,
                               @Value("${app.login.window:PT15M}") Duration window,
                               @Value("${app.login.lockout:PT15M}") Duration lockout) {
        this.clock = clock;
        this.maxFailures = maxFailures;
        this.window = window;
        this.lockout = lockout;
    }

    private static final class Entry {
        final Deque<Instant> failures = new ArrayDeque<>();
        Instant lockedUntil;
    }

    private static String key(String email, String address) {
        return (email == null ? "" : email.trim().toLowerCase(Locale.ROOT)) + "|" + address;
    }

    /** @throws TooManyLoginAttemptsException while this email + address is locked */
    public void checkAllowed(String email, String address) {
        Entry e = entries.get(key(email, address));
        if (e == null) {
            return;
        }
        synchronized (e) {
            Instant now = clock.instant();
            if (e.lockedUntil != null && now.isBefore(e.lockedUntil)) {
                throw new TooManyLoginAttemptsException(Math.max(1, Duration.between(now, e.lockedUntil).toSeconds()));
            }
        }
    }

    public void recordFailure(String email, String address) {
        sweepIfLarge();
        Entry e = entries.computeIfAbsent(key(email, address), k -> new Entry());
        synchronized (e) {
            Instant now = clock.instant();
            if (e.lockedUntil != null && !now.isBefore(e.lockedUntil)) {
                e.lockedUntil = null;       // an expired lock starts a fresh count
                e.failures.clear();
            }
            e.failures.addLast(now);
            while (!e.failures.isEmpty() && e.failures.peekFirst().isBefore(now.minus(window))) {
                e.failures.removeFirst();
            }
            if (e.failures.size() >= maxFailures) {
                e.lockedUntil = now.plus(lockout);
            }
        }
    }

    /** Forget all counters (used by tests). */
    public void reset() {
        entries.clear();
    }

    public void recordSuccess(String email, String address) {
        entries.remove(key(email, address));
    }

    /** Keeps memory bounded when many different emails/addresses fail: drop entries that can no longer matter. */
    private void sweepIfLarge() {
        if (entries.size() < SWEEP_THRESHOLD) {
            return;
        }
        Instant now = clock.instant();
        entries.entrySet().removeIf(en -> {
            Entry e = en.getValue();
            synchronized (e) {
                boolean lockActive = e.lockedUntil != null && now.isBefore(e.lockedUntil);
                boolean recent = !e.failures.isEmpty() && !e.failures.peekLast().isBefore(now.minus(window));
                return !lockActive && !recent;
            }
        });
    }
}
