package com.danzo.backend.stats;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public record Period(Instant start, Instant end) {

    public static Period of(LocalDate from, LocalDate to, ZoneId zone) {
        Instant start = from == null ? null : from.atStartOfDay(zone).toInstant();
        Instant end = to == null ? null : to.plusDays(1).atStartOfDay(zone).toInstant();
        return new Period(start, end);
    }

    public boolean contains(Instant moment) {
        if (start != null && moment.isBefore(start)) {
            return false;
        }
        if (end != null && !moment.isBefore(end)) {
            return false;
        }
        return true;
    }
}