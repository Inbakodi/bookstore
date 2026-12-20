package com.pageturner.bookstore.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.pageturner.bookstore.exception.TooManyLoginAttemptsException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LoginAttemptLimiterTest {

    /** A clock the test can move forward. */
    private static final class MutableClock extends Clock {
        private Instant now = Instant.parse("2030-01-01T10:00:00Z");

        void advance(Duration d) {
            now = now.plus(d);
        }

        @Override public java.time.ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(java.time.ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    }

    private MutableClock clock;
    private LoginAttemptLimiter limiter;

    @BeforeEach
    void setUp() {
        clock = new MutableClock();
        limiter = new LoginAttemptLimiter(clock, 5, Duration.ofMinutes(15), Duration.ofMinutes(15));
    }

    private void fail(int times, String email, String address) {
        for (int i = 0; i < times; i++) {
            limiter.checkAllowed(email, address);
            limiter.recordFailure(email, address);
        }
    }

    @Test
    void allowsFourFailuresThenLocksOnTheFifth() {
        fail(4, "a@x.com", "1.1.1.1");
        assertThatCode(() -> limiter.checkAllowed("a@x.com", "1.1.1.1")).doesNotThrowAnyException();
        limiter.recordFailure("a@x.com", "1.1.1.1");
        assertThatThrownBy(() -> limiter.checkAllowed("a@x.com", "1.1.1.1"))
                .isInstanceOf(TooManyLoginAttemptsException.class)
                .extracting(e -> ((TooManyLoginAttemptsException) e).getRetryAfterSeconds())
                .isEqualTo(900L);
    }

    @Test
    void lockExpiresAndTheCountStartsAgain() {
        fail(5, "a@x.com", "1.1.1.1");
        clock.advance(Duration.ofMinutes(14));
        assertThatThrownBy(() -> limiter.checkAllowed("a@x.com", "1.1.1.1")).isInstanceOf(TooManyLoginAttemptsException.class);
        clock.advance(Duration.ofMinutes(2));
        assertThatCode(() -> limiter.checkAllowed("a@x.com", "1.1.1.1")).doesNotThrowAnyException();
        fail(4, "a@x.com", "1.1.1.1");   // fresh count: four more failures are still tolerated
        assertThatCode(() -> limiter.checkAllowed("a@x.com", "1.1.1.1")).doesNotThrowAnyException();
    }

    @Test
    void failuresOutsideTheWindowDoNotCount() {
        fail(4, "a@x.com", "1.1.1.1");
        clock.advance(Duration.ofMinutes(16));
        limiter.recordFailure("a@x.com", "1.1.1.1");   // old four have aged out: this is failure #1
        assertThatCode(() -> limiter.checkAllowed("a@x.com", "1.1.1.1")).doesNotThrowAnyException();
    }

    @Test
    void successClearsTheCount() {
        fail(4, "a@x.com", "1.1.1.1");
        limiter.recordSuccess("a@x.com", "1.1.1.1");
        fail(4, "a@x.com", "1.1.1.1");
        assertThatCode(() -> limiter.checkAllowed("a@x.com", "1.1.1.1")).doesNotThrowAnyException();
    }

    @Test
    void lockIsPerEmailAndPerAddressSoAVictimCannotBeLockedOutFromElsewhere() {
        fail(5, "victim@x.com", "6.6.6.6");   // attacker hammers the victim's email
        assertThatThrownBy(() -> limiter.checkAllowed("victim@x.com", "6.6.6.6")).isInstanceOf(TooManyLoginAttemptsException.class);
        assertThatCode(() -> limiter.checkAllowed("victim@x.com", "2.2.2.2")).doesNotThrowAnyException();  // the real owner
        assertThatCode(() -> limiter.checkAllowed("other@x.com", "6.6.6.6")).doesNotThrowAnyException();
    }

    @Test
    void emailIsMatchedCaseInsensitivelyAndTrimmed() {
        fail(5, "Alex@Example.com", "1.1.1.1");
        assertThatThrownBy(() -> limiter.checkAllowed("  alex@example.COM ", "1.1.1.1")).isInstanceOf(TooManyLoginAttemptsException.class);
    }

    @Test
    void unknownAndKnownEmailsAreTreatedTheSame() {
        // The limiter has no notion of "exists", so locking cannot be used to discover accounts.
        fail(5, "does-not-exist@x.com", "1.1.1.1");
        assertThat(catchLocked("does-not-exist@x.com")).isTrue();
    }

    private boolean catchLocked(String email) {
        try {
            limiter.checkAllowed(email, "1.1.1.1");
            return false;
        } catch (TooManyLoginAttemptsException e) {
            return true;
        }
    }
}
