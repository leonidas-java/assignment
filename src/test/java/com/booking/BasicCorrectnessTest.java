package com.booking;

import com.booking.model.BookingResult;
import com.booking.model.HoldResult;
import com.booking.model.Seat;
import com.booking.model.SeatStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BasicCorrectnessTest {

    private static final int TOTAL_SEATS = 10;
    private static final Duration HOLD_TIMEOUT = Duration.ofSeconds(5);

    private SeatBookingSystem system;

    @BeforeEach
    void setUp() {
        system = new SeatBookingSystemImpl(TOTAL_SEATS, HOLD_TIMEOUT);
    }

    @Test
    @DisplayName("All seats start as available")
    void allSeatsStartAvailable() {
        List<Seat> available = system.getAvailableSeats();
        assertEquals(TOTAL_SEATS, available.size());
        for (Seat seat : available) {
            assertEquals(SeatStatus.AVAILABLE, seat.status());
        }
    }

    @Test
    @DisplayName("Single user can hold and book a seat")
    void singleUserHoldAndBook() {
        HoldResult hold = system.holdSeat("seat-1", "user-A");
        assertTrue(hold.success());

        Seat seat = system.getSeatStatus("seat-1");
        assertEquals(SeatStatus.HELD, seat.status());
        assertEquals("user-A", seat.heldByUserId().orElse(null));

        BookingResult booking = system.confirmBooking("seat-1", "user-A");
        assertTrue(booking.success());

        seat = system.getSeatStatus("seat-1");
        assertEquals(SeatStatus.BOOKED, seat.status());
        assertEquals("user-A", seat.bookedByUserId().orElse(null));
    }

    @Test
    @DisplayName("Cannot hold a seat that is already held")
    void cannotDoubleHold() {
        system.holdSeat("seat-1", "user-A");
        HoldResult result = system.holdSeat("seat-1", "user-B");
        assertFalse(result.success());
    }

    @Test
    @DisplayName("Cannot book a seat without holding it")
    void cannotBookWithoutHold() {
        BookingResult result = system.confirmBooking("seat-1", "user-A");
        assertFalse(result.success());
    }

    @Test
    @DisplayName("Cannot book a seat held by another user")
    void cannotBookOthersHold() {
        system.holdSeat("seat-1", "user-A");
        BookingResult result = system.confirmBooking("seat-1", "user-B");
        assertFalse(result.success());
    }

    @Test
    @DisplayName("Released hold makes seat available again")
    void releaseHoldMakesSeatAvailable() {
        system.holdSeat("seat-1", "user-A");
        boolean released = system.releaseHold("seat-1", "user-A");
        assertTrue(released);

        Seat seat = system.getSeatStatus("seat-1");
        assertEquals(SeatStatus.AVAILABLE, seat.status());

        HoldResult result = system.holdSeat("seat-1", "user-B");
        assertTrue(result.success());
    }

    @Test
    @DisplayName("Cannot release a hold you don't own")
    void cannotReleaseOthersHold() {
        system.holdSeat("seat-1", "user-A");
        boolean released = system.releaseHold("seat-1", "user-B");
        assertFalse(released);

        Seat seat = system.getSeatStatus("seat-1");
        assertEquals(SeatStatus.HELD, seat.status());
        assertEquals("user-A", seat.heldByUserId().orElse(null));
    }

    @Test
    @DisplayName("Booked seat cannot be held or released")
    void bookedSeatIsImmutable() {
        system.holdSeat("seat-1", "user-A");
        system.confirmBooking("seat-1", "user-A");

        HoldResult hold = system.holdSeat("seat-1", "user-B");
        assertFalse(hold.success());

        boolean released = system.releaseHold("seat-1", "user-A");
        assertFalse(released);
    }

    @Test
    @DisplayName("Expired hold makes seat available again")
    void expiredHoldsAreReleased() throws Exception {
        SeatBookingSystem shortTimeout = new SeatBookingSystemImpl(5, Duration.ofMillis(200));

        HoldResult hold = shortTimeout.holdSeat("seat-1", "user-A");
        assertTrue(hold.success());

        Thread.sleep(500);

        Seat seat = shortTimeout.getSeatStatus("seat-1");
        assertEquals(SeatStatus.AVAILABLE, seat.status());

        HoldResult newHold = shortTimeout.holdSeat("seat-1", "user-B");
        assertTrue(newHold.success());
    }

    @Test
    @DisplayName("Cannot confirm booking after hold expires")
    void cannotConfirmExpiredHold() throws Exception {
        SeatBookingSystem shortTimeout = new SeatBookingSystemImpl(5, Duration.ofMillis(200));

        shortTimeout.holdSeat("seat-1", "user-A");
        Thread.sleep(500);

        BookingResult result = shortTimeout.confirmBooking("seat-1", "user-A");
        assertFalse(result.success());
    }

    @Test
    @DisplayName("Available seats count tracks state changes")
    void availableCountTracksState() {
        assertEquals(TOTAL_SEATS, system.getAvailableSeats().size());

        system.holdSeat("seat-1", "user-A");
        assertEquals(TOTAL_SEATS - 1, system.getAvailableSeats().size());

        system.holdSeat("seat-2", "user-B");
        assertEquals(TOTAL_SEATS - 2, system.getAvailableSeats().size());

        system.confirmBooking("seat-1", "user-A");
        assertEquals(TOTAL_SEATS - 2, system.getAvailableSeats().size());

        system.releaseHold("seat-2", "user-B");
        assertEquals(TOTAL_SEATS - 1, system.getAvailableSeats().size());
    }
}
