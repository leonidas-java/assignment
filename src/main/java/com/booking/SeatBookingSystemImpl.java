package com.booking;

import com.booking.model.BookingResult;
import com.booking.model.HoldResult;
import com.booking.model.Seat;

import java.time.Duration;
import java.util.List;

public class SeatBookingSystemImpl implements SeatBookingSystem {
    private final int totalSeats;
    private final Duration holdTimeout;

    /**
     * @param totalSeats  number of seats (IDs: "seat-1" through "seat-N")
     * @param holdTimeout how long a hold lasts before expiring
     */
    public SeatBookingSystemImpl(int totalSeats, Duration holdTimeout) {
        this.totalSeats = totalSeats;
        this.holdTimeout = holdTimeout;

        // TODO: Implement
        throw new UnsupportedOperationException("Implement me!");
    }

    @Override
    public HoldResult holdSeat(String seatId, String userId) {
        throw new UnsupportedOperationException("Implement me!");
    }

    @Override
    public BookingResult confirmBooking(String seatId, String userId) {
        throw new UnsupportedOperationException("Implement me!");
    }

    @Override
    public boolean releaseHold(String seatId, String userId) {
        throw new UnsupportedOperationException("Implement me!");
    }

    @Override
    public List<Seat> getAvailableSeats() {
        throw new UnsupportedOperationException("Implement me!");
    }

    @Override
    public Seat getSeatStatus(String seatId) {
        throw new UnsupportedOperationException("Implement me!");
    }
}
