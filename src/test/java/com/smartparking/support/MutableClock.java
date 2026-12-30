package com.smartparking.support;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** A clock the tests can move. */
public class MutableClock extends Clock {
    private Instant now;

    public MutableClock(LocalDateTime start) {
        set(start);
    }

    public final void set(LocalDateTime time) {
        now = time.toInstant(ZoneOffset.UTC);
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return now;
    }
}
