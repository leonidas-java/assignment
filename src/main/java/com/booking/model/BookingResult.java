package com.booking.model;

public record BookingResult(
        boolean success,
        String seatId,
        String userId,
        String message
) {
    public static BookingResult success(String seatId, String userId) {
        return new BookingResult(true, seatId, userId, "Seat booked successfully");
    }

    public static BookingResult failure(String seatId, String userId, String reason) {
        return new BookingResult(false, seatId, userId, reason);
    }
}
