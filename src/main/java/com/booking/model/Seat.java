package com.booking.model;

import java.time.Instant;
import java.util.Optional;

/**
 * Immutable snapshot of a seat's current state.
 */
public record Seat(
        String seatId,
        SeatStatus status,
        Optional<String> heldByUserId,
        Optional<String> bookedByUserId,
        Optional<Instant> holdExpiresAt
) {
    public static Seat available(String seatId) {
        return new Seat(seatId, SeatStatus.AVAILABLE, Optional.empty(), Optional.empty(), Optional.empty());
    }
}
