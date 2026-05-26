package com.booking.model;

public record HoldResult(
        boolean success,
        String seatId,
        String userId,
        String message
) {
    public static HoldResult success(String seatId, String userId) {
        return new HoldResult(true, seatId, userId, "Seat held successfully");
    }

    public static HoldResult failure(String seatId, String userId, String reason) {
        return new HoldResult(false, seatId, userId, reason);
    }
}
