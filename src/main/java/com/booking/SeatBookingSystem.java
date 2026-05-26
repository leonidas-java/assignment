package com.booking;

import com.booking.model.BookingResult;
import com.booking.model.HoldResult;
import com.booking.model.Seat;

import java.util.List;

/**
 * A concurrent seat booking system.
 *
 * All methods must be safe to call concurrently from multiple threads.
 *
 * Invariants:
 * - A seat can only be held by one user at a time
 * - A seat can only be booked by the user currently holding it
 * - A seat can never be double-booked
 * - Expired holds are eventually released
 */
public interface SeatBookingSystem {

    /**
     * Attempt to hold a seat for a user.
     * A held seat is reserved temporarily — the user has a window to confirm.
     * If the seat is already held or booked, this should fail.
     */
    HoldResult holdSeat(String seatId, String userId);

    /**
     * Confirm a booking for a seat the user currently holds.
     * Transitions the seat from HELD to BOOKED permanently.
     */
    BookingResult confirmBooking(String seatId, String userId);

    /**
     * Release a hold on a seat, making it available again.
     *
     * @return true if the hold was released, false if the user didn't hold it
     */
    boolean releaseHold(String seatId, String userId);

    /**
     * Get all currently available (not held, not booked) seats.
     */
    List<Seat> getAvailableSeats();

    /**
     * Get the current state of a specific seat.
     *
     * @return the seat state, or null if seat doesn't exist
     */
    Seat getSeatStatus(String seatId);
}
