package com.danzo.backend.stats;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PeriodTests {

    private static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");
    private static final LocalDate DEC_1 = LocalDate.of(2026, 12, 1);
    private static final LocalDate DEC_31 = LocalDate.of(2026, 12, 31);

    @Test
    void firstAndLastDayAreIncluded() {
        Period december = Period.of(DEC_1, DEC_31, BERLIN);

        assertFalse(december.contains(Instant.parse("2026-11-30T22:59:59Z")));
        assertTrue(december.contains(Instant.parse("2026-11-30T23:00:00Z")));
        assertTrue(december.contains(Instant.parse("2026-12-31T22:59:59Z")));
        assertFalse(december.contains(Instant.parse("2026-12-31T23:00:00Z")));
    }

    @Test
    void noDatesMeansNoLimit() {
        Period always = Period.of(null, null, BERLIN);

        assertTrue(always.contains(Instant.parse("2020-01-01T00:00:00Z")));
    }

    @Test
    void onlyOneDateLimitsOneSide() {
        Period fromDecember = Period.of(DEC_1, null, BERLIN);
        Period untilDecember = Period.of(null, DEC_31, BERLIN);

        assertFalse(fromDecember.contains(Instant.parse("2026-11-01T12:00:00Z")));
        assertTrue(fromDecember.contains(Instant.parse("2027-02-01T12:00:00Z")));
        assertTrue(untilDecember.contains(Instant.parse("2026-11-01T12:00:00Z")));
        assertFalse(untilDecember.contains(Instant.parse("2027-02-01T12:00:00Z")));
    }
}
